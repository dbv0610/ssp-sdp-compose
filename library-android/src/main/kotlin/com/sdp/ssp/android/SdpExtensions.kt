package com.sdp.ssp.android

import android.content.Context
import androidx.compose.runtime.Stable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Layout / text scale for a given smallest width, following SDPConfig:
// Material 3 automatic Figma frame mapping by default, intuit buckets in legacy mode.

internal fun layoutDp(value: Double, smallestWidthDp: Int): Double =
    if (SDPConfig.isLegacyIntuit) value * SDPConfig.intuitScale(smallestWidthDp)
    else SDPConfig.roundDp(value * SDPConfig.scaleFactor(smallestWidthDp.toDouble()))

internal fun textSp(value: Double, smallestWidthDp: Int): Double =
    if (SDPConfig.isLegacyIntuit) value * SDPConfig.intuitScale(smallestWidthDp)
    else value * SDPConfig.textScaleFactor(smallestWidthDp.toDouble())

private fun Number.sdpValue(): Dp = layoutDp(toDouble(), SdpRuntime.smallestScreenWidthDp).dp
private fun Number.sspValue(): TextUnit = textSp(toDouble(), SdpRuntime.smallestScreenWidthDp).toFloat().sp
private fun Number.rsspValue(): TextUnit =
    (textSp(toDouble(), SdpRuntime.smallestScreenWidthDp) / SdpRuntime.fontScale).toFloat().sp

/**
 * **Scalable dp**: the value you read in the Figma frame, mapped automatically
 * to the current window (see [SDPConfig]): Compact frame 412 for phones,
 * Medium 700 for tablets/foldables, Expanded 1280×800 for large windows.
 *
 * | Window smallest width   | `16.Sdp` |
 * |-------------------------|----------|
 * | 360 (360×800)           | 15 dp    |
 * | 393 (393×873)           | 15.5 dp  |
 * | 412 (Figma Compact)     | 16 dp    |
 * | 480 (high-res phone)    | 18.5 dp  |
 * | 673 (foldable inner)    | 15.5 dp  |
 * | 700 (Figma Medium)      | 16 dp    |
 * | 800 (Figma Expanded)    | 16 dp    |
 *
 * Not composable, so it works anywhere (default parameter values, plain classes,
 * drawing code). It follows the current activity's window and, when read in a
 * composable, recomposes when the window is resized, folded/unfolded or moved
 * to another display. With two activities visible at once the last resumed one
 * wins; use `getSdp(activity)` there.
 */
@get:Stable
val Int.Sdp: Dp get() = sdpValue()

@get:Stable
val Float.Sdp: Dp get() = sdpValue()

@get:Stable
val Double.Sdp: Dp get() = sdpValue()

/**
 * **Scalable sp** that also respects the user's font-size (accessibility)
 * setting. Same automatic frame mapping as [Sdp], clamped to the text range of
 * [SDPConfig.setTextScaleRange] (default 0.9–1.3) so the M3 type scale stays intact.
 */
@get:Stable
val Int.Ssp: TextUnit get() = sspValue()

@get:Stable
val Float.Ssp: TextUnit get() = sspValue()

@get:Stable
val Double.Ssp: TextUnit get() = sspValue()

/**
 * Like [Ssp] but **ignores the user's font-size setting** (the font scale is
 * divided out), which Material 3 / WCAG do not allow for readable text.
 */
@Deprecated(
    "Ignores the user's font-size (accessibility) setting, which Material 3 / WCAG require text to respect. Use Ssp.",
    ReplaceWith("this.Ssp"),
)
@get:Stable
val Int.RSsp: TextUnit get() = rsspValue()

@Deprecated(
    "Ignores the user's font-size (accessibility) setting, which Material 3 / WCAG require text to respect. Use Ssp.",
    ReplaceWith("this.Ssp"),
)
@get:Stable
val Float.RSsp: TextUnit get() = rsspValue()

@Deprecated(
    "Ignores the user's font-size (accessibility) setting, which Material 3 / WCAG require text to respect. Use Ssp.",
    ReplaceWith("this.Ssp"),
)
@get:Stable
val Double.RSsp: TextUnit get() = rsspValue()

// ── Context-based versions (exact per window) ───────────────────────────────

/**
 * [Sdp] for the window of [context], in dp. Pass an **Activity** (or a
 * window/display context): exact even when several windows are visible.
 */
fun Number.getSdp(context: Context): Float =
    layoutDp(toDouble(), context.resources.configuration.smallestScreenWidthDp).toFloat()

/** [Ssp] for the window of [context], in sp (the user's font scale applies on top). */
fun Number.getSsp(context: Context): Float =
    textSp(toDouble(), context.resources.configuration.smallestScreenWidthDp).toFloat()
