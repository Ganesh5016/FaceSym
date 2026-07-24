package com.facesym.ai.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.material3.*
import com.facesym.ai.ui.components.*
import com.facesym.ai.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.*

@Composable
fun SplashScreen(onFinish: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(3200)
        onFinish()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
        label = "rot"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "glow"
    )

    var textVisible by remember { mutableStateOf(false) }
    var subtextVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(600); textVisible = true
        delay(400); subtextVisible = true
    }
    val textAlpha by animateFloatAsState(if (textVisible) 1f else 0f, tween(600), label = "ta")
    val subtextAlpha by animateFloatAsState(if (subtextVisible) 1f else 0f, tween(800), label = "sa")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSpace),
        contentAlignment = Alignment.Center
    ) {
        // Background particles
        ParticleBackground(modifier = Modifier.fillMaxSize())

        // Background radial glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonBlue.copy(alpha = 0.08f), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.7f
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo mark
            Box(
                modifier = Modifier.size(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2
                    val cy = size.height / 2
                    val r = size.minDimension / 2

                    // Outer rotating ring
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                NeonBlue.copy(alpha = 0.7f),
                                NeonPurple.copy(alpha = 0.7f),
                                Color.Transparent
                            )
                        ),
                        startAngle = rotation,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                        topLeft = Offset(cx - r * 0.95f, cy - r * 0.95f),
                        size = Size(r * 1.9f, r * 1.9f)
                    )
                    // Counter-rotating inner ring
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                NeonCyan.copy(alpha = 0.5f),
                                Color.Transparent
                            )
                        ),
                        startAngle = -rotation * 1.5f,
                        sweepAngle = 180f,
                        useCenter = false,
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
                        topLeft = Offset(cx - r * 0.72f, cy - r * 0.72f),
                        size = Size(r * 1.44f, r * 1.44f)
                    )

                    // Face outline - oval
                    val faceW = r * 0.55f * pulse
                    val faceH = r * 0.72f * pulse
                    drawOval(
                        color = NeonBlue.copy(alpha = 0.85f),
                        topLeft = Offset(cx - faceW, cy - faceH),
                        size = Size(faceW * 2, faceH * 2),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // Symmetry line
                    drawLine(
                        color = NeonCyan.copy(alpha = 0.9f),
                        start = Offset(cx, cy - faceH - 8.dp.toPx()),
                        end = Offset(cx, cy + faceH + 8.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 4f))
                    )
                    // Eye dots
                    drawCircle(NeonBlue, radius = 5.dp.toPx(), center = Offset(cx - faceW * 0.35f, cy - faceH * 0.2f))
                    drawCircle(NeonBlue, radius = 5.dp.toPx(), center = Offset(cx + faceW * 0.35f, cy - faceH * 0.2f))
                    // Glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NeonBlue.copy(alpha = glowAlpha * 0.4f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = r * 0.8f
                        )
                    )
                    // Landmark dots scattered
                    val dotPositions = listOf(
                        Offset(cx - faceW * 0.5f, cy),
                        Offset(cx + faceW * 0.5f, cy),
                        Offset(cx, cy + faceH * 0.25f),
                        Offset(cx - faceW * 0.2f, cy + faceH * 0.5f),
                        Offset(cx + faceW * 0.2f, cy + faceH * 0.5f),
                    )
                    dotPositions.forEach { pos ->
                        drawCircle(NeonPurple.copy(alpha = 0.7f), radius = 2.5.dp.toPx(), center = pos)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // App name
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(textAlpha)
            ) {
                Text(
                    text = "FACESYM",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 8.sp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(NeonBlue, NeonPurple, NeonCyan)
                        )
                    ),
                    fontSize = 38.sp
                )
                Text(
                    text = "ARTIFICIAL INTELLIGENCE",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonBlue.copy(alpha = 0.7f),
                    letterSpacing = 4.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Facial Asymmetry Detection System",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary.copy(alpha = subtextAlpha),
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(60.dp))

            // Loading bar
            Box(
                modifier = Modifier
                    .width(200.dp)
                    .alpha(subtextAlpha)
            ) {
                var loadingProgress by remember { mutableFloatStateOf(0f) }
                LaunchedEffect(Unit) {
                    while (loadingProgress < 1f) {
                        loadingProgress += 0.012f
                        delay(30)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    NeonProgressBar(
                        progress = loadingProgress,
                        modifier = Modifier.fillMaxWidth(),
                        color = NeonBlue,
                        height = 2.dp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "INITIALIZING AI ENGINE...",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonBlue.copy(alpha = 0.6f),
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}
