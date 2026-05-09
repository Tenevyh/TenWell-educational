package com.example.tenwell

import android.app.Application
import com.example.tenwell.data.database.TenWellDatabase
import com.example.tenwell.data.repository.*
import com.example.tenwell.ui.viewmodel.*
import com.example.tenwell.util.DatabaseInitializer
import com.example.tenwell.util.AppNotificationManager
import com.example.tenwell.util.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TenWellApplication : Application() {
    val database by lazy { TenWellDatabase.getDatabase(this) }
    val userRepository by lazy { UserRepository(database.userDao()) }
    val medicineRepository by lazy { MedicineRepository(database.medicineDao()) }
    val orderRepository by lazy { OrderRepository(database.orderDao(), database.orderItemDao()) }
    val auditRepository by lazy { AuditRepository(database.auditLogDao()) }
    val preferencesManager by lazy { PreferencesManager(this) }
    val notificationManager by lazy { AppNotificationManager(this) }

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            val initializer = DatabaseInitializer(userRepository, medicineRepository)
            initializer.initializeDatabase()
        }
    }
}
