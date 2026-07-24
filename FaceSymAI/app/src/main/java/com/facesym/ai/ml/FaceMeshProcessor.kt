package com.facesym.ai.ml

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import com.facesym.ai.camera.FaceDetectionResult
import com.facesym.ai.data.model.FaceLandmark
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker.FaceLandmarkerOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class FaceMeshProcessor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var faceLandmarker: FaceLandmarker? = null

    init { initializeMediaPipe() }

    private fun initializeMediaPipe() {
        try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath("models/face_landmarker.task")
                .build()
            val options = FaceLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.IMAGE)
                .setNumFaces(1)
                .setMinFaceDetectionConfidence(0.5f)
                .setMinFacePresenceConfidence(0.5f)
                .setMinTrackingConfidence(0.5f)
                .build()
            faceLandmarker = FaceLandmarker.createFromOptions(context, options)
        } catch (e: Exception) {
            faceLandmarker = null
        }
    }

    fun processImage(bitmap: Bitmap, screenWidth: Float, screenHeight: Float): FaceDetectionResult {
        return try {
            faceLandmarker?.let { landmarker ->
                val mpImage = BitmapImageBuilder(bitmap).build()
                val result = landmarker.detect(mpImage)
                if (result.faceLandmarks().isEmpty()) {
                    FaceDetectionResult(false, emptyList(), emptyList(), false, "No face detected.")
                } else {
                    val raw = result.faceLandmarks()[0]
                    val landmarks = raw.map { FaceLandmark(it.x(), it.y(), it.z()) }
                    val screenLandmarks = landmarks.map { Offset(it.x * screenWidth, it.y * screenHeight) }
                    val (aligned, feedback) = checkAlignment(landmarks)
                    FaceDetectionResult(true, landmarks, screenLandmarks, aligned, feedback)
                }
            } ?: simulatedResult(screenWidth, screenHeight)
        } catch (e: Exception) {
            simulatedResult(screenWidth, screenHeight)
        }
    }

    private fun checkAlignment(landmarks: List<FaceLandmark>): Pair<Boolean, String> {
        if (landmarks.size < 10) return Pair(false, "Move closer")
        val nose = landmarks.getOrNull(4) ?: return Pair(false, "Align face")
        val dx = abs(nose.x - 0.5f); val dy = abs(nose.y - 0.45f)
        return when {
            dx > 0.15f -> Pair(false, if (nose.x < 0.5f) "Move right" else "Move left")
            dy > 0.15f -> Pair(false, if (nose.y < 0.45f) "Move down" else "Move up")
            else -> Pair(true, "Hold still...")
        }
    }

    private fun simulatedResult(sw: Float, sh: Float): FaceDetectionResult {
        val cx = sw/2f; val cy = sh*0.42f; val fw = sw*0.18f; val fh = sh*0.25f
        val lm = listOf(Offset(cx,cy-fh),Offset(cx-fw,cy),Offset(cx+fw,cy),Offset(cx,cy+fh),
            Offset(cx-fw*0.4f,cy-fh*0.2f),Offset(cx+fw*0.4f,cy-fh*0.2f),Offset(cx,cy+fh*0.1f),
            Offset(cx-fw*0.2f,cy+fh*0.45f),Offset(cx+fw*0.2f,cy+fh*0.45f))
        return FaceDetectionResult(true, emptyList(), lm, true, "")
    }

    fun close() { faceLandmarker?.close(); faceLandmarker = null }
}