package com.manuromero.smartfridge.domain.model

import kotlinx.serialization.Serializable

/**
 * Representa un alimento en el inventario del usuario.
 * Inmutable por defecto — se crean copias para modificaciones.
 */
@Serializable
data class Alimento(
    val id: Long = 0,
    val userId: String = "",
    val nombre: String,
    val cantidad: Float,
    val unidad: String,
    val categoria: String,
    val fechaCaducidad: String? = null,
    val imagenUrl: String? = null
) {
    fun isExpired(): Boolean {
        if (fechaCaducidad.isNullOrEmpty()) return false
        return try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val expiry = sdf.parse(fechaCaducidad)
            val todayStr = sdf.format(java.util.Date())
            val todayDate = sdf.parse(todayStr)
            expiry != null && expiry.before(todayDate)
        } catch (e: Exception) {
            false
        }
    }
}
