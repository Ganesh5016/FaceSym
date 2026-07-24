package com.facesym.ai.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.facesym.ai.ui.components.*
import com.facesym.ai.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.sin

data class OnboardPage(
    val title: String,
    val subtitle: String,
    val description: String,
    val accentColor: Color,
    val illustration: @Composable () -> Unit
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = rememberOnboardPages()
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSpace)
    ) {
        ParticleBackground(Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            // Skip button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                TextButton(onClick = onFinish) {
                    Text("SKIP", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                }
            }

            // Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                OnboardPageContent(page = pages[page])
            }

            // Indicators + Navigation
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    repeat(pages.size) { index ->
                        val isActive = pagerState.currentPage == index
                        val color = pages[pagerState.currentPage].accentColor
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(if (isActive) 32.dp else 8.dp)
                                .animateContentSize(tween(300))
                                .background(
                                    color = if (isActive) color else TextMuted,
                                    shape = RoundedCornerShape(2.dp)
                                )
                        )
                    }
                }

                // Buttons
                if (pagerState.currentPage == pages.size - 1) {
                    NeonButton(
                        text = "Start Analysis",
                        onClick = onFinish,
                        modifier = Modifier.fillMaxWidth(),
                        color = NeonBlue
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (pagerState.currentPage > 0) {
                            TextButton(onClick = {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }) {
                                Text("← BACK", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                            }
                        } else Spacer(Modifier.width(80.dp))

                        NeonButton(
                            text = "Next →",
                            onClick = {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            },
                            modifier = Modifier.width(160.dp),
                            color = pages[pagerState.currentPage].accentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardPageContent(page: OnboardPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(220.dp)) {
            page.illustration()
        }
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = page.subtitle.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = page.accentColor,
            letterSpacing = 3.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = page.title,
            style = MaterialTheme.typography.displaySmall,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            lineHeight = 36.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
    }
}

@Composable
private fun rememberOnboardPages(): List<OnboardPage> {
    return listOf(
        OnboardPage(
            title = "AI-Powered Face Analysis",
            subtitle = "Welcome to FaceSym",
            description = "Advanced machine learning detects facial asymmetry with 468 precision landmarks in real-time using your device camera.",
            accentColor = NeonBlue,
            illustration = { FaceDetectionIllustration() }
        ),
        OnboardPage(
            title = "Instant Asymmetry Score",
            subtitle = "Deep Learning Engine",
            description = "Get a precise asymmetry score from 0–100%, with detailed breakdowns for eyes, nose, lips, and jawline.",
            accentColor = NeonPurple,
            illustration = { ScoreIllustration() }
        ),
        OnboardPage(
            title = "Heatmap & 3D Visualization",
            subtitle = "Visual Intelligence",
            description = "See exactly where asymmetry occurs with a color-coded heatmap overlay and an interactive 3D face mesh.",
            accentColor = NeonCyan,
            illustration = { HeatmapIllustration() }
        ),
        OnboardPage(
            title = "Track Your Progress",
            subtitle = "Over Time",
            description = "Save scan history and view improvement trends. All processing happens on-device — your data stays private.",
            accentColor = NeonPink,
            illustration = { ProgressIllustration() }
        )
    )
}

@Composable
private fun FaceDetectionIllustration() {
    val infiniteTransition = rememberInfiniteTransition(label = "face")
    val scanY by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Reverse),
        label = "scan"
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2; val cy = size.height / 2
        val fw = size.width * 0.3f; val fh = size.height * 0.38f
        // Oval face
        drawOval(color = NeonBlue.copy(alpha = 0.7f),
            topLeft = Offset(cx - fw, cy - fh), size = Size(fw*2, fh*2),
            style = Stroke(2.dp.toPx()))
        // Corner brackets
        val bLen = 20.dp.toPx(); val bOff = 10.dp.toPx()
        listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f).forEach { (sx, sy) ->
            val bx = cx + sx * (fw + bOff); val by = cy + sy * (fh + bOff)
            drawLine(NeonBlue, Offset(bx, by), Offset(bx - sx*bLen, by), 2.dp.toPx())
            drawLine(NeonBlue, Offset(bx, by), Offset(bx, by - sy*bLen), 2.dp.toPx())
        }
        // Landmark dots
        val landmarks = listOf(
            Offset(cx - fw*0.4f, cy - fh*0.2f), Offset(cx + fw*0.4f, cy - fh*0.2f),
            Offset(cx, cy - fh*0.05f), Offset(cx - fw*0.18f, cy + fh*0.35f),
            Offset(cx + fw*0.18f, cy + fh*0.35f), Offset(cx - fw*0.5f, cy),
            Offset(cx + fw*0.5f, cy), Offset(cx, cy + fh*0.6f)
        )
        landmarks.forEach { pos ->
            drawCircle(NeonBlue.copy(alpha = 0.9f), 3.dp.toPx(), pos)
            drawCircle(NeonBlue.copy(alpha = 0.3f), 6.dp.toPx(), pos)
        }
        // Scan line
        val scanLineY = cy - fh + scanY * fh * 2
        drawLine(brush = Brush.horizontalGradient(listOf(Color.Transparent, NeonCyan, Color.Transparent)),
            start = Offset(cx - fw, scanLineY), end = Offset(cx + fw, scanLineY), 1.5.dp.toPx())
        // Symmetry line
        drawLine(color = NeonCyan.copy(0.6f),
            start = Offset(cx, cy - fh - 20), end = Offset(cx, cy + fh + 20),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)))
    }
}

@Composable
private fun ScoreIllustration() {
    val infiniteTransition = rememberInfiniteTransition(label = "score")
    val angle by infiniteTransition.animateFloat(0f, 360f,
        infiniteRepeatable(tween(5000, easing = LinearEasing)), label = "a")
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width/2; val cy = size.height/2
        val r = size.minDimension * 0.38f
        // Score ring
        drawArc(brush = Brush.sweepGradient(listOf(Color.Transparent, NeonPurple.copy(0.8f), NeonBlue.copy(0.8f), Color.Transparent)),
            startAngle = angle, sweepAngle = 240f, useCenter = false,
            topLeft = Offset(cx-r, cy-r), size = Size(r*2, r*2),
            style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
        drawArc(Color.White.copy(0.05f), -90f, 360f, false,
            topLeft = Offset(cx-r, cy-r), size = Size(r*2, r*2),
            style = Stroke(8.dp.toPx()))
        // Center text placeholder
        drawCircle(NeonPurple.copy(0.1f), r*0.5f, Offset(cx, cy))
        // Metric bars
        listOf(
            Triple(NeonBlue, 0.3f, "Eyes"),
            Triple(NeonPurple, 0.55f, "Nose"),
            Triple(NeonCyan, 0.2f, "Lips"),
            Triple(NeonPink, 0.45f, "Jaw")
        ).forEachIndexed { i, (color, val_, _) ->
            val barY = cy + r + 20.dp.toPx() + i * 14.dp.toPx()
            drawRoundRect(Color.White.copy(0.05f), Offset(cx - r, barY), Size(r*2, 8.dp.toPx()), CornerRadius(4.dp.toPx()))
            drawRoundRect(color.copy(0.8f), Offset(cx - r, barY), Size(r*2*val_, 8.dp.toPx()), CornerRadius(4.dp.toPx()))
        }
    }
}

@Composable
private fun HeatmapIllustration() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width/2; val cy = size.height/2
        val fw = size.width * 0.28f; val fh = size.height * 0.35f
        // Heatmap zones
        val zones = listOf(
            Triple(Offset(cx - fw*0.4f, cy - fh*0.2f), 22.dp.toPx(), SeverityLow),
            Triple(Offset(cx + fw*0.4f, cy - fh*0.2f), 22.dp.toPx(), SeverityMed),
            Triple(Offset(cx, cy + fh*0.1f), 18.dp.toPx(), SeverityLow),
            Triple(Offset(cx - fw*0.2f, cy + fh*0.4f), 20.dp.toPx(), SeverityLow),
            Triple(Offset(cx + fw*0.2f, cy + fh*0.4f), 26.dp.toPx(), SeverityHigh),
            Triple(Offset(cx - fw*0.55f, cy), 18.dp.toPx(), SeverityMed),
            Triple(Offset(cx + fw*0.55f, cy), 14.dp.toPx(), SeverityLow),
        )
        zones.forEach { (pos, r, color) ->
            drawCircle(brush = Brush.radialGradient(listOf(color.copy(0.6f), color.copy(0.0f)), pos, r*2), radius = r*2, center = pos)
            drawCircle(color.copy(0.85f), r*0.35f, pos)
        }
        // Face outline
        drawOval(NeonCyan.copy(0.4f), topLeft = Offset(cx-fw, cy-fh), size = Size(fw*2, fh*2), style = Stroke(1.5.dp.toPx()))
        drawLine(NeonCyan.copy(0.3f), Offset(cx, cy-fh-10), Offset(cx, cy+fh+10), 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f,4f)))
    }
}

@Composable
private fun ProgressIllustration() {
    val infiniteTransition = rememberInfiniteTransition(label = "prog")
    val phase by infiniteTransition.animateFloat(0f, (2*Math.PI).toFloat(),
        infiniteRepeatable(tween(3000, easing = LinearEasing)), label = "ph")
    Canvas(modifier = Modifier.fillMaxSize()) {
        val chartL = size.width * 0.1f; val chartR = size.width * 0.9f
        val chartT = size.height * 0.2f; val chartB = size.height * 0.75f
        val chartW = chartR - chartL; val chartH = chartB - chartT
        // Grid
        repeat(4) { i ->
            val y = chartT + chartH * i / 3f
            drawLine(Color.White.copy(0.04f), Offset(chartL, y), Offset(chartR, y), 1.dp.toPx())
        }
        // Trend lines
        val points1 = (0..20).map { i ->
            val t = i / 20f
            val val_ = 0.7f - t * 0.3f + sin(t * Math.PI * 2 + phase).toFloat() * 0.04f
            Offset(chartL + t * chartW, chartT + chartH * val_.coerceIn(0f, 1f))
        }
        val path = Path().apply {
            moveTo(points1.first().x, points1.first().y)
            points1.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(path, NeonBlue.copy(0.8f), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
        // Dots
        points1.filterIndexed { i, _ -> i % 5 == 0 }.forEach { pos ->
            drawCircle(NeonBlue, 4.dp.toPx(), pos)
        }
        // Bar charts at bottom
        listOf(NeonPurple, NeonBlue, NeonCyan, NeonPurple, NeonBlue).forEachIndexed { i, color ->
            val bx = chartL + (i + 0.5f) * (chartW / 5f)
            val bh = chartH * (0.3f + 0.2f * i % 3)
            drawRoundRect(color.copy(0.5f), Offset(bx - 8.dp.toPx(), chartB - bh), Size(16.dp.toPx(), bh), CornerRadius(4.dp.toPx()))
        }
    }
}
