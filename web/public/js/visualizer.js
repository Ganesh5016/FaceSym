/**
 * FaceSym AI - Heatmap, 3D Mesh & Trend Visualizer Engine
 */

class VisualizerManager {
    constructor() {
        this.heatmapCanvas = null;
        this.heatmapCtx = null;
        this.meshCanvas = null;
        this.meshCtx = null;

        this.meshRotX = 0;
        this.meshRotY = 0;
        this.isDraggingMesh = false;
        this.lastMouseX = 0;
        this.lastMouseY = 0;

        this.activeZones = { eyes: true, nose: true, lips: true, jaw: true };
        this.showWireframe = true;
    }

    init() {
        this.heatmapCanvas = document.getElementById('heatmap-canvas');
        if (this.heatmapCanvas) this.heatmapCtx = this.heatmapCanvas.getContext('2d');

        this.meshCanvas = document.getElementById('mesh3d-canvas');
        if (this.meshCanvas) {
            this.meshCtx = this.meshCanvas.getContext('2d');
            this.bindMeshControls();
        }
    }

    // --- 1. HEATMAP ANALYSIS RENDERER ---
    renderHeatmap(analysis) {
        if (!this.heatmapCanvas || !this.heatmapCtx) this.init();
        const canvas = this.heatmapCanvas;
        const ctx = this.heatmapCtx;
        const width = canvas.parentElement.clientWidth || 800;
        const height = canvas.parentElement.clientHeight || 420;
        canvas.width = width;
        canvas.height = height;

        ctx.clearRect(0, 0, width, height);

        // Dark ambient background
        ctx.fillStyle = '#030812';
        ctx.fillRect(0, 0, width, height);

        const res = analysis || app.currentScan;
        const landmarks = (res && res.landmarks && res.landmarks.length > 0) ? res.landmarks : this.getSyntheticLandmarks();

        // Draw face grid background
        ctx.strokeStyle = 'rgba(0, 212, 255, 0.08)';
        ctx.lineWidth = 1;
        for (let x = 0; x < width; x += 40) {
            ctx.beginPath(); ctx.moveTo(x, 0); ctx.lineTo(x, height); ctx.stroke();
        }
        for (let y = 0; y < height; y += 40) {
            ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(width, y); ctx.stroke();
        }

        // Draw anatomical facial heat zones
        const drawHeatSpot = (x, y, radius, intensity, colorStop) => {
            const grad = ctx.createRadialGradient(x, y, 0, x, y, radius);
            grad.addColorStop(0, colorStop);
            grad.addColorStop(1, 'rgba(0,0,0,0)');
            ctx.fillStyle = grad;
            ctx.beginPath();
            ctx.arc(x, y, radius, 0, Math.PI * 2);
            ctx.fill();
        };

        const getSeverityColor = (score) => {
            if (score < 20) return 'rgba(0, 230, 118, 0.65)';
            if (score < 50) return 'rgba(255, 171, 0, 0.75)';
            return 'rgba(255, 23, 68, 0.85)';
        };

        const eyeVal = res ? res.eyeAlignmentDiff : 15;
        const noseVal = res ? res.noseDeviation : 10;
        const lipVal = res ? res.lipAsymmetry : 20;
        const jawVal = res ? res.jawTilt : 12;

        const centerX = width / 2;
        const centerY = height / 2;

        if (this.activeZones.eyes) {
            drawHeatSpot(centerX - 90, centerY - 60, 65, eyeVal, getSeverityColor(eyeVal));
            drawHeatSpot(centerX + 90, centerY - 60, 65, eyeVal, getSeverityColor(eyeVal));
        }

        if (this.activeZones.nose) {
            drawHeatSpot(centerX, centerY, 55, noseVal, getSeverityColor(noseVal));
        }

        if (this.activeZones.lips) {
            drawHeatSpot(centerX, centerY + 65, 60, lipVal, getSeverityColor(lipVal));
        }

        if (this.activeZones.jaw) {
            drawHeatSpot(centerX - 110, centerY + 110, 50, jawVal, getSeverityColor(jawVal));
            drawHeatSpot(centerX + 110, centerY + 110, 50, jawVal, getSeverityColor(jawVal));
        }

        // Overlay landmark mesh wireframe on heatmap
        ctx.strokeStyle = 'rgba(255, 255, 255, 0.3)';
        ctx.lineWidth = 1;
        landmarks.forEach((pt, i) => {
            const px = (pt.x * width * 0.5) + (width * 0.25);
            const py = (pt.y * height * 0.8) + (height * 0.1);
            if (i % 8 === 0) {
                ctx.beginPath();
                ctx.arc(px, py, 2, 0, Math.PI * 2);
                ctx.fillStyle = '#00FFDD';
                ctx.fill();
            }
        });
    }

    toggleHeatmapZone(zone) {
        this.activeZones[zone] = !this.activeZones[zone];
        this.renderHeatmap();
    }

    // --- 2. 3D INTERACTIVE MESH VISUALIZER ---
    bindMeshControls() {
        const canvas = this.meshCanvas;
        canvas.addEventListener('mousedown', (e) => {
            this.isDraggingMesh = true;
            this.lastMouseX = e.clientX;
            this.lastMouseY = e.clientY;
        });

        window.addEventListener('mouseup', () => this.isDraggingMesh = false);

        canvas.addEventListener('mousemove', (e) => {
            if (!this.isDraggingMesh) return;
            const deltaX = e.clientX - this.lastMouseX;
            const deltaY = e.clientY - this.lastMouseY;
            this.meshRotY += deltaX * 0.01;
            this.meshRotX += deltaY * 0.01;
            this.lastMouseX = e.clientX;
            this.lastMouseY = e.clientY;
            this.render3DMesh();
        });
    }

    render3DMesh(analysis) {
        if (!this.meshCanvas || !this.meshCtx) this.init();
        const canvas = this.meshCanvas;
        const ctx = this.meshCtx;
        const width = canvas.parentElement.clientWidth || 800;
        const height = canvas.parentElement.clientHeight || 420;
        canvas.width = width;
        canvas.height = height;

        ctx.clearRect(0, 0, width, height);

        ctx.fillStyle = '#02050b';
        ctx.fillRect(0, 0, width, height);

        const res = analysis || app.currentScan;
        const rawPoints = (res && res.landmarks && res.landmarks.length > 0) ? res.landmarks : this.getSyntheticLandmarks();

        const cosY = Math.cos(this.meshRotY), sinY = Math.sin(this.meshRotY);
        const cosX = Math.cos(this.meshRotX), sinX = Math.sin(this.meshRotX);

        const projected = rawPoints.map((pt) => {
            // Scale and center landmark coordinates
            let x = (pt.x - 0.5) * 320;
            let y = (pt.y - 0.5) * 320;
            let z = (pt.z || 0) * 320;

            // Rotate around Y axis
            let x1 = x * cosY - z * sinY;
            let z1 = z * cosY + x * sinY;

            // Rotate around X axis
            let y2 = y * cosX - z1 * sinX;
            let z2 = z1 * cosX + y * sinX;

            return {
                x: x1 + (width / 2),
                y: y2 + (height / 2),
                z: z2
            };
        });

        // Draw connecting 3D wireframe lines
        if (this.showWireframe) {
            ctx.strokeStyle = 'rgba(0, 212, 255, 0.25)';
            ctx.lineWidth = 1;
            ctx.beginPath();
            for (let i = 0; i < projected.length - 1; i += 3) {
                ctx.moveTo(projected[i].x, projected[i].y);
                ctx.lineTo(projected[i + 1].x, projected[i + 1].y);
            }
            ctx.stroke();
        }

        // Draw 3D vertex points with depth color shading
        projected.forEach((pt, i) => {
            if (i % 3 === 0) {
                const alpha = Math.min(1.0, Math.max(0.2, (pt.z + 150) / 300));
                ctx.fillStyle = i % 2 === 0 ? `rgba(0, 255, 221, ${alpha})` : `rgba(155, 89, 255, ${alpha})`;
                ctx.beginPath();
                ctx.arc(pt.x, pt.y, 2.5, 0, Math.PI * 2);
                ctx.fill();
            }
        });

        // Control instructions overlay
        ctx.fillStyle = '#8C9BA5';
        ctx.font = '12px Outfit';
        ctx.fillText('🖱️ Drag mouse to rotate 3D facial mesh', 20, 30);
    }

    resetMeshRotation() {
        this.meshRotX = 0;
        this.meshRotY = 0;
        this.render3DMesh();
    }

    toggleMeshWireframe() {
        this.showWireframe = !this.showWireframe;
        this.render3DMesh();
    }

    // --- 3. PROGRESS TREND CHART ---
    renderTrendChart(scans) {
        const canvas = document.getElementById('trend-chart-canvas');
        if (!canvas) return;
        const ctx = canvas.getContext('2d');
        const width = canvas.parentElement.clientWidth || 800;
        const height = canvas.parentElement.clientHeight || 250;
        canvas.width = width;
        canvas.height = height;

        ctx.clearRect(0, 0, width, height);

        if (!scans || scans.length === 0) {
            ctx.fillStyle = '#8C9BA5';
            ctx.font = '14px Outfit';
            ctx.fillText('No scan history available yet.', width / 2 - 80, height / 2);
            return;
        }

        const data = [...scans].reverse();
        const padding = 40;
        const graphWidth = width - (padding * 2);
        const graphHeight = height - (padding * 2);

        // Draw Axis Lines
        ctx.strokeStyle = 'rgba(255, 255, 255, 0.1)';
        ctx.lineWidth = 1;
        ctx.beginPath();
        ctx.moveTo(padding, padding);
        ctx.lineTo(padding, height - padding);
        ctx.lineTo(width - padding, height - padding);
        ctx.stroke();

        const stepX = data.length > 1 ? graphWidth / (data.length - 1) : 0;
        const points = data.map((item, index) => {
            const score = item.asymmetryScore || 0;
            const x = padding + (index * stepX);
            const y = (height - padding) - ((score / 100) * graphHeight);
            return { x, y, score, label: item.dateFormatted };
        });

        // Draw Area Fill Gradient under line
        const grad = ctx.createLinearGradient(0, padding, 0, height - padding);
        grad.addColorStop(0, 'rgba(0, 212, 255, 0.35)');
        grad.addColorStop(1, 'rgba(0, 212, 255, 0.0)');

        ctx.fillStyle = grad;
        ctx.beginPath();
        ctx.moveTo(points[0].x, height - padding);
        points.forEach(p => ctx.lineTo(p.x, p.y));
        ctx.lineTo(points[points.length - 1].x, height - padding);
        ctx.closePath();
        ctx.fill();

        // Draw Connecting Line
        ctx.strokeStyle = '#00D4FF';
        ctx.lineWidth = 3;
        ctx.beginPath();
        points.forEach((p, i) => {
            if (i === 0) ctx.moveTo(p.x, p.y);
            else ctx.lineTo(p.x, p.y);
        });
        ctx.stroke();

        // Draw Data Point Nodes
        points.forEach(p => {
            ctx.fillStyle = '#00FFDD';
            ctx.beginPath();
            ctx.arc(p.x, p.y, 5, 0, Math.PI * 2);
            ctx.fill();

            ctx.fillStyle = '#F0F6FF';
            ctx.font = '10px Space Grotesk';
            ctx.fillText(`${p.score.toFixed(1)}%`, p.x - 12, p.y - 10);
        });
    }

    getSyntheticLandmarks() {
        const pts = [];
        for (let i = 0; i < 468; i++) {
            pts.push({
                x: 0.5 + 0.3 * Math.cos(i * 0.1),
                y: 0.5 + 0.4 * Math.sin(i * 0.1),
                z: 0.1 * Math.sin(i * 0.2)
            });
        }
        return pts;
    }
}

window.visualizerManager = new VisualizerManager();
