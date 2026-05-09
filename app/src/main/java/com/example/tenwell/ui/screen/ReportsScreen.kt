package com.example.tenwell.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.tenwell.AppViewModelFactory
import com.example.tenwell.ui.theme.Strings
import com.example.tenwell.ui.viewmodel.ReportViewModel
import com.example.tenwell.util.CsvExporter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    navController: NavController,
    viewModelFactory: AppViewModelFactory
) {
    val viewModel: ReportViewModel = viewModel(factory = viewModelFactory)
    val isGenerating by viewModel.isGenerating.collectAsState()
    val context = LocalContext.current
    val exporter = remember(context) { CsvExporter(context) }
    val scope = rememberCoroutineScope()

    var reportRange by remember { mutableStateOf(ReportRange.LAST_30_DAYS) }
    var exportMessage by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf<String?>(null) }

    val dateRange = remember(reportRange) { reportRange.toDateRange() }

    fun export(type: ReportType) {
        exportMessage = null
        exportError = null
        scope.launch {
            // Генерация отчета — конечное действие (снимок данных за период), а не "постоянное наблюдение".
            // Поэтому тут важно не держать бесконечные подписки на Flow.
            val csv = when (type) {
                ReportType.ORDERS -> viewModel.generateOrdersReport(dateRange.start, dateRange.end)
                ReportType.AUDIT -> viewModel.generateAuditReport(dateRange.start, dateRange.end)
            }
            val file = exporter.exportToCsv(
                csv,
                "${type.filePrefix}_${System.currentTimeMillis()}.csv"
            )
            if (file != null) {
                exportMessage = "CSV сохранен: ${file.absolutePath}"
            } else {
                exportError = "Не удалось сохранить CSV-файл."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TenWellBackground)
    ) {
        TenWellPage(
            subtitle = "Отчеты и аудит",
            modifier = Modifier.fillMaxSize(),
            onBack = { navController.popBackStack() },
            actions = {
                LogoutHeaderAction(navController, viewModelFactory)
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportRange.values().forEach { range ->
                    FilterChip(
                        selected = reportRange == range,
                        onClick = { reportRange = range },
                        label = { Text(range.title) }
                    )
                }
            }

            ReportExportCard(
                title = "Отчет по заказам",
                body = "Период: ${reportRange.description}\nПоля: статус, сумма, дата, комментарий",
                buttonText = "Экспорт CSV",
                enabled = !isGenerating,
                onExport = { export(ReportType.ORDERS) }
            )

            ReportExportCard(
                title = "Отчет по журналу аудита",
                body = "Период: ${reportRange.description}\nПоля: действие, роль, сущность, время",
                buttonText = "Экспорт CSV",
                enabled = !isGenerating,
                onExport = { export(ReportType.AUDIT) }
            )

            TenWellSecondaryButton(
                text = "Открыть каталог отчетов",
                onClick = {
                    exportMessage = "Отчеты формируются за ${formatDate(dateRange.start)} - ${formatDate(dateRange.end)}"
                    exportError = null
                }
            )

            exportMessage?.let { message ->
                TenWellCard {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = TenWellSuccess,
                        fontWeight = FontWeight.Bold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            exportError?.let { message ->
                TenWellCard {
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportExportCard(
    title: String,
    body: String,
    buttonText: String,
    enabled: Boolean,
    onExport: () -> Unit
) {
    TenWellCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TenWellInk,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = TenWellMuted
                )
            }
        }
        TenWellOutlineButton(
            text = buttonText,
            onClick = onExport,
            enabled = enabled,
            icon = Icons.Default.FileDownload,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

enum class ReportType {
    ORDERS, AUDIT;

    val filePrefix: String
        get() = when (this) {
            ORDERS -> "orders_report"
            AUDIT -> "audit_report"
        }
}

enum class ReportRange(val title: String, val description: String, private val days: Int) {
    LAST_7_DAYS("7 дней", "последние 7 дней", 7),
    LAST_30_DAYS("30 дней", "последние 30 дней", 30),
    LAST_90_DAYS("90 дней", "последние 90 дней", 90);

    fun toDateRange(): DateRange {
        val end = System.currentTimeMillis()
        // Простая математика по миллисекундам достаточна отчета по "последним N дням".
        val start = end - days.toLong() * DAY_MILLIS
        return DateRange(start, end)
    }

    companion object {
        private const val DAY_MILLIS = 24L * 60L * 60L * 1000L
    }
}

data class DateRange(val start: Long, val end: Long)

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(timestamp))
}
