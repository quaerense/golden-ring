package com.goldenring.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.goldenring.app.data.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Query("SELECT * FROM cities ORDER BY name")
    fun observeCities(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities")
    suspend fun getAll(): List<CityEntity>

    @Query("SELECT name FROM cities WHERE id = :id")
    suspend fun nameOf(id: Long): String?

    @Query("SELECT * FROM cities WHERE id = :id")
    suspend fun getById(id: Long): CityEntity?

    @Query("SELECT COUNT(*) FROM cities")
    suspend fun count(): Int
}
