package com.goldenring.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.goldenring.app.data.local.entity.AttractionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttractionDao {
    @Query("SELECT * FROM attractions WHERE cityId = :cityId ORDER BY rating DESC")
    fun observeByCity(cityId: Long): Flow<List<AttractionEntity>>

    @Query("SELECT * FROM attractions")
    suspend fun getAll(): List<AttractionEntity>

    @Query("SELECT * FROM attractions WHERE id IN (:ids)")
    fun observeByIds(ids: List<Long>): Flow<List<AttractionEntity>>

    @Query("SELECT rating FROM attractions WHERE id = :id")
    suspend fun ratingOf(id: Long): Double?
}
