package com.nabude.app.data.repository

import com.nabude.app.core.database.NaBudeDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataRepository @Inject constructor(private val db: NaBudeDatabase) {
    /** Видаляє всі профілі та пресети. */
    suspend fun clearUserContent() = withContext(Dispatchers.IO) { db.clearAllTables() }
}
