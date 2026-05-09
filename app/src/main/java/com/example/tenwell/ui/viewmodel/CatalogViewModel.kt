package com.example.tenwell.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tenwell.data.model.Medicine
import com.example.tenwell.data.model.MedicineCategory
import com.example.tenwell.data.model.MedicineForm
import com.example.tenwell.data.repository.MedicineRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatalogViewModel(
    private val medicineRepository: MedicineRepository
) : ViewModel() {

    private val _medicines = MutableStateFlow<List<Medicine>>(emptyList())
    val medicines: StateFlow<List<Medicine>> = _medicines.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<MedicineCategory?>(null)
    val selectedCategory: StateFlow<MedicineCategory?> = _selectedCategory.asStateFlow()

    private val _selectedForm = MutableStateFlow<MedicineForm?>(null)
    val selectedForm: StateFlow<MedicineForm?> = _selectedForm.asStateFlow()

    private val _selectedManufacturer = MutableStateFlow<String?>(null)
    val selectedManufacturer: StateFlow<String?> = _selectedManufacturer.asStateFlow()

    private var medicinesLoadJob: Job? = null

    init {
        loadMedicines()
    }

    private fun loadMedicines() {
        medicinesLoadJob?.cancel()
        medicinesLoadJob = viewModelScope.launch {
            medicineRepository.filterMedicines(
                query = _searchQuery.value,
                category = _selectedCategory.value,
                form = _selectedForm.value,
                manufacturer = _selectedManufacturer.value
            ).collect { medicines ->
                _medicines.value = medicines
            }
        }
    }

    fun search(query: String) {
        _searchQuery.value = query
        loadMedicines()
    }

    fun filterByCategory(category: MedicineCategory?) {
        _selectedCategory.value = category
        loadMedicines()
    }

    fun filterByForm(form: MedicineForm?) {
        _selectedForm.value = form
        loadMedicines()
    }

    fun filterByManufacturer(manufacturer: String?) {
        _selectedManufacturer.value = manufacturer
        loadMedicines()
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _selectedForm.value = null
        _selectedManufacturer.value = null
        loadMedicines()
    }
}
