package com.nabude.app.core.datastore

import java.util.Locale

enum class ThemeMode {
    SYSTEM, DARK;

    companion object {
        fun fromName(name: String?): ThemeMode = entries.firstOrNull { it.name == name } ?: DARK
    }
}

enum class AppLanguage(val tag: String) {
    UK("uk"), EN("en");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag }
                ?: if (Locale.getDefault().language == "uk") UK else EN
    }
}

data class UserSettings(
    val theme: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.EN,
    val animations: Boolean = true,
    val lastProfileId: Long? = null,
)
