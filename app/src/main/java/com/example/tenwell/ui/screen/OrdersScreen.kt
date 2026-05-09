package com.example.tenwell.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tenwell.AppViewModelFactory
import com.example.tenwell.data.model.DeliveryMethod
import com.example.tenwell.data.model.Order
import com.example.tenwell.data.model.OrderStatus
import com.example.tenwell.data.model.UserRole
import com.example.tenwell.navigation.Screen
import com.example.tenwell.ui.compose.activityOrderViewModel
import com.example.tenwell.ui.theme.Strings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    navController: NavController,
    viewModelFactory: AppViewModelFactory
) {
    val viewModel = activityOrderViewModel(viewModelFactory)
    val orders by viewModel.orders.collectAsState()
    val role by viewModel.currentUserRole.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TenWellBackground)
    ) {
        TenWellPage(
            subtitle = ordersSubtitle(role),
            modifier = Modifier.fillMaxSize(),
            onBack = if (role == UserRole.EMPLOYEE) ({ navController.popBackStack() }) else null,
            actions = {
                TenWellHeaderAction(
                    icon = Icons.Default.Assessment,
                    contentDescription = Strings.REPORTS,
                    onClick = { navController.navigate(Screen.Reports.route) }
                )
                LogoutHeaderAction(navController, viewModelFactory)
            }
        ) {
            if (orders.isEmpty()) {
                EmptyStateCard(
                    title = "Нет заказов",
                    body = when (role) {
                        UserRole.EMPLOYEE -> "Созданные заявки появятся здесь со статусами."
                        UserRole.HR_COORDINATOR, UserRole.APPROVER -> "Заявок на согласование пока нет."
                        else -> "Новых заказов пока нет."
                    }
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
                        OrderCard(
                            order = order,
                            onClick = {
                                navController.navigate(Screen.OrderDetail.createRoute(order.id))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrderCard(
    order: Order,
    onClick: () -> Unit
) {
    TenWellCard(modifier = Modifier.clickable(onClick = onClick)) {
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
                    text = "Сотрудник: ${order.userName} • ${rubles(order.totalAmount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TenWellMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusChip(status = order.status)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                    .format(Date(order.createdAt)),
                style = MaterialTheme.typography.labelMedium,
                color = TenWellMuted
            )
            Text(
                text = if (order.deliveryMethod == DeliveryMethod.PICKUP) Strings.PICKUP else Strings.DELIVERY,
                style = MaterialTheme.typography.labelMedium,
                color = TenWellActionBlue,
                fontWeight = FontWeight.Bold
            )
        }

        order.comment?.let { comment ->
            Text(
                text = "Комментарий: $comment",
                style = MaterialTheme.typography.bodySmall,
                color = TenWellMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusChip(status: OrderStatus) {
    TenWellPill(
        text = orderStatusText(status),
        tone = when (status) {
            OrderStatus.PENDING -> PillTone.Neutral
            OrderStatus.APPROVAL_REQUIRED -> PillTone.Warning
            OrderStatus.APPROVED -> PillTone.Success
            OrderStatus.REJECTED -> PillTone.Danger
            OrderStatus.IN_PROGRESS -> PillTone.Info
            OrderStatus.READY -> PillTone.Success
            OrderStatus.COMPLETED -> PillTone.Success
            OrderStatus.CANCELLED -> PillTone.Neutral
        }
    )
}

fun orderStatusText(status: OrderStatus): String {
    return when (status) {
        OrderStatus.PENDING -> "Ожидает"
        OrderStatus.APPROVAL_REQUIRED -> "Ожидает решения"
        OrderStatus.APPROVED -> "Одобрено"
        OrderStatus.REJECTED -> "Отклонено"
        OrderStatus.IN_PROGRESS -> "В обработке"
        OrderStatus.READY -> "Готов"
        OrderStatus.COMPLETED -> "Выполнен"
        OrderStatus.CANCELLED -> "Отменен"
    }
}

private fun ordersSubtitle(role: UserRole?): String {
    return when (role) {
        UserRole.EMPLOYEE -> "Статусы заказов"
        UserRole.HR_COORDINATOR, UserRole.APPROVER -> "Согласование заявок"
        UserRole.EXECUTOR -> "Заказы для исполнения"
        null -> Strings.ORDERS
    }
}
