package com.example.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.AnalysisResult
import com.example.data.FoodGroup
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    fun generatePdfReport(context: Context, result: AnalysisResult): File {
        val pdfDocument = PdfDocument()

        // Page dimensions (Standard A4 @ 72 dpi: 595 x 842 pt)
        val pageWidth = 595
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        // Paints
        val titlePaint = Paint().apply {
            color = Color.parseColor("#059669")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val subtitlePaint = Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            isAntiAlias = true
        }

        val sectionPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 10f
            isAntiAlias = true
        }

        val boldTextPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        var yPos = 35f

        // Header
        canvas.drawText("NutriPlate Analyzer", 30f, yPos, titlePaint)
        yPos += 14f
        canvas.drawText("Digital Image Processing Based Food Plate Analysis System (MCA Minor Project)", 30f, yPos, subtitlePaint)
        yPos += 12f
        canvas.drawLine(30f, yPos, (pageWidth - 30).toFloat(), yPos, linePaint)
        yPos += 20f

        // Metadata Block
        val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        canvas.drawText("Report ID: ${result.id}", 30f, yPos, boldTextPaint)
        canvas.drawText("Date: ${dateFormat.format(Date(result.timestamp))}", 300f, yPos, textPaint)
        yPos += 15f
        canvas.drawText("Container: ${result.container.displayName}", 30f, yPos, textPaint)
        canvas.drawText("Execution Time: ${result.processingTimeMs} ms (10-Stage DIP)", 300f, yPos, textPaint)
        yPos += 25f

        // Section 1: Visual Images
        canvas.drawText("1. Visual Image Analysis & Segmentation Overlay", 30f, yPos, sectionPaint)
        yPos += 15f

        // Draw Original & Overlay Bitmaps side by side
        val imgWidth = 240
        val imgHeight = 180

        val origScaled = Bitmap.createScaledBitmap(result.originalBitmap, imgWidth, imgHeight, true)
        val overlayScaled = Bitmap.createScaledBitmap(result.overlayBitmap, imgWidth, imgHeight, true)

        canvas.drawBitmap(origScaled, 30f, yPos, null)
        canvas.drawBitmap(overlayScaled, 300f, yPos, null)

        yPos += imgHeight + 12f
        canvas.drawText("Original Food Photograph", 30f, yPos, textPaint)
        canvas.drawText("Color Segmentation Overlay (DIP)", 300f, yPos, textPaint)
        yPos += 25f

        // Section 2: Healthy Score
        canvas.drawText("2. Healthy Plate Scorecard & Status", 30f, yPos, sectionPaint)
        yPos += 18f

        val scoreBgPaint = Paint().apply {
            color = Color.parseColor("#D1FAE5")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(30f, yPos, 200f, yPos + 45f, 8f, 8f, scoreBgPaint)

        val scoreTextPaint = Paint().apply {
            color = Color.parseColor("#065F46")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("${result.healthyPlateScore} / 100", 45f, yPos + 30f, scoreTextPaint)

        canvas.drawText("Status: ${result.healthStatus}", 220f, yPos + 20f, boldTextPaint)
        canvas.drawText("Evaluated against WHO & ICMR balanced meal guidelines", 220f, yPos + 35f, textPaint)
        yPos += 60f

        // Section 3: Portion Breakdown Table
        canvas.drawText("3. Portion Percentage Breakdown (Pixel Area Counting)", 30f, yPos, sectionPaint)
        yPos += 15f

        // Table Header
        val headerBgPaint = Paint().apply { color = Color.parseColor("#F1F5F9") }
        canvas.drawRect(30f, yPos, (pageWidth - 30).toFloat(), yPos + 20f, headerBgPaint)

        canvas.drawText("Food Category", 40f, yPos + 14f, boldTextPaint)
        canvas.drawText("Area %", 200f, yPos + 14f, boldTextPaint)
        canvas.drawText("Target Range", 300f, yPos + 14f, boldTextPaint)
        canvas.drawText("Pixel Count", 420f, yPos + 14f, boldTextPaint)
        yPos += 22f

        FoodGroup.values().forEach { group ->
            val pct = result.percentages[group] ?: 0f
            val px = result.pixelCounts[group] ?: 0L

            canvas.drawText(group.displayName, 40f, yPos + 14f, textPaint)
            canvas.drawText("${pct}%", 200f, yPos + 14f, boldTextPaint)
            canvas.drawText("${group.targetRangeMin}-${group.targetRangeMax}%", 300f, yPos + 14f, textPaint)
            canvas.drawText("$px px", 420f, yPos + 14f, textPaint)

            canvas.drawLine(30f, yPos + 20f, (pageWidth - 30).toFloat(), yPos + 20f, linePaint)
            yPos += 22f
        }

        yPos += 8f
        val cat = result.categoryBreakdown
        canvas.drawText("Category Differentiation Split (AI Engine & Grounding):", 40f, yPos, boldTextPaint)
        yPos += 14f
        val catSummary = "• Primary: ${cat.primaryType.displayName} | 🥦 Veggie: ${cat.vegFoodPct.toInt()}% | 🍗 No-Veg: ${cat.withoutVegFoodPct.toInt()}% | 🍟 Snacks: ${cat.snacksPct.toInt()}% | 🥤 Liquids: ${cat.liquidsPct.toInt()}%"
        canvas.drawText(catSummary, 40f, yPos, textPaint)
        yPos += 16f

        // Section 4: Recommendations
        canvas.drawText("4. Personalized Dietary Recommendations", 30f, yPos, sectionPaint)
        yPos += 15f

        result.recommendations.forEach { rec ->
            canvas.drawText(rec, 40f, yPos, textPaint)
            yPos += 14f
        }

        yPos += 20f

        // Disclaimer Block
        canvas.drawLine(30f, yPos, (pageWidth - 30).toFloat(), yPos, linePaint)
        yPos += 15f

        val disclaimerTitlePaint = Paint().apply {
            color = Color.parseColor("#B91C1C")
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val disclaimerPaint = Paint().apply {
            color = Color.parseColor("#64748B")
            textSize = 8f
            isAntiAlias = true
        }

        canvas.drawText("SCIENTIFIC LIMITATION DISCLAIMER", 30f, yPos, disclaimerTitlePaint)
        yPos += 12f
        val line1 = "Area percentage is a two-dimensional approximation of food portion and should not be interpreted as exact nutritional quantity."
        val line2 = "This system estimates visible 2D surface area using Classical DIP and does NOT calculate exact weight (grams), volume (ml), or calories."
        canvas.drawText(line1, 30f, yPos, disclaimerPaint)
        yPos += 10f
        canvas.drawText(line2, 30f, yPos, disclaimerPaint)

        pdfDocument.finishPage(page)

        // Save PDF file to cache directory
        val file = File(context.cacheDir, "NutriPlate_Report_${result.id}.pdf")
        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return file
    }
}
