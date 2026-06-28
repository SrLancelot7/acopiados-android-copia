package com.example.acopiados.domain.model

data class Necesidad(
    val id: Long,
    val descripcion: String?,
    val urgencia: String?,
    val activo: Boolean,
    val categoria: String,
    val iconName: String
)
