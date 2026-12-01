package com.nabude.app.feature.home

import android.text.format.Formatter
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nabude.app.BuildConfig
import com.nabude.app.R
import com.nabude.app.core.common.formatDateTime
import com.nabude.app.core.designsystem.BrandWordmark
import com.nabude.app.core.designsystem.EmptyState
import com.nabude.app.core.designsystem.InfoRow
import com.nabude.app.core.designsystem.NbCard
import com.nabude.app.core.designsystem.SectionTitle
import com.nabude.app.core.designsystem.SkeletonBox
import com.nabude.app.core.designsystem.StatTile
import com.nabude.app.core.designsystem.appear
import com.nabude.app.domain.model.DeviceInfo
import java.util.Calendar

@Composable
fun HomeScreen(
    onOpenSettings: () -> Unit,
    onOpenPresets: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Header(onOpenSettings) }
        item { DeviceCard(state.device, Modifier.appear(60)) }
        item {
            Column(Modifier.appear(120), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(stringResource(R.string.quick_actions))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickTile(R.string.tool_sensitivity, Icons.Filled.Edit, false, {}, Modifier.weight(1f))
                    QuickTile(R.string.tool_hud, Icons.Filled.Menu, false, {}, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickTile(R.string.tool_graphics, Icons.Filled.Favorite, false, {}, Modifier.weight(1f))
                    QuickTile(R.string.tool_presets, Icons.Filled.Star, true, onOpenPresets, Modifier.weight(1f))
                }
            }
        }
        item {
            Column(Modifier.appear(180), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(stringResource(R.string.recent_profiles))
                if (state.recentProfiles.isEmpty()) {
                    NbCard {
                        EmptyState(
                            Icons.Filled.Face,
                            stringResource(R.string.empty_profiles_title),
                            stringResource(R.string.empty_profiles_text),
                        )
                    }
                } else {
                    state.recentProfiles.forEach { p ->
                        NbCard(Modifier.fillMaxWidth()) {
                            Text(p.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                p.version.displayName, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Text(
                                stringResource(R.string.edited_fmt, formatDateTime(p.updatedAt)),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        item {
            Column(Modifier.appear(240), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(stringResource(R.string.overview))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile(state.profileCount.toString(), stringResource(R.string.stat_profiles), Modifier.weight(1f))
                    StatTile(state.presetCount.toString(), stringResource(R.string.stat_presets), Modifier.weight(1f))
                }
                StatTile(
                    value = state.lastActivity?.let(::formatDateTime) ?: stringResource(R.string.no_activity),
                    label = stringResource(R.string.stat_last_activity),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun Header(onOpenSettings: () -> Unit) {
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = stringResource(
        when (hour) {
            in 5..11 -> R.string.greeting_morning
            in 12..17 -> R.string.greeting_day
            in 18..22 -> R.string.greeting_evening
            else -> R.string.greeting_night
        }
    )
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Image(
            painter = painterResource(R.drawable.nabude_logo),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.padding(end = 14.dp).size(64.dp).clip(RoundedCornerShape(16.dp)),
        )
        Column(Modifier.weight(1f)) {
            BrandWordmark()
            Text(greeting, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(R.string.version_fmt, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onOpenSettings) {
            Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.open_settings))
        }
    }
}

@Composable
private fun DeviceCard(device: DeviceInfo?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    NbCard(modifier.fillMaxWidth()) {
        Text(stringResource(R.string.card_device), style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary)
        if (device == null) {
            SkeletonBox(Modifier.padding(top = 8.dp).fillMaxWidth(0.6f).height(22.dp))
            SkeletonBox(Modifier.padding(top = 10.dp).fillMaxWidth().height(14.dp))
            SkeletonBox(Modifier.padding(top = 8.dp).fillMaxWidth().height(14.dp))
        } else {
            Text(device.displayTitle, style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 4.dp, bottom = 6.dp))
            InfoRow(stringResource(R.string.lbl_android), "${device.androidVersion} (SDK ${device.sdkInt})")
            InfoRow(
                stringResource(R.string.lbl_ram),
                device.ramTotalBytes?.let { Formatter.formatFileSize(context, it) }
                    ?: stringResource(R.string.unavailable),
                dimmed = device.ramTotalBytes == null,
            )
            InfoRow(stringResource(R.string.lbl_display), "${device.widthPx} × ${device.heightPx}")
        }
    }
}

@Composable
private fun QuickTile(
    @androidx.annotation.StringRes title: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NbCard(modifier = modifier, onClick = onClick, enabled = enabled) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp), maxLines = 1)
        if (!enabled) {
            Text(stringResource(R.string.soon), style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
