package com.example.acopiados.di

import com.example.acopiados.data.network.AuthApiService
import com.example.acopiados.data.network.AuthInterceptor
import com.example.acopiados.data.network.CentroAcopioApiService
import com.example.acopiados.data.network.PublicacionApiService
import com.example.acopiados.data.network.RecursoApiService
import com.example.acopiados.data.network.SubscriptionApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    //Emulador
    private const val BASE_URL = "http://10.0.2.2:8000/api/"

    // Dispositivo físico (reemplaza con tu IP local)
    //private const val BASE_URL = "http://10.192.224.189:8000/api/"

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)

    @Provides
    @Singleton
    fun provideCentroAcopioApiService(retrofit: Retrofit): CentroAcopioApiService =
        retrofit.create(CentroAcopioApiService::class.java)

    @Provides
    @Singleton
    fun provideRecursoApiService(retrofit: Retrofit): RecursoApiService =
        retrofit.create(RecursoApiService::class.java)

    @Provides
    @Singleton
    fun providePublicacionApiService(retrofit: Retrofit): PublicacionApiService =
        retrofit.create(PublicacionApiService::class.java)

    @Provides
    @Singleton
    fun provideSubscriptionApiService(retrofit: Retrofit): SubscriptionApiService =
        retrofit.create(SubscriptionApiService::class.java)
}
