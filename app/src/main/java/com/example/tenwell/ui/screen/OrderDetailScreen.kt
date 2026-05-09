package com.example.tenwell.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tenwell.AppViewModelFactory
import com.example.tenwell.data.model.DeliveryMethod
import com.example.tenwell.data.model.Order
import com.example.tenwell.data.model.OrderItem
import com.example.tenwell.data.model.OrderStatus
import com.example.tenwell.data.model.UserRole
import com.example.tenwell.ui.compose.activityOrderViewModel
import com.example.tenwell.ui.theme.Strings
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrderDetailScreen(
    navController: NavController,
    orderId: String,
    viewModelFactory: AppViewModelFactory
) {
    val viewModel = activityOrderViewModel(viewModelFactory)
    val order by viewModel.selectedOrder.collectAsState()
    val items by viewModel.orderItems.collectAsState()
    val role by viewModel.currentUserRole.collectAsState()
    val scope = rememberCoroutineScope()

    var showRejectDialog by remember { mutableStateOf(false) }
    var rejectReason by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }
    var detailLoaded by remember(orderId) { mutableStateOf(false) }

    LaunchedEffect(orderId) {
        detailLoaded = false
        if (orderId.isNotBlank()) {
            // Детали заказа загружаются при входе на экран и при смене orderId.
            viewModel.selectOrder(orderId)
        }
        detailLoaded = true
    }

    val displayOrder = order?.takeIf { it.id == orderId }
    val canApproveReject = role == UserRole.APPROVER || role == UserRole.HR_COORDINATOR
    val isExecutor = role == UserRole.EXECUTOR

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TenWellBackground)
    ) {
        TenWellPage(
            subtitle = "Заказ #${orderId.take(8)}",
            modifier = Modifier.fillMaxSize(),
            onBack = { navController.popBackStack() },
            actions = {
                LogoutHeaderAction(navController, viewModelFactory)
            }
        ) {
            when {
                orderId.isBlank() -> {
                    EmptyStateCard("Заказ не указан", "Вернитесь к списку и выберите заявку.")
                }
                !detailLoaded -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TenWellActionBlue)
                    }
                }
                displayOrder == null -> {
                    EmptyStateCard("Заказ не найден", "Возможно, он был удален или недоступен для вашей роли.")
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            OrderSummaryCard(displayOrder)
                        }

                        item {
                            Text(
                                text = "Товары в заказе",
                                style = MaterialTheme.typography.titleMedium,
                                color = TenWellInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        items(items, key = { it.id }) { item ->
                            OrderDetailItemCard(item)
                        }
                    }

                    OrderActionPanel(
                        order = displayOrder,
                        canApproveReject = canApproveReject,
                        isExecutor = isExecutor,
                        isBusy = isBusy,
                        onReject = { showRejectDialog = true },
                        onApprove = {
                            scope.launch {
                                // Флаг busy защищает от двойных кликов и гонок по статусам.
                                isBusy = true
                                viewModel.approveOrder(orderId)
                                isBusy = false
                            }
                        },
                        onStart = {
                            scope.launch {
                                isBusy = true
                                viewModel.startExecution(orderId)
                                isBusy = false
                            }
                        },
                        onReady = {
                            scope.launch {
                                isBusy = true
                                viewModel.markReady(orderId)
                                isBusy = false
                            }
                        },
                        onComplete = {
                            scope.launch {
                                isBusy = true
                                viewModel.completeOrder(orderId)
                                isBusy = false
                            }
                        }
                    )
                }
            }
        }
    }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Отклонить заказ") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Укажите причину отклонения:")
                    TenWellTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = "Комментарий",
                        singleLine = false,
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            keyboardType = KeyboardType.Text
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (rejectReason.isNotBlank()) {
                            scope.launch {
                                isBusy = true
                                viewModel.rejectOrder(orderId, rejectReason)
                                isBusy = false
                                showRejectDialog = false
                                rejectReason = ""
                            }
                        }
                    },
                    enabled = rejectReason.isNotBlank() && !isBusy
                ) {
                    Text("Отклонить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun OrderSummaryCard(order: Order) {
    TenWellCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Информация о заказе",
                    style = MaterialTheme.typography.titleMedium,
                    color = TenWellInk,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = order.userName,
                    style = MaterialTheme.typography.bodySmall,
                    color = TenWellMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusChip(status = order.status)
        }

        InfoRow("Сумма", rubles(order.totalAmount))
        InfoRow(
            "Способ получения",
            if (order.deliveryMethod == DeliveryMethod.PICKUP) Strings.PICKUP else Strings.DELIVERY
        )
        InfoRow(
            "Дата создания",
            SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(order.createdAt))
        )
        order.approvedBy?.let { InfoRow("Согласовал", it) }
        order.executedBy?.let { InfoRow("Исполнитель", it) }

        order.comment?.let { comment ->
            Text(
                text = "Комментарий",
                style = MaterialTheme.typography.labelMedium,
                color = TenWellMuted,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = comment,
                style = MaterialTheme.typography.bodyMedium,
                color = TenWellInk
            )
        }
    }
}

@Composable
private fun OrderActionPanel(
    order: Order,
    canApproveReject: Boolean,
    isExecutor: Boolean,
    isBusy: Boolean,
    onReject: () -> Unit,
    onApprove: () -> Unit,
    onStart: () -> Unit,
    onReady: () -> Unit,
    onComplete: () -> Unit
) {
    when {
        order.status in listOf(OrderStatus.APPROVAL_REQUIRED, OrderStatus.PENDING) && canApproveReject -> {
            // Согласование доступно только ролям с соответствующими правами.
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TenWellPrimaryButton(
                    text = "Одобрить выбранный заказ",
                    onClick = onApprove,
                    enabled = !isBusy
                )
                TenWellSecondaryButton(
                    text = "Отклонить с комментарием",
                    onClick = onReject,
                    enabled = !isBusy
                )
            }
        }
        isExecutor && order.status == OrderStatus.APPROVED -> {
            TenWellPrimaryButton(
                text = Strings.START_EXECUTION,
                onClick = onStart,
                enabled = !isBusy
            )
        }
        isExecutor && order.status == OrderStatus.IN_PROGRESS -> {
            TenWellPrimaryButton(
                text = Strings.MARK_READY,
                onClick = onReady,
                enabled = !isBusy
            )
        }
        isExecutor && order.status == OrderStatus.READY -> {
            TenWellPrimaryButton(
                text = Strings.COMPLETE,
                onClick = onComplete,
                enabled = !isBusy
            )
        }
    }
}

@Composable
private fun OrderDetailItemCard(item: OrderItem) {
    TenWellCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.medicineName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TenWellInk,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Количество: ${item.quantity}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TenWellMuted
                )
            }
            Text(
                text = rubles(item.totalPrice),
                style = MaterialTheme.typography.titleMedium,
                color = TenWellActionBlue,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.42f),
            style = MaterialTheme.typography.bodySmall,
            color = TenWellMuted
        )
        Text(
            text = value,
            modifier = Modifier.weight(0.58f),
            style = MaterialTheme.typography.bodySmall,
            color = TenWellInk,
            fontWeight = FontWeight.Bold
        )
    }
}
