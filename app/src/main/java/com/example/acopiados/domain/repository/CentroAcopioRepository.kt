package com.example.acopiados.domain.repository

import com.example.acopiados.domain.model.CentroAcopio
import com.example.acopiados.domain.model.CentroMetricas
import kotlinx.coroutines.flow.Flow

interface CentroAcopioRepository {
    fun getAll(): Flow<List<CentroAcopio>>
    suspend fun sincronizar()
    suspend fun create(centro: CentroAcopio)
    suspend fun delete(centro: CentroAcopio)
    suspend fun getById(id: Long): CentroAcopio
    suspend fun getMetricas(id: Long): CentroMetricas
}
