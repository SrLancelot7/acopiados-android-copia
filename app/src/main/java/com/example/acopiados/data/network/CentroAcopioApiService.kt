package com.example.acopiados.data.network

import com.example.acopiados.data.network.dto.CentroAcopioDto
import com.example.acopiados.data.network.dto.CentroMetricasDto
import retrofit2.http.*

interface CentroAcopioApiService {
    @GET("centers")
    suspend fun getAll(): List<CentroAcopioDto>

    @GET("centers/{id}")
    suspend fun getById(@Path("id") id: Long): CentroAcopioDto

    @GET("centers/{id}/metrics")
    suspend fun getMetrics(@Path("id") id: Long): CentroMetricasDto

    @POST("centers")
    suspend fun create(@Body dto: CentroAcopioDto): CentroAcopioDto

    @PUT("centers/{id}")
    suspend fun update(@Path("id") id: Long, @Body dto: CentroAcopioDto): CentroAcopioDto

    @DELETE("centers/{id}")
    suspend fun delete(@Path("id") id: Long)
}
