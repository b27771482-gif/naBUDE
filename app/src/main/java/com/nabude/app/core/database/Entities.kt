package com.nabude.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_profiles")
data class GameProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val version: String,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(tableName = "presets")
data class PresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    val createdAt: Long,
    val updatedAt: Long,
    val data: String,
)
