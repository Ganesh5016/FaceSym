package com.facesym.ai.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.facesym.ai.data.model.AsymmetryDetail
import com.facesym.ai.data.model.ScanResult
import com.facesym.ai.ui.components.*
import com.facesym.ai.ui.theme.*
import com.facesym.ai.ui.viewmodel.ResultViewModel

@Composable
fun ResultScreen(
    scanId: Long,
    onBack: () -> Unit,
    onViewHeatmap: () -> Unit,
    onView3D: () -> Unit,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val scan by viewModel.scan.collectAsState()
    LaunchedEffect(scanId) { viewModel.loadScan(scanId) }

    Box(modifier = Modifier.fillMaxSize().background(DeepSpace)) {
        ParticleBackground(Modifier.fillMaxSize())

        scan?.let { result ->
            LazyColumn(
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    FaceSymTopBar(
                        title = "Analysis Result",
                        subtitle = result.dateFormatted,
                        onBack = onBack
                    )
                }

                // Score section
                item {
                    ScoreSection(result)
                }

                // Severity warning
                if (result.asymmetryScore > 60f) {
                    item {
                        HealthWarningCard(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                }

                // Action buttons
                item {
                    ActionButtons(
                        onHeatmap = onViewHeatmap,
                        on3D = onView3D,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }

                // Detailed metrics
                item {
                    Text(
                        "DETAILED ANALYSIS",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp)
                    )
                }

                items(result.details) { detail ->
                    DetailCard(
                        detail = detail,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }

                // AI Insights
                item {
                    AIInsightsCard(
                        insights = result.aiInsights,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }

                // Export
                item {
                    NeonButton(
                        text = "📄 Export PDF Report",
                        onClick = { viewModel.exportPDF() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        color = NeonPurple
                    )
                }
            }
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NeonBlue)
        }
    }
}

@Composable
private fun ScoreSection(result: ScanResult) {
    val color = when {
        result.asymmetryScore < 30f -> SeverityLow
        result.asymmetryScore < 60f -> SeverityMed
        else -> SeverityHigh
    }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(800), label = "sa")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Score ring
        ScoreRing(
            score = result.asymmetryScore,
            modifier = Modifier.size(180.dp),
            strokeWidth = 10.dp
        )

        Spacer(Modifier.height(24.dp))

        // Severity
        SeverityBadge(result.severity)

        Spacer(Modifier.height(12.dp))

        Text(
            text = when {
                result.asymmetryScore < 30f -> "Your face shows excellent symmetry with minimal asymmetry detected."
                result.asymmetryScore < 60f -> "Moderate asymmetry detected. This is very common and generally normal."
                else -> "Significant asymmetry detected. Consider consulting a professional."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        // Quick metrics row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricCard("EYE ALIGN", "${result.eyeAlignmentDiff.toInt()}°", "", NeonBlue, Modifier.weight(1f))
            MetricCard("NOSE DEV", "${result.noseDeviation.toInt()}°", "", NeonPurple, Modifier.weight(1f))
            MetricCard("LIP DIFF", "${result.lipAsymmetry.toInt()}%", "", NeonCyan, Modifier.weight(1f))
            MetricCard("JAW TILT", "${result.jawTilt.toInt()}°", "", NeonPink, Modifier.weight(1f))
        }
    }
}

@Composable
private fun HealthWarningCard(modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "warn").animateFloat(0.6f, 1f,
        infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "wp")

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = SeverityHigh.copy(pulse),
        backgroundColor = SeverityHigh.copy(0.05f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text("⚠️", fontSize = 24.sp)
            Column {
                Text("Significant Asymmetry Detected", style = MaterialTheme.typography.titleMedium, color = SeverityHigh)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Please consult a healthcare professional for a proper evaluation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "⚕ This is not a medical diagnosis tool.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun ActionButtons(
    onHeatmap: () -> Unit,
    on3D: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        NeonButton(
            text = "🌡 Heatmap",
            onClick = onHeatmap,
            modifier = Modifier.weight(1f),
            color = NeonPurple
        )
        NeonButton(
            text = "🧊 3D View",
            onClick = on3D,
            modifier = Modifier.weight(1f),
            color = NeonCyan
        )
    }
}

@Composable
private fun DetailCard(detail: AsymmetryDetail, modifier: Modifier = Modifier) {
    val color = when {
        detail.value < 30f -> SeverityLow
        detail.value < 60f -> SeverityMed
        else -> SeverityHigh
    }

    GlassCard(modifier = modifier.fillMaxWidth(), borderColor = color.copy(0.3f)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(detail.icon, fontSize = 20.sp)
                    Column {
                        Text(detail.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(detail.measurement, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
                Text("${detail.value.toInt()}%", style = MaterialTheme.typography.headlineMedium, color = color)
            }
            Spacer(Modifier.height(10.dp))
            NeonProgressBar(detail.value / 100f, Modifier.fillMaxWidth(), color)
            Spacer(Modifier.height(8.dp))
            Text(detail.insight, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}

@Composable
private fun AIInsightsCard(insights: List<String>, modifier: Modifier = Modifier) {
    if (insights.isEmpty()) return

    GlassCard(modifier = modifier.fillMaxWidth(), borderColor = NeonBlue.copy(0.4f)) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Canvas(Modifier.size(10.dp)) {
                    drawCircle(NeonBlue)
                    drawCircle(NeonBlue.copy(0.3f), size.minDimension * 1.5f)
                }
                Text("AI INSIGHTS", style = MaterialTheme.typography.labelLarge, color = NeonBlue)
            }
            Spacer(Modifier.height(12.dp))
            insights.forEach { insight ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("›", color = NeonBlue, style = MaterialTheme.typography.bodyMedium)
                    Text(insight, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }
    }
}
