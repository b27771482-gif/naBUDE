package com.nabude.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nabude.app.core.datastore.AppLanguage
import com.nabude.app.core.datastore.ThemeMode
import com.nabude.app.core.datastore.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsStore by preferencesDataStore(name = "nabude_settings")

@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {
    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val LANGUAGE = stringPreferencesKey("language")
        val ANIMATIONS = booleanPreferencesKey("animations")
    }

    val settings: Flow<UserSettings> = context.settingsStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { p ->
            UserSettings(
                theme = ThemeMode.fromName(p[Keys.THEME]),
                language = AppLanguage.fromTag(p[Keys.LANGUAGE]),
                animations = p[Keys.ANIMATIONS] ?: true,
            )
        }

    suspend fun setTheme(mode: ThemeMode) { context.settingsStore.edit { it[Keys.THEME] = mode.name } }
    suspend fun setLanguage(language: AppLanguage) { context.settingsStore.edit { it[Keys.LANGUAGE] = language.tag } }
    suspend fun setAnimations(enabled: Boolean) { context.settingsStore.edit { it[Keys.ANIMATIONS] = enabled } }
    suspend fun reset() { context.settingsStore.edit { it.clear() } }
}
