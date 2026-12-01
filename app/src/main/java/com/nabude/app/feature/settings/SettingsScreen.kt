package com.nabude.app.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import com.nabude.app.BuildConfig
import com.nabude.app.R
import com.nabude.app.core.datastore.AppLanguage
import com.nabude.app.core.datastore.ThemeMode
import com.nabude.app.core.designsystem.InfoRow
import com.nabude.app.core.designsystem.NbCard
import kotlinx.coroutines.launch

private enum class ResetAction(val title: Int, val message: Int) {
    SETTINGS(R.string.reset_settings, R.string.reset_settings_message),
    USER_DATA(R.string.delete_user_data, R.string.delete_user_data_message),
    ALL(R.string.wipe_all, R.string.wipe_all_message),
}

@Composable
fun SettingsScreen(snackbar: SnackbarHostState, viewModel: SettingsViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<ResetAction?>(null) }
    val doneMsg = stringResource(R.string.reset_done)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)

        NbCard(Modifier.fillMaxWidth()) {
            SectionLabel(R.string.sec_appearance)
            Text(stringResource(R.string.theme_title), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(settings.theme == ThemeMode.SYSTEM, { viewModel.setTheme(ThemeMode.SYSTEM) },
                    label = { Text(stringResource(R.string.theme_system)) })
                FilterChip(settings.theme == ThemeMode.DARK, { viewModel.setTheme(ThemeMode.DARK) },
                    label = { Text(stringResource(R.string.theme_dark)) })
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.animations_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.animations_desc), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = settings.animations, onCheckedChange = viewModel::setAnimations)
            }
        }

        NbCard(Modifier.fillMaxWidth()) {
            SectionLabel(R.string.sec_language)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(settings.language == AppLanguage.UK, { viewModel.setLanguage(AppLanguage.UK) },
                    label = { Text(stringResource(R.string.lang_uk)) })
                FilterChip(settings.language == AppLanguage.EN, { viewModel.setLanguage(AppLanguage.EN) },
                    label = { Text(stringResource(R.string.lang_en)) })
            }
        }

        NbCard(Modifier.fillMaxWidth()) {
            SectionLabel(R.string.sec_application)
            InfoRow(stringResource(R.string.app_name), BuildConfig.VERSION_NAME)
            Text(stringResource(R.string.about_text), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
        }

        NbCard(Modifier.fillMaxWidth()) {
            SectionLabel(R.string.sec_reset)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ResetAction.entries.forEach { action ->
                    OutlinedButton(onClick = { pending = action }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(action.title),
                            color = if (action == ResetAction.ALL) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }

    pending?.let { action ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(action.title)) },
            text = { Text(stringResource(action.message)) },
            confirmButton = {
                TextButton(onClick = {
                    when (action) {
                        ResetAction.SETTINGS -> viewModel.resetSettings()
                        ResetAction.USER_DATA -> viewModel.deleteUserContent()
                        ResetAction.ALL -> viewModel.wipeAll()
                    }
                    pending = null
                    scope.launch { snackbar.showSnackbar(doneMsg) }
                }) { Text(stringResource(R.string.confirm), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun SectionLabel(res: Int) {
    Text(stringResource(res), style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(bottom = 8.dp))
}
