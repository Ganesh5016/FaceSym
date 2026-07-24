package com.facesym.ai.camera

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.compose.ui.geometry.Offset
import com.facesym.ai.data.model.FaceLandmark
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

/**
 * CameraX ImageAnalysis.Analyzer that converts frames to Bitmap
 * and delegates to the ML pipeline.
 */
class FaceAnalyzer(
    private val onResult: (AnalysisFrame) -> Unit
) : ImageAnalysis.Analyzer {

    override fun analyze(image: ImageProxy) {
        val bitmap = image.toBitmap()
        if (bitmap != null) {
            onResult(AnalysisFrame(bitmap, image.imageInfo.rotationDegrees))
        }
        image.close()
    }

    private fun ImageProxy.toBitmap(): Bitmap? {
        return try {
            val yBuffer = planes[0].buffer
            val uBuffer = planes[1].buffer
            val vBuffer = planes[2].buffer
            val ySize = yBuffer.remaining()
            val uSize = uBuffer.remaining()
            val vSize = vBuffer.remaining()
            val nv21 = ByteArray(ySize + uSize + vSize)
            yBuffer.get(nv21, 0, ySize)
            vBuffer.get(nv21, ySize, vSize)
            uBuffer.get(nv21, ySize + vSize, uSize)
            val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
            val out = ByteArrayOutputStream()
            yuvImage.compressToJpeg(Rect(0, 0, width, height), 80, out)
            val imageBytes = out.toByteArray()
            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
        } catch (e: Exception) {
            null
        }
    }
}

data class AnalysisFrame(
    val bitmap: Bitmap,
    val rotation: Int
)

/**
 * Result of MediaPipe face landmark detection on one frame.
 */
data class FaceDetectionResult(
    val detected: Boolean,
    val landmarks: List<FaceLandmark>,
    val screenLandmarks: List<Offset>,
    val faceAligned: Boolean,
    val feedback: String
)
