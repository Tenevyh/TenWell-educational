package com.example.tenwell.util

import com.example.tenwell.data.model.*
import com.example.tenwell.data.repository.MedicineRepository
import com.example.tenwell.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DatabaseInitializer(
    private val userRepository: UserRepository,
    private val medicineRepository: MedicineRepository
) {
    suspend fun initializeDatabase() = withContext(Dispatchers.IO) {
        if (userRepository.getUserCount() == 0) {
            initializeUsers()
        }
        if (medicineRepository.getMedicineCount() == 0) {
            initializeMedicines()
        }
    }

    private suspend fun initializeUsers() {
        val users = listOf(
            User("user1", "employee@techgroup.ru", "Иван Иванов", UserRole.EMPLOYEE, "Производство", 5000.0, 0.0),
            User("user2", "hr@techgroup.ru", "Мария Петрова", UserRole.HR_COORDINATOR, "HR", 10000.0, 0.0),
            User("user3", "approver@techgroup.ru", "Алексей Сидоров", UserRole.APPROVER, "Финансы", 15000.0, 0.0),
            User("user4", "executor@techgroup.ru", "Елена Козлова", UserRole.EXECUTOR, "Склад", 0.0, 0.0)
        )
        users.forEach { userRepository.insertUser(it) }
    }

    private suspend fun initializeMedicines() {
        val medicines = listOf(
            Medicine("med1", "Парацетамол", MedicineCategory.ANTIPYRETIC, MedicineForm.TABLET, "500мг", "Фармстандарт", 150.0, true, "Жаропонижающее средство", false),
            Medicine("med2", "Ибупрофен", MedicineCategory.PAIN_RELIEF, MedicineForm.TABLET, "200мг", "Тева", 180.0, true, "Обезболивающее и противовоспалительное", false),
            Medicine("med3", "Нурофен", MedicineCategory.PAIN_RELIEF, MedicineForm.CAPSULE, "400мг", "Рекитт Бенкизер", 250.0, true, "Обезболивающее", false),
            Medicine("med4", "Амоксициллин", MedicineCategory.ANTIBIOTIC, MedicineForm.CAPSULE, "500мг", "Синтез", 350.0, true, "Антибиотик широкого спектра", true),
            Medicine("med5", "Аскорбиновая кислота", MedicineCategory.VITAMINS, MedicineForm.TABLET, "100мг", "Марбиофарм", 120.0, true, "Витамин C", false),
            Medicine("med6", "Терафлю", MedicineCategory.COLD_REMEDY, MedicineForm.TABLET, "1 пакет", "Новартис", 280.0, true, "От простуды и гриппа", false),
            Medicine("med7", "Активированный уголь", MedicineCategory.DIGESTIVE, MedicineForm.TABLET, "250мг", "Обновление", 80.0, true, "При отравлениях", false),
            Medicine("med8", "Валидол", MedicineCategory.CARDIOVASCULAR, MedicineForm.TABLET, "60мг", "Фармстандарт", 100.0, true, "При болях в сердце", false),
            Medicine("med9", "Називин", MedicineCategory.COLD_REMEDY, MedicineForm.SPRAY, "0.05%", "Никомед", 200.0, true, "Сосудосуживающий спрей", false),
            Medicine("med10", "Стрепсилс", MedicineCategory.COLD_REMEDY, MedicineForm.TABLET, "1.2мг", "Рекитт Бенкизер", 220.0, true, "От боли в горле", false),
            Medicine("med11", "Амоксиклав", MedicineCategory.ANTIBIOTIC, MedicineForm.TABLET, "875мг+125мг", "Сандоз", 450.0, true, "Антибиотик", true),
            Medicine("med12", "Цитрамон", MedicineCategory.PAIN_RELIEF, MedicineForm.TABLET, "240мг", "Фармстандарт", 90.0, true, "От головной боли", false),
            Medicine("med13", "Но-шпа", MedicineCategory.PAIN_RELIEF, MedicineForm.TABLET, "40мг", "Санофи", 180.0, true, "Спазмолитик", false),
            Medicine("med14", "Витамин D3", MedicineCategory.VITAMINS, MedicineForm.CAPSULE, "2000 МЕ", "Солгар", 320.0, true, "Витамин D", false),
            Medicine("med15", "Мезим", MedicineCategory.DIGESTIVE, MedicineForm.TABLET, "10000 ЕД", "Берлин-Хеми", 280.0, true, "Для пищеварения", false)
        )
        medicineRepository.insertAllMedicines(medicines)
    }
}
