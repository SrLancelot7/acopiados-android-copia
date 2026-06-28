package com.example.acopiados.data.network.dto

import com.google.gson.annotations.SerializedName

data class CampanaUpdateDto(
    @SerializedName("id") val id: Long,
    @SerializedName("body") val body: String?,
    @SerializedName("author") val author: AutorDto?,
    @SerializedName("created_at") val createdAt: String?
)

data class CampanaDto(
    @SerializedName("id") val id: Long,
    @SerializedName("title") val title: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("center") val center: CentroResumenDto?,
    @SerializedName("updates") val updates: List<CampanaUpdateDto>?,
    @SerializedName("created_at") val createdAt: String?
)

data class CampanaPaginatedResponse(
    @SerializedName("data") val data: List<CampanaDto>
)
