package com.nabude.app.domain.model

enum class GameVersion(val displayName: String) {
    GLOBAL("PUBG Mobile Global"),
    KOREA("PUBG Mobile Korea"),
    BGMI("BGMI");

    companion object {
        fun fromName(name: String?): GameVersion = entries.firstOrNull { it.name == name } ?: GLOBAL
    }
}

enum class PresetCategory {
    SENSITIVITY, HUD, GRAPHICS, CUSTOM;

    companion object {
        fun fromName(name: String?): PresetCategory = entries.firstOrNull { it.name == name } ?: CUSTOM
    }
}

data class GameProfile(
    val id: Long,
    val name: String,
    val version: GameVersion,
    val createdAt: Long,
    val updatedAt: Long,
)

data class Preset(
    val id: String,
    val name: String,
    val description: String,
    val category: PresetCategory,
    val createdAt: Long,
    val updatedAt: Long,
    val data: String,
)
