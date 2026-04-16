package com.manuromero.smartfridge.domain.repository

import com.manuromero.smartfridge.domain.model.Alimento

/**
 * Contrato para operaciones sobre alimentos del inventario.
 * Implementado por la capa de datos (Supabase).
 */
interface AlimentoRepository {
    suspend fun getAllByUser(userId: String): Result<List<Alimento>>
    suspend fun getById(id: Long): Result<Alimento>
    suspend fun insert(alimento: Alimento): Result<Alimento>
    suspend fun update(alimento: Alimento): Result<Alimento>
    suspend fun delete(id: Long): Result<Unit>
    suspend fun getByCategoria(userId: String, categoria: String): Result<List<Alimento>>
    suspend fun getProximosACaducar(userId: String, diasLimite: Int = 3): Result<List<Alimento>>
}
