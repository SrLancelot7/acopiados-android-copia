package com.example.acopiados.domain.repository

import com.example.acopiados.domain.model.Recurso
import kotlinx.coroutines.flow.Flow

interface RecursoRepository {
    fun getAll(): Flow<List<Recurso>>
    suspend fun getRecursosByCentro(centroId: Long): List<Recurso>
    suspend fun sincronizar()
    suspend fun create(recurso: Recurso)
    suspend fun delete(recurso: Recurso)
}
