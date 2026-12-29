package com.photoiq.ai

import com.photoiq.ai.ai.LocalImageAnalyzer
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalImageAnalyzerTest {

    private val analyzer = LocalImageAnalyzer()

    private fun makeCheckerboard(width: Int, height: Int, cell: Int = 4): IntArray {
        val out = IntArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val white = ((x / cell) + (y / cell)) % 2 == 0
                val v = if (white) 235 else 20
                out[y * width + x] = (0xFF shl 24) or (v shl 16) or (v shl 8) or v
            }
        }
        return out
    }

    private fun boxBlur(pixels: IntArray, width: Int, height: Int, radius: Int = 3): IntArray {
        val out = IntArray(pixels.size)
        for (y in 0 until height) {
            for (x in 0 until width) {
                var sum = 0
                var count = 0
                for (dy in -radius..radius) {
                    for (dx in -radius..radius) {
                        val ny = (y + dy).coerceIn(0, height - 1)
                        val nx = (x + dx).coerceIn(0, width - 1)
                        sum += pixels[ny * width + nx] and 0xFF
                        count++
                    }
                }
                val v = sum / count
                out[y * width + x] = (0xFF shl 24) or (v shl 16) or (v shl 8) or v
            }
        }
        return out
    }

    @Test
    fun `sharp frame scores higher sharpness and lower blur than box-blurred frame`() {
        val sharp = makeCheckerboard(96, 96, 4)
        val blurry = boxBlur(sharp, 96, 96, 3)

        val sharpMetrics = analyzer.analyzePixels(sharp, 96, 96)
        val blurryMetrics = analyzer.analyzePixels(blurry, 96, 96)

        assertTrue(sharpMetrics.sharpnessScore > 70)
        assertTrue(blurryMetrics.blurScore > sharpMetrics.blurScore + 30)
        assertTrue(sharpMetrics.overallScore > blurryMetrics.overallScore)
    }

    @Test
    fun `overexposed white frame flags clipped highlights`() {
        val bright = IntArray(96 * 96) { (0xFF shl 24) or (254 shl 16) or (254 shl 8) or 254 }
        val metrics = analyzer.analyzePixels(bright, 96, 96)
        assertTrue(metrics.clippedHighlightsPct > 90f)
        assertTrue(metrics.liveGuidanceHints.any { it.contains("Highlights", ignoreCase = true) })
    }
}
