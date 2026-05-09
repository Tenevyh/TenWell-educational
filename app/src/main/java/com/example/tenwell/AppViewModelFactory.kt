package com.example.tenwell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tenwell.ui.viewmodel.AuthViewModel
import com.example.tenwell.ui.viewmodel.CartViewModel
import com.example.tenwell.ui.viewmodel.CatalogViewModel
import com.example.tenwell.ui.viewmodel.OrderViewModel
import com.example.tenwell.ui.viewmodel.ReportViewModel

class AppViewModelFactory(
    private val application: TenWellApplication
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val app = application
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(
                app.userRepository,
                app.auditRepository,
                app.preferencesManager
            ) as T
            modelClass.isAssignableFrom(CatalogViewModel::class.java) -> CatalogViewModel(
                app.medicineRepository
            ) as T
            modelClass.isAssignableFrom(OrderViewModel::class.java) -> OrderViewModel(
                app.orderRepository,
                app.userRepository,
                app.auditRepository,
                app.notificationManager,
                app.preferencesManager
            ) as T
            modelClass.isAssignableFrom(CartViewModel::class.java) -> CartViewModel(
                app.orderRepository,
                app.userRepository,
                app.notificationManager,
                app.auditRepository,
                app.preferencesManager
            ) as T
            modelClass.isAssignableFrom(ReportViewModel::class.java) -> ReportViewModel(
                app.orderRepository,
                app.auditRepository
            ) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
