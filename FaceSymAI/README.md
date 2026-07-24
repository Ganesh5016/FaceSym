# FaceSym AI – Facial Asymmetry Detection System

![FaceSym AI Banner](docs/banner.png)

> **Advanced on-device AI-powered facial asymmetry analysis with a premium futuristic UI.**

---

## 📱 App Overview

FaceSym AI is a full-featured Android application that uses **MediaPipe Face Mesh** (468 landmarks) and **TensorFlow Lite** to analyze facial asymmetry in real time — 100% on-device, no cloud required.

---

## 🏗️ Architecture

```
com.facesym.ai/
├── camera/
│   └── FaceAnalyzer.kt          # CameraX ImageAnalysis adapter
├── data/
│   ├── local/
│   │   ├── Database.kt          # Room DB + DAO
│   │   └── ScanRepository.kt   # Data repository
│   └── model/
│       └── Models.kt            # ScanResult, AsymmetryDetail, etc.
├── di/
│   └── AppModule.kt             # Hilt DI module
├── ml/
│   ├── FaceMeshProcessor.kt    # MediaPipe integration
│   └── AsymmetryAnalyzer.kt   # TFLite + geometric analysis
├── ui/
│   ├── components/
│   │   └── UiComponents.kt     # GlassCard, NeonButton, ScoreRing, etc.
│   ├── screens/
│   │   ├── SplashScreen.kt
│   │   ├── OnboardingScreen.kt
│   │   ├── HomeScreen.kt
│   │   ├── CameraScreen.kt
│   │   ├── ResultScreen.kt
│   │   ├── HeatmapScreen.kt
│   │   ├── VisualizationScreen.kt
│   │   ├── ProgressScreen.kt
│   │   └── SettingsScreen.kt
│   ├── theme/
│   │   └── Theme.kt             # Dark futuristic theme, colors, typography
│   ├── viewmodel/
│   │   └── ViewModels.kt        # MVVM ViewModels (Hilt)
│   └── Navigation.kt            # NavHost + routes
├── utils/
│   └── PDFExporter.kt           # iText PDF generation & sharing
├── FaceSymApp.kt                # @HiltAndroidApp Application
└── MainActivity.kt
```

---

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- Android SDK 35
- Min SDK 26 (Android 8.0)
- A device/emulator with a front camera

### Setup Steps

**1. Clone the repository**
```bash
git clone https://github.com/yourname/FaceSymAI.git
cd FaceSymAI
```

**2. Add MediaPipe model**

Download `face_landmarker.task` from the MediaPipe model repo:
```
https://storage.googleapis.com/mediapipe-models/face_landmarker/face_landmarker/float16/1/face_landmarker.task
```
Place it in: `app/src/main/assets/models/face_landmarker.task`

**3. (Optional) Add TFLite model**

Place your `asymmetry_model.tflite` in: `app/src/main/assets/models/`

If no model is provided, the app falls back to geometric landmark analysis.

**4. (Optional) Firebase setup**

- Create a Firebase project at https://console.firebase.google.com
- Download `google-services.json` → place in `app/`
- Uncomment Firebase dependencies in `build.gradle.kts`

**5. Build and run**
```bash
./gradlew assembleDebug
```

---

## 🎨 UI Design System

| Token             | Value              | Usage                        |
|-------------------|--------------------|------------------------------|
| `DeepSpace`       | `#030812`          | Primary background           |
| `SpaceNavy`       | `#060E1F`          | Surface / card background    |
| `NeonBlue`        | `#00D4FF`          | Primary accent               |
| `NeonPurple`      | `#9B59FF`          | Secondary accent             |
| `NeonCyan`        | `#00FFDD`          | Tertiary / symmetry lines    |
| `NeonPink`        | `#FF2D7E`          | Highlight / CTAs             |
| `SeverityLow`     | `#00E676`          | Score 0–29%                  |
| `SeverityMed`     | `#FFAB00`          | Score 30–59%                 |
| `SeverityHigh`    | `#FF1744`          | Score 60–100%                |

### Key Components

- **`GlassCard`** – Glassmorphism container with animated gradient border
- **`NeonButton`** – Glowing CTA button with pulsing border
- **`ScoreRing`** – Animated circular progress for asymmetry score
- **`SeverityBadge`** – Color-coded severity indicator with pulse animation
- **`ScanningAnimation`** – Moving scan line overlay
- **`ParticleBackground`** – Animated particle + grid background
- **`NeonProgressBar`** – Slim glowing progress bar
- **`MetricCard`** – Glassmorphism metric display card

---

## 🧠 AI Pipeline

```
Camera Frame
     │
     ▼
FaceAnalyzer (CameraX)
     │
     ▼
FaceMeshProcessor (MediaPipe)
  → 468 facial landmarks
  → Alignment check
     │
     ▼
AsymmetryAnalyzer
  ├─ Geometric Analysis (70%)
  │   ├─ Eye alignment angle
  │   ├─ Nose deviation from axis
  │   ├─ Lip height difference
  │   └─ Jaw tilt measurement
  └─ TFLite Deep Learning (30%)
      └─ MobileNetV2 / EfficientNet Lite
     │
     ▼
AsymmetryResult
  ├─ Score: 0–100%
  ├─ Severity: Low / Moderate / High
  ├─ Per-region breakdown
  └─ AI insights (explainable)
     │
     ▼
Room DB → UI
```

---

## 📊 Screens

| Screen              | Description                                              |
|---------------------|----------------------------------------------------------|
| Splash              | Animated logo with rotating face mesh + scan effect      |
| Onboarding (×4)    | Illustrated feature walkthrough with page indicators     |
| Home Dashboard      | Recent scans, quick stats, feature cards                 |
| Camera              | Live preview with oval guide, landmarks, scan line       |
| Analysis Result     | Score ring, metrics, AI insights, export options         |
| Heatmap View        | Color-coded heat overlay on face regions                 |
| 3D Visualization    | Drag-to-rotate 3D face mesh with asymmetry coloring      |
| Progress Dashboard  | Trend chart, scan history timeline                       |
| Settings & Privacy  | Privacy toggles, data management, disclaimer             |

---

## 🔒 Privacy

- ✅ All ML inference runs **on-device**
- ✅ No images are uploaded without explicit user consent
- ✅ Face data excluded from Android cloud backup by default
- ✅ Optional encrypted Firebase sync (opt-in only)
- ✅ Clear in-app medical disclaimer on all result screens

---

## 📄 Export

- PDF report generated with iTextPDF
- Includes: asymmetry score, severity, per-region metrics, AI insights, disclaimer
- Shareable via Android share sheet (WhatsApp, Email, Drive, etc.)

---

## 🛠️ Tech Stack

| Layer          | Technology                          |
|----------------|-------------------------------------|
| Language       | Kotlin 2.0                          |
| UI             | Jetpack Compose + Material3         |
| Architecture   | MVVM + Clean Architecture           |
| DI             | Hilt                                |
| Navigation     | Compose Navigation                  |
| Database       | Room                                |
| Preferences    | DataStore                           |
| Camera         | CameraX                             |
| Face Detection | MediaPipe Face Landmarker           |
| ML Inference   | TensorFlow Lite + GPU delegate      |
| PDF            | iTextPDF 5                          |
| Animations     | Compose Animation + Canvas          |

---

## ⚕️ Medical Disclaimer

> **FaceSym AI is not a medical device and does not provide medical diagnoses.** All results are for informational and educational purposes only. Facial asymmetry is a normal human characteristic. Significant asymmetry detected by this app does not necessarily indicate any medical condition. Always consult a qualified healthcare professional for medical concerns.

---

## 📁 Assets Required

Place these in `app/src/main/assets/`:

```
assets/
└── models/
    ├── face_landmarker.task       ← MediaPipe model (required)
    └── asymmetry_model.tflite    ← TFLite model (optional)
```

---

## 📃 License

MIT License — see [LICENSE](LICENSE) for details.
