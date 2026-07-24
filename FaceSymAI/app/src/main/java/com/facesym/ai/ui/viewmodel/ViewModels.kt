package com.facesym.ai.ui.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facesym.ai.data.local.ScanRepository
import com.facesym.ai.data.model.AppSettings
import com.facesym.ai.data.model.ScanResult
import com.facesym.ai.ml.AsymmetryAnalyzer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject

// ── HomeViewModel ─────────────────────────────────────────────────────────────
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ScanRepository
) : ViewModel() {
    val recentScans: StateFlow<List<ScanResult>> = repository
        .getRecentScans(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lastScore: StateFlow<Float?> = recentScans.map { it.firstOrNull()?.asymmetryScore }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}

// ── CameraViewModel ───────────────────────────────────────────────────────────
data class CameraUiState(
    val faceDetected: Boolean = false,
    val faceAligned: Boolean = false,
    val feedback: String = "Position your face inside the oval",
    val landmarks: List<Offset> = emptyList(),
    val isAnalyzing: Boolean = false,
    val analysisProgress: Float = 0f,
    val completedScanId: Long? = null
)

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val repository: ScanRepository,
    private val asymmetryAnalyzer: AsymmetryAnalyzer
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    // Simulate face detection ticks so UI feels alive
    init {
        viewModelScope.launch {
            delay(1500)
            _uiState.update { it.copy(faceDetected = true, feedback = "Face detected!") }
            delay(1000)
            _uiState.update { it.copy(faceAligned = true, feedback = "") }
        }
    }

    fun onFrameReady() {
        // Called each camera frame — in production wire MediaPipe here
    }

    fun captureAndAnalyze() {
        if (_uiState.value.isAnalyzing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true, analysisProgress = 0f) }

            // Animate progress bar
            val progressJob = launch {
                var p = 0f
                while (p < 0.95f) {
                    delay(40)
                    p += 0.02f
                    _uiState.update { it.copy(analysisProgress = p.coerceAtMost(0.95f)) }
                }
            }

            // Run analysis (uses simulated result when no real landmarks)
            val result = withContext(Dispatchers.Default) {
                asymmetryAnalyzer.analyze(emptyList(), null)
            }

            progressJob.cancelAndJoin()
            _uiState.update { it.copy(analysisProgress = 1f) }
            delay(300)

            val scan = ScanResult(
                asymmetryScore = result.score,
                severity = result.severity,
                eyeAlignmentDiff = result.eyeDiff,
                noseDeviation = result.noseDev,
                lipAsymmetry = result.lipAsym,
                jawTilt = result.jawTilt,
                aiInsightsJson = "[" + result.insights.joinToString(",") { "\"$it\"" } + "]"
            )
            val scanId = repository.saveScan(scan)
            _uiState.update { it.copy(isAnalyzing = false, completedScanId = scanId) }
        }
    }
}

// ── ResultViewModel ───────────────────────────────────────────────────────────
@HiltViewModel
class ResultViewModel @Inject constructor(
    private val repository: ScanRepository
) : ViewModel() {
    private val _scan = MutableStateFlow<ScanResult?>(null)
    val scan: StateFlow<ScanResult?> = _scan.asStateFlow()

    fun loadScan(id: Long) {
        viewModelScope.launch { _scan.value = repository.getScanById(id) }
    }

    fun exportPDF() { /* TODO: wire PDFExporter */ }
}

// ── HeatmapViewModel ──────────────────────────────────────────────────────────
@HiltViewModel
class HeatmapViewModel @Inject constructor(
    private val repository: ScanRepository
) : ViewModel() {
    private val _scan = MutableStateFlow<ScanResult?>(null)
    val scan: StateFlow<ScanResult?> = _scan.asStateFlow()

    fun loadScan(id: Long) {
        viewModelScope.launch { _scan.value = repository.getScanById(id) }
    }
}

// ── ProgressViewModel ─────────────────────────────────────────────────────────
@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val repository: ScanRepository
) : ViewModel() {
    val allScans: StateFlow<List<ScanResult>> = repository
        .getAllScans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

// ── SettingsViewModel ─────────────────────────────────────────────────────────
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: ScanRepository,
    private val dataStore: DataStore<androidx.datastore.preferences.core.Preferences>
) : ViewModel() {

    private val PREF_ON_DEVICE = booleanPreferencesKey("on_device_only")
    private val PREF_SAVE_FACE = booleanPreferencesKey("save_face_data")
    private val PREF_CLOUD     = booleanPreferencesKey("cloud_sync")
    private val PREF_AUTO_CAP  = booleanPreferencesKey("auto_capture")
    private val PREF_LANDMARKS = booleanPreferencesKey("show_landmarks")
    private val PREF_WARNINGS  = booleanPreferencesKey("health_warnings")
    private val PREF_HAPTIC    = booleanPreferencesKey("haptic_feedback")

    val settings: StateFlow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            onDeviceOnly   = prefs[PREF_ON_DEVICE]  ?: true,
            saveFaceData   = prefs[PREF_SAVE_FACE]   ?: false,
            cloudSync      = prefs[PREF_CLOUD]        ?: false,
            autoCapture    = prefs[PREF_AUTO_CAP]     ?: true,
            showLandmarks  = prefs[PREF_LANDMARKS]    ?: true,
            healthWarnings = prefs[PREF_WARNINGS]     ?: true,
            hapticFeedback = prefs[PREF_HAPTIC]       ?: true
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private fun toggle(key: Preferences.Key<Boolean>, value: Boolean) {
        viewModelScope.launch { dataStore.edit { it[key] = value } }
    }

    fun setOnDeviceOnly(v: Boolean)  = toggle(PREF_ON_DEVICE, v)
    fun setSaveFaceData(v: Boolean)  = toggle(PREF_SAVE_FACE, v)
    fun setCloudSync(v: Boolean)     = toggle(PREF_CLOUD, v)
    fun setAutoCapture(v: Boolean)   = toggle(PREF_AUTO_CAP, v)
    fun setShowLandmarks(v: Boolean) = toggle(PREF_LANDMARKS, v)
    fun setHealthWarnings(v: Boolean)= toggle(PREF_WARNINGS, v)
    fun setHapticFeedback(v: Boolean)= toggle(PREF_HAPTIC, v)

    fun clearHistory() { viewModelScope.launch { repository.clearAll() } }
    fun exportAllData() { /* TODO */ }
}