package com.example.acopiados.data.network

import com.example.acopiados.data.network.dto.RecursoDto
import retrofit2.http.*

interface RecursoApiService {
    @GET("recursos")
    suspend fun getAll(): List<RecursoDto>

    @GET("recursos/{id}")
    suspend fun getById(@Path("id") id: Long): RecursoDto

    @GET("centers/{id}/recursos")
    suspend fun getByCentro(@Path("id") id: Long): List<RecursoDto>

    @POST("recursos")
    suspend fun create(@Body dto: RecursoDto): RecursoDto

    @PUT("recursos/{id}")
    suspend fun update(@Path("id") id: Long, @Body dto: RecursoDto): RecursoDto

    @DELETE("recursos/{id}")
    suspend fun delete(@Path("id") id: Long)
}
