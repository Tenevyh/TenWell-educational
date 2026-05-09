package com.example.tenwell.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey
    val id: String,
    val userId: String,
    val userName: String,
    val status: OrderStatus,
    val totalAmount: Double,
    val deliveryMethod: DeliveryMethod,
    val comment: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val requiresApproval: Boolean = false,
    val approvedBy: String? = null,
    val approvedAt: Long? = null,
    val executedBy: String? = null,
    val executedAt: Long? = null
)

enum class OrderStatus {
    PENDING,           // Ожидает проверки
    APPROVAL_REQUIRED, // Требует согласования
    APPROVED,          // Согласован
    REJECTED,          // Отклонен
    IN_PROGRESS,       // В обработке (исполнитель)
    READY,             // Готов к выдаче
    COMPLETED,         // Выполнен
    CANCELLED          // Отменен
}

enum class DeliveryMethod {
    PICKUP,    // Самовывоз
    DELIVERY   // Доставка в офис
}
