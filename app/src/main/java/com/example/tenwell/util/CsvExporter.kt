package com.example.tenwell.util

import android.content.Context
import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.*

class CsvExporter(private val context: Context) {
    
    fun exportToCsv(content: String, filename: String): File? {
        return try {
            val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: context.filesDir
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }

            val file = File(downloadsDir, sanitizeFileName(filename))
            OutputStreamWriter(FileOutputStream(file), StandardCharsets.UTF_8).use { writer ->
                writer.write("\uFEFF")
                writer.write(content)
            }
            file
        } catch (e: IOException) {
            Log.e(TAG, "CSV export failed", e)
            null
        }
    }
    
    fun generateOrdersCsv(orders: List<com.example.tenwell.data.model.Order>): String {
        val sb = StringBuilder()
        sb.appendLine(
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
        
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        orders.forEach { order ->
            sb.appendLine(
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
        
        return sb.toString()
    }
    
    fun generateAuditCsv(logs: List<com.example.tenwell.data.model.AuditLog>): String {
        val sb = StringBuilder()
        sb.appendLine(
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
        
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())
        logs.forEach { log ->
            sb.appendLine(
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
        
        return sb.toString()
    }

    private fun sanitizeFileName(filename: String): String {
        return filename.replace(Regex("""[\\/:*?"<>|]"""), "_")
    }

    companion object {
        private const val TAG = "CsvExporter"
    }
}
