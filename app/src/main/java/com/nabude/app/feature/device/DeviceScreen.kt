package com.nabude.app.feature.device

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nabude.app.R
import com.nabude.app.core.designsystem.InfoRow
import com.nabude.app.core.designsystem.NbCard
import com.nabude.app.core.designsystem.SkeletonBox
import com.nabude.app.core.designsystem.appear
import com.nabude.app.domain.model.DeviceInfo

/** value == null означає «Android не надав інформацію». */
private data class Row2(val label: Int, val value: String?)
private data class Section(val title: Int, val rows: List<Row2>, val note: Int? = null)

@Composable
fun DeviceScreen(viewModel: DeviceViewModel = hiltViewModel()) {
    val info by viewModel.info.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.device_title), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = viewModel::refresh) { Text(stringResource(R.string.refresh)) }
        }
        val data = info
        if (data == null) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(3) { SkeletonBox(Modifier.fillMaxWidth().height(96.dp)) }
            }
        } else {
            val sections = buildSections(context, data)
            LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(sections) { section ->
                    NbCard(Modifier.fillMaxWidth().appear()) {
                        Text(stringResource(section.title), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(bottom = 4.dp))
                        section.rows.forEach { row ->
                            InfoRow(
                                label = stringResource(row.label),
                                value = row.value ?: stringResource(R.string.unavailable),
                                dimmed = row.value == null,
                            )
                        }
                        section.note?.let {
                            Text(stringResource(it), style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun buildSections(context: android.content.Context, d: DeviceInfo): List<Section> {
    fun size(bytes: Long?) = bytes?.let { Formatter.formatFileSize(context, it) }
    val chargingText = d.batteryCharging?.let {
        stringResource(if (it) R.string.battery_charging else R.string.battery_not_charging)
    }
    val shownSensors = d.sensorNames.take(10)
    val extra = d.sensorNames.size - shownSensors.size
    val sensorList = if (shownSensors.isEmpty()) null
    else shownSensors.joinToString("\n") + if (extra > 0) "\n+$extra" else ""

    return listOf(
        Section(R.string.sec_system, listOf(
            Row2(R.string.lbl_manufacturer, d.manufacturer),
            Row2(R.string.lbl_model, d.model),
            Row2(R.string.lbl_device_name, d.deviceName),
            Row2(R.string.lbl_android_version, d.androidVersion),
            Row2(R.string.lbl_sdk, d.sdkInt.toString()),
        )),
        Section(R.string.sec_cpu, listOf(
            Row2(R.string.lbl_abis, d.abis.joinToString(", ").ifBlank { null }),
            Row2(R.string.lbl_hardware, d.hardware),
            Row2(R.string.lbl_soc, d.socModel),
            Row2(R.string.lbl_cores, d.cpuCores.toString()),
        )),
        Section(R.string.sec_memory, listOf(
            Row2(R.string.lbl_ram_total, size(d.ramTotalBytes)),
            Row2(R.string.lbl_ram_available, size(d.ramAvailableBytes)),
        )),
        Section(R.string.sec_display, listOf(
            Row2(R.string.lbl_resolution, "${d.widthPx} × ${d.heightPx}"),
            Row2(R.string.lbl_density, "${d.densityDpi} dpi"),
            Row2(R.string.lbl_refresh_rate, d.refreshRate?.let { "%.0f Hz".format(it) }),
            Row2(R.string.lbl_refresh_modes, d.supportedRefreshRates.takeIf { it.isNotEmpty() }
                ?.joinToString(", ") { "%.0f".format(it) }?.plus(" Hz")),
        )),
        Section(R.string.sec_battery, listOf(
            Row2(R.string.lbl_level, d.batteryPercent?.let { "$it%" }),
            Row2(R.string.lbl_state, chargingText),
            Row2(R.string.lbl_temperature, d.batteryTempC?.let { "%.1f °C".format(it) }),
        )),
        Section(R.string.sec_storage, listOf(
            Row2(R.string.lbl_total, size(d.storageTotalBytes)),
            Row2(R.string.lbl_free, size(d.storageFreeBytes)),
        )),
        Section(R.string.sec_graphics, listOf(
            Row2(R.string.lbl_gles, d.glEsVersion),
        ), note = R.string.gpu_note),
        Section(R.string.sec_sensors, listOf(
            Row2(R.string.lbl_sensor_count, d.sensorNames.size.toString()),
            Row2(R.string.lbl_sensor_list, sensorList),
        )),
    )
}
