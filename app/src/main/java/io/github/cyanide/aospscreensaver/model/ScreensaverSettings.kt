package io.github.cyanide.aospscreensaver.model

enum class MonetColorRole(val label: String) {
    PRIMARY("Primary 强调色"),
    SECONDARY("Secondary 次要色"),
    TERTIARY("Tertiary 三级色"),
    SURFACE_TINT("Surface Tint 表面色"),
    ERROR("Error 警告色")
}

data class ScreensaverSettings(
    val dateFormat: String = "M月d日 EEEE",
    val use24HourFormat: Boolean = true,
    val topLeftFontSizeSp: Int = 18,
    val topLeftMarginDp: Int = 24,
    val centerClockFontSizeSp: Int = 110,
    val centerClockOffsetX: Int = 0,
    val centerClockOffsetY: Int = 0,
    val monetColorRole: MonetColorRole = MonetColorRole.PRIMARY,
    val burnInProtectionEnabled: Boolean = true,
    val topLeftBurnInMaxXDp: Int = 24,
    val topLeftBurnInMaxYDp: Int = 24,
    val centerClockBurnInMaxXDp: Int = 24,
    val centerClockBurnInMaxYDp: Int = 24,
    val burnInIntervalSeconds: Int = 30,
    val reduceBrightnessEnabled: Boolean = true,
    val reducedBrightnessPercent: Int = 10,
    val batteryInfoEnabled: Boolean = true,
    val batteryRefreshIntervalSeconds: Int = 5,
    val batteryFontSizeSp: Int = 14,
    val batteryOffsetX: Int = 0,
    val batteryOffsetY: Int = 0,
    val batteryBurnInMaxXDp: Int = 24,
    val batteryBurnInMaxYDp: Int = 24
)
