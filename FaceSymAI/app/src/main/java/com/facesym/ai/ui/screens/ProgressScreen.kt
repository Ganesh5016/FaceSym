package com.facesym.ai.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.facesym.ai.data.model.ScanResult
import com.facesym.ai.ui.components.*
import com.facesym.ai.ui.theme.*
import com.facesym.ai.ui.viewmodel.ProgressViewModel
import kotlin.math.sin

@Composable
fun ProgressScreen(
    onBack: () -> Unit,
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val scans by viewModel.allScans.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(DeepSpace)) {
        ParticleBackground(Modifier.fillMaxSize())

        LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
            item {
                FaceSymTopBar("Progress Dashboard", "Track improvements over time", onBack)
            }

            if (scans.isNotEmpty()) {
                item {
                    TrendChart(
                        scans = scans,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    )
                }

                item {
                    SummaryStatsRow(
                        scans = scans,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                item {
                    Text(
                        "SCAN HISTORY",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 12.dp)
                    )
                }

                items(scans) { scan ->
                    ScanHistoryItem(
                        scan = scan,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }
            } else {
                item {
                    Box(
                        modifier = Modifier.fillParentMaxHeight().fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📊", fontSize = 48.sp)
                            Spacer(Modifier.height(16.dp))
                            Text("No scans yet", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text("Complete your first scan to see progress", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrendChart(scans: List<ScanResult>, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "chart")
    val shimmer by infiniteTransition.animateFloat(0.6f, 1f,
        infiniteRepeatable(tween(2000), RepeatMode.Reverse), label = "ch")

    GlassCard(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            if (scans.size < 2) return@Canvas

            val chartL = 0f; val chartR = size.width
            val chartT = 0f; val chartB = size.height
            val chartW = chartR - chartL; val chartH = chartB - chartT

            // Grid
            repeat(4) { i ->
                val y = chartT + chartH * i / 3f
                drawLine(Color.White.copy(0.05f), Offset(chartL, y), Offset(chartR, y), 0.5.dp.toPx())
            }

            // Score line
            val maxScore = 100f
            val points = scans.mapIndexed { i, scan ->
                val x = chartL + (i.toFloat() / (scans.size - 1).coerceAtLeast(1)) * chartW
                val y = chartT + chartH * (1f - scan.asymmetryScore / maxScore)
                Offset(x, y)
            }

            // Fill area
            val fillPath = Path().apply {
                moveTo(points.first().x, chartB)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, chartB)
                close()
            }
            drawPath(fillPath, brush = Brush.verticalGradient(
                listOf(NeonBlue.copy(0.2f * shimmer), Color.Transparent),
                startY = chartT, endY = chartB
            ))

            // Line
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(linePath, NeonBlue.copy(0.9f), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

            // Dots
            points.forEach { pos ->
                drawCircle(NeonBlue, 4.dp.toPx(), pos)
                drawCircle(NeonBlue.copy(0.3f), 8.dp.toPx(), pos)
            }
        }
    }
}

@Composable
private fun SummaryStatsRow(scans: List<ScanResult>, modifier: Modifier = Modifier) {
    val avg = scans.map { it.asymmetryScore }.average().toFloat()
    val best = scans.minOf { it.asymmetryScore }
    val latest = scans.firstOrNull()?.asymmetryScore ?: 0f
    val trend = if (scans.size > 1) {
        val diff = scans[0].asymmetryScore - scans[1].asymmetryScore
        if (diff < 0) "↓ Improving" else if (diff > 0) "↑ Increasing" else "→ Stable"
    } else "N/A"

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricCard("AVERAGE", "${avg.toInt()}", "%", NeonBlue, Modifier.weight(1f))
        MetricCard("BEST", "${best.toInt()}", "%", SeverityLow, Modifier.weight(1f))
        MetricCard("TREND", trend, "", NeonPurple, Modifier.weight(1f))
    }
}

@Composable
private fun ScanHistoryItem(scan: ScanResult, modifier: Modifier = Modifier) {
    val color = when {
        scan.asymmetryScore < 30f -> SeverityLow
        scan.asymmetryScore < 60f -> SeverityMed
        else -> SeverityHigh
    }

    GlassCard(modifier = modifier.fillMaxWidth(), borderColor = color.copy(0.2f)) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(color.copy(0.1f), RoundedCornerShape(12.dp))
                        .border(1.dp, color.copy(0.4f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${scan.asymmetryScore.toInt()}%",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
                        color = color)
                }
                Column {
                    Text(scan.dateFormatted, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(scan.timeFormatted, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
            SeverityBadge(scan.severity)
        }
    }
}
