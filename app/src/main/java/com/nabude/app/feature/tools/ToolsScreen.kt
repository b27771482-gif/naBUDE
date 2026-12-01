package com.nabude.app.feature.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nabude.app.R
import com.nabude.app.core.designsystem.NbCard
import com.nabude.app.core.designsystem.appear

private data class ToolItem(val title: Int, val icon: ImageVector)

/**
 * Етап 1: інструменти ще не реалізовані, тому картки позначені «Скоро» і неактивні.
 * Вони стануть активними на Етапі 3 (Sensitivity, HUD, Graphics, Game Profiles).
 */
@Composable
fun ToolsScreen() {
    val tools = listOf(
        ToolItem(R.string.tool_sensitivity, Icons.Filled.Edit),
        ToolItem(R.string.tool_hud, Icons.Filled.Menu),
        ToolItem(R.string.tool_graphics, Icons.Filled.Favorite),
        ToolItem(R.string.tool_game_profiles, Icons.Filled.Face),
    )
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.tools_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.tools_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        tools.forEachIndexed { i, tool ->
            NbCard(Modifier.appear(i * 60), onClick = {}, enabled = false) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Icon(tool.icon, null, tint = MaterialTheme.colorScheme.secondary)
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(tool.title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.soon), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
