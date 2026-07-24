package com.facesym.ai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.*

@Entity(tableName = "scan_results")
data class ScanResult(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val asymmetryScore: Float,
    val severity: String,
    val eyeAlignmentDiff: Float,
    val noseDeviation: Float,
    val lipAsymmetry: Float,
    val jawTilt: Float,
    val imagePath: String = "",
    val notes: String = "",
    val aiInsightsJson: String = "[]",
    val detailsJson: String = "[]",
    val heatmapJson: String = "[]"
) {
    val dateFormatted: String
        get() = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))

    val timeFormatted: String
        get() = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestamp))

    val aiInsights: List<String>
        get() = try {
            val list = mutableListOf<String>()
            if (aiInsightsJson.length > 2) {
                aiInsightsJson.trim('[', ']').split(",").forEach {
                    val clean = it.trim().trim('"')
                    if (clean.isNotEmpty()) list.add(clean)
                }
            }
            list
        } catch (e: Exception) { emptyList() }

    val details: List<AsymmetryDetail>
        get() = listOf(
            AsymmetryDetail("Eyes", "👁", eyeAlignmentDiff,
                "${eyeAlignmentDiff.toInt()}° alignment difference",
                generateInsight("eye", eyeAlignmentDiff)),
            AsymmetryDetail("Nose", "👃", noseDeviation,
                "${noseDeviation.toInt()}° deviation angle",
                generateInsight("nose", noseDeviation)),
            AsymmetryDetail("Lips", "👄", lipAsymmetry,
                "${lipAsymmetry.toInt()}% asymmetry",
                generateInsight("lip", lipAsymmetry)),
            AsymmetryDetail("Jaw", "🦷", jawTilt,
                "${jawTilt.toInt()}° tilt measurement",
                generateInsight("jaw", jawTilt))
        )

    val heatmapData: List<Any>
        get() = emptyList()

    private fun generateInsight(region: String, value: Float): String {
        return when {
            value < 20f -> "The $region region shows excellent symmetry."
            value < 40f -> "Minor $region asymmetry detected — very common and natural."
            value < 60f -> "Moderate $region deviation noted. Likely natural variation."
            else -> "Notable $region asymmetry. Consider professional evaluation."
        }
    }
}

data class AsymmetryDetail(
    val name: String,
    val icon: String,
    val value: Float,
    val measurement: String,
    val insight: String
)

data class FaceLandmark(
    val x: Float,
    val y: Float,
    val z: Float = 0f
)

data class AsymmetryResult(
    val score: Float,
    val severity: String,
    val eyeDiff: Float,
    val noseDev: Float,
    val lipAsym: Float,
    val jawTilt: Float,
    val insights: List<String>,
    val landmarks: List<FaceLandmark>
)

data class AppSettings(
    val onDeviceOnly: Boolean = true,
    val saveFaceData: Boolean = false,
    val cloudSync: Boolean = false,
    val autoCapture: Boolean = true,
    val showLandmarks: Boolean = true,
    val healthWarnings: Boolean = true,
    val hapticFeedback: Boolean = true
)
