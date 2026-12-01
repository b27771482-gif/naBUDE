package com.nabude.app.data.repository

import com.nabude.app.core.database.PresetDao
import com.nabude.app.core.database.PresetEntity
import com.nabude.app.domain.model.Preset
import com.nabude.app.domain.model.PresetCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PresetRepository @Inject constructor(private val dao: PresetDao) {
    fun observeAll(): Flow<List<Preset>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    fun observeCount(): Flow<Int> = dao.observeCount()
    fun observeLastUpdated(): Flow<Long?> = dao.observeLastUpdated()

    suspend fun create(name: String, description: String, category: PresetCategory) {
        val now = System.currentTimeMillis()
        dao.upsert(
            PresetEntity(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                description = description.trim(),
                category = category.name,
                createdAt = now,
                updatedAt = now,
                data = "{}",
            )
        )
    }

    suspend fun delete(id: String) = dao.delete(id)
}
