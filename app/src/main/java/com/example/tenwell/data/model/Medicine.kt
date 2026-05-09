package com.example.tenwell.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey
    val id: String,
    val name: String,
    val category: MedicineCategory,
    val form: MedicineForm,
    val dosage: String, // например "500мг", "10мл"
    val manufacturer: String,
    val price: Double,
    val inStock: Boolean = true,
    val description: String? = null,
    val requiresApproval: Boolean = false // Требует ли согласования
)

enum class MedicineCategory {
    PAIN_RELIEF,      // Обезболивающие
    ANTIPYRETIC,      // Жаропонижающие
    ANTIBIOTIC,       // Антибиотики
    VITAMINS,         // Витамины
    COLD_REMEDY,      // От простуды
    DIGESTIVE,        // Для пищеварения
    CARDIOVASCULAR,   // Сердечно-сосудистые
    OTHER             // Прочее
}

enum class MedicineForm {
    TABLET,          // Таблетки
    CAPSULE,         // Капсулы
    SYRUP,           // Сироп
    INJECTION,       // Инъекции
    OINTMENT,        // Мазь
    DROPS,           // Капли
    SPRAY            // Спрей
}
