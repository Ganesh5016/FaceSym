package com.facesym.ai.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.style.TextAlign
import com.facesym.ai.ui.theme.*
import kotlin.math.*

// ── Glass Card ─────────────────────────────────────────────────────────────────
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GlassBorder,
    backgroundColor: Color = GlassPanel,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        backgroundColor.copy(alpha = 0.15f),
                        backgroundColor.copy(alpha = 0.05f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        borderColor.copy(alpha = 0.6f),
                        borderColor.copy(alpha = 0.1f),
                        borderColor.copy(alpha = 0.4f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            ),
        content = content
    )
}

// ── Neon Button ────────────────────────────────────────────────────────────────
@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = NeonBlue,
    enabled: Boolean = true
) {
    val glowAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.3f,
        animationSpec = spring(dampingRatio = 0.8f),
        label = "glow"
    )

    Box(
        modifier = modifier
            .height(52.dp)
            .clickable(enabled = enabled) { onClick() }
            .drawBehind {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.3f * glowAlpha), Color.Transparent),
                        radius = size.width * 0.6f
                    ),
                    cornerRadius = CornerRadius(26.dp.toPx()),
                    blendMode = BlendMode.Screen
                )
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(color.copy(alpha = 0.9f * glowAlpha), color.copy(alpha = 0.6f * glowAlpha))
                    ),
                    cornerRadius = CornerRadius(26.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.15f * glowAlpha),
                        color.copy(alpha = 0.08f * glowAlpha)
                    )
                ),
                shape = RoundedCornerShape(26.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) color else color.copy(alpha = 0.4f),
            letterSpacing = 2.sp
        )
    }
}

// ── Scan Animation ─────────────────────────────────────────────────────────────
@Composable
fun ScanningAnimation(
    modifier: Modifier = Modifier,
    color: Color = NeonBlue
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanY"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Canvas(modifier = modifier) {
        val y = scanY * size.height
        // Scan line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    color.copy(alpha = glowAlpha),
                    color,
                    color.copy(alpha = glowAlpha),
                    Color.Transparent
                )
            ),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 2.dp.toPx()
        )
        // Glow below scan line
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    color.copy(alpha = 0.05f * glowAlpha),
                    Color.Transparent
                ),
                startY = y,
                endY = y + 40.dp.toPx()
            )
        )
    }
}

// ── Metric Card ────────────────────────────────────────────────────────────────
@Composable
fun MetricCard(
    label: String,
    value: String,
    unit: String = "",
    color: Color = NeonBlue,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.padding(4.dp),
        borderColor = color
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = color
            )
            if (unit.isNotEmpty()) {
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = color.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── Severity Badge ─────────────────────────────────────────────────────────────
@Composable
fun SeverityBadge(severity: String, modifier: Modifier = Modifier) {
    val (color, icon) = when (severity.lowercase()) {
        "low"      -> Pair(SeverityLow, "✓")
        "moderate" -> Pair(SeverityMed, "⚠")
        "high"     -> Pair(SeverityHigh, "!")
        else       -> Pair(NeonBlue, "?")
    }

    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgePulse"
    )

    Row(
        modifier = modifier
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
            .border(1.dp, color.copy(alpha = if (severity == "high") pulse else 0.6f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = icon, color = color, style = MaterialTheme.typography.labelLarge)
        Text(
            text = severity.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = color
        )
    }
}

// ── Score Ring ─────────────────────────────────────────────────────────────────
@Composable
fun ScoreRing(
    score: Float,       // 0..100
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 8.dp
) {
    val color = when {
        score < 30f -> SeverityLow
        score < 60f -> SeverityMed
        else        -> SeverityHigh
    }
    val animScore by animateFloatAsState(
        targetValue = score,
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "scoreAnim"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2
            // Background track
            drawArc(
                color = Color.White.copy(alpha = 0.05f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            // Score arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(color.copy(alpha = 0.5f), color, color)
                ),
                startAngle = -90f,
                sweepAngle = (animScore / 100f) * 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            // Glow
            drawArc(
                color = color.copy(alpha = 0.25f),
                startAngle = -90f,
                sweepAngle = (animScore / 100f) * 360f,
                useCenter = false,
                topLeft = Offset(inset - stroke, inset - stroke),
                size = Size(size.width - stroke + stroke * 2, size.height - stroke + stroke * 2),
                style = Stroke(width = stroke * 2.5f, cap = StrokeCap.Round),
                blendMode = BlendMode.Screen
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${animScore.toInt()}%",
                style = MaterialTheme.typography.displaySmall,
                color = color
            )
            Text(
                text = "ASYMMETRY",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

// ── Top Bar ────────────────────────────────────────────────────────────────────
@Composable
fun FaceSymTopBar(
    title: String,
    subtitle: String = "",
    onBack: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Text("←", color = NeonBlue, style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonBlue
                )
            }
        }
        // Decorative neon dot
        Canvas(modifier = Modifier.size(8.dp)) {
            drawCircle(color = NeonBlue)
            drawCircle(color = NeonBlue.copy(alpha = 0.3f), radius = size.minDimension)
        }
    }
}

// ── Progress Bar Neon ──────────────────────────────────────────────────────────
@Composable
fun NeonProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = NeonBlue,
    trackColor: Color = Color.White.copy(alpha = 0.05f),
    height: Dp = 4.dp
) {
    val animProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "progress"
    )
    Canvas(modifier = modifier.height(height)) {
        drawRoundRect(color = trackColor, cornerRadius = CornerRadius(height.toPx() / 2))
        if (animProgress > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(color.copy(alpha = 0.8f), color),
                    endX = size.width * animProgress
                ),
                size = Size(size.width * animProgress, size.height),
                cornerRadius = CornerRadius(height.toPx() / 2)
            )
        }
    }
}

// ── Particle Background ────────────────────────────────────────────────────────
@Composable
fun ParticleBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particleOffset"
    )

    Canvas(modifier = modifier) {
        val particles = listOf(
            Pair(Offset(size.width * 0.1f, size.height * 0.1f), NeonBlue),
            Pair(Offset(size.width * 0.9f, size.height * 0.2f), NeonPurple),
            Pair(Offset(size.width * 0.3f, size.height * 0.8f), NeonCyan),
            Pair(Offset(size.width * 0.7f, size.height * 0.9f), NeonBlue),
            Pair(Offset(size.width * 0.5f, size.height * 0.5f), NeonPurple),
        )
        particles.forEachIndexed { i, (center, color) ->
            val phase = (offset + i * 0.2f) % 1f
            val radius = (4 + 8 * sin(phase * Math.PI * 2).toFloat()).coerceAtLeast(0f)
            drawCircle(
                color = color.copy(alpha = 0.15f),
                radius = radius * 8,
                center = center
            )
            drawCircle(
                color = color.copy(alpha = 0.4f),
                radius = radius,
                center = center
            )
        }
        // Grid lines
        val gridSpacing = 60.dp.toPx()
        val gridAlpha = 0.04f
        var x = 0f
        while (x < size.width) {
            drawLine(Color.White.copy(alpha = gridAlpha), Offset(x, 0f), Offset(x, size.height))
            x += gridSpacing
        }
        var y = 0f
        while (y < size.height) {
            drawLine(Color.White.copy(alpha = gridAlpha), Offset(0f, y), Offset(size.width, y))
            y += gridSpacing
        }
    }
}
