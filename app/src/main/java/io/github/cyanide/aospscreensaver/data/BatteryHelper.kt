package io.github.cyanide.aospscreensaver.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import java.util.Locale

data class BatteryInfoData(
    val levelPercent: Int = 0,
    val voltageVolts: Float = 0f,
    val currentAmperes: Float = 0f,
    val temperatureCelsius: Float = 0f,
    val isCharging: Boolean = false
) {
    fun formatDisplayString(): String {
        val statusStr = if (isCharging) "充电中" else "未充电"
        return String.format(
            Locale.getDefault(),
            "电量 %d%% (%s)  |  %.2f V  |  %.3f A  |  %.1f °C",
            levelPercent,
            statusStr,
            voltageVolts,
            currentAmperes,
            temperatureCelsius
        )
    }
}

object BatteryHelper {
    fun getBatteryInfo(context: Context): BatteryInfoData {
        val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus: Intent? = context.registerReceiver(null, intentFilter)

        val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val levelPercent = if (level >= 0 && scale > 0) (level * 100 / scale) else 0

        val rawVoltage = batteryStatus?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val voltageVolts = rawVoltage / 1000.0f

        val rawTemp = batteryStatus?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val temperatureCelsius = rawTemp / 10.0f

        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val rawCurrentNow = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0
        // BatteryManager CURRENT_NOW is usually in microamperes (uA)
        // Convert uA to Amperes
        val currentAmperes = rawCurrentNow / 1000000.0f

        return BatteryInfoData(
            levelPercent = levelPercent,
            voltageVolts = voltageVolts,
            currentAmperes = currentAmperes,
            temperatureCelsius = temperatureCelsius,
            isCharging = isCharging
        )
    }
}
