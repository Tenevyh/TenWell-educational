package com.example.tenwell.data.repository

import com.example.tenwell.data.dao.AuditLogDao
import com.example.tenwell.data.model.AuditLog
import kotlinx.coroutines.flow.Flow

class AuditRepository(private val auditLogDao: AuditLogDao) {
    fun getAllLogs(): Flow<List<AuditLog>> = auditLogDao.getAllLogs()
    fun getLogsByUser(userId: String): Flow<List<AuditLog>> = auditLogDao.getLogsByUser(userId)
    fun getLogsByEntity(entityType: String, entityId: String): Flow<List<AuditLog>> = auditLogDao.getLogsByEntity(entityType, entityId)
    suspend fun insertLog(log: AuditLog) = auditLogDao.insertLog(log)
    suspend fun getLogsByDateRange(startTime: Long, endTime: Long) = auditLogDao.getLogsByDateRange(startTime, endTime)
}
