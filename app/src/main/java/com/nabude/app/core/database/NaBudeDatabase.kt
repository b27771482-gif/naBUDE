package com.nabude.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [GameProfileEntity::class, PresetEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class NaBudeDatabase : RoomDatabase() {
    abstract fun gameProfileDao(): GameProfileDao
    abstract fun presetDao(): PresetDao
}
