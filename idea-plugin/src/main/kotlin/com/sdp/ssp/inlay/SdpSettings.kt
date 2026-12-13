package com.sdp.ssp.inlay

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service

/**
 * The device width (in dp) the hints are computed for, plus a mirror of the
 * library's `SDPConfig` curve. Defaults match `SDPConfig`'s Material 3 defaults
 * and the M3 Design Kit "Android Compact" frame (412×917).
 */
@Service(Service.Level.APP)
@State(name = "SdpSspValueHints", storages = [Storage("sdpSspValueHints.xml")])
class SdpSettings : PersistentStateComponent<SdpSettings.State> {

    class State {
        var deviceWidthDp: Int = 412
        /** Automatic M3 frame mapping (Compact / Medium / Expanded). */
        var autoFrames: Boolean = true
        var compactFrameDp: Double = 412.0
        var mediumFrameDp: Double = 700.0
        var expandedFrameDp: Double = 800.0
        /** Single design width, used when [autoFrames] is off. */
        var designWidthDp: Double = 412.0
        /** Sdp / RSsp / Ssp behave like intuit/sdp (SDPConfig.setLegacyIntuitScaling). */
        var legacyIntuit: Boolean = false
        /** 0 = 480 for phones (Compact), the frame itself for tablets, or the design width when autoFrames is off. */
        var breakpointDp: Double = 0.0
        var smallScreenRate: Double = 0.5
        var largeScreenRate: Double = 0.1
        var minTextScale: Double = 0.9
        var maxTextScale: Double = 1.3
        var roundingStepDp: Double = 0.5
    }

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    var deviceWidthDp: Int
        get() = state.deviceWidthDp
        set(value) {
            if (value > 0) state.deviceWidthDp = value
        }

    /** Mirrors `SDPConfig.referenceFor`. */
    fun referenceFor(screenDp: Double): Double = when {
        !state.autoFrames -> state.designWidthDp
        screenDp < 600 -> state.compactFrameDp
        screenDp < 840 -> state.mediumFrameDp
        else -> state.expandedFrameDp
    }

    /** Mirrors `SDPConfig.scaleFactor`. */
    fun scaleFactor(screenDp: Double): Double {
        val base = referenceFor(screenDp)
        val classEnd = when {
            !state.autoFrames -> base
            screenDp < 600 -> 480.0
            else -> base
        }
        val breakpoint = maxOf(if (state.breakpointDp > 0) state.breakpointDp else classEnd, base)
        return when {
            screenDp < base -> 1.0 - (1.0 - screenDp / base) * state.smallScreenRate
            screenDp <= breakpoint -> screenDp / base
            else -> (breakpoint + (screenDp - breakpoint) * state.largeScreenRate) / base
        }
    }

    /** Mirrors `SDPConfig.textScaleFactor`. */
    fun textScaleFactor(screenDp: Double): Double =
        scaleFactor(screenDp).coerceIn(state.minTextScale, state.maxTextScale)

    /** Mirrors `SDPConfig.roundDp`. */
    fun roundDp(value: Double): Double {
        val step = state.roundingStepDp
        if (step <= 0.0) return value
        return Math.round(value / step) * step
    }

    /** Mirrors `SDPConfig.intuitScale`. */
    fun intuitScale(width: Int): Double {
        if (width < 300) return 1.0
        return minOf(1080, width / 30 * 30) / 300.0
    }

    companion object {
        fun getInstance(): SdpSettings = service()
    }
}
