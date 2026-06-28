package com.example.acopiados.domain.model

data class CentroAcopio(
    val id: Long,
    val nombre: String,
    val tipo: String,
    val ubicacion: String,
    val capacidad: Int?,
    val estado: EstadoCentro,
    val latitud: Double,
    val longitud: Double,
    val telefono: String?,
    val horario: String?,
    val descripcion: String?
)

enum class EstadoCentro { ABIERTO, LLENO, CERRADO }
