package com.example.acopiados.domain.model

data class CentroMetricas(
    val centroId: Long,
    val publicaciones: Long,
    val comentarios: Long,
    val donaciones: Long,
    val solicitudes: Long,
    val suscripciones: Long,
    val campanas: Long,
    val operaciones: Long,
    val reacciones: Long,
)
