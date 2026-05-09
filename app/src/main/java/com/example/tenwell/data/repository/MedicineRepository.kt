package com.example.tenwell.data.repository

import com.example.tenwell.data.dao.MedicineDao
import com.example.tenwell.data.model.Medicine
import com.example.tenwell.data.model.MedicineCategory
import com.example.tenwell.data.model.MedicineForm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Репозиторий оставил тонким: он просто инкапсулирует DAO и формирует понятный API для ViewModel.
 * В таком виде легко заменить источник данных (например, добавить сеть) не переписывая UI.
 */
class MedicineRepository(private val medicineDao: MedicineDao) {
    fun getAllMedicines(): Flow<List<Medicine>> = medicineDao.getAllMedicines()
    suspend fun getMedicineCount(): Int = medicineDao.getMedicineCount()
    suspend fun getMedicineById(medicineId: String) = medicineDao.getMedicineById(medicineId)
    fun getMedicinesByCategory(category: MedicineCategory): Flow<List<Medicine>> = medicineDao.getMedicinesByCategory(category)
    fun getAllCategories(): Flow<List<MedicineCategory>> = medicineDao.getAllCategories()
    fun searchMedicines(query: String): Flow<List<Medicine>> = filterMedicines(query = query)
    fun filterMedicines(
        query: String = "",
        category: MedicineCategory? = null,
        form: MedicineForm? = null,
        manufacturer: String? = null
    ): Flow<List<Medicine>> {
        val normalizedQuery = query.trim()

        return medicineDao.getAllMedicines().map { medicines ->
            medicines.filter { medicine ->
                (category == null || medicine.category == category) &&
                    (form == null || medicine.form == form) &&
                    (manufacturer == null || medicine.manufacturer == manufacturer) &&
                    medicine.matchesSearchQuery(normalizedQuery)
            }
        }
    }

    suspend fun insertMedicine(medicine: Medicine) = medicineDao.insertMedicine(medicine)
    suspend fun insertAllMedicines(medicines: List<Medicine>) = medicineDao.insertAllMedicines(medicines)
    suspend fun updateMedicine(medicine: Medicine) = medicineDao.updateMedicine(medicine)
    suspend fun updateStockStatus(medicineId: String, inStock: Boolean) = medicineDao.updateStockStatus(medicineId, inStock)
}

private fun Medicine.matchesSearchQuery(query: String): Boolean =
    query.isBlank() ||
        name.contains(query, ignoreCase = true) ||
        manufacturer.contains(query, ignoreCase = true) ||
        description?.contains(query, ignoreCase = true) == true
