package com.phone.cleaner.junk.remover.storage.boost.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import java.io.File
import kotlin.math.cos
import kotlin.math.sqrt
import androidx.core.graphics.scale

object PerceptualImageHash {

    /** Max Hamming distance for two pHashes to be treated as visually similar. */
    const val SIMILAR_HAMMING_THRESHOLD = 12

    private const val DCT_SIZE = 32
    private const val HASH_SIZE = 8
    private const val MAX_BUCKET_SIZE = 200

    fun hammingDistance(first: Long, second: Long): Int =
        java.lang.Long.bitCount(first xor second)

    /**
     * 64-bit perceptual hash (pHash): 32×32 grayscale → DCT → 8×8 low frequencies → median bits.
     */
    fun File.perceptualHash(): Long? {
        if (!isFile || !exists()) return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, DCT_SIZE, DCT_SIZE)
        val decodeOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = false
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }

        val bitmap = BitmapFactory.decodeFile(absolutePath, decodeOptions) ?: return null
        return try {
            computePHash(bitmap)
        } finally {
            bitmap.recycle()
        }
    }

    fun findSimilarGroups(
        files: List<MediaFile>,
        ensureActive: () -> Unit,
    ): List<DuplicateGroup> {
        val entries = buildList {
            for (file in files) {
                ensureActive()
                val hash = File(file.path).perceptualHash() ?: continue
                add(file to hash)
            }
        }
        if (entries.size < 2) return emptyList()

        val parent = IntArray(entries.size) { it }

        fun find(index: Int): Int {
            var root = index
            while (parent[root] != root) {
                parent[root] = parent[parent[root]]
                root = parent[root]
            }
            return root
        }

        fun union(first: Int, second: Int) {
            val rootA = find(first)
            val rootB = find(second)
            if (rootA != rootB) parent[rootB] = rootA
        }

        val bandBuckets = Array(4) { mutableMapOf<Int, MutableList<Int>>() }
        entries.forEachIndexed { index, (_, hash) ->
            for (band in 0 until 4) {
                val key = ((hash ushr (band * 16)) and 0xFFFFL).toInt()
                bandBuckets[band].getOrPut(key) { mutableListOf() }.add(index)
            }
        }

        val compared = HashSet<Long>()
        for (band in bandBuckets) {
            for (indices in band.values) {
                ensureActive()
                val bucketsToCompare = if (indices.size <= MAX_BUCKET_SIZE) {
                    listOf(indices)
                } else {
                    indices.groupBy { entries[it].second and 0xFFL }.values.toList()
                }
                for (bucket in bucketsToCompare) {
                    if (bucket.size < 2) continue
                    for (i in bucket.indices) {
                        for (j in i + 1 until bucket.size) {
                            val a = minOf(bucket[i], bucket[j])
                            val b = maxOf(bucket[i], bucket[j])
                            val pairKey = (a.toLong() shl 32) or b.toLong()
                            if (!compared.add(pairKey)) continue
                            val distance = hammingDistance(entries[a].second, entries[b].second)
                            if (distance <= SIMILAR_HAMMING_THRESHOLD) {
                                union(a, b)
                            }
                        }
                    }
                }
            }
        }

        val grouped = mutableMapOf<Int, MutableList<MediaFile>>()
        for (index in entries.indices) {
            grouped.getOrPut(find(index)) { mutableListOf() }.add(entries[index].first)
        }

        return grouped.values
            .filter { it.size > 1 }
            .map { groupFiles ->
                DuplicateGroup(groupFiles.sortedByDescending { it.sizeInBytes })
            }
            .sortedByDescending { it.totalSizeInBytes }
    }

    private fun computePHash(source: Bitmap): Long {
        val scaled = source.scale(DCT_SIZE, DCT_SIZE)
        try {
            val gray = DoubleArray(DCT_SIZE * DCT_SIZE)
            val pixels = IntArray(DCT_SIZE * DCT_SIZE)
            scaled.getPixels(pixels, 0, DCT_SIZE, 0, 0, DCT_SIZE, DCT_SIZE)
            for (i in pixels.indices) {
                val pixel = pixels[i]
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                gray[i] = 0.299 * r + 0.587 * g + 0.114 * b
            }

            val dct = dct2d(gray, DCT_SIZE)
            val lowFreq = DoubleArray(HASH_SIZE * HASH_SIZE)
            for (y in 0 until HASH_SIZE) {
                for (x in 0 until HASH_SIZE) {
                    lowFreq[y * HASH_SIZE + x] = dct[y * DCT_SIZE + x]
                }
            }

            val median = lowFreq.sorted().let { sorted ->
                val mid = sorted.size / 2
                if (sorted.size % 2 == 0) {
                    (sorted[mid - 1] + sorted[mid]) / 2.0
                } else {
                    sorted[mid]
                }
            }

            var hash = 0L
            for (i in lowFreq.indices) {
                if (lowFreq[i] > median) {
                    hash = hash or (1L shl i)
                }
            }
            return hash
        } finally {
            if (scaled !== source) scaled.recycle()
        }
    }

    private fun dct2d(input: DoubleArray, size: Int): DoubleArray {
        val rowDct = DoubleArray(size * size)
        val temp = DoubleArray(size)
        for (row in 0 until size) {
            dct1d(input, row * size, temp, size)
            System.arraycopy(temp, 0, rowDct, row * size, size)
        }
        val output = DoubleArray(size * size)
        val column = DoubleArray(size)
        for (col in 0 until size) {
            for (row in 0 until size) {
                column[row] = rowDct[row * size + col]
            }
            dct1d(column, 0, temp, size)
            for (row in 0 until size) {
                output[row * size + col] = temp[row]
            }
        }
        return output
    }

    private fun dct1d(input: DoubleArray, inputOffset: Int, output: DoubleArray, length: Int) {
        val factor = Math.PI / (2.0 * length)
        for (k in 0 until length) {
            var sum = 0.0
            for (i in 0 until length) {
                sum += input[inputOffset + i] * cos(factor * (2 * i + 1) * k)
            }
            val scale = if (k == 0) 1.0 / sqrt(length.toDouble()) else sqrt(2.0 / length)
            output[k] = sum * scale
        }
    }

    private fun calculateInSampleSize(
        width: Int,
        height: Int,
        reqWidth: Int,
        reqHeight: Int,
    ): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            var halfHeight = height / 2
            var halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
