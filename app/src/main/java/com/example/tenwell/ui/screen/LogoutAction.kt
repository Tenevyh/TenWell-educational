package com.example.tenwell.ui.screen

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.tenwell.AppViewModelFactory
import com.example.tenwell.navigation.Screen
import com.example.tenwell.ui.theme.Strings
import com.example.tenwell.ui.viewmodel.AuthViewModel

@Composable
fun LogoutHeaderAction(
    navController: NavController,
    viewModelFactory: AppViewModelFactory
) {
    val authViewModel: AuthViewModel = viewModel(factory = viewModelFactory)

    TenWellHeaderAction(
        icon = Icons.Default.Logout,
        contentDescription = Strings.LOGOUT,
        onClick = {
            authViewModel.logout()
            navController.navigate(Screen.Login.route) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    )
}
