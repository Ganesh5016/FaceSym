/**
 * FaceSym AI - Main Application Controller
 */

class FaceSymApp {
    constructor() {
        this.currentScreen = 'auth';
        this.scans = [];
        this.currentScan = null;
        this.currentUser = JSON.parse(localStorage.getItem('facesym_user')) || null;
        this.settings = {
            onDeviceOnly: true,
            showLandmarks: true,
            saveSnapshots: true
        };
    }

    async init() {
        this.initParticleBackground();
        this.camera = window.cameraManager;
        this.camera.init();
        this.visualizer = window.visualizerManager;
        this.visualizer.init();

        if (this.currentUser) {
            await this.unlockApp();
        } else {
            this.lockApp();
        }
    }

    lockApp() {
        const navbar = document.getElementById('app-navbar');
        if (navbar) navbar.style.display = 'none';

        // Clear in-memory scans
        this.scans = [];
        this.currentScan = null;

        this.navigateTo('auth');
    }

    async unlockApp() {
        const navbar = document.getElementById('app-navbar');
        if (navbar) navbar.style.display = 'flex';

        this.renderUserBadge();
        await this.loadScans();
        this.updateDashboardUI();

        if (this.scans.length > 0) {
            this.setScanResult(this.scans[0], false);
        } else {
            this.currentScan = null;
        }

        this.navigateTo('dashboard');
    }

    // --- USER AUTHENTICATION ENGINE ---
    renderUserBadge() {
        const container = document.getElementById('user-nav-container');
        if (!container) return;

        if (this.currentUser) {
            const initial = (this.currentUser.name || 'U').charAt(0).toUpperCase();
            container.innerHTML = `
                <div class="user-badge">
                    <div class="user-avatar">${initial}</div>
                    <span style="font-size: 0.9rem; font-weight: 600;">${this.currentUser.name.split(' ')[0]}</span>
                    <button class="neon-btn-secondary" style="padding: 0.3rem 0.6rem; font-size: 0.78rem; border-color: rgba(255,23,68,0.4); color: var(--severity-high);" onclick="event.stopPropagation(); app.handleLogout();">Sign Out</button>
                </div>
            `;
        }
    }

    switchAuthTab(tab) {
        const tabLogin = document.getElementById('tab-login');
        const tabRegister = document.getElementById('tab-register');
        const formLogin = document.getElementById('form-login');
        const formRegister = document.getElementById('form-register');

        this.hideAuthError();

        if (tab === 'login') {
            tabLogin.classList.add('active');
            tabRegister.classList.remove('active');
            formLogin.style.display = 'block';
            formRegister.style.display = 'none';
        } else {
            tabRegister.classList.add('active');
            tabLogin.classList.remove('active');
            formRegister.style.display = 'block';
            formLogin.style.display = 'none';
        }
    }

    showAuthError(msg) {
        const errDiv = document.getElementById('auth-error-msg');
        if (errDiv) {
            errDiv.innerText = msg;
            errDiv.style.display = 'block';
        }
    }

    hideAuthError() {
        const errDiv = document.getElementById('auth-error-msg');
        if (errDiv) errDiv.style.display = 'none';
    }

    async handleLogin(event) {
        event.preventDefault();
        const email = document.getElementById('login-email').value;
        const password = document.getElementById('login-password').value;

        try {
            const res = await fetch('/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password })
            });

            const data = await res.json();
            if (data.success) {
                this.currentUser = data.user;
                localStorage.setItem('facesym_user', JSON.stringify(data.user));
                await this.unlockApp();
            } else {
                this.showAuthError(data.message || 'Invalid email or password.');
            }
        } catch (err) {
            this.showAuthError("Server connection error.");
        }
    }

    async handleRegister(event) {
        event.preventDefault();
        const name = document.getElementById('reg-name').value;
        const email = document.getElementById('reg-email').value;
        const password = document.getElementById('reg-password').value;

        try {
            const res = await fetch('/api/auth/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ name, email, password })
            });

            const data = await res.json();
            if (data.success) {
                this.currentUser = data.user;
                localStorage.setItem('facesym_user', JSON.stringify(data.user));
                await this.unlockApp();
            } else {
                this.showAuthError(data.message || 'Registration failed.');
            }
        } catch (err) {
            this.showAuthError("Server connection error.");
        }
    }

    handleLogout() {
        this.currentUser = null;
        localStorage.removeItem('facesym_user');
        this.lockApp();
    }

    // --- NAVIGATION ENGINE ---
    navigateTo(screenId) {
        if (!this.currentUser && screenId !== 'auth') {
            this.lockApp();
            return;
        }

        document.querySelectorAll('.screen-view').forEach(el => el.classList.remove('active'));
        document.querySelectorAll('.nav-btn').forEach(btn => btn.classList.remove('active'));

        const targetScreen = document.getElementById(`screen-${screenId}`);
        const targetBtn = document.querySelector(`.nav-btn[data-screen="${screenId}"]`);

        if (targetScreen) targetScreen.classList.add('active');
        if (targetBtn) targetBtn.classList.add('active');

        this.currentScreen = screenId;

        if (screenId === 'heatmap') {
            setTimeout(() => this.visualizer.renderHeatmap(this.currentScan), 100);
        } else if (screenId === 'mesh') {
            setTimeout(() => this.visualizer.render3DMesh(this.currentScan), 100);
        } else if (screenId === 'history') {
            setTimeout(() => {
                this.renderHistoryList();
                this.visualizer.renderTrendChart(this.scans);
            }, 100);
        }
    }

    // --- DATA PERSISTENCE (STRICT USER ISOLATION) ---
    async loadScans() {
        if (!this.currentUser || !this.currentUser.id) {
            this.scans = [];
            return;
        }
        try {
            const res = await fetch(`/api/scans?userId=${encodeURIComponent(this.currentUser.id)}`);
            const data = await res.json();
            if (data.success) {
                this.scans = data.scans;
            }
        } catch (e) {
            console.warn("Could not fetch scans for user from server API", e);
        }
    }

    async saveCurrentScan() {
        if (!this.currentScan || !this.currentUser) return;
        try {
            const payload = {
                ...this.currentScan,
                userId: this.currentUser.id
            };
            const res = await fetch('/api/scans', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            const data = await res.json();
            if (data.success) {
                this.scans.unshift(data.scan);
                this.updateDashboardUI();
                alert("Scan saved to your account history!");
                this.navigateTo('result');
            }
        } catch (e) {
            alert("Error saving scan: " + e.message);
        }
    }

    async deleteScan(id) {
        try {
            await fetch(`/api/scans/${id}`, { method: 'DELETE' });
            this.scans = this.scans.filter(s => s.id !== id);
            this.renderHistoryList();
            this.visualizer.renderTrendChart(this.scans);
            this.updateDashboardUI();
        } catch (e) {
            console.error("Delete error:", e);
        }
    }

    async clearHistory() {
        if (!this.currentUser) return;
        if (!confirm("Are you sure you want to clear your saved scan history?")) return;
        try {
            await fetch(`/api/scans?userId=${encodeURIComponent(this.currentUser.id)}`, { method: 'DELETE' });
            this.scans = [];
            this.renderHistoryList();
            this.visualizer.renderTrendChart(this.scans);
            this.updateDashboardUI();
        } catch (e) {
            console.error("Clear history error:", e);
        }
    }

    setScanResult(scan, navigate = true) {
        this.currentScan = scan;
        if (!scan) return;

        const ring = document.getElementById('res-score-ring');
        const num = document.getElementById('res-score-num');
        const badge = document.getElementById('res-severity-badge');

        if (num) num.innerText = `${scan.asymmetryScore.toFixed(1)}%`;
        if (ring) {
            const offset = 440 - (440 * (scan.asymmetryScore / 100));
            ring.style.strokeDashoffset = offset;
        }
        if (badge) {
            badge.innerText = `${scan.severity} Asymmetry`;
            badge.className = `severity-badge severity-${scan.severity.toLowerCase().substring(0,3)}`;
        }

        document.getElementById('res-timestamp').innerText = `Analyzed on ${scan.dateFormatted || new Date().toLocaleDateString()}`;

        document.getElementById('res-eye-val').innerText = `${scan.eyeAlignmentDiff.toFixed(1)}°`;
        document.getElementById('res-eye-bar').style.width = `${Math.min(100, scan.eyeAlignmentDiff * 2.5)}%`;

        document.getElementById('res-nose-val').innerText = `${scan.noseDeviation.toFixed(1)}°`;
        document.getElementById('res-nose-bar').style.width = `${Math.min(100, scan.noseDeviation * 2.5)}%`;

        document.getElementById('res-lip-val').innerText = `${scan.lipAsymmetry.toFixed(1)}%`;
        document.getElementById('res-lip-bar').style.width = `${Math.min(100, scan.lipAsymmetry * 2.0)}%`;

        document.getElementById('res-jaw-val').innerText = `${scan.jawTilt.toFixed(1)}°`;
        document.getElementById('res-jaw-bar').style.width = `${Math.min(100, scan.jawTilt * 2.5)}%`;

        const list = document.getElementById('res-insights-list');
        if (list) {
            list.innerHTML = '';
            (scan.aiInsights || ['Symmetry scan completed.']).forEach(text => {
                const li = document.createElement('li');
                li.style.cssText = 'color: var(--text-primary); font-size: 0.95rem; display: flex; align-items: center; gap: 0.5rem;';
                li.innerHTML = `<span style="color: var(--neon-cyan);">▹</span> ${text}`;
                list.appendChild(li);
            });
        }

        if (navigate) this.navigateTo('result');
    }

    updateDashboardUI() {
        const latest = this.scans[0];
        if (latest) {
            document.getElementById('dash-score-num').innerText = `${latest.asymmetryScore.toFixed(1)}%`;
            const ring = document.getElementById('dash-score-ring');
            if (ring) {
                ring.style.strokeDashoffset = 440 - (440 * (latest.asymmetryScore / 100));
            }
            const badge = document.getElementById('dash-severity-badge');
            if (badge) {
                badge.innerText = `${latest.severity} Asymmetry`;
                badge.className = `severity-badge severity-${latest.severity.toLowerCase().substring(0,3)}`;
            }

            document.getElementById('dash-eye-val').innerText = `${latest.eyeAlignmentDiff.toFixed(1)}°`;
            document.getElementById('dash-nose-val').innerText = `${latest.noseDeviation.toFixed(1)}°`;
            document.getElementById('dash-lip-val').innerText = `${latest.lipAsymmetry.toFixed(1)}%`;
            document.getElementById('dash-jaw-val').innerText = `${latest.jawTilt.toFixed(1)}°`;
        } else {
            document.getElementById('dash-score-num').innerText = `--`;
            document.getElementById('dash-severity-badge').innerText = `Ready for Scan`;
            document.getElementById('dash-eye-val').innerText = `0.0°`;
            document.getElementById('dash-nose-val').innerText = `0.0°`;
            document.getElementById('dash-lip-val').innerText = `0.0%`;
            document.getElementById('dash-jaw-val').innerText = `0.0°`;
        }

        this.renderRecentHistoryList();
    }

    renderRecentHistoryList() {
        const container = document.getElementById('dash-history-list');
        if (!container) return;
        container.innerHTML = '';

        const recent = this.scans.slice(0, 3);
        if (recent.length === 0) {
            container.innerHTML = `<p style="color: var(--text-muted); font-size: 0.9rem;">No scan history recorded yet for this account.</p>`;
            return;
        }

        recent.forEach(scan => {
            const item = document.createElement('div');
            item.className = 'history-item';
            item.innerHTML = `
                <div>
                    <strong style="display: block; font-size: 1.05rem;">${scan.asymmetryScore.toFixed(1)}% Score</strong>
                    <span style="font-size: 0.82rem; color: var(--text-secondary);">${scan.dateFormatted} • ${scan.timeFormatted}</span>
                </div>
                <div style="display: flex; align-items: center; gap: 1rem;">
                    <span class="severity-badge severity-${scan.severity.toLowerCase().substring(0,3)}">${scan.severity}</span>
                    <button class="neon-btn-secondary" style="padding: 0.35rem 0.75rem; font-size: 0.8rem;" onclick="app.setScanResult(app.scans.find(s=>s.id===${scan.id}))">Inspect</button>
                </div>
            `;
            container.appendChild(item);
        });
    }

    renderHistoryList() {
        const container = document.getElementById('full-history-list');
        if (!container) return;
        container.innerHTML = '';

        if (this.scans.length === 0) {
            container.innerHTML = `<p style="color: var(--text-muted); font-size: 0.9rem; text-align: center; padding: 2rem;">No scan history recorded for this account yet.</p>`;
            return;
        }

        this.scans.forEach(scan => {
            const item = document.createElement('div');
            item.className = 'history-item';
            item.innerHTML = `
                <div>
                    <strong style="display: block; font-size: 1.1rem; color: var(--neon-cyan);">${scan.asymmetryScore.toFixed(1)}% Asymmetry Index</strong>
                    <span style="font-size: 0.85rem; color: var(--text-secondary);">${scan.dateFormatted} (${scan.timeFormatted})</span>
                </div>
                <div style="display: flex; align-items: center; gap: 0.75rem;">
                    <span class="severity-badge severity-${scan.severity.toLowerCase().substring(0,3)}">${scan.severity}</span>
                    <button class="neon-btn-secondary" style="padding: 0.4rem 0.8rem; font-size: 0.85rem;" onclick="app.setScanResult(app.scans.find(s=>s.id===${scan.id}))">View</button>
                    <button class="neon-btn-secondary" style="padding: 0.4rem 0.8rem; font-size: 0.85rem; color: var(--severity-high); border-color: rgba(255,23,68,0.3);" onclick="app.deleteScan(${scan.id})">Delete</button>
                </div>
            `;
            container.appendChild(item);
        });
    }

    triggerFileUpload() {
        const fileInput = document.getElementById('file-input');
        if (fileInput) fileInput.click();
    }

    updateSettings() {
        const landmarks = document.getElementById('setting-landmarks');
        const snapshots = document.getElementById('setting-snapshots');
        if (landmarks) this.settings.showLandmarks = landmarks.checked;
        if (snapshots) this.settings.saveSnapshots = snapshots.checked;
    }

    // --- PARTICLE BACKGROUND ANIMATION ---
    initParticleBackground() {
        const canvas = document.getElementById('particle-canvas');
        if (!canvas) return;
        const ctx = canvas.getContext('2d');

        let width = canvas.width = window.innerWidth;
        let height = canvas.height = window.innerHeight;

        window.addEventListener('resize', () => {
            width = canvas.width = window.innerWidth;
            height = canvas.height = window.innerHeight;
        });

        const particles = [];
        for (let i = 0; i < 45; i++) {
            particles.push({
                x: Math.random() * width,
                y: Math.random() * height,
                vx: (Math.random() - 0.5) * 0.4,
                vy: (Math.random() - 0.5) * 0.4,
                radius: Math.random() * 2 + 1,
                alpha: Math.random() * 0.5 + 0.2
            });
        }

        const animate = () => {
            ctx.clearRect(0, 0, width, height);

            particles.forEach(p => {
                p.x += p.vx;
                p.y += p.vy;

                if (p.x < 0 || p.x > width) p.vx *= -1;
                if (p.y < 0 || p.y > height) p.vy *= -1;

                ctx.fillStyle = `rgba(0, 212, 255, ${p.alpha})`;
                ctx.beginPath();
                ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2);
                ctx.fill();
            });

            requestAnimationFrame(animate);
        };
        animate();
    }
}

window.app = new FaceSymApp();
document.addEventListener('DOMContentLoaded', () => window.app.init());
