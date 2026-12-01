package com.nabude.app.feature.presets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nabude.app.data.repository.PresetRepository
import com.nabude.app.domain.model.Preset
import com.nabude.app.domain.model.PresetCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PresetsUiState(
    val query: String = "",
    val filter: PresetCategory? = null,
    val items: List<Preset> = emptyList(),
    val totalCount: Int = 0,
)

/** Чиста функція фільтрації — покрита unit-тестом. */
fun filterPresets(all: List<Preset>, query: String, filter: PresetCategory?): List<Preset> {
    val q = query.trim()
    return all.filter { p ->
        (filter == null || p.category == filter) &&
            (q.isEmpty() || p.name.contains(q, ignoreCase = true) || p.description.contains(q, ignoreCase = true))
    }
}

@HiltViewModel
class PresetsViewModel @Inject constructor(private val repository: PresetRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow<PresetCategory?>(null)

    val state: StateFlow<PresetsUiState> = combine(repository.observeAll(), query, filter) { all, q, f ->
        PresetsUiState(q, f, filterPresets(all, q, f), all.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PresetsUiState())

    fun onQueryChange(value: String) { query.value = value }
    fun onFilterChange(value: PresetCategory?) { filter.value = value }

    fun create(name: String, description: String, category: PresetCategory) {
        viewModelScope.launch { repository.create(name, description, category) }
    }

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }
}
