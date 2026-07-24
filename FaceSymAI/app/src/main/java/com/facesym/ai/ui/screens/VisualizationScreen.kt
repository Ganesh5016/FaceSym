package com.facesym.ai.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.*
import com.facesym.ai.ui.components.*
import com.facesym.ai.ui.theme.*
import kotlin.math.*

@Composable
fun VisualizationScreen(
    scanId: Long,
    onBack: () -> Unit
) {
    var rotationX by remember { mutableFloatStateOf(0f) }
    var rotationY by remember { mutableFloatStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "viz")
    val autoRotate by infiniteTransition.animateFloat(0f, 360f,
        infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "ar")
    val pulse by infiniteTransition.animateFloat(0.8f, 1f,
        infiniteRepeatable(tween(1500), RepeatMode.Reverse), label = "p")

    var isDragging by remember { mutableStateOf(false) }
    val displayRotY = if (isDragging) rotationY else autoRotate

    Box(modifier = Modifier.fillMaxSize().background(DeepSpace)) {
        ParticleBackground(Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            FaceSymTopBar("3D Face Mesh", "Drag to rotate", onBack)

            // 3D Visualization canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { isDragging = true },
                            onDragEnd = { isDragging = false }
                        ) { _, dragAmount ->
                            rotationY += dragAmount.x * 0.4f
                            rotationX += dragAmount.y * 0.2f
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Face3DCanvas(
                    rotationY = displayRotY,
                    rotationX = rotationX.coerceIn(-45f, 45f),
                    pulse = pulse,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Controls hint
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ControlHint("👆 Drag", "Rotate model")
                    ControlHint("🔵 Blue", "Symmetric")
                    ControlHint("🔴 Red", "Asymmetric")
                    ControlHint("⚡ Glow", "AI detection")
                }
            }

            // Depth legend
            AsymmetryLegend(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Face3DCanvas(
    rotationY: Float,
    rotationX: Float,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2; val cy = size.height / 2
        val scale = size.minDimension * 0.38f
        val rotYRad = rotationY * PI.toFloat() / 180f
        val rotXRad = rotationX * PI.toFloat() / 180f
        val cosY = cos(rotYRad); val sinY = sin(rotYRad)
        val cosX = cos(rotXRad); val sinX = sin(rotXRad)

        // 3D face landmark positions (relative: x, y, z)
        val landmarks3D = buildFaceLandmarks()

        // Project 3D -> 2D
        fun project(x: Float, y: Float, z: Float): Offset {
            // Rotate Y
            val x1 = x * cosY - z * sinY
            val z1 = x * sinY + z * cosY
            // Rotate X
            val y2 = y * cosX - z1 * sinX
            val z2 = y * sinX + z1 * cosX
            val fov = 2.5f
            val pz = z2 + fov
            return Offset(cx + x1 * scale / pz, cy + y2 * scale / pz)
        }

        // Draw mesh edges
        val meshEdges = buildMeshEdges()
        meshEdges.forEach { (i, j) ->
            if (i < landmarks3D.size && j < landmarks3D.size) {
                val (ax, ay, az, ai) = landmarks3D[i]
                val (bx, by, bz, bi) = landmarks3D[j]
                val pA = project(ax, ay, az)
                val pB = project(bx, by, bz)
                val avgAsym = (ai + bi) / 2f
                val col = lerpColor(NeonBlue.copy(0.5f), SeverityHigh.copy(0.6f), avgAsym)
                drawLine(col, pA, pB, 0.8.dp.toPx())
            }
        }

        // Draw landmark dots
        landmarks3D.forEach { (x, y, z, asymIntensity) ->
            val pos = project(x, y, z)
            val col = lerpColor(NeonBlue, SeverityHigh, asymIntensity)
            val dotR = (2.5f + asymIntensity * 2f).dp.toPx()
            drawCircle(col.copy(0.3f * pulse), dotR * 2.5f, pos)
            drawCircle(col, dotR, pos)
        }

        // Symmetry plane (transparent)
        val topP = project(0f, -0.8f, 0f)
        val bottomP = project(0f, 0.8f, 0f)
        drawLine(NeonCyan.copy(0.3f), topP, bottomP, 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f)))

        // Outer glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonBlue.copy(0.05f * pulse), Color.Transparent),
                radius = scale * 1.5f
            ),
            radius = scale * 1.5f
        )
    }
}

// 4-tuple: x, y, z, asymmetryIntensity (0..1)
private fun buildFaceLandmarks(): List<FloatArray> {
    // Simplified 3D face mesh landmarks
    val landmarks = mutableListOf<FloatArray>()
    // Oval face outline
    for (i in 0..16) {
        val angle = (i / 16f) * 2 * PI.toFloat()
        val x = sin(angle) * 0.55f
        val y = -cos(angle) * 0.75f - 0.02f
        val z = -0.05f * sin(angle).pow(2)
        val asym = if (x > 0) 0.3f + sin(i.toFloat()).abs() * 0.2f else 0.15f
        landmarks.add(floatArrayOf(x, y, z, asym))
    }
    // Eyes
    for (i in 0..7) {
        val a = (i / 7f) * 2 * PI.toFloat()
        val lx = -0.35f + cos(a) * 0.14f; val ly = -0.25f + sin(a) * 0.08f
        landmarks.add(floatArrayOf(lx, ly, 0.05f, 0.15f))
        val rx = 0.35f + cos(a) * 0.14f; val ry = -0.25f + sin(a) * 0.08f
        landmarks.add(floatArrayOf(rx, ry, 0.05f, 0.55f))
    }
    // Nose bridge
    landmarks.add(floatArrayOf(0f, -0.12f, 0.1f, 0.1f))
    landmarks.add(floatArrayOf(0f, 0f, 0.18f, 0.12f))
    landmarks.add(floatArrayOf(0f, 0.12f, 0.15f, 0.18f))
    landmarks.add(floatArrayOf(-0.12f, 0.12f, 0.1f, 0.22f))
    landmarks.add(floatArrayOf(0.12f, 0.12f, 0.1f, 0.22f))
    // Lips
    for (i in 0..9) {
        val a = (i / 9f) * PI.toFloat()
        landmarks.add(floatArrayOf(cos(PI.toFloat() + a) * 0.22f, 0.35f + sin(a) * 0.06f, 0.08f,
            if (i > 5) 0.7f else 0.25f))
    }
    // Cheekbones
    landmarks.add(floatArrayOf(-0.5f, -0.05f, -0.05f, 0.3f))
    landmarks.add(floatArrayOf(0.5f, -0.05f, -0.05f, 0.2f))
    return landmarks
}

private fun Float.abs() = kotlin.math.abs(this)
private fun Float.pow(n: Float) = this.toDouble().pow(n.toDouble()).toFloat()

private fun buildMeshEdges(): List<Pair<Int, Int>> {
    val edges = mutableListOf<Pair<Int, Int>>()
    // Face outline ring
    for (i in 0..15) edges.add(i to i + 1)
    edges.add(16 to 0)
    // Connect eyes to outline
    for (i in 0..6) {
        edges.add((17 + i) to (17 + i + 1))
        edges.add((25 + i) to (25 + i + 1))
    }
    edges.add(17 to 24); edges.add(25 to 32)
    // Nose
    edges.add(33 to 34); edges.add(34 to 35); edges.add(35 to 36); edges.add(35 to 37)
    // Lips outer ring
    for (i in 38..46) edges.add(i to i + 1)
    return edges
}

private fun lerpColor(a: Color, b: Color, t: Float): Color {
    val ct = t.coerceIn(0f, 1f)
    return Color(a.red + (b.red - a.red)*ct, a.green + (b.green - a.green)*ct, a.blue + (b.blue - a.blue)*ct)
}

@Composable
private fun ControlHint(icon: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 16.sp)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun AsymmetryLegend(modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SYMMETRIC", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Canvas(
                Modifier
                    .weight(1f)
                    .height(8.dp)
                    .padding(horizontal = 12.dp)
            ) {
                drawRoundRect(
                    Brush.horizontalGradient(listOf(NeonBlue, SeverityMed, SeverityHigh)),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            }
            Text("ASYMMETRIC", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}
