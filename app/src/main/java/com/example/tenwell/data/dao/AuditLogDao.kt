package com.example.tenwell.data.dao

import androidx.room.*
import com.example.tenwell.data.model.AuditLog
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<AuditLog>>

    @Query("SELECT * FROM audit_logs WHERE userId = :userId ORDER BY timestamp DESC")
    fun getLogsByUser(userId: String): Flow<List<AuditLog>>

    @Query("SELECT * FROM audit_logs WHERE entityType = :entityType AND entityId = :entityId ORDER BY timestamp DESC")
    fun getLogsByEntity(entityType: String, entityId: String): Flow<List<AuditLog>>

    @Insert
    suspend fun insertLog(log: AuditLog)

    @Query("SELECT * FROM audit_logs WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
    suspend fun getLogsByDateRange(startTime: Long, endTime: Long): List<AuditLog>
}
