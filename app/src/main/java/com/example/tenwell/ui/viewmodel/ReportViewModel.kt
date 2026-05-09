package com.example.tenwell.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tenwell.data.repository.AuditRepository
import com.example.tenwell.data.repository.OrderRepository
import com.example.tenwell.util.CsvEscaper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportViewModel(
    private val orderRepository: OrderRepository,
    private val auditRepository: AuditRepository
) : ViewModel() {

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    suspend fun generateOrdersReport(startDate: Long, endDate: Long): String {
        _isGenerating.value = true
        return try {
            val ordersList = orderRepository.getAllOrders()
                .first()
                .filter { it.createdAt in startDate..endDate }
            val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

            buildString {
                appendLine(
                    CsvEscaper.row(
                        "ID заказа",
                        "Пользователь",
                        "Статус",
                        "Сумма",
                        "Способ получения",
                        "Дата создания",
                        "Комментарий"
                    )
                )
                ordersList.forEach { order ->
                    appendLine(
                        CsvEscaper.row(
                            order.id,
                            order.userName,
                            order.status,
                            order.totalAmount,
                            order.deliveryMethod,
                            dateFormat.format(Date(order.createdAt)),
                            order.comment.orEmpty()
                        )
                    )
                }
            }
        } finally {
            _isGenerating.value = false
        }
    }

    suspend fun generateAuditReport(startDate: Long, endDate: Long): String {
        _isGenerating.value = true
        return try {
            val logs = auditRepository.getLogsByDateRange(startDate, endDate)
            val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())

            buildString {
                appendLine(
                    CsvEscaper.row(
                        "ID",
                        "Пользователь",
                        "Роль",
                        "Действие",
                        "Тип сущности",
                        "ID сущности",
                        "Детали",
                        "Время"
                    )
                )
                logs.forEach { log ->
                    appendLine(
                        CsvEscaper.row(
                            log.id,
                            log.userName,
                            log.userRole,
                            log.action,
                            log.entityType,
                            log.entityId,
                            log.details.orEmpty(),
                            dateFormat.format(Date(log.timestamp))
                        )
                    )
                }
            }
        } finally {
            _isGenerating.value = false
        }
    }
}
