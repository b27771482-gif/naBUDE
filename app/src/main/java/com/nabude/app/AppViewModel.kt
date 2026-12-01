package com.nabude.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nabude.app.core.datastore.UserSettings
import com.nabude.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(settingsRepository: SettingsRepository) : ViewModel() {
    /** null = налаштування ще завантажуються (splash лишається на екрані). */
    val settings: StateFlow<UserSettings?> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
