package com.example.acopiados.data.network.dto

import com.google.gson.annotations.SerializedName

data class AutorDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String
)

data class CentroResumenDto(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String
)

data class ComentarioDto(
    @SerializedName("id") val id: Long,
    @SerializedName("post_id") val postId: Long? = null,
    @SerializedName("body") val body: String,
    @SerializedName("author") val author: AutorDto? = null,
    @SerializedName("is_blocked") val isBlocked: Boolean = false,
    @SerializedName("created_at") val createdAt: String? = null
)

data class PublicacionDto(
    @SerializedName("id") val id: Long,
    @SerializedName("title") val title: String?,
    @SerializedName("body") val body: String?,
    @SerializedName("collection_center_id") val centroId: Long?,
    @SerializedName("author") val author: AutorDto?,
    @SerializedName("center") val center: CentroResumenDto?,
    @SerializedName("comments") val comments: List<ComentarioDto>?,
    @SerializedName("created_at") val createdAt: String?
)

data class PostPaginatedResponse(
    @SerializedName("data") val data: List<PublicacionDto>
)

data class CreateCommentDto(
    @SerializedName("post_id") val postId: Long,
    @SerializedName("body") val body: String
)

data class SolicitudRecursoDto(
    @SerializedName("recurso_id") val recursoId: Long,
    @SerializedName("cantidad") val cantidad: Int
)

data class CreateDonationDto(
    @SerializedName("collection_center_id") val collectionCenterId: Long,
    @SerializedName("source_center_id") val sourceCenterId: Long? = null,
    @SerializedName("recursos") val recursos: List<SolicitudRecursoDto>,
    @SerializedName("details") val details: String
)

data class CreateAidRequestDto(
    @SerializedName("collection_center_id") val collectionCenterId: Long,
    @SerializedName("recursos") val recursos: List<SolicitudRecursoDto>,
    @SerializedName("details") val details: String
)

data class ToggleReactionDto(
    @SerializedName("post_id") val postId: Long,
    @SerializedName("type") val type: String = "like"
)

data class ReactionResponseDto(
    @SerializedName("status") val status: String
)
