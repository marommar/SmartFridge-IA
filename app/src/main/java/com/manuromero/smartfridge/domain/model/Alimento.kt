package com.manuromero.smartfridge.domain.model

import kotlinx.serialization.Serializable

/**
 * Representa un alimento en el inventario del usuario.
 * Inmutable por defecto — se crean copias para modificaciones.
 */
@Serializable
data class Alimento(
    val id: String = "",
    val userId: String = "",
    val nombre: String,
    val cantidad: Float,
    val unidad: String,
    val categoria: String,
    val fechaCaducidad: String? = null,
    val imagenUrl: String? = null
)
