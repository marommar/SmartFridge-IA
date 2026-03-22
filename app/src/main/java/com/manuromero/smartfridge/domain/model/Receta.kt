package com.manuromero.smartfridge.domain.model

import kotlinx.serialization.Serializable

/**
 * Receta generada por la IA — no persistida hasta que se guarde como favorita.
 */
@Serializable
data class Receta(
    val titulo: String,
    val ingredientes: List<String>,
    val pasos: List<String>,
    val tiempoEstimado: Int = 0,
    val tipoDieta: String = "",
    val calorias: Float? = null,
    val proteinas: Float? = null,
    val carbohidratos: Float? = null,
    val grasas: Float? = null
)
