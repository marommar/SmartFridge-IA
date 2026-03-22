package com.manuromero.smartfridge.data.supabase.dto

import com.manuromero.smartfridge.domain.model.Alimento
import com.manuromero.smartfridge.domain.model.RecetaFavorita

/**
 * Mappers DTO ↔ Domain.
 * Separación estricta entre modelo de red y modelo de dominio.
 */
object DtoMappers {

    fun AlimentoDto.toDomain(): Alimento = Alimento(
        id = id,
        userId = userId,
        nombre = nombre,
        cantidad = cantidad,
        unidad = unidad,
        categoria = categoria,
        fechaCaducidad = fechaCaducidad,
        imagenUrl = imagenUrl
    )

    fun Alimento.toDto(): AlimentoDto = AlimentoDto(
        id = id,
        userId = userId,
        nombre = nombre,
        cantidad = cantidad,
        unidad = unidad,
        categoria = categoria,
        fechaCaducidad = fechaCaducidad,
        imagenUrl = imagenUrl
    )

    fun RecetaFavoritaDto.toDomain(): RecetaFavorita = RecetaFavorita(
        id = id,
        userId = userId,
        titulo = titulo,
        instrucciones = instrucciones,
        ingredientes = ingredientes,
        calorias = calorias,
        proteinas = proteinas,
        carbohidratos = carbohidratos,
        grasas = grasas,
        fechaGuardado = fechaGuardado
    )

    fun RecetaFavorita.toDto(): RecetaFavoritaDto = RecetaFavoritaDto(
        id = id,
        userId = userId,
        titulo = titulo,
        instrucciones = instrucciones,
        ingredientes = ingredientes,
        calorias = calorias,
        proteinas = proteinas,
        carbohidratos = carbohidratos,
        grasas = grasas,
        fechaGuardado = fechaGuardado
    )
}
