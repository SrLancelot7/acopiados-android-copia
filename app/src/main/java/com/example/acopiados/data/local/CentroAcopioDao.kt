package com.example.acopiados.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CentroAcopioDao {

    @Query("SELECT * FROM centros_acopio")
    suspend fun getAll(): List<CentroAcopioEntity>

    @Query("SELECT * FROM centros_acopio WHERE id = :id")
    suspend fun getById(id: Long): CentroAcopioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(centros: List<CentroAcopioEntity>)

    @Query("DELETE FROM centros_acopio")
    suspend fun deleteAll()
}
