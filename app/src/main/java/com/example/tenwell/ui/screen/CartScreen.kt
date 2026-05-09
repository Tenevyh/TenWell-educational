package com.example.tenwell.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.tenwell.data.model.Medicine
import com.example.tenwell.navigation.Screen
import com.example.tenwell.ui.compose.activityCartViewModel
import com.example.tenwell.ui.theme.Strings
import com.example.tenwell.ui.viewmodel.CreateOrderResult
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    navController: NavController,
    viewModelFactory: AppViewModelFactory
) {
    val viewModel = activityCartViewModel(viewModelFactory)
    val cartItems by viewModel.cartItems.collectAsState()
    val deliveryMethod by viewModel.deliveryMethod.collectAsState()
    val comment by viewModel.comment.collectAsState()
    val totalAmount by viewModel.totalAmount.collectAsState()

    val scope = rememberCoroutineScope()
    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }
    var checkoutError by remember { mutableStateOf<String?>(null) }
    var isCheckingOut by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TenWellBackground)
    ) {
        TenWellPage(
            subtitle = Strings.CART,
            modifier = Modifier.fillMaxSize(),
            onBack = { navController.popBackStack() },
            actions = {
                LogoutHeaderAction(navController, viewModelFactory)
            }
        ) {
            if (cartItems.isEmpty()) {
                EmptyStateCard(
                    title = "Корзина пуста",
                    body = "Добавьте лекарства из каталога, чтобы оформить заявку."
                )
                TenWellSecondaryButton(
                    text = "Открыть каталог",
                    onClick = { navController.navigate(Screen.Catalog.route) }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Список позиций в корзине — ключевой для пользователя блок, поэтому держу его первым.
                    items(cartItems, key = { it.medicine.id }) { item ->
                        CartItemCard(
                            medicine = item.medicine,
                            quantity = item.quantity,
                            deliveryMethod = deliveryMethod,
                            onQuantityChange = { newQuantity ->
                                viewModel.updateQuantity(item.medicine.id, newQuantity)
                            },
                            onRemove = {
                                viewModel.removeFromCart(item.medicine.id)
                            }
                        )
                    }

                    item {
                        TenWellCard {
                            Text(
                                text = Strings.DELIVERY_METHOD,
                                style = MaterialTheme.typography.labelMedium,
                                color = TenWellMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = deliveryMethod == DeliveryMethod.PICKUP,
                                    onClick = { viewModel.setDeliveryMethod(DeliveryMethod.PICKUP) },
                                    label = { Text(Strings.PICKUP) },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = deliveryMethod == DeliveryMethod.DELIVERY,
                                    onClick = { viewModel.setDeliveryMethod(DeliveryMethod.DELIVERY) },
                                    label = { Text("Офис") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            TenWellTextField(
                                value = comment,
                                onValueChange = { viewModel.setComment(it) },
                                label = Strings.COMMENT,
                                singleLine = false,
                                maxLines = 3,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    keyboardType = KeyboardType.Text
                                )
                            )
                        }
                    }

                    item {
                        TenWellCard {
                            Text(
                                text = "Итоговая сумма",
                                style = MaterialTheme.typography.labelMedium,
                                color = TenWellMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = rubles(totalAmount),
                                style = MaterialTheme.typography.titleMedium,
                                color = TenWellInk,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                TenWellPrimaryButton(
                    text = if (isCheckingOut) "Оформляем..." else Strings.CHECKOUT,
                    onClick = {
                        checkoutError = null
                        isCheckingOut = true
                        scope.launch {
                            // createOrder() возвращает типизированный результат — так UI показывает понятную причину,
                            // а не ловит исключения.
                            val result = viewModel.createOrder()
                            isCheckingOut = false
                            when (result) {
                                is CreateOrderResult.Success -> {
                                        successMessage = if (result.requiresApproval) {
                                            "Заказ создан и отправлен на согласование."
                                        } else {
                                            "Заказ создан и ожидает проверки."
                                        }
                                    showSuccessDialog = true
                                }
                                CreateOrderResult.EmptyCart -> {
                                    checkoutError = "Корзина пуста."
                                }
                                CreateOrderResult.Unauthorized -> {
                                    checkoutError = "Сессия истекла. Выполните вход повторно."
                                }
                                is CreateOrderResult.LimitExceeded -> {
                                    checkoutError =
                                        "Превышен месячный лимит: доступно ${rubles(result.availableAmount)}, не хватает ${rubles(result.deficit)}."
                                }
                            }
                        }
                    },
                    enabled = cartItems.isNotEmpty() && !isCheckingOut
                )

                checkoutError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Заказ создан") },
            text = { Text(successMessage) },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    // После успешного оформления логично отправить пользователя в список заказов.
                    navController.navigate(Screen.Orders.route) {
                        popUpTo(Screen.Catalog.route) { inclusive = false }
                    }
                }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun CartItemCard(
    medicine: Medicine,
    quantity: Int,
    deliveryMethod: DeliveryMethod,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit
) {
    TenWellCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = medicine.nameWithQuantity(quantity),
                        style = MaterialTheme.typography.titleMedium,
                        color = TenWellInk,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (medicine.requiresApproval) {
                        TenWellPill("Согласование", PillTone.Info)
                    }
                }
                Text(
                    text = rubles(medicine.price * quantity),
                    style = MaterialTheme.typography.bodySmall,
                    color = TenWellMuted
                )
                Text(
                    text = if (medicine.requiresApproval) {
                        "Комментарий: для аптечки отдела"
                    } else {
                        "Способ получения: ${if (deliveryMethod == DeliveryMethod.PICKUP) "самовывоз" else "офис"}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = TenWellActionBlue,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(onClick = { onQuantityChange(quantity - 1) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Remove, contentDescription = "Уменьшить", tint = TenWellBlue)
                }
                Text(
                    text = quantity.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = TenWellInk
                )
                IconButton(onClick = { onQuantityChange(quantity + 1) }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Увеличить", tint = TenWellBlue)
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = TenWellDanger)
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(title: String, body: String) {
    TenWellCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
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
    }
}

private fun Medicine.nameWithQuantity(quantity: Int): String = "$name x $quantity"
