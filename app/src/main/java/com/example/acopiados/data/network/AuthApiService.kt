package com.example.acopiados.data.network

import com.example.acopiados.data.network.dto.ForgotPasswordDto
import com.example.acopiados.data.network.dto.LoginDto
import com.example.acopiados.data.network.dto.LoginResponseDto
import com.example.acopiados.data.network.dto.MessageResponseDto
import com.example.acopiados.data.network.dto.RegisterDto
import com.example.acopiados.data.network.dto.UpdateProfileDto
import com.example.acopiados.data.network.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface AuthApiService {
    @POST("login")
    suspend fun login(@Body loginDto: LoginDto): LoginResponseDto

    @POST("register")
    suspend fun register(@Body registerDto: RegisterDto): LoginResponseDto

    @POST("logout")
    suspend fun logout()

    @GET("profile")
    suspend fun getCurrentUser(): UserDto

    @PUT("profile")
    suspend fun updateProfile(@Body dto: UpdateProfileDto): UserDto

    @POST("forgot-password")
    suspend fun forgotPassword(@Body dto: ForgotPasswordDto): MessageResponseDto
}
