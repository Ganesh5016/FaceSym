package com.facesym.ai.ui.screens

import android.Manifest
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.*
import com.facesym.ai.ui.components.*
import com.facesym.ai.ui.theme.*
import com.facesym.ai.ui.viewmodel.CameraViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    onBack: () -> Unit,
    onScanComplete: (Long) -> Unit,
    viewModel: CameraViewModel = hiltViewModel()
) {
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.completedScanId) {
        uiState.completedScanId?.let { onScanComplete(it) }
    }

    if (!cameraPermission.status.isGranted) {
        PermissionRationale(
            onRequest = { cameraPermission.launchPermissionRequest() },
            onBack = onBack
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Camera preview
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            onFrameReady = viewModel::onFrameReady
        )
        // UI overlay
        CameraOverlay(
            faceDetected = uiState.faceDetected,
            faceAligned = uiState.faceAligned,
            feedback = uiState.feedback,
            landmarks = uiState.landmarks,
            isAnalyzing = uiState.isAnalyzing,
            analysisProgress = uiState.analysisProgress,
            onBack = onBack,
            onCapture = viewModel::captureAndAnalyze
        )
    }
}

@Composable
private fun CameraPreview(
    modifier: Modifier = Modifier,
    onFrameReady: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember { PreviewView(context).apply {
        scaleType = PreviewView.ScaleType.FILL_CENTER
        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
    }}

    LaunchedEffect(Unit) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            runCatching {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_FRONT_CAMERA,
                    preview
                )
            }.onFailure { e ->
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

@Composable
private fun CameraOverlay(
    faceDetected: Boolean,
    faceAligned: Boolean,
    feedback: String,
    landmarks: List<Offset>,
    isAnalyzing: Boolean,
    analysisProgress: Float,
    onBack: () -> Unit,
    onCapture: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cam")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "pa"
    )
    val scanLine by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Reverse), label = "sl"
    )
    val ovalColor by animateColorAsState(
        targetValue = if (faceAligned) SeverityLow else if (faceDetected) SeverityMed else NeonBlue,
        animationSpec = tween(400), label = "oc"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Oval guide overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.42f
            val fw = size.width * 0.38f
            val fh = size.height * 0.32f

            // Dark mask outside oval
            val path = Path().apply {
                addRect(Rect(0f, 0f, size.width, size.height))
                addOval(Rect(cx - fw, cy - fh, cx + fw, cy + fh))
                fillType = PathFillType.EvenOdd
            }
            drawPath(path, Color.Black.copy(alpha = 0.55f))

            // Oval border
            drawOval(
                color = ovalColor.copy(alpha = pulseAlpha),
                topLeft = Offset(cx - fw, cy - fh),
                size = Size(fw * 2f, fh * 2f),
                style = Stroke(width = 2.5.dp.toPx())
            )

            // Corner brackets
            val bLen = 20.dp.toPx()
            listOf(
                Pair(Offset(cx - fw, cy - fh), Pair(1f, 1f)),
                Pair(Offset(cx + fw, cy - fh), Pair(-1f, 1f)),
                Pair(Offset(cx - fw, cy + fh), Pair(1f, -1f)),
                Pair(Offset(cx + fw, cy + fh), Pair(-1f, -1f))
            ).forEach { (corner, dir) ->
                drawLine(ovalColor.copy(alpha = pulseAlpha), corner, Offset(corner.x + dir.first * bLen, corner.y), 2.dp.toPx())
                drawLine(ovalColor.copy(alpha = pulseAlpha), corner, Offset(corner.x, corner.y + dir.second * bLen), 2.dp.toPx())
            }

            // Scan line
            if (faceDetected) {
                val sy = cy - fh + scanLine * fh * 2f
                if (sy in (cy - fh)..(cy + fh)) {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, NeonCyan.copy(0.8f), NeonCyan, NeonCyan.copy(0.8f), Color.Transparent),
                            startX = cx - fw, endX = cx + fw
                        ),
                        start = Offset(cx - fw, sy),
                        end = Offset(cx + fw, sy),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
            }

            // Symmetry axis
            if (faceDetected) {
                drawLine(
                    color = NeonCyan.copy(alpha = 0.5f),
                    start = Offset(cx, cy - fh),
                    end = Offset(cx, cy + fh),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
                )
            }

            // Landmark dots
            landmarks.forEach { lm ->
                drawCircle(color = NeonBlue.copy(alpha = 0.8f), radius = 1.5.dp.toPx(), center = lm)
            }
        }

        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(40.dp)
                    .background(Color.Black.copy(0.5f), CircleShape)
                    .border(1.dp, GlassBorder, CircleShape)
            ) {
                Text("<", color = TextPrimary, fontSize = 18.sp)
            }

            // Status chip
            Row(
                modifier = Modifier
                    .background(Color.Black.copy(0.6f), RoundedCornerShape(20.dp))
                    .border(1.dp,
                        if (faceDetected) SeverityLow.copy(0.6f) else GlassBorder,
                        RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Canvas(modifier = Modifier.size(6.dp)) {
                    drawCircle(if (faceDetected) SeverityLow else ScanYellow)
                }
                Text(
                    text = when {
                        faceAligned -> "FACE ALIGNED"
                        faceDetected -> "FACE DETECTED"
                        else -> "SEARCHING..."
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (faceDetected) SeverityLow else ScanYellow
                )
            }

            Box(modifier = Modifier.size(40.dp))
        }

        // Feedback
        if (feedback.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 120.dp)
                    .background(Color.Black.copy(0.7f), RoundedCornerShape(12.dp))
                    .border(1.dp, NeonBlue.copy(0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(feedback, style = MaterialTheme.typography.bodyMedium, color = NeonBlue)
            }
        }

        // Analysis overlay
        if (isAnalyzing) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ScanningAnimation(Modifier.fillMaxWidth().height(200.dp), NeonBlue)
                    Spacer(Modifier.height(32.dp))
                    NeonProgressBar(analysisProgress, Modifier.width(220.dp), NeonBlue, height = 3.dp)
                    Spacer(Modifier.height(12.dp))
                    Text("ANALYZING FACIAL GEOMETRY...",
                        style = MaterialTheme.typography.labelLarge, color = NeonBlue)
                    Spacer(Modifier.height(6.dp))
                    Text("${(analysisProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
            }
        }

        // Bottom capture button
        if (!isAnalyzing) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (faceAligned) "TAP TO CAPTURE" else "ALIGN FACE TO CAPTURE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (faceAligned) NeonBlue else TextMuted
                )
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clickable(enabled = !isAnalyzing, onClick = onCapture),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension / 2f
                        val col = NeonBlue
                        drawCircle(color = col.copy(alpha = 0.15f), radius = r, center = center)
                        drawCircle(color = col.copy(alpha = pulseAlpha * 0.3f), radius = r * 1.15f, center = center)
                        drawCircle(color = col, radius = r, center = center, style = Stroke(2.dp.toPx()))
                        drawCircle(color = col.copy(alpha = 0.85f), radius = r * 0.65f, center = center)
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRationale(onRequest: () -> Unit, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(DeepSpace), contentAlignment = Alignment.Center) {
        GlassCard(modifier = Modifier.padding(24.dp)) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Camera Access Required",
                    style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    "FaceSym AI needs camera access to detect facial landmarks. No images are stored without your consent.",
                    style = MaterialTheme.typography.bodyMedium, color = TextSecondary
                )
                NeonButton("Grant Permission", onRequest, Modifier.fillMaxWidth())
                TextButton(onBack) { Text("Go Back", color = TextSecondary) }
            }
        }
    }
}