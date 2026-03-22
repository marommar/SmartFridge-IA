package com.manuromero.smartfridge.domain.model

import kotlinx.serialization.Serializable

/**
 * Receta guardada en favoritos por el usuario.
 * Persistida en Supabase con referencia al user_id.
 */
@Serializable
data class RecetaFavorita(
    val id: String = "",
    val userId: String = "",
    val titulo: String,
    val instrucciones: String,
    val ingredientes: List<String>,
    val calorias: Float? = null,
    val proteinas: Float? = null,
    val carbohidratos: Float? = null,
    val grasas: Float? = null,
    val fechaGuardado: String = ""
)
