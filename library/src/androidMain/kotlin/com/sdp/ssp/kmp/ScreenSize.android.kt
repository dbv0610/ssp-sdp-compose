package com.sdp.ssp.kmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

@Composable
internal actual fun platformScreenWidth(): Float =
    LocalConfiguration.current.screenWidthDp.toFloat()

@Composable
internal actual fun platformScreenHeight(): Float =
    LocalConfiguration.current.screenHeightDp.toFloat()

/** Stable across rotation, unlike `min(screenWidthDp, screenHeightDp)` (which loses the system bars in landscape). */
@Composable
internal actual fun platformSmallestWidth(): Float =
    LocalConfiguration.current.smallestScreenWidthDp.toFloat()
