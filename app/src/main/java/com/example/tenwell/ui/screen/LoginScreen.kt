package com.example.tenwell.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.tenwell.AppViewModelFactory
import com.example.tenwell.data.model.UserRole
import com.example.tenwell.navigation.Screen
import com.example.tenwell.ui.theme.Strings
import com.example.tenwell.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    navController: NavController,
    viewModelFactory: AppViewModelFactory
) {
    val viewModel: AuthViewModel = viewModel(factory = viewModelFactory)
    val isLoading by viewModel.isLoading.collectAsState()
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("employee@techgroup.ru") }
    var password by remember { mutableStateOf(AuthViewModel.TEST_PASSWORD) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun signIn(loginEmail: String = email, loginPassword: String = password) {
        if (loginEmail.isBlank() || loginPassword.isBlank()) {
            errorMessage = "Заполните email и пароль"
            return
        }
        errorMessage = null
        scope.launch {
            // Локальная аутентификация выполняется через coroutine, чтобы UI одинаково работал
            // и при дальнейшем переходе на сетевой источник данных.
            val user = viewModel.login(loginEmail.trim(), loginPassword)
            if (user != null) {
                navController.navigate(startRouteFor(user.role)) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            } else {
                errorMessage = "Неверный email или пароль"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TenWellBackground)
    ) {
        TenWellPage(
            subtitle = "Вход в приложение",
            modifier = Modifier.fillMaxSize()
        ) {
            TenWellTextField(
                value = email,
                onValueChange = { email = it },
                label = "Корпоративный e-mail",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Mail,
                        contentDescription = null,
                        tint = TenWellMuted
                    )
                }
            )

            TenWellTextField(
                value = password,
                onValueChange = { password = it },
                label = Strings.PASSWORD,
                visualTransformation = PasswordVisualTransformation(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = TenWellMuted
                    )
                }
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            TenWellPrimaryButton(
                text = Strings.LOGIN_BUTTON,
                onClick = { signIn() },
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(2.dp))

            TenWellSecondaryButton(
                text = "Роль сотрудника",
                onClick = {
                    // Быстрые кнопки заполняют учетные данные выбранной роли.
                    email = "employee@techgroup.ru"
                    password = AuthViewModel.TEST_PASSWORD
                    signIn("employee@techgroup.ru", AuthViewModel.TEST_PASSWORD)
                },
                enabled = !isLoading
            )
            TenWellSecondaryButton(
                text = "Роль согласующего",
                onClick = {
                    email = "approver@techgroup.ru"
                    password = AuthViewModel.TEST_PASSWORD
                    signIn("approver@techgroup.ru", AuthViewModel.TEST_PASSWORD)
                },
                enabled = !isLoading
            )
            TenWellSecondaryButton(
                text = "Роль исполнителя",
                onClick = {
                    email = "executor@techgroup.ru"
                    password = AuthViewModel.TEST_PASSWORD
                    signIn("executor@techgroup.ru", AuthViewModel.TEST_PASSWORD)
                },
                enabled = !isLoading
            )

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = TenWellActionBlue,
                        strokeWidth = 2.dp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Рабочий доступ к корпоративным заявкам и отчетам",
                modifier = Modifier.fillMaxWidth(),
                color = TenWellMuted,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun startRouteFor(role: UserRole): String {
    return when (role) {
        UserRole.EMPLOYEE -> Screen.Catalog.route
        UserRole.HR_COORDINATOR, UserRole.APPROVER -> Screen.Orders.route
        UserRole.EXECUTOR -> Screen.ExecutorOrders.route
    }
}
