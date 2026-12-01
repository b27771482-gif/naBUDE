package com.nabude.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nabude.app.core.common.LocaleManager
import com.nabude.app.core.datastore.AppLanguage
import com.nabude.app.core.datastore.ThemeMode
import com.nabude.app.core.datastore.UserSettings
import com.nabude.app.data.repository.DataRepository
import com.nabude.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val dataRepository: DataRepository,
) : ViewModel() {

    val settings: StateFlow<UserSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun setTheme(mode: ThemeMode) { viewModelScope.launch { settingsRepository.setTheme(mode) } }
    fun setAnimations(enabled: Boolean) { viewModelScope.launch { settingsRepository.setAnimations(enabled) } }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.setLanguage(language)
            LocaleManager.apply(language) // перезапускає Activity з новою мовою
        }
    }

    fun resetSettings() {
        viewModelScope.launch {
            settingsRepository.reset()
            LocaleManager.clear()
        }
    }

    fun deleteUserContent() { viewModelScope.launch { dataRepository.clearUserContent() } }

    fun wipeAll() {
        viewModelScope.launch {
            dataRepository.clearUserContent()
            settingsRepository.reset()
            LocaleManager.clear()
        }
    }
}
