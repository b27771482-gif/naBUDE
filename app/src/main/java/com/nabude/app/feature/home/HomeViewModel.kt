package com.nabude.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nabude.app.data.repository.DeviceInfoRepository
import com.nabude.app.data.repository.PresetRepository
import com.nabude.app.data.repository.ProfileRepository
import com.nabude.app.domain.model.DeviceInfo
import com.nabude.app.domain.model.GameProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val device: DeviceInfo? = null,
    val profileCount: Int = 0,
    val presetCount: Int = 0,
    val lastActivity: Long? = null,
    val recentProfiles: List<GameProfile> = emptyList(),
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    profiles: ProfileRepository,
    presets: PresetRepository,
    private val deviceRepository: DeviceInfoRepository,
) : ViewModel() {

    private val device = MutableStateFlow<DeviceInfo?>(null)

    init {
        viewModelScope.launch { device.value = deviceRepository.read() }
    }

    val state: StateFlow<HomeUiState> = combine(
        device,
        profiles.observeCount(),
        presets.observeCount(),
        combine(profiles.observeLastUpdated(), presets.observeLastUpdated()) { a, b ->
            listOfNotNull(a, b).maxOrNull()
        },
        profiles.observeRecent(5),
    ) { dev, pc, prc, last, recent ->
        HomeUiState(dev, pc, prc, last, recent)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
