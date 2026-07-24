package com.facesym.ai.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.facesym.ai.ui.components.*
import com.facesym.ai.ui.theme.*
import com.facesym.ai.ui.viewmodel.HeatmapViewModel

data class HeatPoint(val relX: Float, val relY: Float, val intensity: Float, val radius: Float = 1f)

@Composable
fun HeatmapScreen(scanId: Long, onBack: () -> Unit, viewModel: HeatmapViewModel = hiltViewModel()) {
    val scan by viewModel.scan.collectAsState()
    LaunchedEffect(scanId) { viewModel.loadScan(scanId) }
    Box(modifier = Modifier.fillMaxSize().background(DeepSpace)) {
        ParticleBackground(Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize()) {
            FaceSymTopBar("Asymmetry Heatmap", "Color-coded deviation map", onBack)
            Box(Modifier.fillMaxWidth().aspectRatio(0.85f).padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center) {
                HeatmapCanvas(defaultHeatData(), Modifier.fillMaxSize())
            }
            HeatmapLegend(Modifier.padding(horizontal = 24.dp, vertical = 16.dp))
            scan?.details?.let { details ->
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text("REGION BREAKDOWN", style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary, modifier = Modifier.padding(bottom = 8.dp))
                    details.forEach { RegionRow(it.name, it.value, it.icon, Modifier.padding(vertical = 4.dp)) }
                }
            }
        }
    }
}

@Composable
private fun HeatmapCanvas(heatData: List<HeatPoint>, modifier: Modifier = Modifier) {
    val shimmer by rememberInfiniteTransition(label = "hm").animateFloat(0.7f, 1f,
        infiniteRepeatable(tween(1500), RepeatMode.Reverse), label = "sh")
    Canvas(modifier = modifier) {
        val cx = size.width/2; val cy = size.height*0.45f
        val fw = size.width*0.38f; val fh = size.height*0.42f
        drawOval(Color.White.copy(0.03f), Offset(cx-fw,cy-fh), Size(fw*2,fh*2))
        heatData.forEach { hp ->
            val pos = Offset(cx+hp.relX*fw, cy+hp.relY*fh)
            val r = hp.radius*size.minDimension*0.12f
            val col = heatColor(hp.intensity)
            drawCircle(Brush.radialGradient(listOf(col.copy(0.7f*shimmer),col.copy(0.3f),Color.Transparent),pos,r*2.5f),r*2.5f,pos)
            drawCircle(col.copy(0.85f),r*0.4f,pos)
        }
        drawOval(NeonBlue.copy(0.4f),Offset(cx-fw,cy-fh),Size(fw*2,fh*2),style=Stroke(1.5.dp.toPx()))
        drawLine(NeonCyan.copy(0.35f),Offset(cx,cy-fh),Offset(cx,cy+fh),1.dp.toPx(),
            pathEffect=PathEffect.dashPathEffect(floatArrayOf(5f,4f)))
    }
}

@Composable
private fun HeatmapLegend(modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
            Text("SYMMETRIC", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Canvas(Modifier.weight(1f).height(12.dp).padding(horizontal = 12.dp)) {
                drawRoundRect(Brush.horizontalGradient(listOf(SeverityLow,SeverityMed,SeverityHigh)),cornerRadius=CornerRadius(6.dp.toPx()))
            }
            Text("ASYMMETRIC", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}

@Composable
private fun RegionRow(name: String, value: Float, icon: String, modifier: Modifier = Modifier) {
    val color = when { value < 30f -> SeverityLow; value < 60f -> SeverityMed; else -> SeverityHigh }
    Row(modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        Text(icon, fontSize=18.sp)
        Text(name, style=MaterialTheme.typography.bodyMedium, color=TextPrimary, modifier=Modifier.weight(1f))
        NeonProgressBar(value/100f, Modifier.weight(2f), color)
        Text("${value.toInt()}%", style=MaterialTheme.typography.labelLarge, color=color)
    }
}

private fun heatColor(t: Float): Color {
    val c = t.coerceIn(0f,1f)
    return if (c < 0.5f) {
        val r = c*2f
        Color(SeverityLow.red+(SeverityMed.red-SeverityLow.red)*r,SeverityLow.green+(SeverityMed.green-SeverityLow.green)*r,SeverityLow.blue+(SeverityMed.blue-SeverityLow.blue)*r)
    } else {
        val r = (c-0.5f)*2f
        Color(SeverityMed.red+(SeverityHigh.red-SeverityMed.red)*r,SeverityMed.green+(SeverityHigh.green-SeverityMed.green)*r,SeverityMed.blue+(SeverityHigh.blue-SeverityMed.blue)*r)
    }
}

private fun defaultHeatData() = listOf(
    HeatPoint(-0.35f,-0.22f,0.2f,1.2f), HeatPoint(0.35f,-0.22f,0.55f,1.2f),
    HeatPoint(0f,0f,0.15f,0.9f), HeatPoint(-0.15f,0.38f,0.3f,1f),
    HeatPoint(0.15f,0.38f,0.75f,1f), HeatPoint(-0.5f,0.05f,0.4f,0.9f),
    HeatPoint(0.5f,0.05f,0.25f,0.9f), HeatPoint(0f,0.65f,0.35f,0.9f))
