package io.github.cyanide.aospscreensaver

import android.app.KeyguardManager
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

class ScreensaverActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep screen on and allow showing when locked
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setShowWhenLocked(true)
        setTurnScreenOn(true)

        enableEdgeToEdge()

        // Hide system bars for immersive screensaver mode
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        val repository = PreferencesRepository(this)
        val settings = repository.loadSettings()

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

    private fun handleExitScreensaver() {
        val km = getSystemService(KEYGUARD_SERVICE) as? KeyguardManager
        if (km != null && km.isKeyguardLocked) {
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
    }
}
