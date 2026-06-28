package com.example.acopiados.domain.model

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val role: String?,
    val centroAcopioId: Long?,
    val telefono: String? = null,
    val donacionesCount: Int = 0,
    val solicitudesCount: Int = 0,
)
