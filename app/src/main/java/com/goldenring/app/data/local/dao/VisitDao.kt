package com.goldenring.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.goldenring.app.data.local.entity.VisitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: VisitEntity)

    @Query("SELECT DISTINCT attractionId FROM visits")
    fun observeVisitedIds(): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM (SELECT DISTINCT attractionId FROM visits)")
    fun observeVisitCount(): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM visits WHERE attractionId = :attractionId)")
    suspend fun isVisited(attractionId: Long): Boolean
}
