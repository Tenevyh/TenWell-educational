package com.example.tenwell.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = Order::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Medicine::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["orderId"]),
        Index(value = ["medicineId"])
    ]
)
data class OrderItem(
    @PrimaryKey
    val id: String,
    val orderId: String,
    val medicineId: String,
    val medicineName: String,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double
)
