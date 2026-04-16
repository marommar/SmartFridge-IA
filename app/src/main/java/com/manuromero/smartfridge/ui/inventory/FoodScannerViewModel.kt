package com.manuromero.smartfridge.ui.inventory

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manuromero.smartfridge.data.remote.GeminiAiClient
import com.manuromero.smartfridge.domain.model.DetectedFood
import kotlinx.coroutines.launch

/**
 * ViewModel para el escáner de alimentos.
 * Coordina el análisis de imágenes via GeminiAiClient (Vision)
 * y expone los resultados de forma reactiva.
 */
class FoodScannerViewModel : ViewModel() {

    private val geminiClient = GeminiAiClient()

    private val _detectedFoods = MutableLiveData<List<DetectedFood>>(emptyList())
    val detectedFoods: LiveData<List<DetectedFood>> = _detectedFoods

    private val _isAnalyzing = MutableLiveData(false)
    val isAnalyzing: LiveData<Boolean> = _isAnalyzing

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _analysisComplete = MutableLiveData(false)
    val analysisComplete: LiveData<Boolean> = _analysisComplete

    /**
     * Envía un Bitmap a Gemini Vision para detectar alimentos.
     */
    fun analyzeImage(bitmap: Bitmap) {
        _isAnalyzing.value = true
        _error.value = null
        _analysisComplete.value = false

        viewModelScope.launch {
            geminiClient.detectarAlimentosDesdeImagen(bitmap)
                .onSuccess { foods ->
                    _detectedFoods.postValue(foods)
                    _analysisComplete.postValue(true)
                    _isAnalyzing.postValue(false)
                }
                .onFailure { e ->
                    _error.postValue(e.message ?: "Error al analizar la imagen")
                    _isAnalyzing.postValue(false)
                }
        }
    }

    fun clearResults() {
        _detectedFoods.value = emptyList()
        _analysisComplete.value = false
        _error.value = null
    }
}
