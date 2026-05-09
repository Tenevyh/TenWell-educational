package com.example.tenwell.data.dao

import androidx.room.*
import com.example.tenwell.data.model.Medicine
import com.example.tenwell.data.model.MedicineCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Query("SELECT COUNT(*) FROM medicines")
    suspend fun getMedicineCount(): Int

    @Query("SELECT * FROM medicines WHERE id = :medicineId")
    suspend fun getMedicineById(medicineId: String): Medicine?

    @Query("SELECT * FROM medicines WHERE category = :category")
    fun getMedicinesByCategory(category: MedicineCategory): Flow<List<Medicine>>

    @Query("SELECT DISTINCT category FROM medicines")
    fun getAllCategories(): Flow<List<MedicineCategory>>

    @Query("""
        SELECT * FROM medicines 
        WHERE name LIKE '%' || :query || '%' 
        OR manufacturer LIKE '%' || :query || '%'
    """)
    fun searchMedicines(query: String): Flow<List<Medicine>>

    @Query("""
        SELECT * FROM medicines 
        WHERE (:category IS NULL OR category = :category)
        AND (:form IS NULL OR form = :form)
        AND (:manufacturer IS NULL OR manufacturer = :manufacturer)
        AND (name LIKE '%' || :query || '%' OR manufacturer LIKE '%' || :query || '%')
    """)
    fun filterMedicines(
        query: String = "",
        category: String? = null,
        form: String? = null,
        manufacturer: String? = null
    ): Flow<List<Medicine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMedicines(medicines: List<Medicine>)

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Query("UPDATE medicines SET inStock = :inStock WHERE id = :medicineId")
    suspend fun updateStockStatus(medicineId: String, inStock: Boolean)
}
