package io.github.cyanide.aospscreensaver.ui

import android.app.Activity
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.view.WindowManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.cyanide.aospscreensaver.data.PreferencesRepository

/**
 * 全屏屏保预览组件（供 MainActivity 使用）
 * 包含完整 Keyguard 锁屏超时保护：即使通过 am start -n .../MainActivity 打开预览，
 * 当经历过系统锁定超时后点击屏幕，也会正确请求系统拉起锁屏界面，而不是透传返回上一个应用。
 */
@Composable
fun FullPreviewScreen(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { PreferencesRepository(context) }
    val settings = remember { repository.loadSettings() }
    val activity = context as? Activity

    // 记录预览期间是否触发过系统熄屏/锁屏超时
    var isScreenOffOccurred by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_SCREEN_OFF -> {
                        // 系统熄屏/达到屏幕锁定超时，标记记录
                        isScreenOffOccurred = true
                    }
                    Intent.ACTION_USER_PRESENT -> {
                        // 用户解锁后直接关闭预览
                        onDismiss()
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        context.registerReceiver(receiver, filter)

        // 配置 Preview 沉浸式与锁屏上方显示 Flag
        activity?.let { act ->
            act.setShowWhenLocked(true)
            act.setTurnScreenOn(true)
            act.window?.addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
            )
        }

        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
        }
    }

    DisposableEffect(settings.reduceBrightnessEnabled, settings.reducedBrightnessPercent) {
        val window = activity?.window
        val originalBrightness = window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        if (settings.reduceBrightnessEnabled && window != null) {
            window.attributes = window.attributes.apply {
                screenBrightness = (settings.reducedBrightnessPercent.coerceIn(1, 100) / 100f)
            }
        }
        onDispose {
            window?.attributes = window.attributes.apply {
                screenBrightness = originalBrightness
            }
        }
    }

    /**
     * 退出预览逻辑处理
     * 参考谷歌时钟 ScreensaverActivity 逻辑：判断系统 Keyguard 状态
     */
    val handleExitPreview: () -> Unit = {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (isScreenOffOccurred || (km != null && km.isKeyguardLocked)) {
            if (km != null && activity != null && km.isKeyguardLocked) {
                // 如果经历过屏幕超时或 Keyguard 已锁定，主动请求系统拉起 PIN/图案/指纹锁屏界面
                km.requestDismissKeyguard(activity, object : KeyguardManager.KeyguardDismissCallback() {
                    override fun onDismissSucceeded() {
                        super.onDismissSucceeded()
                        onDismiss()
                    }

                    override fun onDismissCancelled() {
                        super.onDismissCancelled()
                        onDismiss()
                    }

                    override fun onDismissError() {
                        super.onDismissError()
                        onDismiss()
                    }
                })
            } else {
                onDismiss()
            }
        } else {
            onDismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { handleExitPreview() }
    ) {
        AospScreensaverContent(settings = settings)

        // Exit preview hint
        Surface(
            color = Color.Black.copy(alpha = 0.6f),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "点击任意位置退出预览",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}
