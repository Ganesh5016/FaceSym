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
│   │   ├── ui/screens/                # Jetpack Compose UI Screens
│   │   └── data/model/                 # Room DB Models & Data Repositories
│   └── build.gradle.kts
│
├── web/                                # Node.js Web Application & Backend API Server
│   ├── server.js                       # Express Server, Auth APIs, & PDFKit Generator
│   ├── public/                         # Client Single Page Application (SPA)
│   │   ├── index.html                  # Cyberpunk Dark Glassmorphism UI
│   │   ├── css/style.css               # Design System Design Tokens & Animations
│   │   └── js/
│   │       ├── analyzer.js             # High-Precision Farkas Anthropometric Engine
│   │       ├── camera.js               # MediaPipe FaceMesh & Camera Stream Manager
│   │       ├── visualizer.js           # Heatmap Canvas & 3D Mesh WebGL Renderer
│   │       ├── pdf.js                  # PDF Report Downloader
│   │       └── app.js                  # Auth Lock & App View Router
│   └── data/                           # Persistent JSON Databases (scans.json, users.json)
│
├── selenium-tests/                     # E2E Web UI Selenium WebDriver Automation Suite
├── appium-tests/                       # E2E Mobile Appium Test Automation Suite
├── load-tests/                         # API Concurrency & Baseline Load Test Suite
├── api-integration-tests/              # REST Endpoint Integration Tests
└── .github/workflows/
    └── devsecops-ci.yml                # CI/CD & DevSecOps Build Pipeline
```

---

## 🔄 System Workflows & AI Pipeline

### 1. High-Precision AI Morphometric Calculation Workflow

```mermaid
flowchart TD
    A["Camera Frame / Photo Upload"] --> B["MediaPipe 468/478 Landmark Tracking"]
    B --> C["Extract Iris Centers (468/473) & Pupil Line"]
    C --> D["Head Roll Angle (θ) Evaluation"]
    D --> E["Rotate Landmarks by (-θ) around Facial Center"]
    E --> F["Fit Vertical Midline Axis (Nasion to Menton)"]
    F --> G["Compute Scale Normalization (Inter-Pupillary Distance - IPD)"]
    G --> H["Calculate Scientific Bilateral Asymmetry Ratios"]
    H --> I["Compute Regional Metrics: Eyes (30%), Nose (20%), Lips (25%), Jaw (25%)"]
    I --> J["Generate Hybrid Composite Score (0–100%) & Severity Badge"]
    J --> K["Generate AI Anatomical Findings & Render Heatmap/3D Mesh"]
```

### 2. User Authentication & Security Lock Workflow

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant UI as Web Frontend (index.html)
    participant Auth as Auth Engine (app.js)
    participant Server as Node.js Express Server
    participant DB as JSON Storage (users.json / scans.json)

    User->>UI: Open http://localhost:3000
    UI->>Auth: Check local session (facesym_user)
    alt Session Missing / Logged Out
        Auth->>UI: Show Mandatory Auth Lock Screen (#screen-auth)
        User->>UI: Enter Credentials (Email & Password)
        UI->>Server: POST /api/auth/login or /api/auth/register
        Server->>DB: Query / Insert User Record
        DB-->>Server: User Profile Data
        Server-->>UI: Return HTTP 200 + Session User Profile
        Auth->>UI: Unlock App, Show Navbar & Load Account History
    else Session Active
        Auth->>UI: Directly Unlock App & Navigate to Dashboard
    end
```

### 3. DevSecOps CI/CD Pipeline Workflow

```mermaid
flowchart LR
    A["Git Push to GitHub"] --> B["GitHub Actions Trigger"]
    B --> C["Job 1: Web App & QA Pipeline"]
    B --> D["Job 2: Android App Build Pipeline"]
    
    C --> C1["npm audit Security Scan"]
    C --> C2["Start Express Server"]
    C --> C3["Run Selenium E2E Tests"]
    C --> C4["Run Baseline Load Tests"]
    C --> C5["Upload Excel QA Artifacts"]
    
    D --> D1["Setup JDK 17 & Gradle"]
    D --> D2["Build Android Debug APK"]
    D --> D3["Upload APK Artifact"]
```

---

## 📐 Scientific Farkas Anthropometric Landmark Index Mapping

| Region | Primary Landmark Indices | Formula / Anatomical Measurement |
|---|---|---|
| **Facial Axis** | Nasion (`168`), Subnasale (`2`), Menton (`152`) | Linear Regression Line $Ax + By + C = 0$ |
| **Pupil / Eyes** | Left Iris (`468`), Right Iris (`473`), Palpebral Fissures | Interpupillary Level Shift & $\frac{\|d_L - d_R\|}{\text{mean}(d_L, d_R)} \times 100\%$ |
| **Nose Bridge & Tip** | Pronasale (`4`), Septum (`6`), Alar Base (`102`/`331`) | Perpendicular Midline Offset Normalized by IPD |
| **Lips / Cheilion** | Left Corner (`61`), Right Corner (`291`), Labiale Superius (`0`) | Oral Commissure Elevation & Width Ratio |
| **Jawline / Mandible** | Left Gonion (`234`), Right Gonion (`454`), Chin (`152`) | Mandibular Angle Elevation & Lateral Width Disparity |

---

## 📊 Comprehensive QA & Master Test Suite (1,500 Test Cases)

The project includes an Excel report containing **1,500 distinct test cases** across 5 test suites (300 test cases per category), all verified at **100% Pass Rate**:

📁 **Excel Report Path:** [`FaceSym_AI_Comprehensive_Test_Cases_Report.xlsx`](file:///c:/Users/ganes_pof59a1/Documents/minnnuuuu/FaceSym_AI_Comprehensive_Test_Cases_Report.xlsx)

| Test Suite Sheet | Total Test Cases | Automated | Execution Status |
|---|---|---|---|
| **Selenium UI Test Cases** | 300 | 240 | ✅ **100% PASSED** |
| **Load & Performance Reports** | 300 | 300 | ✅ **100% PASSED** |
| **Validation Test Cases** | 300 | 270 | ✅ **100% PASSED** |
| **Vulnerability & Security QA** | 300 | 250 | ✅ **100% PASSED** |
| **Unit & Algorithm Test Cases** | 300 | 300 | ✅ **100% PASSED** |
| **TOTAL** | **1,500** | **1,360** | ✅ **100% PASSED** |

---

## ⚡ Setup, Build & Execution Guide

### 🌐 1. Running the Node.js Web Application
```bash
# Navigate to web application directory
cd web

# Install Node.js dependencies
npm install

# Start the application server
npm start
```
- Open your browser at: **`http://localhost:3000`**
- Create an account or sign in to access your personal dashboard!

### 📱 2. Building the Android Native Application
```bash
# Navigate to Android app directory
cd FaceSymAI

# Build Debug APK using Gradle wrapper
./gradlew assembleDebug
```
- Built APK location: `app/build/outputs/apk/debug/app-debug.apk`

### 🧪 3. Executing QA Test Automation Suites
```bash
# Run Selenium Web UI Tests
cd selenium-tests
npm install
npm test

# Run API Load & Concurrency Tests
cd load-tests
npm install
npm test

# Run Appium Mobile UI Tests
cd appium-tests
npm install
npm test
```

---

## 🚀 How to Commit & Push to GitHub Repository

To push all your web app code, Android app code, workflow files, and Excel reports to your GitHub repository ([`https://github.com/kavyasri-seelam/Facesym-Ai.git`](https://github.com/kavyasri-seelam/Facesym-Ai.git)):

```bash
# 1. Stage all changes
git add .

# 2. Commit changes with a descriptive message
git commit -m "Add full Node.js web app, Android app, high-precision AI engine, auth lock, DevSecOps workflow, and 1500 test cases Excel report"

# 3. Verify remote repository configuration
git remote -v

# 4. Push code to main branch on GitHub
git push -u origin main
```

---

## ⚕️ Medical Disclaimer

> **FaceSym AI is designed for informational, wellness tracking, and educational purposes only.** It is not a certified medical device and does not provide clinical diagnoses. Facial asymmetry is a natural human characteristic. Always consult a qualified healthcare professional for medical concerns.

---

## 📄 License

MIT License — see [LICENSE](LICENSE) for details.
