package com.example.acopiados.data.repository

import com.example.acopiados.data.network.SubscriptionApiService
import com.example.acopiados.domain.repository.SubscriptionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionRepositoryImpl @Inject constructor(
    private val api: SubscriptionApiService
) : SubscriptionRepository {

    override suspend fun getSubscribedCentroIds(): List<Long> =
        api.getSubscriptions().map { it.resolvedCentroId }

    override suspend fun subscribe(centroId: Long) {
        api.subscribe(mapOf("collection_center_id" to centroId))
    }

    override suspend fun unsubscribe(centroId: Long) {
        api.unsubscribe(centroId)
    }
}
