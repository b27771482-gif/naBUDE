package com.nabude.app.feature.device

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nabude.app.data.repository.DeviceInfoRepository
import com.nabude.app.domain.model.DeviceInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeviceViewModel @Inject constructor(private val repository: DeviceInfoRepository) : ViewModel() {
    private val _info = MutableStateFlow<DeviceInfo?>(null)
    val info: StateFlow<DeviceInfo?> = _info

    init { refresh() }

    fun refresh() {
        viewModelScope.launch { _info.value = repository.read() }
    }
}
