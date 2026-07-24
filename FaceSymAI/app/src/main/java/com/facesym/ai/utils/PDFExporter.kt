package com.facesym.ai.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Environment
import androidx.core.content.FileProvider
import com.facesym.ai.data.model.ScanResult
import com.itextpdf.text.*
import com.itextpdf.text.pdf.PdfWriter
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PDFExporter {

    fun exportScanReport(context: Context, scan: ScanResult, bitmap: Bitmap? = null): File? {
        return try {
            val fileName = "FaceSym_Report_${System.currentTimeMillis()}.pdf"
            val outputDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            val outputFile = File(outputDir, fileName)

            val document = Document(PageSize.A4)
            PdfWriter.getInstance(document, FileOutputStream(outputFile))
            document.open()

            // Set margins
            document.setMargins(40f, 40f, 40f, 40f)

            // Add content
            addHeader(document)
            addScanInfo(document, scan)
            addResults(document, scan)
            addInsights(document, scan)
            addDisclaimer(document)

            document.close()
            outputFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun addHeader(document: Document) {
        val titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24f, BaseColor(0, 212, 255))
        val subFont = FontFactory.getFont(FontFactory.HELVETICA, 12f, BaseColor(139, 160, 192))

        val title = Paragraph("FACESYM AI", titleFont).apply {
            alignment = Element.ALIGN_CENTER
            spacingAfter = 4f
        }
        val subtitle = Paragraph("Facial Asymmetry Analysis Report", subFont).apply {
            alignment = Element.ALIGN_CENTER
            spacingAfter = 20f
        }

        document.add(title)
        document.add(subtitle)

        // Separator line
        val separator = Chunk(
            "─".repeat(80),
            FontFactory.getFont(FontFactory.HELVETICA, 8f, BaseColor(68, 85, 102))
        )
        document.add(Paragraph(separator).apply { spacingAfter = 20f })
    }

    private fun addScanInfo(document: Document, scan: ScanResult) {
        val labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, BaseColor(139, 160, 192))
        val valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10f, BaseColor(240, 248, 255))

        val dateStr = SimpleDateFormat("MMMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
            .format(Date(scan.timestamp))

        document.add(Paragraph("Scan Date:  $dateStr", valueFont).apply { spacingAfter = 8f })
        document.add(Paragraph("Report ID:  ${scan.id}", valueFont).apply { spacingAfter = 20f })
    }

    private fun addResults(document: Document, scan: ScanResult) {
        val headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14f, BaseColor(0, 212, 255))
        val valueFont = FontFactory.getFont(FontFactory.HELVETICA, 12f, BaseColor(240, 248, 255))
        val labelFont = FontFactory.getFont(FontFactory.HELVETICA, 10f, BaseColor(139, 160, 192))

        document.add(Paragraph("ANALYSIS RESULTS", headerFont).apply { spacingAfter = 12f; spacingBefore = 8f })

        val severityColor = when (scan.severity.lowercase()) {
            "low"      -> BaseColor(0, 230, 118)
            "moderate" -> BaseColor(255, 171, 0)
            else       -> BaseColor(255, 23, 68)
        }
        val sevFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12f, severityColor)

        document.add(Paragraph("Overall Asymmetry Score:", labelFont).apply { spacingAfter = 4f })
        document.add(Paragraph("  ${scan.asymmetryScore.toInt()}%  —  ${scan.severity.uppercase()} SEVERITY", sevFont).apply { spacingAfter = 16f })

        val metrics = listOf(
            "Eye Alignment Difference" to "${scan.eyeAlignmentDiff.toInt()}°",
            "Nose Deviation Angle"     to "${scan.noseDeviation.toInt()}°",
            "Lip Asymmetry"            to "${scan.lipAsymmetry.toInt()}%",
            "Jaw Tilt Measurement"     to "${scan.jawTilt.toInt()}°"
        )
        metrics.forEach { (label, value) ->
            document.add(Paragraph("  • $label:  $value", valueFont).apply { spacingAfter = 6f })
        }
    }

    private fun addInsights(document: Document, scan: ScanResult) {
        val headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14f, BaseColor(0, 212, 255))
        val bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10f, BaseColor(139, 160, 192))

        document.add(Paragraph("AI INSIGHTS", headerFont).apply { spacingBefore = 20f; spacingAfter = 12f })

        scan.aiInsights.forEach { insight ->
            document.add(Paragraph("  › $insight", bodyFont).apply { spacingAfter = 6f })
        }
    }

    private fun addDisclaimer(document: Document) {
        val disclaimerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8f, BaseColor(68, 85, 102))
        val separator = Chunk(
            "─".repeat(80),
            FontFactory.getFont(FontFactory.HELVETICA, 8f, BaseColor(68, 85, 102))
        )
        document.add(Paragraph(separator).apply { spacingBefore = 30f; spacingAfter = 8f })
        document.add(Paragraph(
            "⚕ MEDICAL DISCLAIMER: This report is generated by FaceSym AI and is intended " +
                    "for informational purposes only. It does not constitute medical advice, diagnosis, " +
                    "or treatment. Always consult a qualified healthcare professional for medical concerns.",
            disclaimerFont
        ).apply { spacingAfter = 6f })
        document.add(Paragraph(
            "Generated by FaceSym AI v1.0 — All processing performed on-device.",
            disclaimerFont
        ))
    }

    fun sharePDF(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share FaceSym Report"))
    }
}
