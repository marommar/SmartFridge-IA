package com.manuromero.smartfridge.data.supabase

import com.manuromero.smartfridge.data.supabase.dto.DtoMappers.toDomain
import com.manuromero.smartfridge.data.supabase.dto.DtoMappers.toDto
import com.manuromero.smartfridge.data.supabase.dto.RecetaFavoritaDto
import com.manuromero.smartfridge.domain.model.RecetaFavorita
import com.manuromero.smartfridge.domain.repository.RecetaFavoritaRepository
import io.github.jan.supabase.postgrest.from

/**
 * Implementación de RecetaFavoritaRepository usando Supabase Postgrest.
 */
class RecetaFavoritaRepositoryImpl : RecetaFavoritaRepository {

    private val client = SupabaseClientProvider.getClient()
    private val tableName = "recetas_favoritas"

    override suspend fun getAllByUser(userId: String): Result<List<RecetaFavorita>> = runCatching {
        client.from(tableName)
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeList<RecetaFavoritaDto>()
            .map { it.toDomain() }
    }

    override suspend fun getById(id: String): Result<RecetaFavorita> = runCatching {
        client.from(tableName)
            .select {
                filter { eq("id", id) }
            }
            .decodeSingle<RecetaFavoritaDto>()
            .toDomain()
    }

    override suspend fun insert(receta: RecetaFavorita): Result<RecetaFavorita> = runCatching {
        val dto = receta.toDto()
        client.from(tableName)
            .insert(dto) {
                select()
            }
            .decodeSingle<RecetaFavoritaDto>()
            .toDomain()
    }

    override suspend fun delete(id: String): Result<Unit> = runCatching {
        client.from(tableName)
            .delete {
                filter { eq("id", id) }
            }
    }
}
