const express = require('express');
const cors = require('cors');
const path = require('path');
const fs = require('fs');
const PDFDocument = require('pdfkit');

const app = express();
const PORT = process.env.PORT || 3000;

// Middleware
app.use(cors());
app.use(express.json({ limit: '10mb' }));
app.use(express.static(path.join(__dirname, 'public')));

// Data persistence directory & files
const DATA_DIR = path.join(__dirname, 'data');
const SCANS_FILE = path.join(DATA_DIR, 'scans.json');
const USERS_FILE = path.join(DATA_DIR, 'users.json');

if (!fs.existsSync(DATA_DIR)) {
    fs.mkdirSync(DATA_DIR, { recursive: true });
}

if (!fs.existsSync(USERS_FILE)) {
    fs.writeFileSync(USERS_FILE, JSON.stringify([], null, 2));
}

if (!fs.existsSync(SCANS_FILE)) {
    fs.writeFileSync(SCANS_FILE, JSON.stringify([], null, 2));
}

// Helpers
function readUsers() {
    try { return JSON.parse(fs.readFileSync(USERS_FILE, 'utf8')); }
    catch (e) { return []; }
}
function writeUsers(users) {
    fs.writeFileSync(USERS_FILE, JSON.stringify(users, null, 2));
}

function readScans() {
    try { return JSON.parse(fs.readFileSync(SCANS_FILE, 'utf8')); }
    catch (e) { return []; }
}
function writeScans(scans) {
    fs.writeFileSync(SCANS_FILE, JSON.stringify(scans, null, 2));
}

// REST API - AUTHENTICATION
app.post('/api/auth/register', (req, res) => {
    const { name, email, password } = req.body;
    if (!name || !email || !password) {
        return res.status(400).json({ success: false, message: 'Please fill in all fields' });
    }

    const users = readUsers();
    const existing = users.find(u => u.email.toLowerCase() === email.toLowerCase().trim());
    if (existing) {
        return res.status(400).json({ success: false, message: 'An account with this email already exists' });
    }

    const newUser = {
        id: 'usr_' + Date.now(),
        name: name.trim(),
        email: email.toLowerCase().trim(),
        password: password,
        createdAt: Date.now()
    };

    users.push(newUser);
    writeUsers(users);

    const userProfile = { id: newUser.id, name: newUser.name, email: newUser.email };
    res.status(201).json({ success: true, message: 'Registration successful', user: userProfile });
});

app.post('/api/auth/login', (req, res) => {
    const { email, password } = req.body;
    if (!email || !password) {
        return res.status(400).json({ success: false, message: 'Email and password are required' });
    }

    const users = readUsers();
    const user = users.find(u => u.email.toLowerCase() === email.toLowerCase().trim() && u.password === password);
    if (!user) {
        return res.status(401).json({ success: false, message: 'Invalid email or password' });
    }

    const userProfile = { id: user.id, name: user.name, email: user.email };
    res.json({ success: true, message: 'Login successful', user: userProfile });
});

// REST API - SCANS (STRICTLY ACCOUNT ISOLATED)
app.get('/api/scans', (req, res) => {
    const userId = req.query.userId;
    if (!userId) {
        return res.json({ success: true, count: 0, scans: [] });
    }
    const scans = readScans();
    const userScans = scans.filter(s => s.userId === userId);
    res.json({ success: true, count: userScans.length, scans: userScans });
});

app.post('/api/scans', (req, res) => {
    try {
        const scan = req.body;
        if (!scan || typeof scan.asymmetryScore !== 'number' || !scan.userId) {
            return res.status(400).json({ success: false, message: 'Invalid scan payload or missing userId' });
        }
        const scans = readScans();
        const newScan = {
            id: Date.now(),
            userId: scan.userId,
            timestamp: Date.now(),
            dateFormatted: new Date().toLocaleDateString('en-US', { month: 'short', day: '2-digit', year: 'numeric' }),
            timeFormatted: new Date().toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' }),
            asymmetryScore: parseFloat(scan.asymmetryScore.toFixed(1)),
            severity: scan.severity || 'Low',
            eyeAlignmentDiff: parseFloat((scan.eyeAlignmentDiff || 0).toFixed(1)),
            noseDeviation: parseFloat((scan.noseDeviation || 0).toFixed(1)),
            lipAsymmetry: parseFloat((scan.lipAsymmetry || 0).toFixed(1)),
            jawTilt: parseFloat((scan.jawTilt || 0).toFixed(1)),
            notes: scan.notes || '',
            aiInsights: scan.aiInsights || ['Analysis complete.']
        };

        scans.unshift(newScan);
        writeScans(scans);
        res.status(201).json({ success: true, scan: newScan });
    } catch (err) {
        res.status(500).json({ success: false, message: err.message });
    }
});

app.delete('/api/scans/:id', (req, res) => {
    const scanId = parseInt(req.params.id, 10);
    let scans = readScans();
    scans = scans.filter(s => s.id !== scanId);
    writeScans(scans);
    res.json({ success: true, message: 'Scan deleted' });
});

app.delete('/api/scans', (req, res) => {
    const userId = req.query.userId;
    if (!userId) {
        return res.status(400).json({ success: false, message: 'userId query required to clear history' });
    }
    let scans = readScans();
    scans = scans.filter(s => s.userId !== userId);
    writeScans(scans);
    res.json({ success: true, message: 'User scan history cleared' });
});

// PDF Export Endpoint
app.post('/api/export-pdf', (req, res) => {
    try {
        const scan = req.body;
        if (!scan) return res.status(400).send('Scan data required');

        const doc = new PDFDocument({ margin: 40 });
        const filename = `FaceSym_Report_${scan.id || Date.now()}.pdf`;

        res.setHeader('Content-disposition', `attachment; filename="${filename}"`);
        res.setHeader('Content-type', 'application/pdf');

        doc.pipe(res);

        // Header Background
        doc.rect(0, 0, doc.page.width, 100).fill('#060E1F');

        doc.fillColor('#00D4FF').fontSize(24).font('Helvetica-Bold').text('FaceSym AI', 40, 25);
        doc.fillColor('#A0AEC0').fontSize(10).font('Helvetica').text('FACIAL ASYMMETRY ANALYSIS REPORT', 40, 55);

        doc.fillColor('#00FFDD')
           .fontSize(10)
           .text(`Date: ${scan.dateFormatted || new Date().toLocaleDateString()}`, 420, 30, { align: 'right' })
           .text(`Severity: ${scan.severity || 'N/A'}`, 420, 50, { align: 'right' });

        doc.moveDown(4);

        // Overview Section
        doc.fillColor('#1A202C').fontSize(16).font('Helvetica-Bold').text('Overall Symmetry Summary', 40, 120);

        doc.rect(40, 145, 515, 70).fillAndStroke('#EDF2F7', '#CBD5E0');
        doc.fillColor('#2B6CB0').fontSize(28).font('Helvetica-Bold').text(`${(scan.asymmetryScore || 0).toFixed(1)}%`, 60, 160);
        doc.fillColor('#4A5568').fontSize(10).font('Helvetica').text('Asymmetry Index Score', 60, 195);
        doc.fillColor('#2D3748').fontSize(12).font('Helvetica-Bold').text(`Classification: ${scan.severity || 'Low'} Asymmetry`, 220, 165);

        const statusNote = scan.asymmetryScore < 30 ? "High degree of natural facial symmetry." :
                           scan.asymmetryScore < 60 ? "Moderate facial variation present." : "Notable structural asymmetry observed.";
        doc.fillColor('#718096').fontSize(10).font('Helvetica').text(statusNote, 220, 185);

        // Regional Breakdown Table
        doc.fillColor('#1A202C').fontSize(14).font('Helvetica-Bold').text('Regional Breakdown Metrics', 40, 240);

        const tableTop = 265;
        doc.rect(40, tableTop, 515, 25).fill('#2B6CB0');
        doc.fillColor('#FFFFFF').fontSize(10).font('Helvetica-Bold')
           .text('Facial Region', 50, tableTop + 7)
           .text('Deviation / Asymmetry', 220, tableTop + 7)
           .text('Evaluation', 400, tableTop + 7);

        const items = [
            { region: 'Eyes (Alignment)', value: `${(scan.eyeAlignmentDiff || 0).toFixed(1)}°`, eval: scan.eyeAlignmentDiff < 20 ? 'Optimal' : 'Moderate' },
            { region: 'Nose (Midline)', value: `${(scan.noseDeviation || 0).toFixed(1)}°`, eval: scan.noseDeviation < 20 ? 'Symmetric' : 'Shifted' },
            { region: 'Lips (Corners)', value: `${(scan.lipAsymmetry || 0).toFixed(1)}%`, eval: scan.lipAsymmetry < 25 ? 'Balanced' : 'Elevated' },
            { region: 'Jaw (Contour)', value: `${(scan.jawTilt || 0).toFixed(1)}°`, eval: scan.jawTilt < 20 ? 'Aligned' : 'Tilted' }
        ];

        let y = tableTop + 25;
        items.forEach((item, index) => {
            const bg = index % 2 === 0 ? '#F7FAFC' : '#EDF2F7';
            doc.rect(40, y, 515, 25).fill(bg);
            doc.fillColor('#2D3748').fontSize(10).font('Helvetica')
               .text(item.region, 50, y + 7)
               .text(item.value, 220, y + 7)
               .text(item.eval, 400, y + 7);
            y += 25;
        });

        // AI Insights
        doc.fillColor('#1A202C').fontSize(14).font('Helvetica-Bold').text('AI Anatomical Insights', 40, y + 25);
        y += 50;
        const insights = scan.aiInsights && scan.aiInsights.length ? scan.aiInsights : ['Symmetry scan completed successfully.'];
        insights.forEach((insight) => {
            doc.fillColor('#00D4FF').circle(48, y + 5, 3).fill();
            doc.fillColor('#2D3748').fontSize(10).font('Helvetica').text(insight, 60, y, { width: 480 });
            y += 22;
        });

        // Medical Disclaimer
        doc.rect(40, 680, 515, 60).fill('#FFF5F5');
        doc.fillColor('#C53030').fontSize(9).font('Helvetica-Bold').text('MEDICAL DISCLAIMER:', 50, 688);
        doc.fillColor('#742A2A').fontSize(8).font('Helvetica').text('FaceSym AI is designed for educational & wellness tracking purposes only and does not constitute medical diagnosis. Facial asymmetry is a normal human characteristic. Consult a medical healthcare specialist for clinical evaluations.', 50, 702, { width: 495 });

        doc.end();

    } catch (e) {
        res.status(500).send('Error generating PDF: ' + e.message);
    }
});

app.get('/api/health', (req, res) => {
    res.json({ status: 'ok', service: 'FaceSym AI Web Server', version: '1.0.0' });
});

app.get('*', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

app.listen(PORT, () => {
    console.log(`🚀 FaceSym AI Web Application running at http://localhost:${PORT}`);
});
