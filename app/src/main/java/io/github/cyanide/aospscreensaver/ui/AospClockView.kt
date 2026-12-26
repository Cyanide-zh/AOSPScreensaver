package io.github.cyanide.aospscreensaver.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.cyanide.aospscreensaver.data.BatteryHelper
import io.github.cyanide.aospscreensaver.model.MonetColorRole
import io.github.cyanide.aospscreensaver.model.ScreensaverSettings
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

@Composable
fun getMonetColor(role: MonetColorRole): Color {
    return when (role) {
        MonetColorRole.PRIMARY -> MaterialTheme.colorScheme.primary
        MonetColorRole.SECONDARY -> MaterialTheme.colorScheme.secondary
        MonetColorRole.TERTIARY -> MaterialTheme.colorScheme.tertiary
        MonetColorRole.SURFACE_TINT -> MaterialTheme.colorScheme.surfaceTint
        MonetColorRole.ERROR -> MaterialTheme.colorScheme.error
    }
}

@Composable
fun AospScreensaverContent(
    settings: ScreensaverSettings,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Current time state updating every second
    var currentTime by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Date()
            delay(1000L)
        }
    }

    // Battery info state updating at configured interval
    var batteryInfo by remember { mutableStateOf(BatteryHelper.getBatteryInfo(context)) }
    LaunchedEffect(settings.batteryInfoEnabled, settings.batteryRefreshIntervalSeconds) {
        if (!settings.batteryInfoEnabled) return@LaunchedEffect
        val intervalMs = (settings.batteryRefreshIntervalSeconds.coerceAtLeast(1) * 1000).toLong()
        while (true) {
            batteryInfo = BatteryHelper.getBatteryInfo(context)
            delay(intervalMs)
        }
    }

    // Separate Burn-in protection offsets
    var rawTopLeftShiftX by remember { mutableIntStateOf(0) }
    var rawTopLeftShiftY by remember { mutableIntStateOf(0) }
    var rawCenterShiftX by remember { mutableIntStateOf(0) }
    var rawCenterShiftY by remember { mutableIntStateOf(0) }
    var rawBatteryShiftX by remember { mutableIntStateOf(0) }
    var rawBatteryShiftY by remember { mutableIntStateOf(0) }

    LaunchedEffect(
        settings.burnInProtectionEnabled,
        settings.topLeftBurnInMaxXDp,
        settings.topLeftBurnInMaxYDp,
        settings.centerClockBurnInMaxXDp,
        settings.centerClockBurnInMaxYDp,
        settings.batteryBurnInMaxXDp,
        settings.batteryBurnInMaxYDp,
        settings.burnInIntervalSeconds
    ) {
        if (!settings.burnInProtectionEnabled) {
            rawTopLeftShiftX = 0
            rawTopLeftShiftY = 0
            rawCenterShiftX = 0
            rawCenterShiftY = 0
            rawBatteryShiftX = 0
            rawBatteryShiftY = 0
            return@LaunchedEffect
        }
        val intervalMs = (settings.burnInIntervalSeconds.coerceAtLeast(1) * 1000).toLong()
        while (true) {
            delay(intervalMs)
            val tlMaxX = settings.topLeftBurnInMaxXDp.coerceAtLeast(0)
            val tlMaxY = settings.topLeftBurnInMaxYDp.coerceAtLeast(0)
            val centerMaxX = settings.centerClockBurnInMaxXDp.coerceAtLeast(0)
            val centerMaxY = settings.centerClockBurnInMaxYDp.coerceAtLeast(0)
            val batMaxX = settings.batteryBurnInMaxXDp.coerceAtLeast(0)
            val batMaxY = settings.batteryBurnInMaxYDp.coerceAtLeast(0)

            rawTopLeftShiftX = if (tlMaxX > 0) Random.nextInt(-tlMaxX, tlMaxX + 1) else 0
            rawTopLeftShiftY = if (tlMaxY > 0) Random.nextInt(-tlMaxY, tlMaxY + 1) else 0
            rawCenterShiftX = if (centerMaxX > 0) Random.nextInt(-centerMaxX, centerMaxX + 1) else 0
            rawCenterShiftY = if (centerMaxY > 0) Random.nextInt(-centerMaxY, centerMaxY + 1) else 0
            rawBatteryShiftX = if (batMaxX > 0) Random.nextInt(-batMaxX, batMaxX + 1) else 0
            rawBatteryShiftY = if (batMaxY > 0) Random.nextInt(-batMaxY, batMaxY + 1) else 0
        }
    }

    val animatedTopLeftShiftX: Dp by animateDpAsState(
        targetValue = rawTopLeftShiftX.dp,
        animationSpec = tween(durationMillis = 1000),
        label = "topLeftShiftX"
    )
    val animatedTopLeftShiftY: Dp by animateDpAsState(
        targetValue = rawTopLeftShiftY.dp,
        animationSpec = tween(durationMillis = 1000),
        label = "topLeftShiftY"
    )
    val animatedCenterShiftX: Dp by animateDpAsState(
        targetValue = rawCenterShiftX.dp,
        animationSpec = tween(durationMillis = 1000),
        label = "centerShiftX"
    )
    val animatedCenterShiftY: Dp by animateDpAsState(
        targetValue = rawCenterShiftY.dp,
        animationSpec = tween(durationMillis = 1000),
        label = "centerShiftY"
    )
    val animatedBatteryShiftX: Dp by animateDpAsState(
        targetValue = rawBatteryShiftX.dp,
        animationSpec = tween(durationMillis = 1000),
        label = "batteryShiftX"
    )
    val animatedBatteryShiftY: Dp by animateDpAsState(
        targetValue = rawBatteryShiftY.dp,
        animationSpec = tween(durationMillis = 1000),
        label = "batteryShiftY"
    )

    val textColor = getMonetColor(settings.monetColorRole)

    // Formatted strings
    val fullDateTimeText = remember(currentTime, settings.dateFormat) {
        try {
            SimpleDateFormat(settings.dateFormat, Locale.getDefault()).format(currentTime)
        } catch (_: Exception) {
            SimpleDateFormat("M月d日 EEEE", Locale.getDefault()).format(currentTime)
        }
    }

    val hoursText = remember(currentTime, settings.use24HourFormat) {
        val pattern = if (settings.use24HourFormat) "HH" else "hh"
        SimpleDateFormat(pattern, Locale.getDefault()).format(currentTime)
    }

    val minutesText = remember(currentTime) {
        SimpleDateFormat("mm", Locale.getDefault()).format(currentTime)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. Top-Left Corner custom date & time text with its own burn-in shift offset
        Text(
            text = fullDateTimeText,
            color = textColor,
            fontSize = settings.topLeftFontSizeSp.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(settings.topLeftMarginDp.dp)
                .offset(x = animatedTopLeftShiftX, y = animatedTopLeftShiftY)
        )

        // 2. Screen Center 4 Big Digits AOSP Lockscreen style clock with its own burn-in shift offset
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(
                    x = settings.centerClockOffsetX.dp + animatedCenterShiftX,
                    y = settings.centerClockOffsetY.dp + animatedCenterShiftY
                )
        ) {
            // Hours digits
            Text(
                text = hoursText,
                color = textColor,
                fontSize = settings.centerClockFontSizeSp.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = settings.centerClockFontSizeSp.sp * 0.85f,
                textAlign = TextAlign.Center
            )
            // Minutes digits
            Text(
                text = minutesText,
                color = textColor,
                fontSize = settings.centerClockFontSizeSp.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = settings.centerClockFontSizeSp.sp * 0.85f,
                textAlign = TextAlign.Center
            )
        }

        // 3. Screen Bottom Battery Info (Level %, Voltage V, Current A, Temp °C)
        if (settings.batteryInfoEnabled) {
            Text(
                text = batteryInfo.formatDisplayString(),
                color = textColor,
                fontSize = settings.batteryFontSizeSp.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .offset(
                        x = settings.batteryOffsetX.dp + animatedBatteryShiftX,
                        y = settings.batteryOffsetY.dp + animatedBatteryShiftY
                    )
            )
        }
    }
}
