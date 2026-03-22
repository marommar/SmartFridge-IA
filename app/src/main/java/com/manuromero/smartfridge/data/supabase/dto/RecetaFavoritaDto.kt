package com.manuromero.smartfridge.data.supabase.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO para transferencia con Supabase (tabla "recetas_favoritas").
 */
@Serializable
data class RecetaFavoritaDto(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val titulo: String = "",
    val instrucciones: String = "",
    val ingredientes: List<String> = emptyList(),
    val calorias: Float? = null,
    val proteinas: Float? = null,
    val carbohidratos: Float? = null,
    val grasas: Float? = null,
    @SerialName("fecha_guardado") val fechaGuardado: String = ""
)
