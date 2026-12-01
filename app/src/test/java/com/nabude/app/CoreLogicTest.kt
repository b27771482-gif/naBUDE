package com.nabude.app

import com.nabude.app.core.datastore.AppLanguage
import com.nabude.app.core.datastore.ThemeMode
import com.nabude.app.domain.model.Preset
import com.nabude.app.domain.model.PresetCategory
import com.nabude.app.feature.presets.filterPresets
import org.junit.Assert.assertEquals
import org.junit.Test

class CoreLogicTest {
    private fun preset(name: String, cat: PresetCategory, desc: String = "") =
        Preset(name, name, desc, cat, 0L, 0L, "{}")

    private val all = listOf(
        preset("Close range", PresetCategory.SENSITIVITY, "fast"),
        preset("Layout A", PresetCategory.HUD),
        preset("Smooth", PresetCategory.GRAPHICS),
    )

    @Test fun emptyQueryAndNoFilterReturnsAll() =
        assertEquals(3, filterPresets(all, "", null).size)

    @Test fun queryMatchesNameCaseInsensitively() =
        assertEquals(listOf("Layout A"), filterPresets(all, "  layout ", null).map { it.name })

    @Test fun queryMatchesDescription() =
        assertEquals(listOf("Close range"), filterPresets(all, "FAST", null).map { it.name })

    @Test fun categoryFilterApplies() =
        assertEquals(listOf("Smooth"), filterPresets(all, "", PresetCategory.GRAPHICS).map { it.name })

    @Test fun unknownEnumNamesFallBackToDefaults() {
        assertEquals(ThemeMode.DARK, ThemeMode.fromName("garbage"))
        assertEquals(PresetCategory.CUSTOM, PresetCategory.fromName(null))
        assertEquals(AppLanguage.UK, AppLanguage.fromTag("uk"))
    }
}
