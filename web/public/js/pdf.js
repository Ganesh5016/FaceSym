/**
 * FaceSym AI - PDF Exporter Script
 */

class PDFExporter {
    async downloadPDF(scanResult) {
        const scan = scanResult || app.currentScan;
        if (!scan) {
            alert("No scan data available for PDF export.");
            return;
        }

        try {
            const response = await fetch('/api/export-pdf', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(scan)
            });

            if (!response.ok) throw new Error("Failed to generate PDF report from server.");

            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `FaceSym_AI_Report_${scan.id || Date.now()}.pdf`;
            document.body.appendChild(a);
            a.click();
            a.remove();
            window.URL.revokeObjectURL(url);

        } catch (err) {
            console.error("PDF Export error:", err);
            alert("Error downloading PDF: " + err.message);
        }
    }
}

window.pdfManager = new PDFExporter();
