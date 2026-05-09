package com.example.tenwell.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tenwell.data.model.AuditAction
import com.example.tenwell.data.model.AuditLog
import com.example.tenwell.data.model.User
import com.example.tenwell.data.repository.AuditRepository
import com.example.tenwell.data.repository.UserRepository
import com.example.tenwell.util.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class AuthViewModel(
    private val userRepository: UserRepository,
    private val auditRepository: AuditRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            preferencesManager.getCurrentUserId().collectLatest { userId ->
                _currentUser.value = userId?.let { userRepository.getUserById(it) }
            }
        }
    }

    suspend fun login(email: String, password: String): User? {
        _isLoading.value = true
        return try {
            val user = userRepository.getUserByEmail(email.lowercase())
            if (user != null && password == TEST_PASSWORD) {
                preferencesManager.saveCurrentUserId(user.id)
                _currentUser.value = user
                auditRepository.insertLog(
                    AuditLog(
                        id = UUID.randomUUID().toString(),
                        userId = user.id,
                        userName = user.name,
                        userRole = user.role,
                        action = AuditAction.LOGIN,
                        entityType = "User",
                        entityId = user.id,
                        details = "Вход пользователя в мобильное приложение"
                    )
                )
                user
            } else {
                null
            }
        } finally {
            _isLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user != null) {
                auditRepository.insertLog(
                    AuditLog(
                        id = UUID.randomUUID().toString(),
                        userId = user.id,
                        userName = user.name,
                        userRole = user.role,
                        action = AuditAction.LOGOUT,
                        entityType = "User",
                        entityId = user.id,
                        details = "Выход пользователя из мобильного приложения"
                    )
                )
            }
            preferencesManager.clearCurrentUserId()
            _currentUser.value = null
        }
    }

    companion object {
        const val TEST_PASSWORD = "demo123"
    }
}
