package com.sdp.ssp.kmp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Global scaling settings for `sdp` / `ssp`.
 *
 * Sizes follow a three-segment curve over the screen's smallest side (`sw`):
 *
 * | Segment                        | Scaling                                        |
 * |--------------------------------|------------------------------------------------|
 * | `sw < base` (small phones)     | shrinks at [setSmallScreenRate] (default 0.0)  |
 * | `base ≤ sw ≤ breakpoint`       | linear with the screen                         |
 * | `sw > breakpoint` (tablets…)   | grows at [setLargeScreenRate] (default 0.3)    |
 *
 * By default, small screens below base ratio do not shrink (`shrinkRate = 0.0`),
 * preventing text from becoming unreadably small on low-end phones. Large screens
 * above breakpoint scale at a damped rate (`growRate = 0.3`), keeping UI elements
 * well-proportioned on tablets without over-expanding.
 */
object SDPConfig {
    private var baseRatio by mutableStateOf(360.0)
    private var breakpointDp by mutableStateOf(480.0)
    private var shrinkRate by mutableStateOf(0.0)
    private var growRate by mutableStateOf(0.3)

    /** Screen width in dp the design was made for (`sdp` / `ssp` only). Default 360. */
    fun setScalingRatio(ratio: Double) {
        if (ratio > 0) baseRatio = ratio
    }

    /** Smallest width in dp above which growth is damped. Default 480. */
    fun setLargeScreenBreakpoint(dp: Double) {
        if (dp > 0) breakpointDp = dp
    }

    /** How fast sizes shrink below the base width, `0.0..1.0`. Default 0.0 (no shrink). */
    fun setSmallScreenRate(rate: Double) {
        if (rate in 0.0..1.0) shrinkRate = rate
    }

    /** How fast sizes grow above the breakpoint, `0.0..1.0`. Default 0.3 (damped growth). */
    fun setLargeScreenRate(rate: Double) {
        if (rate in 0.0..1.0) growRate = rate
    }

    internal fun getScalingRatio(): Double = baseRatio

    /** Scale factor for a screen whose smallest side is [screenDp], relative to [baseDp]. */
    internal fun scaleFactor(screenDp: Double, baseDp: Double = baseRatio): Double {
        val breakpoint = maxOf(breakpointDp, baseDp)
        return when {
            screenDp < baseDp -> 1.0 - (1.0 - screenDp / baseDp) * shrinkRate
            screenDp <= breakpoint -> screenDp / baseDp
            else -> (breakpoint + (screenDp - breakpoint) * growRate) / baseDp
        }
    }
}
