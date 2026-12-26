package io.github.cyanide.aospscreensaver.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.cyanide.aospscreensaver.data.PreferencesRepository
import io.github.cyanide.aospscreensaver.model.MonetColorRole
import io.github.cyanide.aospscreensaver.model.ScreensaverSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onOpenFullPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { PreferencesRepository(context) }
    var settings by remember { mutableStateOf(repository.loadSettings()) }

    val updateSettings: (ScreensaverSettings) -> Unit = { newSettings ->
        settings = newSettings
        repository.saveSettings(newSettings)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AOSP 屏保时钟设置", fontWeight = FontWeight.Bold) }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Mini-Preview Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "实时效果预览",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    ) {
                        AospScreensaverContent(settings = settings)
                    }
                }
            }

            // Section 1: Date & Time Format
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "日期与时间格式",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = settings.dateFormat,
                        onValueChange = { updateSettings(settings.copy(dateFormat = it)) },
                        label = { Text("左上角日期自定义格式 (如: M月d日 EEEE)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Presets
                    Text("快速预设格式:", style = MaterialTheme.typography.bodySmall)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val presets = listOf("M月d日 EEEE HH:mm", "yyyy-MM-dd HH:mm:ss")
                        presets.forEach { preset ->
                            FilterChip(
                                selected = settings.dateFormat == preset,
                                onClick = { updateSettings(settings.copy(dateFormat = preset)) },
                                label = { Text(preset, fontSize = 12.sp) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("使用 24 小时制", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = settings.use24HourFormat,
                            onCheckedChange = { updateSettings(settings.copy(use24HourFormat = it)) }
                        )
                    }
                }
            }

            // Section 2: Layout & Font Size
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "字体大小与相对位置",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    SliderWithInputField(
                        label = "左上角小字字体大小",
                        value = settings.topLeftFontSizeSp,
                        onValueChange = { updateSettings(settings.copy(topLeftFontSizeSp = it)) },
                        valueRange = 8f..120f,
                        unit = "sp"
                    )

                    SliderWithInputField(
                        label = "左上角边距",
                        value = settings.topLeftMarginDp,
                        onValueChange = { updateSettings(settings.copy(topLeftMarginDp = it)) },
                        valueRange = 0f..300f,
                        unit = "dp"
                    )

                    SliderWithInputField(
                        label = "中央4大数字字体大小",
                        value = settings.centerClockFontSizeSp,
                        onValueChange = { updateSettings(settings.copy(centerClockFontSizeSp = it)) },
                        valueRange = 20f..400f,
                        unit = "sp"
                    )

                    SliderWithInputField(
                        label = "中央时钟左右偏移 (X轴)",
                        value = settings.centerClockOffsetX,
                        onValueChange = { updateSettings(settings.copy(centerClockOffsetX = it)) },
                        valueRange = -600f..600f,
                        unit = "dp",
                        allowNegative = true
                    )

                    SliderWithInputField(
                        label = "中央时钟上下偏移 (Y轴)",
                        value = settings.centerClockOffsetY,
                        onValueChange = { updateSettings(settings.copy(centerClockOffsetY = it)) },
                        valueRange = -800f..800f,
                        unit = "dp",
                        allowNegative = true
                    )
                }
            }

            // Section 3: Monet Accent Color
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Monet 莫奈强调色调",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("屏保元素遵循 Android 12+ 系统 Monet 动态提取配色:", style = MaterialTheme.typography.bodySmall)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        MonetColorRole.entries.forEach { role ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (settings.monetColorRole == role)
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                        else Color.Transparent
                                    )
                                    .clickable { updateSettings(settings.copy(monetColorRole = role)) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(24.dp)
                                        .width(24.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(getMonetColor(role))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = role.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (settings.monetColorRole == role) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            // Section 4: Battery Info Display
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "底部显示电池状态 (电量/电压/电流/温度)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = settings.batteryInfoEnabled,
                            onCheckedChange = { updateSettings(settings.copy(batteryInfoEnabled = it)) }
                        )
                    }

                    AnimatedVisibility(visible = settings.batteryInfoEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            SliderWithInputField(
                                label = "电池信息刷新间隔",
                                value = settings.batteryRefreshIntervalSeconds,
                                onValueChange = { updateSettings(settings.copy(batteryRefreshIntervalSeconds = it)) },
                                valueRange = 1f..60f,
                                unit = "秒"
                            )

                            SliderWithInputField(
                                label = "电池信息字体大小",
                                value = settings.batteryFontSizeSp,
                                onValueChange = { updateSettings(settings.copy(batteryFontSizeSp = it)) },
                                valueRange = 8f..40f,
                                unit = "sp"
                            )

                            SliderWithInputField(
                                label = "电池信息左右偏移 (X轴)",
                                value = settings.batteryOffsetX,
                                onValueChange = { updateSettings(settings.copy(batteryOffsetX = it)) },
                                valueRange = -600f..600f,
                                unit = "dp",
                                allowNegative = true
                            )

                            SliderWithInputField(
                                label = "电池信息上下偏移 (Y轴)",
                                value = settings.batteryOffsetY,
                                onValueChange = { updateSettings(settings.copy(batteryOffsetY = it)) },
                                valueRange = -800f..800f,
                                unit = "dp",
                                allowNegative = true
                            )
                        }
                    }
                }
            }

            // Section 5: Screen Brightness & Power Saving
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "屏保启动时降低屏幕亮度",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = settings.reduceBrightnessEnabled,
                            onCheckedChange = { updateSettings(settings.copy(reduceBrightnessEnabled = it)) }
                        )
                    }

                    AnimatedVisibility(visible = settings.reduceBrightnessEnabled) {
                        SliderWithInputField(
                            label = "降低后的屏幕亮度比例",
                            value = settings.reducedBrightnessPercent,
                            onValueChange = { updateSettings(settings.copy(reducedBrightnessPercent = it)) },
                            valueRange = 1f..100f,
                            unit = "%"
                        )
                    }
                }
            }

            // Section 6: Burn-In Protection
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "防烧屏保护 (OLED Drift)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = settings.burnInProtectionEnabled,
                            onCheckedChange = { updateSettings(settings.copy(burnInProtectionEnabled = it)) }
                        )
                    }

                    AnimatedVisibility(visible = settings.burnInProtectionEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                text = "1. 左上角小时间防烧屏距离",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            SliderWithInputField(
                                label = "左上角 左右防烧屏距离 (Max X)",
                                value = settings.topLeftBurnInMaxXDp,
                                onValueChange = { updateSettings(settings.copy(topLeftBurnInMaxXDp = it)) },
                                valueRange = 0f..300f,
                                unit = "dp"
                            )

                            SliderWithInputField(
                                label = "左上角 上下防烧屏距离 (Max Y)",
                                value = settings.topLeftBurnInMaxYDp,
                                onValueChange = { updateSettings(settings.copy(topLeftBurnInMaxYDp = it)) },
                                valueRange = 0f..300f,
                                unit = "dp"
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "2. 中间大数字时钟防烧屏距离",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            SliderWithInputField(
                                label = "中央时钟 左右防烧屏距离 (Max X)",
                                value = settings.centerClockBurnInMaxXDp,
                                onValueChange = { updateSettings(settings.copy(centerClockBurnInMaxXDp = it)) },
                                valueRange = 0f..300f,
                                unit = "dp"
                            )

                            SliderWithInputField(
                                label = "中央时钟 上下防烧屏距离 (Max Y)",
                                value = settings.centerClockBurnInMaxYDp,
                                onValueChange = { updateSettings(settings.copy(centerClockBurnInMaxYDp = it)) },
                                valueRange = 0f..300f,
                                unit = "dp"
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "3. 底部电池信息防烧屏距离",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            SliderWithInputField(
                                label = "电池信息 左右防烧屏距离 (Max X)",
                                value = settings.batteryBurnInMaxXDp,
                                onValueChange = { updateSettings(settings.copy(batteryBurnInMaxXDp = it)) },
                                valueRange = 0f..300f,
                                unit = "dp"
                            )

                            SliderWithInputField(
                                label = "电池信息 上下防烧屏距离 (Max Y)",
                                value = settings.batteryBurnInMaxYDp,
                                onValueChange = { updateSettings(settings.copy(batteryBurnInMaxYDp = it)) },
                                valueRange = 0f..300f,
                                unit = "dp"
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "4. 防烧屏移动时间间隔",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            SliderWithInputField(
                                label = "防烧屏平移动画间隔时间",
                                value = settings.burnInIntervalSeconds,
                                onValueChange = { updateSettings(settings.copy(burnInIntervalSeconds = it)) },
                                valueRange = 1f..600f,
                                unit = "秒"
                            )
                        }
                    }
                }
            }

            // Section 5: Actions (Preview & Set as Screensaver)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "屏幕保护程序操作",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = onOpenFullPreview,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("全屏预览屏幕保护")
                    }

                    OutlinedButton(
                        onClick = { openDreamSettings(context) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("在安卓系统设置中将其设为屏幕保护")
                    }
                }
            }
        }
    }
}

@Composable
private fun SliderWithInputField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    unit: String = "",
    allowNegative: Boolean = false
) {
    var textState by remember(value) { mutableStateOf(value.toString()) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))

            OutlinedTextField(
                value = textState,
                onValueChange = { input ->
                    textState = input
                    val parsed = input.toIntOrNull()
                    if (parsed != null) {
                        onValueChange(parsed)
                    }
                },
                suffix = if (unit.isNotEmpty()) { { Text(unit, fontSize = 12.sp) } } else null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (allowNegative) KeyboardType.Text else KeyboardType.Number
                ),
                singleLine = true,
                modifier = Modifier.width(115.dp)
            )
        }

        Slider(
            value = value.coerceIn(valueRange.start.toInt(), valueRange.endInclusive.toInt()).toFloat(),
            onValueChange = { newValue ->
                val rounded = newValue.toInt()
                textState = rounded.toString()
                onValueChange(rounded)
            },
            valueRange = valueRange
        )
    }
}

private fun openDreamSettings(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_DREAM_SETTINGS)
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            val intent = Intent("android.settings.DREAM_SETTINGS")
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "无法打开系统屏幕保护设置，请在系统【设置 -> 显示 -> 屏幕保护程序】中配置", Toast.LENGTH_LONG).show()
        }
    }
}
