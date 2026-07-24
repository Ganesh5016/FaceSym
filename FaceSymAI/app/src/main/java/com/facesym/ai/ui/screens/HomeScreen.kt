package com.facesym.ai.ui.screens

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
import com.facesym.ai.data.model.ScanResult
import com.facesym.ai.ui.components.*
import com.facesym.ai.ui.theme.*
import com.facesym.ai.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onStartScan: () -> Unit,
    onViewProgress: () -> Unit,
    onSettings: () -> Unit,
    onViewResult: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val recentScans by viewModel.recentScans.collectAsState()
    val lastScore by viewModel.lastScore.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(DeepSpace)) {
        ParticleBackground(Modifier.fillMaxSize())
        LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
            item { HomeHeader(onSettings) }
            item { ScanButton(onStartScan, Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) }
            if (lastScore != null) {
                item { QuickStatsRow(lastScore!!, Modifier.padding(horizontal = 20.dp)) }
            }
            if (recentScans.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("RECENT SCANS", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                        TextButton(onClick = onViewProgress) {
                            Text("VIEW ALL", style = MaterialTheme.typography.labelSmall, color = NeonBlue)
                        }
                    }
                }
                items(recentScans.take(3)) { scan ->
                    RecentScanCard(
                        scan = scan,
                        onClick = { onViewResult(scan.id) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }
            } else {
                item { EmptyStateCard(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) }
            }
            item {
                Text("FEATURES", style = MaterialTheme.typography.labelLarge, color = TextSecondary,
                    modifier = Modifier.padding(start = 20.dp, top = 24.dp, bottom = 12.dp))
            }
            item { FeatureGrid(onViewProgress, Modifier.padding(horizontal = 20.dp)) }
        }
    }
}

@Composable
private fun HomeHeader(onSettings: () -> Unit) {
    val glow by rememberInfiniteTransition(label = "hdr").animateFloat(
        initialValue = 0.4f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse), label = "g"
    )
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Canvas(modifier = Modifier.size(8.dp)) {
                    drawCircle(color = NeonBlue.copy(alpha = glow))
                }
                Text("AI SYSTEM ONLINE", style = MaterialTheme.typography.labelSmall, color = NeonBlue.copy(alpha = glow))
            }
            Spacer(Modifier.height(4.dp))
            Text("FACESYM AI", style = MaterialTheme.typography.headlineLarge.copy(
                brush = Brush.horizontalGradient(listOf(NeonBlue, NeonPurple))))
            Text("Asymmetry Detection System", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        IconButton(
            onClick = onSettings,
            modifier = Modifier.size(44.dp).background(GlassPanel, CircleShape).border(1.dp, GlassBorder, CircleShape)
        ) {
            Text("⚙", color = TextSecondary, fontSize = 20.sp)
        }
    }
}

@Composable
private fun ScanButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val borderAlpha by rememberInfiniteTransition(label = "scan").animateFloat(
        initialValue = 0.4f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "ba"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .clickable(onClick = onClick)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(NeonBlue.copy(alpha = 0.08f), NeonPurple.copy(alpha = 0.05f), NeonBlue.copy(alpha = 0.08f))
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(NeonBlue.copy(alpha = borderAlpha), NeonPurple.copy(alpha = 0.3f), NeonCyan.copy(alpha = 0.5f))),
                shape = RoundedCornerShape(24.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        ScanningAnimation(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)), color = NeonBlue.copy(alpha = 0.5f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Canvas(modifier = Modifier.size(60.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension / 2f
                // Background circle
                drawCircle(color = NeonBlue.copy(alpha = 0.15f), radius = r, center = Offset(cx, cy))
                // Arc ring
                drawArc(
                    color = NeonBlue,
                    startAngle = 0f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.7f, cy - r * 0.7f),
                    size = Size(r * 1.4f, r * 1.4f),
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
                // Face oval
                drawOval(
                    color = NeonBlue.copy(alpha = 0.8f),
                    topLeft = Offset(cx - r * 0.25f, cy - r * 0.32f),
                    size = Size(r * 0.5f, r * 0.65f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                // Center dot
                drawCircle(color = NeonCyan.copy(alpha = 0.6f), radius = 2.dp.toPx(), center = Offset(cx, cy))
            }
            Column {
                Text("START SCAN", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text("Tap to begin facial analysis", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("● 468 LANDMARKS", style = MaterialTheme.typography.labelSmall, color = NeonBlue.copy(alpha = 0.7f))
                    Text("● REAL-TIME AI", style = MaterialTheme.typography.labelSmall, color = NeonPurple.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
private fun QuickStatsRow(score: Float, modifier: Modifier = Modifier) {
    val color = when { score < 30f -> SeverityLow; score < 60f -> SeverityMed; else -> SeverityHigh }
    val severity = when { score < 30f -> "Low"; score < 60f -> "Moderate"; else -> "High" }
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricCard("LAST SCORE", "${score.toInt()}", "%", color, Modifier.weight(1f))
        MetricCard("SEVERITY", severity, "", color, Modifier.weight(1f))
        MetricCard("STATUS", if (score < 30) "GOOD" else "CHECK", "", color, Modifier.weight(1f))
    }
}

@Composable
private fun RecentScanCard(scan: ScanResult, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = when { scan.asymmetryScore < 30f -> SeverityLow; scan.asymmetryScore < 60f -> SeverityMed; else -> SeverityHigh }
    GlassCard(modifier = modifier.fillMaxWidth().clickable(onClick = onClick), borderColor = color.copy(alpha = 0.3f)) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(scan.dateFormatted, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(scan.notes.ifEmpty { "No notes" }, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 1)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${scan.asymmetryScore.toInt()}%", style = MaterialTheme.typography.headlineMedium, color = color)
                SeverityBadge(scan.severity)
            }
        }
    }
}

@Composable
private fun EmptyStateCard(modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("No Scans Yet", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Spacer(Modifier.height(8.dp))
            Text(
                "Tap Start Scan to begin your first facial asymmetry analysis.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FeatureGrid(onProgress: () -> Unit, modifier: Modifier = Modifier) {
    data class Feature(val icon: String, val label: String, val color: Color, val action: () -> Unit)
    val features = listOf(
        Feature("📊", "Progress", NeonBlue, onProgress),
        Feature("🌡️", "Heatmap", NeonPurple, {}),
        Feature("🧊", "3D View", NeonCyan, {}),
        Feature("📄", "Export", NeonPink, {})
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        features.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { feature ->
                    GlassCard(
                        modifier = Modifier.weight(1f).clickable(onClick = feature.action),
                        borderColor = feature.color.copy(alpha = 0.4f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(feature.icon, fontSize = 28.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(feature.label, style = MaterialTheme.typography.labelLarge,
                                color = feature.color, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}