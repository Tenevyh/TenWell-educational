package com.example.tenwell.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.tenwell.AppViewModelFactory
import com.example.tenwell.data.model.Medicine
import com.example.tenwell.data.model.MedicineCategory
import com.example.tenwell.data.model.MedicineForm
import com.example.tenwell.navigation.Screen
import com.example.tenwell.ui.compose.activityCartViewModel
import com.example.tenwell.ui.theme.Strings
import com.example.tenwell.ui.viewmodel.CatalogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    navController: NavController,
    viewModelFactory: AppViewModelFactory
) {
    val viewModel: CatalogViewModel = viewModel(factory = viewModelFactory)
    val cartViewModel = activityCartViewModel(viewModelFactory)

    val medicines by viewModel.medicines.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TenWellBackground)
    ) {
        TenWellPage(
            subtitle = "Каталог лекарственных средств",
            modifier = Modifier.fillMaxSize(),
            actions = {
                TenWellHeaderAction(
                    icon = Icons.Default.ShoppingCart,
                    contentDescription = Strings.CART,
                    onClick = { navController.navigate(Screen.Cart.route) }
                )
                TenWellHeaderAction(
                    icon = Icons.Default.List,
                    contentDescription = Strings.ORDERS,
                    onClick = { navController.navigate(Screen.Orders.route) }
                )
                LogoutHeaderAction(navController, viewModelFactory)
            }
        ) {
            TenWellTextField(
                value = searchQuery,
                onValueChange = { viewModel.search(it) },
                label = "Поиск по каталогу",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TenWellMuted
                    )
                }
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 1.dp)
            ) {
                // Категории вынесены в чипы
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { viewModel.filterByCategory(null) },
                        label = { Text("Все") }
                    )
                }
                items(MedicineCategory.values().toList(), key = { it.name }) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            // Повторный тап по активной категории сбрасывает фильтр.
                            viewModel.filterByCategory(
                                if (selectedCategory == category) null else category
                            )
                        },
                        label = { Text(getCategoryName(category)) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(medicines, key = { it.id }) { medicine ->
                    MedicineCard(
                        medicine = medicine,
                        onAddToCart = {
                            cartViewModel.addToCart(medicine, 1)
                            // После добавления пользователь сразу видит корзину и может оформить заказ.
                            navController.navigate(Screen.Cart.route)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MedicineCard(
    medicine: Medicine,
    onAddToCart: () -> Unit
) {
    TenWellCard(
        modifier = Modifier.clickable(enabled = medicine.inStock, onClick = onAddToCart)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = medicine.nameWithDosage(),
                    style = MaterialTheme.typography.titleMedium,
                    color = TenWellInk,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formName(medicine.form)} • ${medicine.dosage} • ${if (medicine.inStock) "В наличии" else "Нет в наличии"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TenWellMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (medicine.requiresApproval) {
                TenWellPill("Согласование", PillTone.Info)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Цена: ${rubles(medicine.price)}",
                style = MaterialTheme.typography.bodyMedium,
                color = TenWellActionBlue,
                fontWeight = FontWeight.ExtraBold
            )
            TenWellOutlineButton(
                text = "В корзину",
                onClick = onAddToCart,
                enabled = medicine.inStock,
                icon = Icons.Default.AddShoppingCart,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

private fun Medicine.nameWithDosage(): String {
    return if (name.contains(dosage, ignoreCase = true)) name else "$name $dosage"
}

fun getCategoryName(category: MedicineCategory): String {
    return when (category) {
        MedicineCategory.PAIN_RELIEF -> "Обезболивающие"
        MedicineCategory.ANTIPYRETIC -> "Жаропонижающие"
        MedicineCategory.ANTIBIOTIC -> "Антибиотики"
        MedicineCategory.VITAMINS -> "Витамины"
        MedicineCategory.COLD_REMEDY -> "От простуды"
        MedicineCategory.DIGESTIVE -> "Для пищеварения"
        MedicineCategory.CARDIOVASCULAR -> "Сердечно-сосудистые"
        MedicineCategory.OTHER -> "Прочее"
    }
}

fun formName(form: MedicineForm): String {
    return when (form) {
        MedicineForm.TABLET -> "Таблетки"
        MedicineForm.CAPSULE -> "Капсулы"
        MedicineForm.SYRUP -> "Сироп"
        MedicineForm.INJECTION -> "Инъекции"
        MedicineForm.OINTMENT -> "Мазь"
        MedicineForm.DROPS -> "Капли"
        MedicineForm.SPRAY -> "Спрей"
    }
}
