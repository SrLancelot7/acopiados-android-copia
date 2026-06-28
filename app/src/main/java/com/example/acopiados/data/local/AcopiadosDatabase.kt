package com.example.acopiados.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CentroAcopioEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AcopiadosDatabase : RoomDatabase() {
    abstract fun centroAcopioDao(): CentroAcopioDao
}
