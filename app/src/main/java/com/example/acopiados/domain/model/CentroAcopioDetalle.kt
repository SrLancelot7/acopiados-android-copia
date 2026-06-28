package com.example.acopiados.domain.model

data class CentroAcopioDetalle(
    val centro: CentroAcopio,
    val necesidades: List<Necesidad>,
    val recursos: List<Recurso>
)
