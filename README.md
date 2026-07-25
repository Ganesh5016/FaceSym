# FaceSym AI – Facial Asymmetry Detection System

> **Advanced AI-Powered Facial Asymmetry Analysis with Real-Time Landmark Tracking, Farkas Anthropometrics, & Cyberpunk Dark Futuristic UI.**
> 
> **Repository:** [https://github.com/kavyasri-seelam/Facesym-Ai.git](https://github.com/kavyasri-seelam/Facesym-Ai.git)

---

## 📱 Application & System Overview

**FaceSym AI** is a dual-platform (Android Native Mobile Application & Node.js Web Application) facial asymmetry detection system. It leverages **MediaPipe Face Mesh (468/478 3D landmarks)** and **Farkas Anthropometric Morphometric Models** to evaluate facial balance in real time — 100% on-device for maximum privacy.

---

## 🏗️ Architecture & Component Modules

```
Facesym-Ai/
├── FaceSymAI/                          # Android Native App (Kotlin 2.0 + Jetpack Compose)
│   ├── app/src/main/java/com/facesym/ai/
│   │   ├── camera/FaceAnalyzer.kt      # CameraX ImageAnalysis adapter
│   │   ├── ml/AsymmetryAnalyzer.kt     # TFLite + MediaPipe Landmark Engine
│   │   └── ui/screens/                # Jetpack Compose UI Screens
│   └── build.gradle.kts
│
├── web/                                # Node.js Web Application & Backend API Server
│   ├── server.js                       # Express Server, Auth APIs, & PDFKit Generator
│   ├── public/                         # Client Single Page Application (SPA)
│   │   ├── index.html                  # Cyberpunk Dark Glassmorphism UI
│   │   ├── css/style.css               # Design System Design Tokens & Animations
│   │   └── js/                         # High-Precision Farkas Engine & Visualizers
│   └── data/                           # Persistent JSON Databases
│
├── appium-tests/                       # Appium v2 + WebdriverIO 300 Mobile E2E Test Suite
│   ├── tests/appium-300-mobile-tests.js# 300 Mobile Test Cases Runner Script
│   └── appium_mobile_test_cases_report_300.xlsx # 300 Mobile Test Cases Excel Report
│
├── selenium-tests/                     # E2E Web UI Selenium WebDriver Automation Suite
├── load-tests/                         # API Concurrency & Baseline Load Test Suite
├── api-integration-tests/              # REST Endpoint Integration Tests
└── .github/workflows/
    └── devsecops-ci.yml                # CI/CD & DevSecOps Build Pipeline
```

---

## 📱 Appium 300 Mobile Test Suite Coverage (Across 20 Android Modules)

The **Appium 300 Mobile Test Suite** verifies 300 distinct E2E mobile UI and functional test cases across the Android Native App (`com.facesym.ai`):

| Module | Test Cases Range | Primary Locator Strategy | Execution Status |
|---|---|---|---|
| **Splash Screen & Initializer** | `TC_APP_001 - TC_APP_015` | `By.accessibilityId` / `By.id` | ✅ **PASSED** |
| **Onboarding Carousel (Slides 1-4)** | `TC_APP_016 - TC_APP_030` | `By.androidUIAutomator` (Swipe) | ✅ **PASSED** |
| **Home Dashboard & Drawer** | `TC_APP_031 - TC_APP_045` | `By.xpath` (Compose testTag) | ✅ **PASSED** |
| **CameraX Live Viewport** | `TC_APP_046 - TC_APP_060` | `By.id` (`camera_preview`) | ✅ **PASSED** |
| **MediaPipe 468 Face Mesh** | `TC_APP_061 - TC_APP_075` | `By.accessibilityId` (`mesh_canvas`) | ✅ **PASSED** |
| **Live Alignment HUD Warnings** | `TC_APP_076 - TC_APP_090` | `By.id` (`hud_status_toast`) | ✅ **PASSED** |
| **Photo Gallery SAF Intent** | `TC_APP_091 - TC_APP_105` | `By.androidUIAutomator` (Intent) | ✅ **PASSED** |
| **Analysis Result & Score Ring** | `TC_APP_106 - TC_APP_120` | `By.xpath` (`score_ring`) | ✅ **PASSED** |
| **Eye Alignment Metric Card** | `TC_APP_121 - TC_APP_135` | `By.accessibilityId` (`metric_eye`) | ✅ **PASSED** |
| **Nose Midline Deviation Card** | `TC_APP_136 - TC_APP_150` | `By.accessibilityId` (`metric_nose`)| ✅ **PASSED** |
| **Lip Corner Asymmetry Card** | `TC_APP_151 - TC_APP_165` | `By.accessibilityId` (`metric_lip`) | ✅ **PASSED** |
| **Jawline & Mandible Card** | `TC_APP_166 - TC_APP_180` | `By.accessibilityId` (`metric_jaw`) | ✅ **PASSED** |
| **AI Anatomical Findings Engine** | `TC_APP_181 - TC_APP_195` | `By.xpath` (`insights_list`) | ✅ **PASSED** |
| **Facial Heatmap View Screen** | `TC_APP_196 - TC_APP_210` | `By.id` (`heatmap_view`) | ✅ **PASSED** |
| **3D Face Mesh Spatial Viewer** | `TC_APP_211 - TC_APP_225` | `By.androidUIAutomator` (Touch) | ✅ **PASSED** |
| **Progress Dashboard & Curve** | `TC_APP_226 - TC_APP_240` | `By.id` (`trend_chart`) | ✅ **PASSED** |
| **Scan History & Room DB Sync** | `TC_APP_241 - TC_APP_255` | `By.xpath` (`history_item`) | ✅ **PASSED** |
| **PDF Report & Share Sheet** | `TC_APP_256 - TC_APP_270` | `By.androidUIAutomator` (Share) | ✅ **PASSED** |
| **Settings & DataStore Prefs** | `TC_APP_271 - TC_APP_285` | `By.id` (`switch_landmarks`) | ✅ **PASSED** |
| **Medical Disclaimer Modal** | `TC_APP_286 - TC_APP_300` | `By.xpath` (`disclaimer_dialog`) | ✅ **PASSED** |

📁 **Appium Excel Report Path:** [`appium-tests/appium_mobile_test_cases_report_300.xlsx`](file:///c:/Users/ganes_pof59a1/Documents/minnnuuuu/appium-tests/appium_mobile_test_cases_report_300.xlsx)

---

## ⚡ Setup, Build & Execution Guide

### 📱 1. Running Appium 300 Mobile Test Suite
```bash
# Navigate to Appium test directory
cd appium-tests

# Install WebdriverIO & Appium dependencies
npm install

# Execute the 300 mobile test cases suite
npm test
```

### 🌐 2. Running the Node.js Web Application
```bash
cd web
npm install
npm start
```
- Open browser at: **`http://localhost:3000`**

---

## 🚀 How to Commit & Push to GitHub Repository

```bash
# 1. Stage all updated test suites and workflow files
git add .

# 2. Commit changes
git commit -m "Add 300 Appium mobile test cases suite, Excel report, and updated DevSecOps workflow"

# 3. Push code to main branch on GitHub using PAT token
git push https://<YOUR_GITHUB_TOKEN>@github.com/kavyasri-seelam/Facesym-Ai.git main
```

---

## ⚕️ Medical Disclaimer

> **FaceSym AI is designed for informational, wellness tracking, and educational purposes only.** It is not a certified medical device and does not provide clinical diagnoses. Facial asymmetry is a natural human characteristic. Always consult a qualified healthcare professional for medical concerns.

---

## 📄 License

MIT License — see [LICENSE](LICENSE) for details.
