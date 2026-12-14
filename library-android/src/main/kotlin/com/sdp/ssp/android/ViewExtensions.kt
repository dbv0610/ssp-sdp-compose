package com.sdp.ssp.android

import android.util.TypedValue
import android.widget.TextView

// Same scaling as `12.Sdp` / `14.Ssp`, but returning plain pixels for the classic
// View system (margins, LayoutParams, paddings, TextView sizes). Not composable.

/** `12.sdp` → scalable dp as **pixels** (rounded), for LayoutParams, padding, margins. */
@get:JvmName("sdpPx")
val Number.sdp: Int get() = sdpPxF.let { Math.round(it) }

/** `12.sdpF` → scalable dp as **pixels** (Float), for drawing code, corner radius. */
@get:JvmName("sdpPxF")
val Number.sdpF: Float get() = sdpPxF

/**
 * `14.ssp` → scalable sp as **pixels**, the user's font size applied. Use with
 * `TypedValue.COMPLEX_UNIT_PX`, or call [TextView.setSspSize].
 */
@get:JvmName("sspPx")
val Number.ssp: Float get() = sspValueDp() * SdpRuntime.density * SdpRuntime.fontScale

/** `textView.setSspSize(14)`: text size scaled like `14.Ssp`. */
fun TextView.setSspSize(value: Number) {
    setTextSize(TypedValue.COMPLEX_UNIT_PX, value.ssp)
}

private val Number.sdpPxF: Float
    get() = (layoutDp(toDouble(), SdpRuntime.smallestScreenWidthDp) * SdpRuntime.density).toFloat()

private fun Number.sspValueDp(): Float = textSp(toDouble(), SdpRuntime.smallestScreenWidthDp).toFloat()
