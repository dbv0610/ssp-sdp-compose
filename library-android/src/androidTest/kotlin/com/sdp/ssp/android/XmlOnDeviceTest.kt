package com.sdp.ssp.android

import android.content.Context
import android.content.res.Configuration
import android.util.TypedValue
import androidx.test.platform.app.InstrumentationRegistry
import kotlin.math.abs
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * On a real device / emulator: the resources the system actually resolves for a given
 * smallest width (AAPT qualifiers `values-sw<N>dp`) must equal what Sdp / Ssp compute.
 */
class XmlOnDeviceTest {
    private val ctx: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @AfterTest
    fun reset() = SDPConfig.useMaterial3Defaults()

    private fun contextFor(sw: Int): Context {
        val cfg = Configuration(ctx.resources.configuration).apply {
            smallestScreenWidthDp = sw
            screenWidthDp = sw
            screenHeightDp = sw * 2
        }
        return ctx.createConfigurationContext(cfg)
    }

    /** Raw value in dp / sp as written in the XML that the system picked for this context. */
    private fun raw(c: Context, name: String): Float {
        val id = c.resources.getIdentifier(name, "dimen", ctx.packageName)
        assertTrue(id != 0, "missing @dimen/$name")
        val tv = TypedValue()
        c.resources.getValue(id, tv, true)
        return TypedValue.complexToFloat(tv.data)
    }

    @Test
    fun resolvedXmlMatchesSdpForEveryWidth() {
        var worst = 0.0
        var checked = 0
        for (sw in 320..1700) {
            val c = contextFor(sw)
            for (n in listOf(1, 2, 4, 8, 12, 16, 20, 24, 32, 48, 64, 100, 200, 360, 600)) {
                val exact = n.toDouble().getSdp(c)
                val xml = raw(c, "_${n}sdp")
                val err = abs(xml - exact)
                worst = maxOf(worst, err / maxOf(exact.toDouble(), 1.0))
                assertTrue(err <= 0.5 + 0.03 * exact, "_${n}sdp at sw$sw: xml=$xml Sdp=$exact")
                if (n <= 60) assertEquals(-xml, raw(c, "_minus${n}sdp"), 1e-4f)
                checked++
            }
            for (n in listOf(8, 10, 12, 14, 16, 20, 24, 32, 48, 100)) {
                val exact = n.toDouble().getSsp(c)
                val xml = raw(c, "_${n}ssp")
                assertTrue(abs(xml - exact) <= 0.02 * exact + 0.01, "_${n}ssp at sw$sw: xml=$xml Ssp=$exact")
                checked++
            }
        }
        println("on-device: $checked values checked, worst relative sdp error ${"%.2f".format(worst * 100)}%")
    }

    @Test
    fun thisDeviceXmlEqualsRuntimeValue() {
        val sw = ctx.resources.configuration.smallestScreenWidthDp
        println("on-device: real smallestScreenWidthDp = $sw, density = ${ctx.resources.displayMetrics.density}")
        for (n in listOf(4, 8, 12, 16, 24, 48, 100)) {
            val exact = n.toDouble().getSdp(ctx)
            assertTrue(abs(raw(ctx, "_${n}sdp") - exact) <= 0.5 + 0.03 * exact, "_${n}sdp on this device sw$sw")
            // the dimension in pixels, as a view would receive it
            val px = ctx.resources.getDimension(ctx.resources.getIdentifier("_${n}sdp", "dimen", ctx.packageName))
            assertEquals(raw(ctx, "_${n}sdp") * ctx.resources.displayMetrics.density, px, 0.01f)
        }
    }
}
