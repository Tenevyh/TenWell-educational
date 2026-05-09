package com.example.tenwell.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.tenwell.data.dao.*
import com.example.tenwell.data.model.*

@Database(
    entities = [User::class, Medicine::class, Order::class, OrderItem::class, AuditLog::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class TenWellDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun medicineDao(): MedicineDao
    abstract fun orderDao(): OrderDao
    abstract fun orderItemDao(): OrderItemDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: TenWellDatabase? = null

        fun getDatabase(context: Context): TenWellDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TenWellDatabase::class.java,
                    "tenwell_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_users_email ON users(email)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_order_items_orderId ON order_items(orderId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_order_items_medicineId ON order_items(medicineId)")
            }
        }
    }
}
