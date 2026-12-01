package com.nabude.app.data.repository

import com.nabude.app.core.database.GameProfileDao
import com.nabude.app.domain.model.GameProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(private val dao: GameProfileDao) {
    fun observeRecent(limit: Int = 5): Flow<List<GameProfile>> =
        dao.observeRecent(limit).map { list -> list.map { it.toDomain() } }

    fun observeCount(): Flow<Int> = dao.observeCount()
    fun observeLastUpdated(): Flow<Long?> = dao.observeLastUpdated()
}
