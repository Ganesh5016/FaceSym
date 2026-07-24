package com.facesym.ai.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.facesym.ai.ui.components.*
import com.facesym.ai.ui.theme.*
import com.facesym.ai.ui.viewmodel.SettingsViewModel
import androidx.compose.ui.graphics.Color

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(DeepSpace)) {
        ParticleBackground(Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            FaceSymTopBar("Settings & Privacy", "App configuration", onBack)

            SettingsSection("PRIVACY & SECURITY") {
                SettingsToggle("On-Device Processing Only",
                    "All analysis done locally. No data leaves your device.",
                    settings.onDeviceOnly, SeverityLow, viewModel::setOnDeviceOnly)
                SettingsDivider()
                SettingsToggle("Save Face Data",
                    "Store scan images locally for comparison.",
                    settings.saveFaceData, NeonBlue, viewModel::setSaveFaceData)
                SettingsDivider()
                SettingsToggle("Cloud Sync (Optional)",
                    "Encrypted backup via Firebase. Requires consent.",
                    settings.cloudSync, NeonPurple, viewModel::setCloudSync)
            }

            SettingsSection("ANALYSIS SETTINGS") {
                SettingsToggle("Auto-Capture",
                    "Automatically capture when face is stable and aligned.",
                    settings.autoCapture, NeonBlue, viewModel::setAutoCapture)
                SettingsDivider()
                SettingsToggle("Show Landmark Overlay",
                    "Display 468 facial landmarks during scanning.",
                    settings.showLandmarks, NeonCyan, viewModel::setShowLandmarks)
                SettingsDivider()
                SettingsToggle("Health Warnings",
                    "Alert when significant asymmetry is detected.",
                    settings.healthWarnings, SeverityMed, viewModel::setHealthWarnings)
            }

            SettingsSection("DISPLAY") {
                SettingsToggle("Haptic Feedback", "Vibration on scan completion.",
                    settings.hapticFeedback, NeonPurple, viewModel::setHapticFeedback)
            }

            SettingsSection("DATA MANAGEMENT") {
                SettingsAction("Clear Scan History", "Delete all saved scans", SeverityHigh) {
                    viewModel.clearHistory()
                }
                SettingsDivider()
                SettingsAction("Export All Data", "Save all scan data to file", NeonBlue) {
                    viewModel.exportAllData()
                }
            }

            SettingsSection("ABOUT") {
                SettingsInfo("Version", "1.0.0")
                SettingsDivider()
                SettingsInfo("AI Engine", "TensorFlow Lite + MediaPipe")
                SettingsDivider()
                SettingsInfo("Processing", "100% On-Device")
            }

            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                borderColor = SeverityMed.copy(alpha = 0.4f),
                backgroundColor = SeverityMed.copy(alpha = 0.05f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Medical Disclaimer", style = MaterialTheme.typography.titleMedium, color = SeverityMed)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "FaceSym AI is not a medical device and does not provide medical diagnoses. " +
                        "All results are for informational purposes only. Consult a qualified healthcare " +
                        "professional for any medical concerns.",
                        style = MaterialTheme.typography.bodyMedium, color = TextSecondary
                    )
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = TextSecondary,
            modifier = Modifier.padding(bottom = 8.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(content = content)
        }
    }
}

@Composable
private fun SettingsToggle(
    title: String, subtitle: String, checked: Boolean,
    color: Color, onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Switch(
            checked = checked, onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = color, checkedTrackColor = color.copy(alpha = 0.3f),
                uncheckedThumbColor = TextMuted, uncheckedTrackColor = TextMuted.copy(alpha = 0.2f)
            )
        )
    }
}

@Composable
private fun SettingsAction(title: String, subtitle: String, color: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = color)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Text(">", color = color, style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun SettingsInfo(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = NeonBlue)
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp),
        color = GlassBorder.copy(alpha = 0.3f), thickness = 0.5.dp)
}