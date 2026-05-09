package com.example.tenwell.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tenwell.data.model.AuditAction
import com.example.tenwell.data.model.AuditLog
import com.example.tenwell.data.model.Medicine
import com.example.tenwell.data.model.Order
import com.example.tenwell.data.model.OrderItem
import com.example.tenwell.data.repository.AuditRepository
import com.example.tenwell.data.repository.OrderRepository
import com.example.tenwell.data.repository.UserRepository
import com.example.tenwell.domain.OrderPolicy
import com.example.tenwell.util.AppNotificationManager
import com.example.tenwell.util.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

data class CartItem(
    val medicine: Medicine,
    var quantity: Int
)

class CartViewModel(
    private val orderRepository: OrderRepository,
    private val userRepository: UserRepository,
    private val notificationManager: AppNotificationManager,
    private val auditRepository: AuditRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    // ID текущего пользователя хранится локально в ViewModel и не протекает в UI.
    private var currentUserId: String = ""

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _deliveryMethod = MutableStateFlow(com.example.tenwell.data.model.DeliveryMethod.PICKUP)
    val deliveryMethod: StateFlow<com.example.tenwell.data.model.DeliveryMethod> = _deliveryMethod.asStateFlow()

    private val _comment = MutableStateFlow("")
    val comment: StateFlow<String> = _comment.asStateFlow()

    val totalAmount: StateFlow<Double> = _cartItems.asStateFlow().let { flow ->
        // Сумма — производное состояние корзины; отдельный StateFlow оставляет расчет внутри ViewModel.
        MutableStateFlow(0.0).apply {
            viewModelScope.launch {
                flow.collect { items ->
                    value = items.sumOf { it.medicine.price * it.quantity }
                }
            }
        }
    }

    init {
        viewModelScope.launch {
            // Подписка на DataStore: при смене пользователя корзина остаётся, но создание заказа пойдёт от новой сессии.
            preferencesManager.getCurrentUserId().collectLatest { userId ->
                currentUserId = userId.orEmpty()
            }
        }
    }

    fun addToCart(medicine: Medicine, quantity: Int = 1) {
        val currentItems = _cartItems.value.toMutableList()
        val existingItem = currentItems.find { it.medicine.id == medicine.id }
        
        if (existingItem != null) {
            existingItem.quantity += quantity
        } else {
            currentItems.add(CartItem(medicine, quantity))
        }
        
        _cartItems.value = currentItems
    }

    fun removeFromCart(medicineId: String) {
        _cartItems.value = _cartItems.value.filter { it.medicine.id != medicineId }
    }

    fun updateQuantity(medicineId: String, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(medicineId)
            return
        }
        
        _cartItems.value = _cartItems.value.map {
            if (it.medicine.id == medicineId) {
                it.copy(quantity = quantity)
            } else {
                it
            }
        }
    }

    fun setDeliveryMethod(method: com.example.tenwell.data.model.DeliveryMethod) {
        _deliveryMethod.value = method
    }

    fun setComment(comment: String) {
        _comment.value = comment
    }

    suspend fun createOrder(): CreateOrderResult {
        val items = _cartItems.value
        if (items.isEmpty()) return CreateOrderResult.EmptyCart
        if (currentUserId.isBlank()) return CreateOrderResult.Unauthorized

        val user = userRepository.getUserById(currentUserId) ?: return CreateOrderResult.Unauthorized
        val totalAmount = items.sumOf { it.medicine.price * it.quantity }

        val newUsedLimit = user.usedLimit + totalAmount
        if (!OrderPolicy.canSpend(user.usedLimit, user.monthlyLimit, totalAmount)) {
            // Структурированный результат позволяет UI показать причину отказа и цифры,
            // а не "что-то пошло не так".
            return CreateOrderResult.LimitExceeded(
                requestedAmount = totalAmount,
                availableAmount = OrderPolicy.availableLimit(user.usedLimit, user.monthlyLimit),
                deficit = OrderPolicy.limitDeficit(user.usedLimit, user.monthlyLimit, totalAmount)
            )
        }

        val requiresApproval = OrderPolicy.requiresApproval(
            totalAmount = totalAmount,
            hasApprovalRestrictedMedicine = items.any { it.medicine.requiresApproval }
        )

        val orderId = UUID.randomUUID().toString()
        val order = Order(
            id = orderId,
            userId = currentUserId,
            userName = user.name,
            status = OrderPolicy.initialStatus(requiresApproval),
            totalAmount = totalAmount,
            deliveryMethod = _deliveryMethod.value,
            comment = _comment.value.takeIf { it.isNotBlank() },
            requiresApproval = requiresApproval
        )

        val orderItems = items.map { item ->
            OrderItem(
                id = UUID.randomUUID().toString(),
                orderId = orderId,
                medicineId = item.medicine.id,
                medicineName = item.medicine.name,
                quantity = item.quantity,
                unitPrice = item.medicine.price,
                totalPrice = item.medicine.price * item.quantity
            )
        }

        orderRepository.insertOrder(order)
        orderRepository.insertAllOrderItems(orderItems)
        // usedLimit обновляется только после успешной вставки заказа.
        userRepository.updateUsedLimit(currentUserId, newUsedLimit)
        auditRepository.insertLog(
            AuditLog(
                id = UUID.randomUUID().toString(),
                userId = currentUserId,
                userName = user.name,
                userRole = user.role,
                action = AuditAction.CREATE_ORDER,
                entityType = "Order",
                entityId = orderId,
                details = "Создан заказ на сумму $totalAmount; позиций: ${items.size}"
            )
        )

        // Уведомление — часть "корпоративного" ощущения приложения: заказ создан, и пользователь сразу это видит.
        val statusText = if (requiresApproval) "требует согласования" else "ожидает проверки"
        notificationManager.showNotification(
            "Заказ создан",
            "Ваш заказ на сумму ${totalAmount}₽ $statusText",
            orderId
        )

        _cartItems.value = emptyList()
        _comment.value = ""

        return CreateOrderResult.Success(orderId, requiresApproval)
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _comment.value = ""
    }
}

sealed class CreateOrderResult {
    data class Success(
        val orderId: String,
        val requiresApproval: Boolean
    ) : CreateOrderResult()

    object EmptyCart : CreateOrderResult()
    object Unauthorized : CreateOrderResult()

    data class LimitExceeded(
        val requestedAmount: Double,
        val availableAmount: Double,
        val deficit: Double
    ) : CreateOrderResult()
}
