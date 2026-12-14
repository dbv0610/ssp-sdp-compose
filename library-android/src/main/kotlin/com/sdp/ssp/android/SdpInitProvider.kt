package com.sdp.ssp.android

import android.app.Activity
import android.app.Application
import android.content.ComponentCallbacks2
import android.content.ContentProvider
import android.content.ContentValues
import android.content.res.Configuration
import android.content.res.Resources
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.core.content.OnConfigurationChangedProvider
import androidx.core.util.Consumer
import java.lang.ref.WeakReference

/**
 * Window metrics used by the non-composable `Sdp` / `RSsp` / `Ssp`.
 *
 * Multi-window aware: follows the **current activity's** configuration (its own
 * window in split screen, freeform / desktop windowing, foldable inner/outer
 * display, external display), not the Application's display-wide one.
 *
 * The values are Compose snapshot state: a composable that reads `16.Sdp`
 * recomposes when the window is resized, folded/unfolded or moved to another
 * display, even when the activity handles the configuration change itself.
 *
 * Still one value per process: if two activities of the app are visible at once,
 * the last resumed one wins (use `getSdp(activity)` there).
 */
internal object SdpRuntime {
    private val initial = Resources.getSystem().configuration
    private val smallestWidthState = mutableIntStateOf(initial.smallestScreenWidthDp)
    private val fontScaleState = mutableFloatStateOf(initial.fontScale)
    private val densityState = mutableFloatStateOf(initial.densityDpi / 160f)

    @Volatile
    private var activityRef: WeakReference<Activity>? = null

    private val configListener = Consumer<Configuration> { update(it) }

    val smallestScreenWidthDp: Int get() = smallestWidthState.intValue
    val fontScale: Float get() = fontScaleState.floatValue
    val density: Float get() = densityState.floatValue

    internal fun update(config: Configuration) {
        if (smallestWidthState.intValue != config.smallestScreenWidthDp) {
            smallestWidthState.intValue = config.smallestScreenWidthDp
        }
        val d = config.densityDpi / 160f
        if (config.densityDpi > 0 && densityState.floatValue != d) densityState.floatValue = d
        if (fontScaleState.floatValue != config.fontScale) {
            fontScaleState.floatValue = config.fontScale
        }
    }

    internal val hasActivity: Boolean get() = activityRef?.get() != null

    internal fun track(activity: Activity) {
        val current = activityRef?.get()
        if (current !== activity) {
            (current as? OnConfigurationChangedProvider)?.removeOnConfigurationChangedListener(configListener)
            (activity as? OnConfigurationChangedProvider)?.addOnConfigurationChangedListener(configListener)
            activityRef = WeakReference(activity)
        }
        update(activity.resources.configuration)
    }

    internal fun untrack(activity: Activity) {
        if (activityRef?.get() === activity) {
            (activity as? OnConfigurationChangedProvider)?.removeOnConfigurationChangedListener(configListener)
            activityRef = null
        }
    }
}

/**
 * Auto-initializes [SdpRuntime] and tracks the current activity so [Sdp], [RSsp]
 * and [Ssp] resolve against the current window. Registered in the library
 * manifest: no setup code required.
 */
class SdpInitProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        val ctx = context ?: return false
        val app = (ctx.applicationContext as? Application) ?: return false
        SdpRuntime.update(app.resources.configuration)
        app.registerComponentCallbacks(object : ComponentCallbacks2 {
            override fun onConfigurationChanged(newConfig: Configuration) {
                // Display-wide config: only meaningful before any activity exists.
                if (!SdpRuntime.hasActivity) SdpRuntime.update(newConfig)
            }
            @Deprecated("", ReplaceWith(""))
            @Suppress("OVERRIDE_DEPRECATION")
            override fun onLowMemory() {}
            override fun onTrimMemory(level: Int) {}
        })
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            // Created: dispatched inside super.onCreate(), i.e. before setContent {}.
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = SdpRuntime.track(activity)
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityResumed(activity: Activity) = SdpRuntime.track(activity)
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) = SdpRuntime.untrack(activity)
        })
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?,
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0
    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?,
    ): Int = 0
}
