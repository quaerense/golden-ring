package com.goldenring.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Отметка о посещении достопримечательности (подтверждённый чек-ин). */
@Entity(tableName = "visits")
data class VisitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val attractionId: Long,
    val visitedAt: Long,
)
