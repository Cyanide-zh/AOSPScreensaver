package io.github.cyanide.aospscreensaver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.cyanide.aospscreensaver.ui.FullPreviewScreen
import io.github.cyanide.aospscreensaver.ui.SettingsScreen
import io.github.cyanide.aospscreensaver.ui.theme.AOSPScreensaverTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AOSPScreensaverTheme {
                var isFullPreviewShowing by remember { mutableStateOf(false) }

                if (isFullPreviewShowing) {
                    BackHandler {
                        isFullPreviewShowing = false
                    }
                }

                AnimatedContent(
                    targetState = isFullPreviewShowing,
                    modifier = Modifier.fillMaxSize(),
                    label = "previewTransition"
                ) { showingPreview ->
                    if (showingPreview) {
                        FullPreviewScreen(
                            onDismiss = { isFullPreviewShowing = false }
                        )
                    } else {
                        SettingsScreen(
                            onOpenFullPreview = { isFullPreviewShowing = true }
                        )
                    }
                }
            }
        }
    }
}
