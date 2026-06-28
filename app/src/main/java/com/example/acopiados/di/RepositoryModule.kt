package com.example.acopiados.di

import com.example.acopiados.data.repository.AuthRepositoryImpl
import com.example.acopiados.data.repository.CentroAcopioRepositoryImpl
import com.example.acopiados.data.repository.PublicacionRepositoryImpl
import com.example.acopiados.data.repository.RecursoRepositoryImpl
import com.example.acopiados.data.repository.SubscriptionRepositoryImpl
import com.example.acopiados.domain.repository.AuthRepository
import com.example.acopiados.domain.repository.CentroAcopioRepository
import com.example.acopiados.domain.repository.PublicacionRepository
import com.example.acopiados.domain.repository.RecursoRepository
import com.example.acopiados.domain.repository.SubscriptionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl,
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCentroAcopioRepository(
        impl: CentroAcopioRepositoryImpl,
    ): CentroAcopioRepository

    @Binds
    @Singleton
    abstract fun bindRecursoRepository(
        impl: RecursoRepositoryImpl,
    ): RecursoRepository

    @Binds
    @Singleton
    abstract fun bindPublicacionRepository(
        impl: PublicacionRepositoryImpl,
    ): PublicacionRepository

    @Binds
    @Singleton
    abstract fun bindSubscriptionRepository(
        impl: SubscriptionRepositoryImpl,
    ): SubscriptionRepository
}
