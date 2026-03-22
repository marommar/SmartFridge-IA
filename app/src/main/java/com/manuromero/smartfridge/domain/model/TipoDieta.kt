package com.manuromero.smartfridge.domain.model

/**
 * Tipos de dieta disponibles para filtrar recetas.
 */
enum class TipoDieta(val displayName: String) {
    OMNIVORA("Omnívora"),
    VEGETARIANA("Vegetariana"),
    VEGANA("Vegana"),
    SIN_GLUTEN("Sin Gluten"),
    BAJA_EN_CALORIAS("Baja en Calorías")
}
