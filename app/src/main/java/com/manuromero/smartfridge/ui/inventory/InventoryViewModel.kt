package com.manuromero.smartfridge.ui.inventory

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manuromero.smartfridge.data.supabase.AlimentoRepositoryImpl
import com.manuromero.smartfridge.domain.model.Alimento
import com.manuromero.smartfridge.domain.model.CategoriaAlimento
import com.manuromero.smartfridge.domain.repository.AlimentoRepository
import kotlinx.coroutines.launch

/**
 * ViewModel para el módulo de inventario.
 * Contiene TODA la lógica de negocio — los Fragments solo observan y muestran.
 */
class InventoryViewModel : ViewModel() {

    private val repository: AlimentoRepository = AlimentoRepositoryImpl()

    // -- Estado principal --
    private val _alimentos = MutableLiveData<List<Alimento>>(emptyList())
    val alimentos: LiveData<List<Alimento>> = _alimentos

    private val _filteredAlimentos = MutableLiveData<List<Alimento>>(emptyList())
    val filteredAlimentos: LiveData<List<Alimento>> = _filteredAlimentos

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _operationSuccess = MutableLiveData(false)
    val operationSuccess: LiveData<Boolean> = _operationSuccess

    private val _proximosACaducar = MutableLiveData<List<Alimento>>(emptyList())
    val proximosACaducar: LiveData<List<Alimento>> = _proximosACaducar

    // -- Filtros activos --
    private var currentCategory: CategoriaAlimento? = null
    private var currentSearchQuery: String = ""

    fun loadAlimentos(userId: String) {
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            repository.getAllByUser(userId)
                .onSuccess { list ->
                    _alimentos.postValue(list)
                    applyFilters(list)
                    _isLoading.postValue(false)
                }
                .onFailure { e ->
                    _error.postValue(e.message ?: "Error al cargar el inventario")
                    _isLoading.postValue(false)
                }
        }
    }

    fun loadProximosACaducar(userId: String) {
        viewModelScope.launch {
            repository.getProximosACaducar(userId)
                .onSuccess { list ->
                    _proximosACaducar.postValue(list)
                }
        }
    }

    fun addAlimento(alimento: Alimento, userId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            repository.insert(alimento)
                .onSuccess {
                    _operationSuccess.postValue(true)
                    loadAlimentos(userId)
                }
                .onFailure { e ->
                    _error.postValue(e.message ?: "Error al añadir alimento")
                    _isLoading.postValue(false)
                }
        }
    }

    fun updateAlimento(alimento: Alimento, userId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            repository.update(alimento)
                .onSuccess {
                    _operationSuccess.postValue(true)
                    loadAlimentos(userId)
                }
                .onFailure { e ->
                    _error.postValue(e.message ?: "Error al actualizar alimento")
                    _isLoading.postValue(false)
                }
        }
    }

    fun deleteAlimento(id: Long, userId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            repository.delete(id)
                .onSuccess {
                    _operationSuccess.postValue(true)
                    loadAlimentos(userId)
                }
                .onFailure { e ->
                    _error.postValue(e.message ?: "Error al eliminar alimento")
                    _isLoading.postValue(false)
                }
        }
    }

    fun filterByCategory(category: CategoriaAlimento?) {
        currentCategory = category
        applyFilters(_alimentos.value ?: emptyList())
    }

    fun searchByName(query: String) {
        currentSearchQuery = query
        applyFilters(_alimentos.value ?: emptyList())
    }

    fun resetOperationSuccess() {
        _operationSuccess.value = false
    }

    private fun applyFilters(list: List<Alimento>) {
        var filtered = list

        // Filtro de categoría
        currentCategory?.let { category ->
            filtered = filtered.filter {
                it.categoria.equals(category.name, ignoreCase = true)
            }
        }

        // Filtro de búsqueda
        if (currentSearchQuery.isNotBlank()) {
            filtered = filtered.filter {
                it.nombre.contains(currentSearchQuery, ignoreCase = true)
            }
        }

        _filteredAlimentos.postValue(filtered)
    }

    fun deductIngredientsFromRecipe(recipeIngredients: List<String>, userId: String) {
        val currentList = _alimentos.value ?: return
        
        // Find which inventory items are mentioned in the recipe ingredients
        // Creamos un mapa de { Alimento -> amountToDeduct }
        val itemsToModify = mutableMapOf<Alimento, Float>()

        for (inventoryItem in currentList) {
            // Find the recipe line that mentions this inventory item
            val matchingLine = recipeIngredients.firstOrNull { recipeLine -> 
                recipeLine.contains(inventoryItem.nombre, ignoreCase = true) 
            }
            
            if (matchingLine != null) {
                // Extract first number found in the matching string (e.g. "3 huevos" -> 3)
                val regex = Regex("(\\d+(?:[.,]\\d+)?)")
                val match = regex.find(matchingLine)
                val amountStr = match?.value?.replace(",", ".")
                val amountToDeduct = amountStr?.toFloatOrNull() ?: 1f
                
                itemsToModify[inventoryItem] = amountToDeduct
            }
        }

        if (itemsToModify.isEmpty()) return
        
        _isLoading.value = true
        viewModelScope.launch {
            itemsToModify.forEach { (item, deductAmount) ->
                // If the user's inventory has more than or equal to the amount to deduct
                if (item.cantidad > deductAmount) {
                    repository.update(item.copy(cantidad = item.cantidad - deductAmount))
                } else {
                    // Si se usó todo el alimento o más de lo que quedaba, lo borramos (consumido)
                    repository.delete(item.id)
                }
            }
            // Reload the inventory to reflect changes
            loadAlimentos(userId)
        }
    }
}
