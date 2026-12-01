package com.nabude.app.data.repository

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.util.DisplayMetrics
import android.view.Display
import com.nabude.app.domain.model.DeviceInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceInfoRepository @Inject constructor(@ApplicationContext private val context: Context) {

    suspend fun read(): DeviceInfo = withContext(Dispatchers.IO) { readBlocking() }

    @Suppress("DEPRECATION")
    private fun readBlocking(): DeviceInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val mem = ActivityManager.MemoryInfo().also { am?.getMemoryInfo(it) }

        val display: Display? = (context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager)
            ?.getDisplay(Display.DEFAULT_DISPLAY)
        val metrics = DisplayMetrics()
        display?.getRealMetrics(metrics)
        val width = if (metrics.widthPixels > 0) metrics.widthPixels else context.resources.displayMetrics.widthPixels
        val height = if (metrics.heightPixels > 0) metrics.heightPixels else context.resources.displayMetrics.heightPixels

        val battery: Intent? = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val temp = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE

        val sensors = (context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager)
            ?.getSensorList(Sensor.TYPE_ALL)?.map { it.name }?.distinct().orEmpty()

        val stat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()

        return DeviceInfo(
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            deviceName = Build.DEVICE,
            androidVersion = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            abis = Build.SUPPORTED_ABIS.toList(),
            hardware = Build.HARDWARE.takeIf { it.isNotBlank() && it != Build.UNKNOWN },
            socModel = if (Build.VERSION.SDK_INT >= 31) Build.SOC_MODEL.takeIf { it.isNotBlank() && it != Build.UNKNOWN } else null,
            cpuCores = Runtime.getRuntime().availableProcessors(),
            ramTotalBytes = mem.totalMem.takeIf { it > 0 },
            ramAvailableBytes = mem.availMem.takeIf { it > 0 },
            widthPx = width,
            heightPx = height,
            densityDpi = context.resources.displayMetrics.densityDpi,
            refreshRate = display?.refreshRate,
            supportedRefreshRates = display?.supportedModes?.map { it.refreshRate }?.distinct()?.sorted().orEmpty(),
            batteryPercent = if (level >= 0 && scale > 0) level * 100 / scale else null,
            batteryCharging = if (status >= 0) {
                status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
            } else null,
            batteryTempC = if (temp != Int.MIN_VALUE) temp / 10f else null,
            glEsVersion = am?.deviceConfigurationInfo?.glEsVersion,
            sensorNames = sensors,
            storageTotalBytes = stat?.totalBytes,
            storageFreeBytes = stat?.availableBytes,
        )
    }
}
