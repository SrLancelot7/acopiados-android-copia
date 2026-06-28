package com.example.acopiados.domain.repository

import com.example.acopiados.domain.model.Comentario
import com.example.acopiados.domain.model.Publicacion

interface PublicacionRepository {
    suspend fun getPostsByCenter(centroId: Long): List<Publicacion>
    suspend fun addComment(postId: Long, body: String): Comentario
}
