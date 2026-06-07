package com.goldenring.app.data.repository

import com.goldenring.app.data.local.dao.VisitDao
import com.goldenring.app.data.local.entity.VisitEntity
import com.goldenring.app.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow

class VisitRepositoryImpl(
    private val visitDao: VisitDao,
) : VisitRepository {

    override fun observeVisitedIds(): Flow<List<Long>> = visitDao.observeVisitedIds()

    override suspend fun recordVisit(attractionId: Long) {
        visitDao.insert(
            VisitEntity(
                attractionId = attractionId,
                visitedAt = System.currentTimeMillis(),
            ),
        )
    }
}
