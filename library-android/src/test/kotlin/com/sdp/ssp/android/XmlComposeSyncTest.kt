package com.sdp.ssp.android

import java.io.File
import kotlin.math.abs
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Keeps the bundled XML dimens (`@dimen/_16sdp`, `_14ssp`) in sync with the Compose / View
 * scaling of [SDPConfig]. Fails when SDPConfig changes without re-running
 * `python3 scripts/generate_xml_dimens.py`.
 */
class XmlComposeSyncTest {
    private val res = File("src/main/res")
    private val entry = Regex("""name="([^"]+)">(-?[\d.]+)""")

    @AfterTest
    fun reset() = SDPConfig.useMaterial3Defaults()

    private fun load(folder: String): Map<String, Double> =
        File(res, folder).listFiles { f -> f.extension == "xml" }!!
            .flatMap { f -> entry.findAll(f.readText()).map { it.groupValues[1] to it.groupValues[2].toDouble() }.toList() }
            .toMap()

    private val buckets: List<Int> = res.listFiles()!!
        .mapNotNull { Regex("""values-sw(\d+)dp""").matchEntire(it.name)?.groupValues?.get(1)?.toInt() }
        .sorted()
    private val tables: Map<Int, Map<String, Double>> =
        buckets.associateWith { load("values-sw${it}dp") } + (0 to load("values"))

    private fun bucketFor(sw: Int) = buckets.lastOrNull { it <= sw } ?: 0

    /** Width each bucket is generated for: the middle of its range (see the script). */
    private fun representative(b: Int): Int {
        val i = buckets.indexOf(b)
        return if (i + 1 < buckets.size) (b + buckets[i + 1] - 1) / 2 else b
    }

    private fun sdp(n: Int, sw: Double) = SDPConfig.roundDp(n * SDPConfig.scaleFactor(sw))
    private fun ssp(n: Int, sw: Double) = n * SDPConfig.textScaleFactor(sw)

    @Test
    fun everyBucketMatchesSdpConfigAtItsRepresentativeWidth() {
        for (b in buckets) {
            val sw = representative(b).toDouble()
            val t = tables.getValue(b)
            for (n in 1..600) assertEquals(sdp(n, sw), t.getValue("_${n}sdp"), 1e-9, "_${n}sdp sw$b")
            for (n in 1..60) assertEquals(-sdp(n, sw), t.getValue("_minus${n}sdp"), 1e-9, "_minus${n}sdp sw$b")
            for (n in 1..100) assertEquals(ssp(n, sw), t.getValue("_${n}ssp"), 0.0051, "_${n}ssp sw$b")
        }
    }

    @Test
    fun fallbackValuesMatchTheLowestRealWidth() {
        val t = tables.getValue(0)
        for (n in 1..600) assertEquals(sdp(n, 320.0), t.getValue("_${n}sdp"), 1e-9)
    }

    /** Every real window width (CDD: sw >= 320) stays close to Compose despite the bucketing. */
    @Test
    fun everyWidthStaysCloseToCompose() {
        var worst = 0.0
        for (sw in 320..1700) {
            val t = tables.getValue(bucketFor(sw))
            for (n in 1..600) {
                val exact = sdp(n, sw.toDouble())
                val err = abs(t.getValue("_${n}sdp") - exact)
                worst = maxOf(worst, err / maxOf(exact, 1.0))
                // one 0.5dp rounding step + at most 3% of the value
                assertTrue(err <= 0.5 + 0.03 * exact, "_${n}sdp at sw$sw: xml=${t["_${n}sdp"]} compose=$exact")
            }
            for (n in 1..100) {
                val exact = ssp(n, sw.toDouble())
                val err = abs(t.getValue("_${n}ssp") - exact)
                assertTrue(err <= 0.02 * exact + 0.01, "_${n}ssp at sw$sw: xml=${t["_${n}ssp"]} compose=$exact")
            }
        }
        println("worst relative sdp error: ${"%.2f".format(worst * 100)}%")
    }

    @Test
    fun commonDevicesGetTheComposeValue() {
        // sw -> 16.Sdp, from SDPConfigTest / README
        val expected = mapOf(360 to 15.0, 384 to 15.5, 393 to 15.5, 411 to 16.0, 412 to 16.0, 480 to 18.5,
            600 to 15.0, 673 to 15.5, 700 to 16.0, 800 to 16.0, 840 to 16.0)
        for ((sw, dp) in expected) assertEquals(dp, tables.getValue(bucketFor(sw)).getValue("_16sdp"), "16.sdp at sw$sw")
    }

    @Test
    fun layoutDpHelperUsedByCodeAndViewsEqualsXml() {
        for (sw in listOf(360, 393, 412, 480, 600, 700, 840)) {
            assertEquals(sdp(16, sw.toDouble()), layoutDp(16.0, sw), 1e-9)
        }
    }
}
