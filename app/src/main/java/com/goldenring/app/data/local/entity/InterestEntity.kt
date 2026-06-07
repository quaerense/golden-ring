package com.goldenring.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Справочник категорий интересов (для экрана подбора). */
@Entity(tableName = "interests")
data class InterestEntity(
    @PrimaryKey val code: String,
    val title: String,
)
