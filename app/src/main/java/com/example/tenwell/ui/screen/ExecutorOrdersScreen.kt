package com.example.tenwell.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tenwell.AppViewModelFactory
import com.example.tenwell.data.model.Order
import com.example.tenwell.data.model.OrderStatus
import com.example.tenwell.navigation.Screen
import com.example.tenwell.ui.compose.activityOrderViewModel
import com.example.tenwell.ui.theme.Strings
import kotlinx.coroutines.launch

@Composable
fun ExecutorOrdersScreen(
    navController: NavController,
    viewModelFactory: AppViewModelFactory
) {
    val viewModel = activityOrderViewModel(viewModelFactory)
    val orders by viewModel.orders.collectAsState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TenWellBackground)
    ) {
        TenWellPage(
            subtitle = "Заказы для исполнения",
            modifier = Modifier.fillMaxSize(),
            actions = {
                LogoutHeaderAction(navController, viewModelFactory)
            }
        ) {
            if (orders.isEmpty()) {
                EmptyStateCard(
                    title = "Нет заказов для обработки",
                    body = "Одобренные заявки появятся здесь автоматически."
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(orders, key = { it.id }) { order ->
                        ExecutorOrderCard(
                            order = order,
                            onViewDetail = {
                                navController.navigate(Screen.OrderDetail.createRoute(order.id))
                            },
                            onAction = { action ->
                                scope.launch {
                                    when (action) {
                                        ExecutorAction.START -> viewModel.startExecution(order.id)
                                        ExecutorAction.READY -> viewModel.markReady(order.id)
                                        ExecutorAction.COMPLETE -> viewModel.completeOrder(order.id)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

enum class ExecutorAction {
    START, READY, COMPLETE
}

@Composable
fun ExecutorOrderCard(
    order: Order,
    onViewDetail: () -> Unit,
    onAction: (ExecutorAction) -> Unit
) {
    TenWellCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Заказ #${order.id.take(8)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TenWellInk,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${order.userName} • ${rubles(order.totalAmount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TenWellMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusChip(status = order.status)
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (order.status) {
                OrderStatus.APPROVED -> {
                    TenWellPrimaryButton(
                        text = Strings.START_EXECUTION,
                        onClick = { onAction(ExecutorAction.START) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TenWellOutlineButton(
                        text = "Детали",
                        onClick = onViewDetail,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OrderStatus.IN_PROGRESS -> {
                    TenWellPrimaryButton(
                        text = Strings.MARK_READY,
                        onClick = { onAction(ExecutorAction.READY) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TenWellOutlineButton(
                        text = "Детали",
                        onClick = onViewDetail,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OrderStatus.READY -> {
                    TenWellPrimaryButton(
                        text = Strings.COMPLETE,
                        onClick = { onAction(ExecutorAction.COMPLETE) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    TenWellOutlineButton(
                        text = "Детали",
                        onClick = onViewDetail,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                else -> {
                    TenWellOutlineButton(
                        text = "Детали",
                        onClick = onViewDetail,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
