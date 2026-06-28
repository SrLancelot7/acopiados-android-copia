package com.example.acopiados.domain.repository

interface SubscriptionRepository {
    suspend fun getSubscribedCentroIds(): List<Long>
    suspend fun subscribe(centroId: Long)
    suspend fun unsubscribe(centroId: Long)
}
