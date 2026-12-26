package io.github.cyanide.aospscreensaver.data

import android.content.Context
import android.content.SharedPreferences
import io.github.cyanide.aospscreensaver.model.MonetColorRole
import io.github.cyanide.aospscreensaver.model.ScreensaverSettings

class PreferencesRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): ScreensaverSettings {
        val legacyMaxX = prefs.getInt(KEY_BURN_IN_MAX_X, 24)
        val legacyMaxY = prefs.getInt(KEY_BURN_IN_MAX_Y, 24)

        return ScreensaverSettings(
            dateFormat = prefs.getString(KEY_DATE_FORMAT, "M月d日 EEEE") ?: "M月d日 EEEE",
            use24HourFormat = prefs.getBoolean(KEY_USE_24H, true),
            topLeftFontSizeSp = prefs.getInt(KEY_TOP_LEFT_FONT_SIZE, 18),
            topLeftMarginDp = prefs.getInt(KEY_TOP_LEFT_MARGIN, 24),
            centerClockFontSizeSp = prefs.getInt(KEY_CENTER_CLOCK_FONT_SIZE, 110),
            centerClockOffsetX = prefs.getInt(KEY_CENTER_CLOCK_OFFSET_X, 0),
            centerClockOffsetY = prefs.getInt(KEY_CENTER_CLOCK_OFFSET_Y, 0),
            monetColorRole = try {
                MonetColorRole.valueOf(prefs.getString(KEY_MONET_COLOR_ROLE, MonetColorRole.PRIMARY.name) ?: MonetColorRole.PRIMARY.name)
            } catch (_: Exception) {
                MonetColorRole.PRIMARY
            },
            burnInProtectionEnabled = prefs.getBoolean(KEY_BURN_IN_ENABLED, true),
            topLeftBurnInMaxXDp = prefs.getInt(KEY_TOP_LEFT_BURN_IN_MAX_X, legacyMaxX),
            topLeftBurnInMaxYDp = prefs.getInt(KEY_TOP_LEFT_BURN_IN_MAX_Y, legacyMaxY),
            centerClockBurnInMaxXDp = prefs.getInt(KEY_CENTER_CLOCK_BURN_IN_MAX_X, legacyMaxX),
            centerClockBurnInMaxYDp = prefs.getInt(KEY_CENTER_CLOCK_BURN_IN_MAX_Y, legacyMaxY),
            burnInIntervalSeconds = prefs.getInt(KEY_BURN_IN_INTERVAL, 30),
            reduceBrightnessEnabled = prefs.getBoolean(KEY_REDUCE_BRIGHTNESS_ENABLED, true),
            reducedBrightnessPercent = prefs.getInt(KEY_REDUCED_BRIGHTNESS_PERCENT, 10),
            batteryInfoEnabled = prefs.getBoolean(KEY_BATTERY_INFO_ENABLED, true),
            batteryRefreshIntervalSeconds = prefs.getInt(KEY_BATTERY_REFRESH_INTERVAL, 5),
            batteryFontSizeSp = prefs.getInt(KEY_BATTERY_FONT_SIZE, 14),
            batteryOffsetX = prefs.getInt(KEY_BATTERY_OFFSET_X, 0),
            batteryOffsetY = prefs.getInt(KEY_BATTERY_OFFSET_Y, 0),
            batteryBurnInMaxXDp = prefs.getInt(KEY_BATTERY_BURN_IN_MAX_X, legacyMaxX),
            batteryBurnInMaxYDp = prefs.getInt(KEY_BATTERY_BURN_IN_MAX_Y, legacyMaxY)
        )
    }

    fun saveSettings(settings: ScreensaverSettings) {
        prefs.edit()
            .putString(KEY_DATE_FORMAT, settings.dateFormat)
            .putBoolean(KEY_USE_24H, settings.use24HourFormat)
            .putInt(KEY_TOP_LEFT_FONT_SIZE, settings.topLeftFontSizeSp)
            .putInt(KEY_TOP_LEFT_MARGIN, settings.topLeftMarginDp)
            .putInt(KEY_CENTER_CLOCK_FONT_SIZE, settings.centerClockFontSizeSp)
            .putInt(KEY_CENTER_CLOCK_OFFSET_X, settings.centerClockOffsetX)
            .putInt(KEY_CENTER_CLOCK_OFFSET_Y, settings.centerClockOffsetY)
            .putString(KEY_MONET_COLOR_ROLE, settings.monetColorRole.name)
            .putBoolean(KEY_BURN_IN_ENABLED, settings.burnInProtectionEnabled)
            .putInt(KEY_TOP_LEFT_BURN_IN_MAX_X, settings.topLeftBurnInMaxXDp)
            .putInt(KEY_TOP_LEFT_BURN_IN_MAX_Y, settings.topLeftBurnInMaxYDp)
            .putInt(KEY_CENTER_CLOCK_BURN_IN_MAX_X, settings.centerClockBurnInMaxXDp)
            .putInt(KEY_CENTER_CLOCK_BURN_IN_MAX_Y, settings.centerClockBurnInMaxYDp)
            .putInt(KEY_BURN_IN_INTERVAL, settings.burnInIntervalSeconds)
            .putBoolean(KEY_REDUCE_BRIGHTNESS_ENABLED, settings.reduceBrightnessEnabled)
            .putInt(KEY_REDUCED_BRIGHTNESS_PERCENT, settings.reducedBrightnessPercent)
            .putBoolean(KEY_BATTERY_INFO_ENABLED, settings.batteryInfoEnabled)
            .putInt(KEY_BATTERY_REFRESH_INTERVAL, settings.batteryRefreshIntervalSeconds)
            .putInt(KEY_BATTERY_FONT_SIZE, settings.batteryFontSizeSp)
            .putInt(KEY_BATTERY_OFFSET_X, settings.batteryOffsetX)
            .putInt(KEY_BATTERY_OFFSET_Y, settings.batteryOffsetY)
            .putInt(KEY_BATTERY_BURN_IN_MAX_X, settings.batteryBurnInMaxXDp)
            .putInt(KEY_BATTERY_BURN_IN_MAX_Y, settings.batteryBurnInMaxYDp)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "aosp_screensaver_prefs"
        private const val KEY_DATE_FORMAT = "date_format"
        private const val KEY_USE_24H = "use_24h"
        private const val KEY_TOP_LEFT_FONT_SIZE = "top_left_font_size"
        private const val KEY_TOP_LEFT_MARGIN = "top_left_margin"
        private const val KEY_CENTER_CLOCK_FONT_SIZE = "center_clock_font_size"
        private const val KEY_CENTER_CLOCK_OFFSET_X = "center_clock_offset_x"
        private const val KEY_CENTER_CLOCK_OFFSET_Y = "center_clock_offset_y"
        private const val KEY_MONET_COLOR_ROLE = "monet_color_role"
        private const val KEY_BURN_IN_ENABLED = "burn_in_enabled"
        private const val KEY_BURN_IN_MAX_X = "burn_in_max_x"
        private const val KEY_BURN_IN_MAX_Y = "burn_in_max_y"
        private const val KEY_TOP_LEFT_BURN_IN_MAX_X = "top_left_burn_in_max_x"
        private const val KEY_TOP_LEFT_BURN_IN_MAX_Y = "top_left_burn_in_max_y"
        private const val KEY_CENTER_CLOCK_BURN_IN_MAX_X = "center_clock_burn_in_max_x"
        private const val KEY_CENTER_CLOCK_BURN_IN_MAX_Y = "center_clock_burn_in_max_y"
        private const val KEY_BURN_IN_INTERVAL = "burn_in_interval"
        private const val KEY_REDUCE_BRIGHTNESS_ENABLED = "reduce_brightness_enabled"
        private const val KEY_REDUCED_BRIGHTNESS_PERCENT = "reduced_brightness_percent"
        private const val KEY_BATTERY_INFO_ENABLED = "battery_info_enabled"
        private const val KEY_BATTERY_REFRESH_INTERVAL = "battery_refresh_interval"
        private const val KEY_BATTERY_FONT_SIZE = "battery_font_size"
        private const val KEY_BATTERY_OFFSET_X = "battery_offset_x"
        private const val KEY_BATTERY_OFFSET_Y = "battery_offset_y"
        private const val KEY_BATTERY_BURN_IN_MAX_X = "battery_burn_in_max_x"
        private const val KEY_BATTERY_BURN_IN_MAX_Y = "battery_burn_in_max_y"
    }
}
