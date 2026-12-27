package io.github.cyanide.aospscreensaver

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.github.cyanide.aospscreensaver.data.PreferencesRepository
import io.github.cyanide.aospscreensaver.ui.AospScreensaverContent
import io.github.cyanide.aospscreensaver.ui.theme.AOSPScreensaverTheme

/**
 * 原生 AOSP / 谷歌 Clock 屏保 Activity (支持 DESK_DOCK 及 am start 调起)
 * 参考 com.best.deskclock.screensaver.ScreensaverActivity 架构实现。
 */
class ScreensaverActivity : ComponentActivity() {

    private var isScreenOffOccurred = false

    /**
     * 广播接收器：监听系统屏幕超时/熄屏 (ACTION_SCREEN_OFF) 与用户解锁 (ACTION_USER_PRESENT)
     */
    private val mIntentReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    // 记录屏保运行期间曾发生过系统熄屏/锁屏超时
                    isScreenOffOccurred = true
                }
                Intent.ACTION_USER_PRESENT -> {
                    // 当用户解锁设备后，直接退出屏保 Activity
                    finish()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. 保持屏幕常亮、允许在锁屏上方显示并亮屏
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
        )
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        enableEdgeToEdge()

        // 2. 隐藏系统状态栏与导航栏，实现沉浸式屏保
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        val repository = PreferencesRepository(this)
        val settings = repository.loadSettings()

        // 3. 应用屏幕降低亮度选项
        if (settings.reduceBrightnessEnabled) {
            window.attributes = window.attributes.apply {
                screenBrightness = (settings.reducedBrightnessPercent.coerceIn(1, 100) / 100f)
            }
        }

        setContent {
            AOSPScreensaverTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            handleExitScreensaver()
                        }
                ) {
                    AospScreensaverContent(settings = settings)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // 动态注册 ACTION_SCREEN_OFF 和 ACTION_USER_PRESENT 广播
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(mIntentReceiver, filter)
    }

    override fun onStop() {
        super.onStop()
        try {
            unregisterReceiver(mIntentReceiver)
        } catch (_: Exception) {
        }
    }

    /**
     * 响应用户点击或触碰退出屏保
     * 参照谷歌时钟逻辑：若曾发生系统锁定超时或 Keyguard 已锁定，退出时主动请求系统拉起锁屏界面
     */
    private fun handleExitScreensaver() {
        val km = getSystemService(KEYGUARD_SERVICE) as? KeyguardManager
        if (isScreenOffOccurred || (km != null && km.isKeyguardLocked)) {
            if (km != null && km.isKeyguardLocked) {
                // 主动调用 requestDismissKeyguard 拉起系统 PIN/图案/指纹锁屏界面，防止直接透传返回前一个应用
                km.requestDismissKeyguard(this, object : KeyguardManager.KeyguardDismissCallback() {
                    override fun onDismissSucceeded() {
                        super.onDismissSucceeded()
                        finish()
                    }

                    override fun onDismissCancelled() {
                        super.onDismissCancelled()
                        finish()
                    }

                    override fun onDismissError() {
                        super.onDismissError()
                        finish()
                    }
                })
            } else {
                finish()
            }
        } else {
            finish()
        }
    }
}
