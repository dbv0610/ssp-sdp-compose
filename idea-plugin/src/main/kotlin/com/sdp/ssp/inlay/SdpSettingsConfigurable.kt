package com.sdp.ssp.inlay

import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBTextField
import java.awt.BorderLayout
import java.awt.GridLayout
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel

class SdpSettingsConfigurable : Configurable {

    private class Field(val label: String, val get: (SdpSettings.State) -> String, val set: (SdpSettings.State, String) -> Boolean) {
        val input = JBTextField(8)
    }

    private val fields = listOf(
        Field("Device smallest width (dp) for computed values:", { it.deviceWidthDp.toString() }) { s, v ->
            v.toIntOrNull()?.takeIf { it > 0 }?.let { s.deviceWidthDp = it; true } ?: false
        },
        Field("Automatic M3 frame mapping (true/false):", { it.autoFrames.toString() }) { s, v ->
            v.toBooleanStrictOrNull()?.let { s.autoFrames = it; true } ?: false
        },
        Field("Compact frame smallest side dp:", { it.compactFrameDp.toString() }) { s, v ->
            v.toDoubleOrNull()?.takeIf { it > 0 }?.let { s.compactFrameDp = it; true } ?: false
        },
        Field("Medium frame smallest side dp:", { it.mediumFrameDp.toString() }) { s, v ->
            v.toDoubleOrNull()?.takeIf { it > 0 }?.let { s.mediumFrameDp = it; true } ?: false
        },
        Field("Expanded frame smallest side dp:", { it.expandedFrameDp.toString() }) { s, v ->
            v.toDoubleOrNull()?.takeIf { it > 0 }?.let { s.expandedFrameDp = it; true } ?: false
        },
        Field("Legacy intuit Sdp/Ssp/RSsp (true/false):", { it.legacyIntuit.toString() }) { s, v ->
            v.toBooleanStrictOrNull()?.let { s.legacyIntuit = it; true } ?: false
        },
        Field("Single design width when mapping is off (SDPConfig.setScalingRatio):", { it.designWidthDp.toString() }) { s, v ->
            v.toDoubleOrNull()?.takeIf { it > 0 }?.let { s.designWidthDp = it; true } ?: false
        },
        Field("Large-screen breakpoint dp (0 = design width):", { it.breakpointDp.toString() }) { s, v ->
            v.toDoubleOrNull()?.takeIf { it >= 0 }?.let { s.breakpointDp = it; true } ?: false
        },
        Field("Small-screen rate (0..1):", { it.smallScreenRate.toString() }) { s, v ->
            v.toDoubleOrNull()?.takeIf { it in 0.0..1.0 }?.let { s.smallScreenRate = it; true } ?: false
        },
        Field("Large-screen rate (0..1):", { it.largeScreenRate.toString() }) { s, v ->
            v.toDoubleOrNull()?.takeIf { it in 0.0..1.0 }?.let { s.largeScreenRate = it; true } ?: false
        },
        Field("Min text scale:", { it.minTextScale.toString() }) { s, v ->
            v.toDoubleOrNull()?.takeIf { it >= 0 }?.let { s.minTextScale = it; true } ?: false
        },
        Field("Max text scale:", { it.maxTextScale.toString() }) { s, v ->
            v.toDoubleOrNull()?.takeIf { it >= 0 }?.let { s.maxTextScale = it; true } ?: false
        },
        Field("Rounding step dp (0 = off):", { it.roundingStepDp.toString() }) { s, v ->
            v.toDoubleOrNull()?.takeIf { it >= 0 }?.let { s.roundingStepDp = it; true } ?: false
        },
    )

    override fun getDisplayName(): String = "SDP/SSP Hints"

    override fun createComponent(): JComponent {
        reset()
        val grid = JPanel(GridLayout(fields.size, 2, 8, 4))
        fields.forEach {
            grid.add(JLabel(it.label))
            grid.add(it.input)
        }
        return JPanel(BorderLayout()).apply { add(grid, BorderLayout.NORTH) }
    }

    private val current get() = SdpSettings.getInstance().state

    override fun isModified(): Boolean = fields.any { it.input.text.trim() != it.get(current) }

    override fun apply() {
        val state = current
        fields.forEach { it.set(state, it.input.text.trim()) }
        if (state.minTextScale > state.maxTextScale) state.maxTextScale = state.minTextScale
    }

    override fun reset() {
        val state = current
        fields.forEach { it.input.text = it.get(state) }
    }
}
