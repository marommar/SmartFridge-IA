package com.manuromero.smartfridge.domain.model

/**
 * Modelo que representa un alimento detectado por la IA a partir de una imagen.
 * Es un modelo transitorio — se usa solo en el flujo de escaneo antes de
 * convertirse en un Alimento real si el usuario lo confirma.
 */
data class DetectedFood(
    val nombre: String,
    val cantidad: Float,
    val unidad: String,
    val categoria: String,
    var isSelected: Boolean = true
)
