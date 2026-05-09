package com.example.tenwell.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.tenwell.AppViewModelFactory
import com.example.tenwell.ui.screen.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Catalog : Screen("catalog")
    object Cart : Screen("cart")
    object Orders : Screen("orders")
    object OrderDetail : Screen("order_detail/{orderId}") {
        fun createRoute(orderId: String) = "order_detail/$orderId"
    }
    object ExecutorOrders : Screen("executor_orders")
    object Reports : Screen("reports")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModelFactory: AppViewModelFactory,
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(navController = navController, viewModelFactory = viewModelFactory)
        }
        
        composable(Screen.Catalog.route) {
            CatalogScreen(navController = navController, viewModelFactory = viewModelFactory)
        }
        
        composable(Screen.Cart.route) {
            CartScreen(navController = navController, viewModelFactory = viewModelFactory)
        }
        
        composable(Screen.Orders.route) {
            OrdersScreen(navController = navController, viewModelFactory = viewModelFactory)
        }
        
        composable(Screen.OrderDetail.route) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderDetailScreen(
                navController = navController,
                orderId = orderId,
                viewModelFactory = viewModelFactory
            )
        }
        
        composable(Screen.ExecutorOrders.route) {
            ExecutorOrdersScreen(navController = navController, viewModelFactory = viewModelFactory)
        }
        
        composable(Screen.Reports.route) {
            ReportsScreen(navController = navController, viewModelFactory = viewModelFactory)
        }
    }
}
