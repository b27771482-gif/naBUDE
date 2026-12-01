package com.nabude.app.domain.model

/** Усі nullable-поля означають «Android не надав цю інформацію». */
data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val deviceName: String,
    val androidVersion: String,
    val sdkInt: Int,
    val abis: List<String>,
    val hardware: String?,
    val socModel: String?,
    val cpuCores: Int,
    val ramTotalBytes: Long?,
    val ramAvailableBytes: Long?,
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val refreshRate: Float?,
    val supportedRefreshRates: List<Float>,
    val batteryPercent: Int?,
    val batteryCharging: Boolean?,
    val batteryTempC: Float?,
    val glEsVersion: String?,
    val sensorNames: List<String>,
    val storageTotalBytes: Long?,
    val storageFreeBytes: Long?,
) {
    val displayTitle: String
        get() = if (model.startsWith(manufacturer, ignoreCase = true)) model
        else "${manufacturer.replaceFirstChar { it.uppercase() }} $model"
}
