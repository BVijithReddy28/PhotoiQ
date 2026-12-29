package com.photoiq.ai.ai

import android.graphics.Bitmap
import com.photoiq.ai.domain.model.PhotoAnalysisMetrics
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Pure on-device computer vision image analyzer.
 * Computes real sharpness (2D Laplacian variance + top-decile Sobel edge energy),
 * exposure balance, RMS contrast, flat-region noise, color balance, and Rule-of-Thirds subject distribution.
 */
@Singleton
class LocalImageAnalyzer @Inject constructor() {

    fun analyzeBitmap(bitmap: Bitmap): PhotoAnalysisMetrics {
        val targetW = 160
        val scale = targetW.toFloat() / bitmap.width.coerceAtLeast(1)
        val targetH = (bitmap.height * scale).roundToInt().coerceIn(32, 240)
        val scaled = if (bitmap.width > targetW) {
            Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
        } else {
            bitmap
        }
        val pixels = IntArray(scaled.width * scaled.height)
        scaled.getPixels(pixels, 0, scaled.width, 0, 0, scaled.width, scaled.height)
        return analyzePixels(pixels, scaled.width, scaled.height)
    }

    fun analyzePixels(pixels: IntArray, width: Int, height: Int): PhotoAnalysisMetrics {
        val n = width * height
        if (n < 16 || pixels.size < n) {
            return PhotoAnalysisMetrics(
                sharpnessScore = 50,
                blurScore = 50,
                brightnessScore = 50,
                exposureBalanceScore = 50,
                contrastScore = 50,
                noiseEstimateScore = 20,
                colorBalanceScore = 70,
                compositionScore = 60,
                overallScore = 54,
                clippedHighlightsPct = 0f,
                crushedShadowsPct = 0f,
                liveGuidanceHints = listOf("Point camera at a subject for live metrics"),
                suggestions = emptyList()
            )
        }

        val lum = FloatArray(n)
        var sumR = 0.0
        var sumG = 0.0
        var sumB = 0.0
        var sumLum = 0.0
        var clipped = 0
        var crushed = 0

        for (i in 0 until n) {
            val px = pixels[i]
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF
            val y = 0.299f * r + 0.587f * g + 0.114f * b
            lum[i] = y
            sumR += r
            sumG += g
            sumB += b
            sumLum += y
            if (y >= 248f) clipped++
            if (y <= 8f) crushed++
        }

        val meanLum = (sumLum / n).toFloat()
        var sqDiff = 0.0
        for (i in 0 until n) {
            val d = lum[i] - meanLum
            sqDiff += d * d
        }
        val stdLum = sqrt(sqDiff / n).toFloat()

        val interiorCount = max(1, (width - 2) * (height - 2))
        val edgeMags = FloatArray(interiorCount)
        var lapSum = 0.0
        var lapSqSum = 0.0
        var flatResidualSum = 0.0
        var flatCount = 0
        var ptr = 0

        // Divide frame into 3x3 Rule-of-Thirds grid cells for subject edge distribution
        val cellEdgeEnergy = DoubleArray(9)

        for (y in 1 until height - 1) {
            val row = y * width
            val gridY = min(2, (y * 3) / height)
            for (x in 1 until width - 1) {
                val c = row + x
                val top = lum[c - width]
                val bot = lum[c + width]
                val lft = lum[c - 1]
                val rgt = lum[c + 1]
                val lap = top + bot + lft + rgt - 4f * lum[c]
                lapSum += lap
                lapSqSum += lap * lap

                val tl = lum[c - width - 1]
                val tr = lum[c - width + 1]
                val bl = lum[c + width - 1]
                val br = lum[c + width + 1]
                val gx = -tl - 2f * lft - bl + tr + 2f * rgt + br
                val gy = -tl - 2f * top - tr + bl + 2f * bot + br
                val mag = sqrt(gx * gx + gy * gy) * 0.25f
                edgeMags[ptr++] = mag

                if (mag < 6.5f) {
                    flatResidualSum += abs(lap)
                    flatCount++
                }

                val gridX = min(2, (x * 3) / width)
                cellEdgeEnergy[gridY * 3 + gridX] += mag.toDouble()
            }
        }

        val lapMean = lapSum / interiorCount
        val lapVar = max(0.0, (lapSqSum / interiorCount) - lapMean * lapMean)

        edgeMags.sort()
        val p90Start = (edgeMags.size * 0.90f).toInt().coerceIn(0, edgeMags.size - 1)
        var topEdgeSum = 0.0
        for (i in p90Start until edgeMags.size) {
            topEdgeSum += edgeMags[i]
        }
        val topEdgeMean = topEdgeSum / max(1, edgeMags.size - p90Start)

        val lapNorm = ((log10(1.0 + lapVar) / 3.45) * 100.0).coerceIn(0.0, 100.0)
        val edgeNorm = ((topEdgeMean / 65.0) * 100.0).coerceIn(0.0, 100.0)
        val sharpnessScore = (lapNorm * 0.55 + edgeNorm * 0.45).roundToInt().coerceIn(0, 100)
        val blurScore = 100 - sharpnessScore

        val clippedPct = (clipped.toFloat() / n) * 100f
        val crushedPct = (crushed.toFloat() / n) * 100f
        val brightnessScore = ((meanLum / 255f) * 100f).roundToInt().coerceIn(0, 100)

        val nightGrace = if (meanLum < 55f && sharpnessScore > 45 && clippedPct < 5f) 20f else 0f
        val rawExposure = 100f - (abs(meanLum - 128f) / 128f) * 58f - (clippedPct * 0.48f) - max(0f, crushedPct - 45f) * 0.35f + nightGrace
        val exposureBalanceScore = rawExposure.roundToInt().coerceIn(10, 100)

        val contrastScore = ((stdLum / 58f) * 100f).roundToInt().coerceIn(8, 100)

        // Noise estimate from high-frequency Laplacian energy inside low-gradient regions
        val avgFlatLap = if (flatCount > 0) flatResidualSum / flatCount else 0.0
        val noiseEstimateScore = ((avgFlatLap / 18.0) * 100.0).roundToInt().coerceIn(5, 98)

        // Color balance: compare channel means against neutral average
        val meanR = sumR / n
        val meanG = sumG / n
        val meanB = sumB / n
        val rgbAvg = max(1.0, (meanR + meanG + meanB) / 3.0)
        val channelDrift = (abs(meanR - rgbAvg) + abs(meanG - rgbAvg) + abs(meanB - rgbAvg)) / rgbAvg
        val colorBalanceScore = (100.0 - channelDrift * 95.0).roundToInt().coerceIn(25, 100)

        // Composition score: reward balanced off-center third placement vs dead-center or clipped border
        val totalEnergy = cellEdgeEnergy.sum().coerceAtLeast(1.0)
        val thirdCells = cellEdgeEnergy[0] + cellEdgeEnergy[2] + cellEdgeEnergy[6] + cellEdgeEnergy[8]
        val centerCell = cellEdgeEnergy[4]
        val thirdsRatio = thirdCells / totalEnergy
        val centerRatio = centerCell / totalEnergy
        val compositionScore = (58.0 + min(30.0, thirdsRatio * 62.0) + min(12.0, centerRatio * 40.0))
            .roundToInt()
            .coerceIn(35, 98)

        val overallScore = (
            sharpnessScore * 0.32 +
                exposureBalanceScore * 0.22 +
                contrastScore * 0.16 +
                compositionScore * 0.16 +
                colorBalanceScore * 0.14
            ).roundToInt().coerceIn(0, 100)

        val hints = mutableListOf<String>()
        val suggestions = mutableListOf<String>()

        if (sharpnessScore < 42) {
            hints.add("Hold steady or tap subject to focus — motion blur detected.")
            suggestions.add("Apply subtle sharpening (+15%) and shoot with faster shutter or firmer grip next time.")
        } else {
            hints.add("Sharpness looks crisp ($sharpnessScore/100).")
        }

        if (clippedPct > 8f) {
            hints.add("Highlights are clipping (${clippedPct.roundToInt()}%) — lower EV slightly.")
            suggestions.add("Trim Highlights (-20%) and reduce Exposure (-0.2 EV) to recover sky detail.")
        } else if (meanLum < 55f) {
            hints.add("Low-light scene — keep phone steady or brace on a surface.")
            suggestions.add("Lift Shadows (+18%) carefully while watching noise.")
        } else {
            hints.add("Exposure is balanced.")
        }

        if (contrastScore < 38) {
            suggestions.add("Increase Contrast (+15%) to add depth between highlights and shadows.")
        }
        if (noiseEstimateScore > 60) {
            suggestions.add("Visible grain detected — avoid heavy shadow lifting or add more ambient light.")
        }
        if (thirdsRatio < 0.30) {
            hints.add("Try placing your main subject near a Rule-of-Thirds intersection.")
        }

        return PhotoAnalysisMetrics(
            sharpnessScore = sharpnessScore,
            blurScore = blurScore,
            brightnessScore = brightnessScore,
            exposureBalanceScore = exposureBalanceScore,
            contrastScore = contrastScore,
            noiseEstimateScore = noiseEstimateScore,
            colorBalanceScore = colorBalanceScore,
            compositionScore = compositionScore,
            overallScore = overallScore,
            clippedHighlightsPct = clippedPct,
            crushedShadowsPct = crushedPct,
            liveGuidanceHints = hints.take(3),
            suggestions = if (suggestions.isEmpty()) {
                listOf("Well-balanced frame — optional +0.1 warmth or gentle contrast tweak for mood.")
            } else {
                suggestions
            }
        )
    }
}
