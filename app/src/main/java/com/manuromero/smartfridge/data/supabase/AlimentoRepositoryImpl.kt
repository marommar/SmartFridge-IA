package com.manuromero.smartfridge.data.supabase

import com.manuromero.smartfridge.data.supabase.dto.AlimentoDto
import com.manuromero.smartfridge.data.supabase.dto.DtoMappers.toDomain
import com.manuromero.smartfridge.data.supabase.dto.DtoMappers.toDto
import com.manuromero.smartfridge.domain.model.Alimento
import com.manuromero.smartfridge.domain.repository.AlimentoRepository
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Implementación de AlimentoRepository usando Supabase Postgrest.
 * Toda la comunicación con Supabase está encapsulada aquí.
 */
class AlimentoRepositoryImpl : AlimentoRepository {

    private val client = SupabaseClientProvider.getClient()
    private val tableName = "alimentos"

    override suspend fun getAllByUser(userId: String): Result<List<Alimento>> = runCatching {
        client.from(tableName)
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeList<AlimentoDto>()
            .map { it.toDomain() }
    }

    override suspend fun getById(id: String): Result<Alimento> = runCatching {
        client.from(tableName)
            .select {
                filter { eq("id", id) }
            }
            .decodeSingle<AlimentoDto>()
            .toDomain()
    }

    override suspend fun insert(alimento: Alimento): Result<Alimento> = runCatching {
        val dto = alimento.toDto()
        client.from(tableName)
            .insert(dto) {
                select()
            }
            .decodeSingle<AlimentoDto>()
            .toDomain()
    }

    override suspend fun update(alimento: Alimento): Result<Alimento> = runCatching {
        val dto = alimento.toDto()
        client.from(tableName)
            .update(dto) {
                filter { eq("id", alimento.id) }
                select()
            }
            .decodeSingle<AlimentoDto>()
            .toDomain()
    }

    override suspend fun delete(id: String): Result<Unit> = runCatching {
        client.from(tableName)
            .delete {
                filter { eq("id", id) }
            }
    }

    override suspend fun getByCategoria(userId: String, categoria: String): Result<List<Alimento>> = runCatching {
        client.from(tableName)
            .select {
                filter {
                    eq("user_id", userId)
                    eq("categoria", categoria)
                }
            }
            .decodeList<AlimentoDto>()
            .map { it.toDomain() }
    }

    override suspend fun getProximosACaducar(userId: String, diasLimite: Int): Result<List<Alimento>> = runCatching {
        val fechaLimite = LocalDate.now().plusDays(diasLimite.toLong())
            .format(DateTimeFormatter.ISO_LOCAL_DATE)

        client.from(tableName)
            .select {
                filter {
                    eq("user_id", userId)
                    lte("fecha_caducidad", fechaLimite)
                }
            }
            .decodeList<AlimentoDto>()
            .map { it.toDomain() }
    }
}
