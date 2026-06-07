package com.goldenring.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cities")
data class CityEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val region: String,
    val foundedYear: Int,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val imageName: String,
)
