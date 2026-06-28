package com.example.acopiados.data.repository

import com.example.acopiados.data.network.PublicacionApiService
import com.example.acopiados.data.network.dto.CreateCommentDto
import com.example.acopiados.domain.model.Comentario
import com.example.acopiados.domain.model.Publicacion
import com.example.acopiados.domain.repository.PublicacionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PublicacionRepositoryImpl @Inject constructor(
    private val api: PublicacionApiService
) : PublicacionRepository {

    override suspend fun getPostsByCenter(centroId: Long): List<Publicacion> {
        return api.getPostsByCenter(centroId).data.map { dto ->
            Publicacion(
                id = dto.id,
                titulo = dto.title ?: "(Sin título)",
                contenido = dto.body ?: "",
                autorNombre = dto.author?.name ?: "Anónimo",
                comentarios = dto.comments
                    ?.filter { !it.isBlocked }
                    ?.map { c ->
                        Comentario(
                            id = c.id,
                            body = c.body,
                            autorNombre = c.author?.name ?: "Anónimo",
                            fechaCreacion = c.createdAt
                        )
                    } ?: emptyList(),
                fechaCreacion = dto.createdAt
            )
        }
    }

    override suspend fun addComment(postId: Long, body: String): Comentario {
        val dto = api.createComment(CreateCommentDto(postId, body))
        return Comentario(
            id = dto.id,
            body = dto.body,
            autorNombre = dto.author?.name ?: "Tú",
            fechaCreacion = dto.createdAt
        )
    }
}
