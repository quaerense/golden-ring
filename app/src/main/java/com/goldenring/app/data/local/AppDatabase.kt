package com.goldenring.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.goldenring.app.data.local.dao.AttractionDao
import com.goldenring.app.data.local.dao.CityDao
import com.goldenring.app.data.local.dao.FavoriteDao
import com.goldenring.app.data.local.dao.VisitDao
import com.goldenring.app.data.local.entity.AttractionEntity
import com.goldenring.app.data.local.entity.CityEntity
import com.goldenring.app.data.local.entity.FavoriteEntity
import com.goldenring.app.data.local.entity.InterestEntity
import com.goldenring.app.data.local.entity.VisitEntity

@Database(
    entities = [
        CityEntity::class,
        AttractionEntity::class,
        InterestEntity::class,
        FavoriteEntity::class,
        VisitEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cityDao(): CityDao

    abstract fun attractionDao(): AttractionDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun visitDao(): VisitDao

    companion object {
        const val NAME = "golden_ring.db"
    }
}
