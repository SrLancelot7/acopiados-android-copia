package com.example.acopiados.data.network

import com.example.acopiados.data.network.dto.CampanaPaginatedResponse
import com.example.acopiados.data.network.dto.ComentarioDto
import com.example.acopiados.data.network.dto.CreateAidRequestDto
import com.example.acopiados.data.network.dto.CreateCommentDto
import com.example.acopiados.data.network.dto.CreateDonationDto
import com.example.acopiados.data.network.dto.NotificacionDto
import com.example.acopiados.data.network.dto.PostPaginatedResponse
import com.example.acopiados.data.network.dto.ReactionResponseDto
import com.example.acopiados.data.network.dto.ToggleReactionDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface PublicacionApiService {
    @GET("posts")
    suspend fun getAllPosts(): PostPaginatedResponse

    @GET("posts")
    suspend fun getPostsByCenter(@Query("center_id") centerId: Long): PostPaginatedResponse

    @POST("comments")
    suspend fun createComment(@Body dto: CreateCommentDto): ComentarioDto

    @POST("donation-requests")
    suspend fun createDonation(@Body dto: CreateDonationDto)

    @POST("aid-requests")
    suspend fun createAidRequest(@Body dto: CreateAidRequestDto)

    @POST("reactions")
    suspend fun toggleReaction(@Body dto: ToggleReactionDto): ReactionResponseDto

    @GET("campaigns")
    suspend fun getCampaigns(): CampanaPaginatedResponse

    @GET("notifications")
    suspend fun getNotifications(): List<NotificacionDto>

    @PATCH("notifications/{id}/read")
    suspend fun markAsRead(@Path("id") id: String)
}
