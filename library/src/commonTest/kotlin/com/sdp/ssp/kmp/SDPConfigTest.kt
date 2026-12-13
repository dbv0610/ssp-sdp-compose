package com.sdp.ssp.kmp

import kotlin.math.abs
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SDPConfigTest {
    @AfterTest
    fun reset() = SDPConfig.useMaterial3Defaults()

    private fun sdp(value: Double, sw: Double) = SDPConfig.roundDp(value * SDPConfig.scaleFactor(sw))
    private fun ssp(value: Double, sw: Double) = value * SDPConfig.textScaleFactor(sw)
    private fun near(expected: Double, actual: Double, eps: Double = 0.01) =
        assertTrue(abs(expected - actual) < eps, "expected $expected but was $actual")

    @Test
    fun figmaFramesMapOneToOne() {
        assertEquals(16.0, sdp(16.0, 412.0)) // Compact 412×917
        assertEquals(16.0, sdp(16.0, 700.0)) // Medium 700×840
        assertEquals(16.0, sdp(16.0, 800.0)) // Expanded 1280×800 (smallest side)
        assertEquals(16.0, sdp(16.0, 840.0))
    }

    @Test
    fun framesPerWindowClass() {
        assertEquals(412.0, SDPConfig.referenceFor(360.0))
        assertEquals(412.0, SDPConfig.referenceFor(599.0))
        assertEquals(700.0, SDPConfig.referenceFor(600.0))
        assertEquals(700.0, SDPConfig.referenceFor(839.0))
        assertEquals(800.0, SDPConfig.referenceFor(840.0))
    }

    @Test
    fun commonAndroidPhones() {
        assertEquals(15.0, sdp(16.0, 360.0))  // 360×800, 360×780
        assertEquals(15.5, sdp(16.0, 384.0))  // 384×832
        assertEquals(15.5, sdp(16.0, 393.0))  // 393×873
        assertEquals(48.0, sdp(48.0, 412.0))  // 412×915
        assertEquals(45.0, sdp(48.0, 360.0))
    }

    @Test
    fun foldablesAndTablets() {
        assertEquals(15.0, sdp(16.0, 600.0))  // 7" tablet / split screen
        assertEquals(15.5, sdp(16.0, 673.0))  // foldable inner display
        assertEquals(16.0, sdp(16.0, 800.0))  // 10" tablet
    }

    @Test
    fun textIsClamped() {
        near(14.0, ssp(14.0, 412.0))
        near(12.6, ssp(14.0, 300.0)) // 0.9 floor
        SDPConfig.useLinearScaling(412.0)
        SDPConfig.setTextScaleRange(0.9, 1.1)
        near(15.4, ssp(14.0, 800.0)) // 1.1 ceiling
    }

    @Test
    fun largerWindowsKeepFrameProportions() {
        assertEquals(18.5, sdp(16.0, 480.0))  // high-res / "small display size" phone
        near(16.31, ssp(14.0, 480.0))         // text grows with the screen, not stuck at 14
        near(1.194, SDPConfig.scaleFactor(599.0)) // damped above 480: small jump at 600
        SDPConfig.setTextScaleRange(0.9, 1.1)
        near(1.1, SDPConfig.textScaleFactor(560.0)) // text ceiling
        assertEquals(16.0, sdp(16.0, 800.0))  // 10" tablet keeps the Expanded frame 1:1
        assertEquals(16.0, sdp(16.0, 840.0))  // Expanded frame stays 1:1
        near(1.05, SDPConfig.scaleFactor(1200.0)) // damped beyond the Expanded frame
    }

        @Test
    fun singleReferenceWhenScalingRatioSet() {
        SDPConfig.setScalingRatio(412.0)
        assertEquals(412.0, SDPConfig.referenceFor(700.0))
    }

    @Test
    fun legacyIntuitBuckets() {
        near(1.2, SDPConfig.intuitScale(360))
        near(1.3, SDPConfig.intuitScale(412))
        near(2.0, SDPConfig.intuitScale(600))
        near(1.0, SDPConfig.intuitScale(250))
    }
}
