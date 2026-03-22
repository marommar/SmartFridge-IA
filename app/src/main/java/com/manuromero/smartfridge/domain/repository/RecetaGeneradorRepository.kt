package com.manuromero.smartfridge.domain.repository

import com.manuromero.smartfridge.domain.model.Receta
import com.manuromero.smartfridge.domain.model.TipoDieta

/**
 * Contrato para generación de recetas con IA.
 * Abstraído del proveedor concreto (Gemini, OpenAI, etc.).
 */
interface RecetaGeneradorRepository {
    suspend fun generarRecetas(
        ingredientes: List<String>,
        tipoDieta: TipoDieta? = null,
        tiempoMaximo: Int? = null,
        numeroRecetas: Int = 3
    ): Result<List<Receta>>
}
