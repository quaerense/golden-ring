package com.goldenring.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attractions",
    foreignKeys = [
        ForeignKey(
            entity = CityEntity::class,
            parentColumns = ["id"],
            childColumns = ["cityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("cityId")],
)
data class AttractionEntity(
    @PrimaryKey val id: Long,
    val cityId: Long,
    val name: String,
    val category: String,
    val description: String,
    val rating: Double,
    val visitDurationMin: Int,
    val latitude: Double,
    val longitude: Double,
    val imageName: String,
)
