package com.phone.cleaner.junk.remover.storage.boost.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.scale
import java.io.File

object BlurImageDetector {

    const val BLUR_SHARPNESS_THRESHOLD = 90.0

    private const val WORKING_SIZE = 512
    private const val TILE_COUNT = 4
    private const val MIN_ANALYZED_SIZE = 3

    fun File.sharpnessScore(): Double? {
        if (!isFile || !exists()) return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val decodeOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = false
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight)
            inPreferredConfig = Bitmap.Config.RGB_565
        }

        val decoded = BitmapFactory.decodeFile(absolutePath, decodeOptions) ?: return null
        return try {
            maxTileLaplacianVariance(decoded)
        } finally {
            decoded.recycle()
        }
    }

    fun isBlurry(score: Double): Boolean = score < BLUR_SHARPNESS_THRESHOLD

    private fun maxTileLaplacianVariance(source: Bitmap): Double? {
        val normalized = normalize(source)
        try {
            val width = normalized.width
            val height = normalized.height
            if (width < MIN_ANALYZED_SIZE || height < MIN_ANALYZED_SIZE) return null

            val gray = IntArray(width * height)
            normalized.getPixels(gray, 0, width, 0, 0, width, height)
            for (index in gray.indices) {
                val pixel = gray[index]
                val red = (pixel shr 16) and 0xFF
                val green = (pixel shr 8) and 0xFF
                val blue = pixel and 0xFF
                gray[index] = (299 * red + 587 * green + 114 * blue) / 1000
            }

            val tiles = TILE_COUNT * TILE_COUNT
            val sums = DoubleArray(tiles)
            val squaredSums = DoubleArray(tiles)
            val counts = IntArray(tiles)

            for (y in 1 until height - 1) {
                val tileRow = y * TILE_COUNT / height
                val rowOffset = y * width
                for (x in 1 until width - 1) {
                    val laplacian = 4 * gray[rowOffset + x] -
                            gray[rowOffset - width + x] -
                            gray[rowOffset + width + x] -
                            gray[rowOffset + x - 1] -
                            gray[rowOffset + x + 1]

                    val tile = tileRow * TILE_COUNT + x * TILE_COUNT / width
                    val value = laplacian.toDouble()
                    sums[tile] += value
                    squaredSums[tile] += value * value
                    counts[tile]++
                }
            }

            var best = 0.0
            for (tile in 0 until tiles) {
                val count = counts[tile]
                if (count == 0) continue
                val mean = sums[tile] / count
                val variance = (squaredSums[tile] / count) - (mean * mean)
                if (variance > best) best = variance
            }
            return best
        } finally {
            if (normalized !== source) normalized.recycle()
        }
    }

    private fun normalize(source: Bitmap): Bitmap {
        val longestSide = maxOf(source.width, source.height)
        if (longestSide <= WORKING_SIZE) return source

        val scale = WORKING_SIZE.toFloat() / longestSide
        val width = (source.width * scale).toInt().coerceAtLeast(MIN_ANALYZED_SIZE)
        val height = (source.height * scale).toInt().coerceAtLeast(MIN_ANALYZED_SIZE)
        return source.scale(width, height)
    }

    private fun calculateInSampleSize(width: Int, height: Int): Int {
        var inSampleSize = 1
        val halfLongestSide = maxOf(width, height) / 2
        while (halfLongestSide / inSampleSize >= WORKING_SIZE) {
            inSampleSize *= 2
        }
        return inSampleSize
    }
}
