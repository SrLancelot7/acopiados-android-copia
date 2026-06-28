package com.example.acopiados.domain.model

data class Recurso(
    val id: Long,
    val nombre: String,
    val categoria: String,
    val cantidad: Int,
    val centrosDisponibles: Int,
    val iconName: String,
    val centroNombre: String = ""
)
