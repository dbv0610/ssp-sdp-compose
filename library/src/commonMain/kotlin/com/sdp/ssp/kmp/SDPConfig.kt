package com.sdp.ssp.kmp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.roundToLong

/**
 * Global scaling settings, tuned for **Material 3** out of the box.
 * **Nothing has to be called**: just write `16.sdp`, `16.Sdp`, `14.ssp`.
 *
 * ## Automatic Figma frame mapping
 *
 * The M3 Design Kit has one frame per window size class. Each value you read in a
 * frame is mapped automatically to the device whose window falls in that class,
 * using the window's smallest side `sw` (stable across rotation):
 *
 * | Window `sw`  | M3 class   | Figma frame | Reference |
 * |--------------|------------|-------------|-----------|
 * | < 600        | Compact    | 412 × 917   | 412       |
 * | 600 – 839    | Medium     | 700 × 840   | 700       |
 * | ≥ 840        | Expanded   | 1280 × 800  | 800       |
 *
 * So `16.sdp` is exactly 16dp on the frame's own size, and close to it on the
 * other devices of the class:
 *
 * ```
 * sw < ref    scale = 1 − (1 − sw / ref) × smallScreenRate   (0.5)
 * ref ≤ sw    scale = sw / ref   up to 480 (phones only: tablets keep
 *             their frame 1:1), so a 480dp phone keeps the 412 frame's proportions
 * beyond      growth damped by largeScreenRate (0.1)
 * sdp = round(value × scale, 0.5dp)
 * ssp = value × clamp(scale, 0.9, 1.3) sp   (× the user's font size)
 * ```
 *
 * Compact examples: 360 → 0.94 · 384 → 0.97 · 393 → 0.98 · 412 → 1.00 · 480 → 1.17.
 *
 * Material 3 changes the *layout* between classes (navigation rail, panes), so
 * values are expected to come from the frame of the matching class. If your
 * design has only the phone frame, call `setScalingRatio(412.0)` to use a single
 * reference for every size.
 */
object SDPConfig {
    /** Smallest side (dp) of the M3 Design Kit "Android Compact" frame (412×917). */
    const val MATERIAL3_COMPACT_WIDTH: Double = 412.0

    /** Smallest side (dp) of the M3 Design Kit "Android Medium" frame (700×840). */
    const val MATERIAL3_MEDIUM_FRAME: Double = 700.0

    /** Smallest side (dp) of the M3 Design Kit "Android Expanded" frame (1280×800). */
    const val MATERIAL3_EXPANDED_FRAME: Double = 800.0

    /** M3 window size class boundary Compact → Medium (dp). */
    const val MATERIAL3_MEDIUM_WIDTH: Double = 600.0

    /** M3 window size class boundary Medium → Expanded (dp). */
    const val MATERIAL3_EXPANDED_WIDTH: Double = 840.0

    /** Largest phone smallest width (dp) that still grows proportionally from the Compact frame. */
    private const val COMPACT_PROPORTIONAL_END: Double = 480.0

    private var autoFrames by mutableStateOf(true)
    private var compactFrame by mutableStateOf(MATERIAL3_COMPACT_WIDTH)
    private var mediumFrame by mutableStateOf(MATERIAL3_MEDIUM_FRAME)
    private var expandedFrame by mutableStateOf(MATERIAL3_EXPANDED_FRAME)
    private var baseRatio by mutableStateOf(MATERIAL3_COMPACT_WIDTH)
    private var breakpointDp by mutableStateOf<Double?>(null) // null = end of the window class
    private var shrinkRate by mutableStateOf(0.5)
    private var growRate by mutableStateOf(0.1)
    private var minTextScale by mutableStateOf(0.9)
    private var maxTextScale by mutableStateOf(1.3)
    private var roundingStepDp by mutableStateOf(0.5)
    private var legacyIntuit by mutableStateOf(false)

    /** Restores the Material 3 defaults described on [SDPConfig]. */
    fun useMaterial3Defaults() {
        autoFrames = true
        compactFrame = MATERIAL3_COMPACT_WIDTH
        mediumFrame = MATERIAL3_MEDIUM_FRAME
        expandedFrame = MATERIAL3_EXPANDED_FRAME
        baseRatio = MATERIAL3_COMPACT_WIDTH
        breakpointDp = null
        shrinkRate = 0.5
        growRate = 0.1
        minTextScale = 0.9
        maxTextScale = 1.3
        roundingStepDp = 0.5
        legacyIntuit = false
    }

    /**
     * Fully proportional scaling from a single design width (`value × sw / width`
     * everywhere, text included, no rounding). Not recommended for Material 3:
     * a 14sp body text becomes ~20sp on a 600dp tablet.
     */
    fun useLinearScaling(designWidthDp: Double = MATERIAL3_COMPACT_WIDTH) {
        setScalingRatio(designWidthDp)
        breakpointDp = null
        shrinkRate = 1.0
        growRate = 1.0
        minTextScale = 0.0
        maxTextScale = Double.MAX_VALUE
        roundingStepDp = 0.0
    }

    /**
     * Uses one design width for every window size (turns automatic frame
     * mapping off). Use when the design only has a phone frame.
     */
    fun setScalingRatio(ratio: Double) {
        if (ratio > 0) {
            baseRatio = ratio
            autoFrames = false
        }
    }

    /** Turns automatic Compact / Medium / Expanded frame mapping on or off. */
    fun setAutoFrameMapping(enabled: Boolean) {
        autoFrames = enabled
    }

    /**
     * Smallest side (dp) of your Figma frames per M3 window size class.
     * Defaults: 412 (Compact 412×917), 700 (Medium 700×840), 800 (Expanded 1280×800).
     */
    fun setDesignFrames(
        compactDp: Double = MATERIAL3_COMPACT_WIDTH,
        mediumDp: Double = MATERIAL3_MEDIUM_FRAME,
        expandedDp: Double = MATERIAL3_EXPANDED_FRAME,
    ) {
        if (compactDp > 0 && mediumDp > 0 && expandedDp > 0) {
            compactFrame = compactDp
            mediumFrame = mediumDp
            expandedFrame = expandedDp
            autoFrames = true
        }
    }

    /**
     * Smallest width in dp above which growth is damped by [setLargeScreenRate];
     * below it sizes grow proportionally from the reference. Default: 480 for
     * phones (Compact); the reference itself for tablets and when
     * [setScalingRatio] is used.
     */
    fun setLargeScreenBreakpoint(dp: Double) {
        if (dp > 0) breakpointDp = dp
    }

    /** How fast sizes shrink below the reference width, `0.0..1.0`. Default 0.5. */
    fun setSmallScreenRate(rate: Double) {
        if (rate in 0.0..1.0) shrinkRate = rate
    }

    /** How fast sizes grow above the breakpoint, `0.0..1.0`. Default 0.1. */
    fun setLargeScreenRate(rate: Double) {
        if (rate in 0.0..1.0) growRate = rate
    }

    /** Clamps the text scale (`ssp`, `RSsp`, `Ssp`, typography) to `min..max`. Default `0.9..1.3`. */
    fun setTextScaleRange(min: Double, max: Double) {
        if (min in 0.0..max) {
            minTextScale = min
            maxTextScale = max
        }
    }

    /** Rounds every layout size to a multiple of [stepDp] (`0` = off). Default 0.5dp. */
    fun setRoundingStep(stepDp: Double) {
        if (stepDp >= 0) roundingStepDp = stepDp
    }

    /**
     * Makes the Android-only `Sdp` / `RSsp` / `Ssp` / `getSdp` / `getSsp` behave
     * exactly like intuit/sdp (`n × floor30(sw) / 300`) instead of Material 3.
     * Only for migrating screens that were tuned against intuit. Default false.
     */
    fun setLegacyIntuitScaling(enabled: Boolean) {
        legacyIntuit = enabled
    }

    internal val isLegacyIntuit: Boolean get() = legacyIntuit

    internal fun getScalingRatio(): Double = baseRatio

    /** Figma frame reference (dp) used for a window whose smallest side is [screenDp]. */
    internal fun referenceFor(screenDp: Double): Double = when {
        !autoFrames -> baseRatio
        screenDp < MATERIAL3_MEDIUM_WIDTH -> compactFrame
        screenDp < MATERIAL3_EXPANDED_WIDTH -> mediumFrame
        else -> expandedFrame
    }

    /** Layout scale for a window whose smallest side is [screenDp]. */
    internal fun scaleFactor(screenDp: Double, baseDp: Double = referenceFor(screenDp)): Double {
        val breakpoint = maxOf(breakpointDp ?: classEnd(screenDp, baseDp), baseDp)
        return when {
            screenDp < baseDp -> 1.0 - (1.0 - screenDp / baseDp) * shrinkRate
            screenDp <= breakpoint -> screenDp / baseDp
            else -> (breakpoint + (screenDp - breakpoint) * growRate) / baseDp
        }
    }

    /** Default breakpoint: phones grow proportionally up to 480dp; tablets stay close to their frame. */
    private fun classEnd(screenDp: Double, baseDp: Double): Double =
        if (autoFrames && screenDp < MATERIAL3_MEDIUM_WIDTH) COMPACT_PROPORTIONAL_END else baseDp

    /** Text scale: [scaleFactor] clamped to the configured text range. */
    internal fun textScaleFactor(screenDp: Double): Double =
        scaleFactor(screenDp).coerceIn(minTextScale, maxTextScale)

    /** Rounds a dp value to the configured step (no-op when the step is 0). */
    internal fun roundDp(value: Double): Double {
        val step = roundingStepDp
        if (step <= 0.0) return value
        return (value / step).roundToLong() * step
    }

    /** intuit/sdp scale: floor to 30dp buckets, clamp 300..1080, divide by 300. */
    internal fun intuitScale(smallestWidthDp: Int): Double {
        if (smallestWidthDp < 300) return 1.0
        return minOf(smallestWidthDp - smallestWidthDp % 30, 1080) / 300.0
    }
}
