package com.ssp.kmp.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import com.sdp.ssp.kmp.RSsp
import com.sdp.ssp.kmp.SdpMaterialTheme
import com.sdp.ssp.kmp.Sdp
import com.sdp.ssp.kmp.sdp
import com.sdp.ssp.kmp.ssp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // No setup: sizes map to the M3 Figma frames automatically.
            // SdpMaterialTheme = MaterialTheme with the type scale mapped too.
            SdpMaterialTheme {
                SampleScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SampleScreen() {
    val config = LocalConfiguration.current
    Scaffold(
        topBar = { TopAppBar(title = { Text("SDP / SSP · Material 3") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.sdp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.sdp)
        ) {
            Spacer(modifier = Modifier.height(8.sdp))

            // Resize the window (split screen / freeform / fold) to see this update.
            Text(
                "Window ${config.screenWidthDp}×${config.screenHeightDp}dp · sw ${config.smallestScreenWidthDp}dp",
                style = MaterialTheme.typography.labelLarge,
            )

            SectionLabel("Sdp (non-composable)  vs  sdp (composable) — same M3 mapping")
            listOf(40, 80, 120).forEach { value ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.sdp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(value.Sdp, 28.Sdp)
                            .background(Color(0xFF1565C0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${value}.Sdp", color = Color.White, fontSize = 9.RSsp)
                    }
                    Box(
                        modifier = Modifier
                            .size(value.sdp, 28.sdp)
                            .background(Color(0xFF2E7D32)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${value}.sdp", color = Color.White, fontSize = 9.ssp)
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.sdp))

            SectionLabel("RSsp (non-composable)  vs  ssp (composable)")
            listOf(12, 16, 24, 32).forEach { value ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.sdp)
                ) {
                    Text(text = "${value}.RSsp", fontSize = value.RSsp, color = Color(0xFF1565C0))
                    Text(text = "${value}.ssp", fontSize = value.ssp, color = Color(0xFF2E7D32))
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.sdp))

            SectionLabel("MaterialTheme.typography (mapped by SdpMaterialTheme)")
            Text("Headline small", style = MaterialTheme.typography.headlineSmall)
            Text("Title medium", style = MaterialTheme.typography.titleMedium)
            Text("Body large — line height scales with the font size.", style = MaterialTheme.typography.bodyLarge)
            Text("Label medium", style = MaterialTheme.typography.labelMedium)

            Spacer(modifier = Modifier.height(16.sdp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleSmall)
}
