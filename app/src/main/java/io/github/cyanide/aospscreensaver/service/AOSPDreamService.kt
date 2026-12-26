package io.github.cyanide.aospscreensaver.service

import android.service.dreams.DreamService
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import io.github.cyanide.aospscreensaver.data.PreferencesRepository
import io.github.cyanide.aospscreensaver.model.ScreensaverSettings
import io.github.cyanide.aospscreensaver.ui.AospScreensaverContent
import io.github.cyanide.aospscreensaver.ui.theme.AOSPScreensaverTheme

class AOSPDreamService : DreamService(), LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

    private lateinit var preferencesRepository: PreferencesRepository

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        preferencesRepository = PreferencesRepository(this)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        // Configure dream service window properties
        isFullscreen = true
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
        }

        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)

        val settings = preferencesRepository.loadSettings()
        applyBrightness(settings)

        val composeView = ComposeView(this).apply {
            setContent {
                AOSPScreensaverTheme {
                    AospScreensaverContent(settings = settings)
                }
            }
        }
        setContentView(composeView)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        val settings = preferencesRepository.loadSettings()
        applyBrightness(settings)
    }

    override fun onDreamingStopped() {
        super.onDreamingStopped()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }

    private fun applyBrightness(settings: ScreensaverSettings) {
        val reduce = settings.reduceBrightnessEnabled
        // If reduce brightness is enabled, set isScreenBright to false so Android System DreamManager enters Dim mode
        isScreenBright = !reduce

        window?.let { win ->
            val lp = win.attributes
            if (reduce) {
                val targetFloat = (settings.reducedBrightnessPercent.coerceIn(1, 100) / 100f)
                lp.screenBrightness = targetFloat
            } else {
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
            win.attributes = lp
        }
    }
}
