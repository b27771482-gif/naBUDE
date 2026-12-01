package com.nabude.app.feature.presets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nabude.app.R
import com.nabude.app.core.common.formatDateTime
import com.nabude.app.core.designsystem.EmptyState
import com.nabude.app.core.designsystem.GradientButton
import com.nabude.app.core.designsystem.NbCard
import com.nabude.app.domain.model.Preset
import com.nabude.app.domain.model.PresetCategory
import kotlinx.coroutines.launch

@Composable
fun PresetCategory.label(): String = stringResource(
    when (this) {
        PresetCategory.SENSITIVITY -> R.string.category_sensitivity
        PresetCategory.HUD -> R.string.category_hud
        PresetCategory.GRAPHICS -> R.string.category_graphics
        PresetCategory.CUSTOM -> R.string.category_custom
    }
)

@Composable
fun PresetsScreen(snackbar: SnackbarHostState, viewModel: PresetsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var showCreate by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Preset?>(null) }
    val createdMsg = stringResource(R.string.preset_created)
    val deletedMsg = stringResource(R.string.preset_deleted)

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.presets_title), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            GradientButton(stringResource(R.string.new_preset), onClick = { showCreate = true })
        }
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(stringResource(R.string.search_presets)) },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onQueryChange("") }) { Icon(Icons.Filled.Close, null) }
                }
            },
            shape = MaterialTheme.shapes.medium,
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.filter == null,
                onClick = { viewModel.onFilterChange(null) },
                label = { Text(stringResource(R.string.filter_all)) },
            )
            PresetCategory.entries.forEach { c ->
                FilterChip(
                    selected = state.filter == c,
                    onClick = { viewModel.onFilterChange(c) },
                    label = { Text(c.label()) },
                )
            }
        }

        when {
            state.totalCount == 0 -> EmptyState(
                Icons.Filled.Star, stringResource(R.string.empty_presets_title), stringResource(R.string.empty_presets_text),
            )
            state.items.isEmpty() -> EmptyState(
                Icons.Filled.Search, stringResource(R.string.no_results_title), stringResource(R.string.no_results_text),
            )
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp)) {
                items(state.items, key = { it.id }) { preset ->
                    NbCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Text(preset.name, style = MaterialTheme.typography.titleMedium)
                                Text(preset.category.label(), style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary)
                                if (preset.description.isNotBlank()) {
                                    Text(preset.description, style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp))
                                }
                                Text(stringResource(R.string.edited_fmt, formatDateTime(preset.updatedAt)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 6.dp))
                            }
                            IconButton(onClick = { toDelete = preset }) {
                                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        CreatePresetDialog(
            onDismiss = { showCreate = false },
            onCreate = { name, desc, cat ->
                viewModel.create(name, desc, cat)
                showCreate = false
                scope.launch { snackbar.showSnackbar(createdMsg) }
            },
        )
    }

    toDelete?.let { preset ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.delete_preset_title)) },
            text = { Text(stringResource(R.string.delete_preset_message, preset.name)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(preset.id)
                    toDelete = null
                    scope.launch { snackbar.showSnackbar(deletedMsg) }
                }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun CreatePresetDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, PresetCategory) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(PresetCategory.CUSTOM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.new_preset)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, singleLine = true, label = { Text(stringResource(R.string.preset_name)) })
                OutlinedTextField(description, { description = it }, label = { Text(stringResource(R.string.preset_description)) }, maxLines = 3)
                Text(stringResource(R.string.preset_category), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PresetCategory.entries.forEach { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c.label()) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name, description, category) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.create))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
