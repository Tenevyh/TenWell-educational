package com.example.tenwell.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tenwell.data.model.Order
import com.example.tenwell.data.model.OrderItem
import com.example.tenwell.data.model.OrderStatus
import com.example.tenwell.data.model.UserRole
import com.example.tenwell.data.repository.AuditRepository
import com.example.tenwell.data.repository.OrderRepository
import com.example.tenwell.data.repository.UserRepository
import com.example.tenwell.util.AppNotificationManager
import com.example.tenwell.util.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * ViewModel для работы с заказами в зависимости от роли.
 *
 * Идея простая: один и тот же экран "Заказы" должен показывать разные очереди
 * (свои заказы для сотрудника, очередь согласования для HR/Approver, очередь исполнения для Executor).
 */
class OrderViewModel(
    private val orderRepository: OrderRepository,
    private val userRepository: UserRepository,
    private val auditRepository: AuditRepository,
    private val notificationManager: AppNotificationManager,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _selectedOrder = MutableStateFlow<Order?>(null)
    val selectedOrder: StateFlow<Order?> = _selectedOrder.asStateFlow()

    private val _orderItems = MutableStateFlow<List<OrderItem>>(emptyList())
    val orderItems: StateFlow<List<OrderItem>> = _orderItems.asStateFlow()

    private val _currentUserRole = MutableStateFlow<UserRole?>(null)
    val currentUserRole: StateFlow<UserRole?> = _currentUserRole.asStateFlow()

    private var currentUserId: String = ""

    init {
        viewModelScope.launch {
            // Роль и списки заказов завязаны на текущую сессию из DataStore.
            preferencesManager.getCurrentUserId().collectLatest { userId ->
                if (userId == null) {
                    _currentUserRole.value = null
                    currentUserId = ""
                    _orders.value = emptyList()
                    return@collectLatest
                }
                val user = userRepository.getUserById(userId) ?: return@collectLatest
                currentUserId = user.id
                _currentUserRole.value = user.role
                when (user.role) {
                    UserRole.EMPLOYEE -> {
                        // Сотруднику показываем только его заказы.
                        orderRepository.getOrdersByUser(user.id).collect { list ->
                            _orders.value = list
                        }
                    }
                    UserRole.HR_COORDINATOR, UserRole.APPROVER -> {
                        // Согласующие роли видят "управленческие" статусы: что нужно решить и что уже решено.
                        orderRepository.getOrdersByStatuses(
                            listOf(
                                OrderStatus.APPROVAL_REQUIRED,
                                OrderStatus.PENDING,
                                OrderStatus.APPROVED,
                                OrderStatus.REJECTED
                            )
                        ).collect { list ->
                            _orders.value = list
                        }
                    }
                    UserRole.EXECUTOR -> {
                        // Исполнителю не нужны отклоненные/ожидающие согласования — только то, что можно обработать.
                        orderRepository.getOrdersByStatuses(
                            listOf(OrderStatus.APPROVED, OrderStatus.IN_PROGRESS, OrderStatus.READY)
                        ).collect { list ->
                            _orders.value = list
                        }
                    }
                }
            }
        }
    }

    suspend fun selectOrder(orderId: String) {
        val order = orderRepository.getOrderById(orderId)
        _selectedOrder.value = order
        if (order != null) {
            // Для детального экрана нужен синхронный "снимок" позиций, чтобы отрисовка была предсказуемой.
            _orderItems.value = orderRepository.getItemsByOrderIdSync(order.id)
        } else {
            _orderItems.value = emptyList()
        }
    }

    private fun currentRole(): UserRole? = _currentUserRole.value

    suspend fun approveOrder(orderId: String): Boolean {
        val role = currentRole() ?: return false
        if (role != UserRole.APPROVER && role != UserRole.HR_COORDINATOR) {
            return false
        }
        val user = userRepository.getUserById(currentUserId) ?: return false

        orderRepository.approveOrder(orderId, user.name, OrderStatus.APPROVED)

        // Аудит нужен, чтобы в отчетах можно было восстановить: кто и когда принял решение.
        auditRepository.insertLog(
            com.example.tenwell.data.model.AuditLog(
                id = UUID.randomUUID().toString(),
                userId = currentUserId,
                userName = user.name,
                userRole = role,
                action = com.example.tenwell.data.model.AuditAction.APPROVE_ORDER,
                entityType = "Order",
                entityId = orderId,
                details = "Заказ одобрен"
            )
        )

        notificationManager.showNotification(
            "Заказ одобрен",
            "Заказ #${orderId.take(8)} был одобрен",
            orderId
        )

        refreshSelectedOrder(orderId)
        return true
    }

    suspend fun rejectOrder(orderId: String, reason: String): Boolean {
        val role = currentRole() ?: return false
        if (role != UserRole.APPROVER && role != UserRole.HR_COORDINATOR) {
            return false
        }
        val user = userRepository.getUserById(currentUserId) ?: return false

        orderRepository.updateOrderStatus(orderId, OrderStatus.REJECTED)

        // Причина отказа сохраняется в тексте аудита.
        auditRepository.insertLog(
            com.example.tenwell.data.model.AuditLog(
                id = UUID.randomUUID().toString(),
                userId = currentUserId,
                userName = user.name,
                userRole = role,
                action = com.example.tenwell.data.model.AuditAction.REJECT_ORDER,
                entityType = "Order",
                entityId = orderId,
                details = "Заказ отклонен: $reason"
            )
        )

        notificationManager.showNotification(
            "Заказ отклонен",
            "Заказ #${orderId.take(8)} был отклонен. Причина: $reason",
            orderId
        )

        refreshSelectedOrder(orderId)
        return true
    }

    suspend fun startExecution(orderId: String): Boolean {
        if (currentRole() != UserRole.EXECUTOR) return false
        val user = userRepository.getUserById(currentUserId) ?: return false

        orderRepository.executeOrder(orderId, user.name, OrderStatus.IN_PROGRESS)

        // Все ключевые статусы исполнителя фиксируются как EXECUTE_ORDER; детали различаются текстом.
        auditRepository.insertLog(
            com.example.tenwell.data.model.AuditLog(
                id = UUID.randomUUID().toString(),
                userId = currentUserId,
                userName = user.name,
                userRole = UserRole.EXECUTOR,
                action = com.example.tenwell.data.model.AuditAction.EXECUTE_ORDER,
                entityType = "Order",
                entityId = orderId,
                details = "Заказ взят в обработку"
            )
        )

        refreshSelectedOrder(orderId)
        return true
    }

    suspend fun markReady(orderId: String): Boolean {
        if (currentRole() != UserRole.EXECUTOR) return false
        val user = userRepository.getUserById(currentUserId) ?: return false

        orderRepository.updateOrderStatus(orderId, OrderStatus.READY)

        auditRepository.insertLog(
            com.example.tenwell.data.model.AuditLog(
                id = UUID.randomUUID().toString(),
                userId = currentUserId,
                userName = user.name,
                userRole = UserRole.EXECUTOR,
                action = com.example.tenwell.data.model.AuditAction.EXECUTE_ORDER,
                entityType = "Order",
                entityId = orderId,
                details = "Заказ готов к выдаче"
            )
        )

        notificationManager.showNotification(
            "Заказ готов",
            "Заказ #${orderId.take(8)} готов к выдаче",
            orderId
        )

        refreshSelectedOrder(orderId)
        return true
    }

    suspend fun completeOrder(orderId: String): Boolean {
        if (currentRole() != UserRole.EXECUTOR) return false
        val user = userRepository.getUserById(currentUserId) ?: return false

        orderRepository.executeOrder(orderId, user.name, OrderStatus.COMPLETED)

        auditRepository.insertLog(
            com.example.tenwell.data.model.AuditLog(
                id = UUID.randomUUID().toString(),
                userId = currentUserId,
                userName = user.name,
                userRole = UserRole.EXECUTOR,
                action = com.example.tenwell.data.model.AuditAction.EXECUTE_ORDER,
                entityType = "Order",
                entityId = orderId,
                details = "Заказ выполнен"
            )
        )

        notificationManager.showNotification(
            "Заказ выполнен",
            "Заказ #${orderId.take(8)} был выполнен",
            orderId
        )

        refreshSelectedOrder(orderId)
        return true
    }

    suspend fun repeatOrder(orderId: String): Boolean {
        orderRepository.getOrderById(orderId) ?: return false
        orderRepository.getItemsByOrderIdSync(orderId)
        return true
    }

    private suspend fun refreshSelectedOrder(orderId: String) {
        val updated = orderRepository.getOrderById(orderId)
        if (_selectedOrder.value?.id == orderId) {
            _selectedOrder.value = updated
            if (updated != null) {
                _orderItems.value = orderRepository.getItemsByOrderIdSync(updated.id)
            }
        }
    }
}
