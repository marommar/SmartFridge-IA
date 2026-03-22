package com.manuromero.smartfridge.domain.repository

import com.manuromero.smartfridge.domain.model.RecetaFavorita

/**
 * Contrato para operaciones sobre recetas favoritas.
 */
interface RecetaFavoritaRepository {
    suspend fun getAllByUser(userId: String): Result<List<RecetaFavorita>>
    suspend fun getById(id: String): Result<RecetaFavorita>
    suspend fun insert(receta: RecetaFavorita): Result<RecetaFavorita>
    suspend fun delete(id: String): Result<Unit>
}
