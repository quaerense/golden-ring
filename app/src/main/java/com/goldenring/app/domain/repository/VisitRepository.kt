package com.goldenring.app.domain.repository

import kotlinx.coroutines.flow.Flow

/** Хранилище подтверждённых посещений (чек-инов). */
interface VisitRepository {
    /** Идентификаторы посещённых достопримечательностей. */
    fun observeVisitedIds(): Flow<List<Long>>

    /** Зафиксировать факт посещения. */
    suspend fun recordVisit(attractionId: Long)
}
