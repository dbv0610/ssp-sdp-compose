package com.sdp.ssp.kmp

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Layout size that scales with the screen's smallest width (see [SDPConfig]). */
val Int.sdp: Dp @Composable get() = scaledSdp()
val Float.sdp: Dp @Composable get() = scaledSdp()
val Double.sdp: Dp @Composable get() = scaledSdp()

/**
 * Text size that scales with the screen's smallest width, clamped to the text
 * range of [SDPConfig.setTextScaleRange]. Returned in `sp`, so the user's
 * font-size (accessibility) setting is still applied on top.
 */
val Int.ssp: TextUnit @Composable get() = scaledSsp()
val Float.ssp: TextUnit @Composable get() = scaledSsp()
val Double.ssp: TextUnit @Composable get() = scaledSsp()

@Composable
private fun <T : Number> T.scaledSdp(): Dp = SDPConfig.roundDp(toDouble() * screenScale()).dp

@Composable
private fun <T : Number> T.scaledSsp(): TextUnit = (toDouble() * textScale()).toFloat().sp

@Composable
private fun screenScale(): Double = SDPConfig.scaleFactor(platformSmallestWidth().toDouble())

@Composable
private fun textScale(): Double = SDPConfig.textScaleFactor(platformSmallestWidth().toDouble())

/**
 * Scales this style's `sp` font size, line height and letter spacing together
 * with the `ssp` text scale, so lines never get cramped (scaling only
 * `fontSize` would leave e.g. bodyLarge's 24sp line height too tight).
 */
@Composable
fun TextStyle.scaled(): TextStyle = scaledBy(textScale().toFloat())

/** True inside [SdpMaterialTheme] / [ScaledMaterialTypography]: guards against scaling twice. */
private val LocalTypographyScaled = staticCompositionLocalOf { false }

/**
 * Drop-in replacement for [MaterialTheme] whose [typography] is mapped
 * automatically with [Typography.scaled]: wrap your app once and every
 * `MaterialTheme.typography.*` style follows the screen like `ssp`.
 *
 * ```kotlin
 * setContent { SdpMaterialTheme(colorScheme = myColors) { App() } }
 * ```
 *
 * [typography] defaults to the unscaled M3 baseline `Typography()` (not the
 * enclosing theme's), so nesting never scales twice.
 */
@Composable
fun SdpMaterialTheme(
    colorScheme: ColorScheme = MaterialTheme.colorScheme,
    shapes: Shapes = MaterialTheme.shapes,
    typography: Typography = Typography(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = shapes,
        typography = typography.scaled(),
    ) {
        CompositionLocalProvider(LocalTypographyScaled provides true, content = content)
    }
}

/**
 * For apps that already have their own theme: maps the typography of the
 * enclosing [MaterialTheme] (whatever fonts and sizes it defines) and keeps its
 * colors and shapes untouched.
 *
 * ```kotlin
 * AppTheme {
 *     ScaledMaterialTypography { App() }
 * }
 * ```
 *
 * Safe to nest or to use inside [SdpMaterialTheme]: the typography is never
 * scaled twice.
 */
@Composable
fun ScaledMaterialTypography(content: @Composable () -> Unit) {
    if (LocalTypographyScaled.current) {
        content()
        return
    }
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        shapes = MaterialTheme.shapes,
        typography = MaterialTheme.typography.scaled(),
    ) {
        CompositionLocalProvider(LocalTypographyScaled provides true, content = content)
    }
}

/**
 * The whole Material 3 type scale scaled with [TextStyle.scaled]:
 *
 * ```kotlin
 * MaterialTheme(typography = Typography().scaled()) { … }
 * ```
 */
@Composable
fun Typography.scaled(): Typography {
    val s = textScale().toFloat()
    if (s == 1f) return this
    return copy(
        displayLarge = displayLarge.scaledBy(s),
        displayMedium = displayMedium.scaledBy(s),
        displaySmall = displaySmall.scaledBy(s),
        headlineLarge = headlineLarge.scaledBy(s),
        headlineMedium = headlineMedium.scaledBy(s),
        headlineSmall = headlineSmall.scaledBy(s),
        titleLarge = titleLarge.scaledBy(s),
        titleMedium = titleMedium.scaledBy(s),
        titleSmall = titleSmall.scaledBy(s),
        bodyLarge = bodyLarge.scaledBy(s),
        bodyMedium = bodyMedium.scaledBy(s),
        bodySmall = bodySmall.scaledBy(s),
        labelLarge = labelLarge.scaledBy(s),
        labelMedium = labelMedium.scaledBy(s),
        labelSmall = labelSmall.scaledBy(s),
    )
}

private fun TextStyle.scaledBy(s: Float): TextStyle {
    if (s == 1f) return this
    fun TextUnit.scale(): TextUnit = if (isSp) (value * s).sp else this
    return copy(
        fontSize = fontSize.scale(),
        lineHeight = lineHeight.scale(),
        letterSpacing = letterSpacing.scale(),
    )
}

/**
 * Smallest side of the screen (Android: `Configuration.smallestScreenWidthDp`,
 * stable across rotation) or of the window (other platforms), in dp.
 */
@Composable
internal expect fun platformSmallestWidth(): Float

/** Width of the screen (Android) or window (other platforms) in dp. */
@Composable
internal expect fun platformScreenWidth(): Float

/** Height of the screen (Android) or window (other platforms) in dp. */
@Composable
internal expect fun platformScreenHeight(): Float
