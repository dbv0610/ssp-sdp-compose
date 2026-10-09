package com.sdp.ssp.kmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

@Composable
internal actual fun platformScreenWidth(): Float =
    LocalConfiguration.current.screenWidthDp.toFloat()

@Composable
internal actual fun platformScreenHeight(): Float =
    LocalConfiguration.current.screenHeightDp.toFloat()
