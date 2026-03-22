package com.manuromero.smartfridge.ui.recipes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manuromero.smartfridge.data.remote.GeminiAiClient
import com.manuromero.smartfridge.data.supabase.RecetaFavoritaRepositoryImpl
import com.manuromero.smartfridge.domain.model.Receta
import com.manuromero.smartfridge.domain.model.RecetaFavorita
import com.manuromero.smartfridge.domain.model.TipoDieta
import com.manuromero.smartfridge.domain.repository.RecetaFavoritaRepository
import com.manuromero.smartfridge.domain.repository.RecetaGeneradorRepository
import kotlinx.coroutines.launch

/**
 * ViewModel para generación de recetas con IA y gestión de favoritos.
 */
class RecipeViewModel : ViewModel() {

    private val aiClient: RecetaGeneradorRepository = GeminiAiClient()
    private val favoritosRepo: RecetaFavoritaRepository = RecetaFavoritaRepositoryImpl()

    // Recetas generadas (transitorias)
    private val _generatedRecipes = MutableLiveData<List<Receta>>(emptyList())
    val generatedRecipes: LiveData<List<Receta>> = _generatedRecipes

    private val _isGenerating = MutableLiveData(false)
    val isGenerating: LiveData<Boolean> = _isGenerating

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    // Favoritos
    private val _favorites = MutableLiveData<List<RecetaFavorita>>(emptyList())
    val favorites: LiveData<List<RecetaFavorita>> = _favorites

    private val _isFavoriteSaved = MutableLiveData(false)
    val isFavoriteSaved: LiveData<Boolean> = _isFavoriteSaved

    fun generateRecipes(
        ingredientes: List<String>,
        tipoDieta: TipoDieta? = null,
        tiempoMaximo: Int? = null
    ) {
        if (ingredientes.isEmpty()) {
            _error.value = "No tienes ingredientes en tu inventario"
            return
        }

        _isGenerating.value = true
        _error.value = null

        viewModelScope.launch {
            aiClient.generarRecetas(ingredientes, tipoDieta, tiempoMaximo)
                .onSuccess { recetas ->
                    _generatedRecipes.postValue(recetas)
                    _isGenerating.postValue(false)
                }
                .onFailure { e ->
                    _error.postValue(e.message ?: "Error al generar recetas")
                    _isGenerating.postValue(false)
                }
        }
    }

    fun saveToFavorites(receta: Receta, userId: String) {
        viewModelScope.launch {
            val favorita = RecetaFavorita(
                userId = userId,
                titulo = receta.titulo,
                instrucciones = receta.pasos.joinToString("\n"),
                ingredientes = receta.ingredientes,
                calorias = receta.calorias,
                proteinas = receta.proteinas,
                carbohidratos = receta.carbohidratos,
                grasas = receta.grasas
            )

            favoritosRepo.insert(favorita)
                .onSuccess {
                    _isFavoriteSaved.postValue(true)
                }
                .onFailure { e ->
                    _error.postValue(e.message ?: "Error al guardar en favoritos")
                }
        }
    }

    fun loadFavorites(userId: String) {
        viewModelScope.launch {
            favoritosRepo.getAllByUser(userId)
                .onSuccess { list ->
                    _favorites.postValue(list)
                }
                .onFailure { e ->
                    _error.postValue(e.message ?: "Error al cargar favoritos")
                }
        }
    }

    fun removeFavorite(id: String, userId: String) {
        viewModelScope.launch {
            favoritosRepo.delete(id)
                .onSuccess { loadFavorites(userId) }
                .onFailure { e ->
                    _error.postValue(e.message ?: "Error al eliminar favorito")
                }
        }
    }

    fun getRecipeAt(index: Int): Receta? {
        return _generatedRecipes.value?.getOrNull(index)
    }

    fun resetFavoriteSaved() {
        _isFavoriteSaved.value = false
    }
}
