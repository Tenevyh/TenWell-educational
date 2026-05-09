package com.example.tenwell.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class User(
    @PrimaryKey
    val id: String,
    val email: String,
    val name: String,
    val role: UserRole,
    val department: String? = null,
    val monthlyLimit: Double = 5000.0, // Лимит на месяц в рублях
    val usedLimit: Double = 0.0 // Использованный лимит
)

enum class UserRole {
    EMPLOYEE,      // Сотрудник
    HR_COORDINATOR, // HR/координатор
    APPROVER,      // Согласующий
    EXECUTOR       // Исполнитель (аптека/склад)
}
