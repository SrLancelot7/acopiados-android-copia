package com.example.acopiados.domain.model

data class Comentario(
    val id: Long,
    val body: String,
    val autorNombre: String,
    val fechaCreacion: String?
)

data class Publicacion(
    val id: Long,
    val titulo: String,
    val contenido: String,
    val autorNombre: String,
    val comentarios: List<Comentario>,
    val fechaCreacion: String?
)
