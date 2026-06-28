package com.example.acopiados.data.network

import com.example.acopiados.data.network.dto.SubscriptionDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface SubscriptionApiService {
    @GET("subscriptions")
    suspend fun getSubscriptions(): List<SubscriptionDto>

    @POST("subscriptions")
    suspend fun subscribe(@Body body: Map<String, Long>)

    @DELETE("subscriptions/{centerId}")
    suspend fun unsubscribe(@Path("centerId") centerId: Long)
}
