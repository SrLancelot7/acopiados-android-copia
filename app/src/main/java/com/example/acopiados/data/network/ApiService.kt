package com.example.acopiados.data.network

import com.example.acopiados.data.model.CentroAcopio
import com.example.acopiados.data.model.LoginRequest
import com.example.acopiados.data.model.LoginResponse
import com.example.acopiados.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- AUTH ---
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>

    @POST("logout")
    suspend fun logout(): Response<Unit>

    // --- CENTROS DE ACOPIO ---
    @GET("centers")
    suspend fun getCentros(): Response<List<CentroAcopio>>

    @GET("centers/{id}")
    suspend fun getCentroDetail(@Path("id") id: Int): Response<CentroAcopio>
}
