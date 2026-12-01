package com.nabude.app.data.repository

import com.nabude.app.core.database.GameProfileEntity
import com.nabude.app.core.database.PresetEntity
import com.nabude.app.domain.model.GameProfile
import com.nabude.app.domain.model.GameVersion
import com.nabude.app.domain.model.Preset
import com.nabude.app.domain.model.PresetCategory

internal fun GameProfileEntity.toDomain() =
    GameProfile(id, name, GameVersion.fromName(version), createdAt, updatedAt)

internal fun PresetEntity.toDomain() =
    Preset(id, name, description, PresetCategory.fromName(category), createdAt, updatedAt, data)
