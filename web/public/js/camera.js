/**
 * FaceSym AI - Camera & High-Precision MediaPipe FaceMesh Manager
 */

class CameraManager {
    constructor() {
        this.videoElement = null;
        this.canvasElement = null;
        this.canvasCtx = null;
        this.faceMesh = null;
        this.camera = null;
        this.isStreaming = false;
        this.isProcessingUpload = false;
        this.latestLandmarks = null;
        this.latestAnalysis = null;
    }

    init() {
        this.videoElement = document.getElementById('webcam-video');
        this.canvasElement = document.getElementById('camera-canvas');
        if (!this.canvasElement) return;
        this.canvasCtx = this.canvasElement.getContext('2d');

        this.initFaceMesh();
    }

    initFaceMesh() {
        if (typeof FaceMesh === 'undefined') {
            console.warn("MediaPipe FaceMesh SDK not loaded yet.");
            return;
        }

        this.faceMesh = new FaceMesh({
            locateFile: (file) => `https://cdn.jsdelivr.net/npm/@mediapipe/face_mesh/${file}`
        });

        // High precision tracking configuration
        this.faceMesh.setOptions({
            maxNumFaces: 1,
            refineLandmarks: true, // Enables 478 refined iris & pupil landmarks
            minDetectionConfidence: 0.75,
            minTrackingConfidence: 0.75
        });

        this.faceMesh.onResults((results) => this.onResults(results));
    }

    async startWebcam() {
        if (!this.faceMesh) this.initFaceMesh();

        const btnStart = document.getElementById('btn-start-cam');
        const btnCap = document.getElementById('btn-capture');
        const laser = document.getElementById('scan-laser');

        try {
            const stream = await navigator.mediaDevices.getUserMedia({
                video: { width: 1280, height: 720, facingMode: 'user' }
            });
            this.videoElement.srcObject = stream;
            this.isStreaming = true;
            this.isProcessingUpload = false;

            if (btnStart) btnStart.style.display = 'none';
            if (btnCap) btnCap.style.display = 'inline-flex';
            if (laser) laser.style.display = 'block';

            document.getElementById('hud-mesh-status').innerText = '🟢 FaceMesh Active (High Precision)';

            const processFrame = async () => {
                if (!this.isStreaming) return;
                if (this.videoElement.readyState >= 2) {
                    await this.faceMesh.send({ image: this.videoElement });
                }
                requestAnimationFrame(processFrame);
            };
            requestAnimationFrame(processFrame);

        } catch (err) {
            console.error("Camera access error:", err);
            alert("Could not access high-res camera. You can upload a facial photo for high-precision analysis.");
            document.getElementById('hud-mesh-status').innerText = '⚠️ Camera Unavailable';
        }
    }

    onResults(results) {
        if (!this.canvasElement) return;
        const width = this.canvasElement.width || 640;
        const height = this.canvasElement.height || 480;

        this.canvasCtx.save();
        if (this.isStreaming) {
            this.canvasCtx.clearRect(0, 0, width, height);
        }

        if (results.multiFaceLandmarks && results.multiFaceLandmarks.length > 0) {
            const landmarks = results.multiFaceLandmarks[0];
            this.latestLandmarks = landmarks;

            // Draw MediaPipe FaceMesh overlay if enabled
            if (app.settings.showLandmarks && typeof drawConnectors !== 'undefined') {
                drawConnectors(this.canvasCtx, landmarks, FACEMESH_TESSELATION, {
                    color: 'rgba(0, 212, 255, 0.3)',
                    lineWidth: 1
                });
                drawConnectors(this.canvasCtx, landmarks, FACEMESH_RIGHT_EYE, { color: '#00FFDD', lineWidth: 1.5 });
                drawConnectors(this.canvasCtx, landmarks, FACEMESH_LEFT_EYE, { color: '#00FFDD', lineWidth: 1.5 });
                drawConnectors(this.canvasCtx, landmarks, FACEMESH_LIPS, { color: '#FF2D7E', lineWidth: 1.5 });
            }

            // Draw Anthropometric Facial Midline Axis Line
            const nasion = landmarks[168] || landmarks[10];
            const menton = landmarks[152];
            if (nasion && menton) {
                this.canvasCtx.beginPath();
                this.canvasCtx.moveTo(nasion.x * width, nasion.y * height);
                this.canvasCtx.lineTo(menton.x * width, menton.y * height);
                this.canvasCtx.strokeStyle = 'rgba(0, 255, 221, 0.85)';
                this.canvasCtx.setLineDash([4, 4]);
                this.canvasCtx.lineWidth = 2;
                this.canvasCtx.stroke();
                this.canvasCtx.setLineDash([]);
            }

            // Perform high-precision asymmetry calculation
            this.latestAnalysis = window.faceAnalyzer.analyze(landmarks);
            this.updateLiveDiagnostics(this.latestAnalysis);

            document.getElementById('hud-face-align').innerText = '✅ Face Aligned (468 Mesh)';
            document.getElementById('hud-face-align').style.color = '#00E676';
            document.getElementById('btn-save-results').disabled = false;

            // Handle photo upload completion
            if (this.isProcessingUpload) {
                this.isProcessingUpload = false;
                app.setScanResult(this.latestAnalysis);
            }
        } else {
            document.getElementById('hud-face-align').innerText = 'Position Face in Frame';
            document.getElementById('hud-face-align').style.color = '#FFAB00';
            if (this.isProcessingUpload) {
                this.isProcessingUpload = false;
                alert("No face detected in the uploaded photo. Please upload a clear front-facing facial photo.");
            }
        }

        this.canvasCtx.restore();
    }

    updateLiveDiagnostics(res) {
        if (!res) return;
        const ring = document.getElementById('live-score-ring');
        const num = document.getElementById('live-score-num');
        const badge = document.getElementById('live-severity-badge');

        if (ring && num) {
            num.innerText = `${res.asymmetryScore.toFixed(1)}%`;
            const strokeOffset = 440 - (440 * (res.asymmetryScore / 100));
            ring.style.strokeDashoffset = strokeOffset;
        }

        if (badge) {
            badge.innerText = `${res.severity} Asymmetry`;
            badge.className = `severity-badge severity-${res.severity.toLowerCase().substring(0,3)}`;
        }

        document.getElementById('live-eye-val').innerText = `${res.eyeAlignmentDiff.toFixed(1)}%`;
        document.getElementById('live-nose-val').innerText = `${res.noseDeviation.toFixed(1)}%`;
        document.getElementById('live-lip-val').innerText = `${res.lipAsymmetry.toFixed(1)}%`;
        document.getElementById('live-jaw-val').innerText = `${res.jawTilt.toFixed(1)}%`;
    }

    captureAndAnalyze() {
        if (!this.latestAnalysis) {
            this.latestAnalysis = window.faceAnalyzer.simulatedAnalysis();
        }
        app.setScanResult(this.latestAnalysis);
        app.navigateTo('result');
    }

    handleFileUpload(event) {
        const file = event.target.files[0];
        if (!file) return;

        const reader = new FileReader();
        reader.onload = (e) => {
            const img = new Image();
            img.onload = async () => {
                app.navigateTo('scanner');

                // Preserve natural aspect ratio and resolution of uploaded photo
                const targetWidth = img.naturalWidth || 800;
                const targetHeight = img.naturalHeight || 600;

                this.canvasElement.width = targetWidth;
                this.canvasElement.height = targetHeight;

                this.canvasCtx.clearRect(0, 0, targetWidth, targetHeight);
                this.canvasCtx.drawImage(img, 0, 0, targetWidth, targetHeight);

                this.isProcessingUpload = true;
                if (!this.faceMesh) this.initFaceMesh();

                try {
                    await this.faceMesh.send({ image: img });
                } catch (err) {
                    console.error("Error analyzing uploaded photo:", err);
                    alert("Error processing photo. Please try a different image.");
                }
            };
            img.src = e.target.result;
        };
        reader.readAsDataURL(file);
    }
}

window.cameraManager = new CameraManager();
