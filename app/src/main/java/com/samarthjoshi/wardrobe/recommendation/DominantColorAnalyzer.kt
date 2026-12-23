package com.samarthjoshi.wardrobe.recommendation

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import java.io.File

/** Samples a small image in memory to estimate a dominant, muted-resistant RGB colour. */
object DominantColorAnalyzer {
    fun detect(file: File): String? {
        if (!file.exists() || file.length() == 0L) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val sample = BitmapFactory.Options().apply {
            inSampleSize = calculateSample(bounds.outWidth, bounds.outHeight)
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        val bitmap = BitmapFactory.decodeFile(file.absolutePath, sample) ?: return null
        return try {
            val bins = IntArray(8 * 8 * 8)
            val stepX = (bitmap.width / 48).coerceAtLeast(1)
            val stepY = (bitmap.height / 48).coerceAtLeast(1)
            var total = 0
            for (y in 0 until bitmap.height step stepY) for (x in 0 until bitmap.width step stepX) {
                val pixel = bitmap.getPixel(x, y)
                val r = Color.red(pixel); val g = Color.green(pixel); val b = Color.blue(pixel)
                val max = maxOf(r, g, b); val min = minOf(r, g, b)
                if (max - min < 14 && max > 238) continue // Ignore near-white background pixels.
                val index = (r shr 5) * 64 + (g shr 5) * 8 + (b shr 5)
                bins[index]++; total++
            }
            if (total == 0) null else {
                val index = bins.indices.maxByOrNull { bins[it] } ?: return null
                val r = ((index / 64) * 32 + 16).coerceIn(0, 255)
                val g = (((index / 8) % 8) * 32 + 16).coerceIn(0, 255)
                val b = ((index % 8) * 32 + 16).coerceIn(0, 255)
                "#%02X%02X%02X".format(r, g, b)
            }
        } finally { bitmap.recycle() }
    }

    private fun calculateSample(width: Int, height: Int): Int {
        var sample = 1
        while (width / (sample * 2) >= 128 && height / (sample * 2) >= 128) sample *= 2
        return sample
    }
}
