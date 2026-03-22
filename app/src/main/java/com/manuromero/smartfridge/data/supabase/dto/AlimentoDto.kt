package com.manuromero.smartfridge.data.supabase.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO para transferencia con Supabase (tabla "alimentos").
 * Los nombres de campo coinciden con las columnas de la tabla Supabase.
 */
@Serializable
data class AlimentoDto(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val nombre: String = "",
    val cantidad: Float = 0f,
    val unidad: String = "",
    val categoria: String = "",
    @SerialName("fecha_caducidad") val fechaCaducidad: String? = null,
    @SerialName("imagen_url") val imagenUrl: String? = null
)
