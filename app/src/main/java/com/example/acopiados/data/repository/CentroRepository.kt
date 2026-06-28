package com.example.acopiados.data.repository

import com.example.acopiados.data.model.CentroAcopio
import com.example.acopiados.data.network.ApiService
import com.example.acopiados.ui.common.NetworkResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CentroRepository @Inject constructor(
    private val apiService: ApiService,
) {
    suspend fun getCentros(): NetworkResult<List<CentroAcopio>> {
        return try {
            val response = apiService.getCentros()
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                NetworkResult.Error("Error al obtener centros: ${response.code()}")
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Error de conexión")
        }
    }

    suspend fun getCentroDetail(id: Int): NetworkResult<CentroAcopio> {
        return try {
            val response = apiService.getCentroDetail(id)
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                NetworkResult.Error("Error al obtener detalle: ${response.code()}")
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Error de conexión")
        }
    }
}
