package com.example.acopiados.di

import android.content.Context
import androidx.room.Room
import com.example.acopiados.data.local.AcopiadosDatabase
import com.example.acopiados.data.local.CentroAcopioDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AcopiadosDatabase {
        return Room.databaseBuilder(
            context,
            AcopiadosDatabase::class.java,
            "acopiados_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideCentroAcopioDao(db: AcopiadosDatabase): CentroAcopioDao {
        return db.centroAcopioDao()
    }
}
