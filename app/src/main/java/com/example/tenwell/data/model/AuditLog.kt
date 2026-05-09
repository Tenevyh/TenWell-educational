package com.example.tenwell.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey
    val id: String,
    val userId: String,
    val userName: String,
    val userRole: UserRole,
    val action: AuditAction,
    val entityType: String, // "Order", "Medicine", etc.
    val entityId: String,
    val details: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class AuditAction {
    CREATE_ORDER,
    UPDATE_ORDER,
    APPROVE_ORDER,
    REJECT_ORDER,
    EXECUTE_ORDER,
    CANCEL_ORDER,
    LOGIN,
    LOGOUT,
    EXPORT_REPORT
}
