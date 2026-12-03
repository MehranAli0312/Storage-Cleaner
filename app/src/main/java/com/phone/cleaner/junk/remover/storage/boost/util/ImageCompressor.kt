package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream

object ImageCompressor {

    private const val PICTURES_SUBDIR = COMPRESSED_PHOTOS_FOLDER
    private const val DEFAULT_MAX_DIMENSION = 1920

    fun compressImage(
        context: Context,
        sourcePath: String,
        quality: Int = 70,
        maxDimension: Int = DEFAULT_MAX_DIMENSION,
    ): File? {
        val sourceFile = File(sourcePath)
        if (!sourceFile.exists()) return null

        val outDir = File(context.cacheDir, "compressed_photos")
        val outFile = File(
            outDir,
            "compressed_${sourceFile.nameWithoutExtension}_${System.currentTimeMillis()}.jpg",
        )
        var written = false
        return try {
            outDir.mkdirs()
            written = outFile.outputStream().use { output ->
                encodeJpeg(sourcePath, quality, maxDimension, output)
            } && outFile.length() > 0L
            outFile.takeIf { written }
        } catch (_: Exception) {
            null
        } finally {
            if (!written) outFile.delete()
        }
    }

    fun compressedPreview(sourcePath: String, quality: Int): Bitmap? {
        return try {
            val jpeg = ByteArrayOutputStream().use { output ->
                if (!encodeJpeg(sourcePath, quality, DEFAULT_MAX_DIMENSION, output)) return null
                output.toByteArray()
            }
            BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size)
        } catch (_: Exception) {
            null
        }
    }

    private fun encodeJpeg(sourcePath: String, quality: Int, maxDimension: Int, output: OutputStream): Boolean {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(sourcePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false

        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
        }
        val bitmap = BitmapFactory.decodeFile(sourcePath, options) ?: return false
        try {
            val upright = bitmap.applyExifOrientation(sourcePath)
            try {
                return upright.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(1, 100), output)
            } finally {
                if (upright !== bitmap) upright.recycle()
            }
        } finally {
            bitmap.recycle()
        }
    }

    private fun Bitmap.applyExifOrientation(sourcePath: String): Bitmap {
        val orientation = try {
            ExifInterface(sourcePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } catch (_: IOException) {
            return this
        }
        val transform = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> transform.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> transform.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> transform.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                transform.setRotate(90f)
                transform.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> transform.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                transform.setRotate(-90f)
                transform.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> transform.setRotate(-90f)
            else -> return this
        }
        return Bitmap.createBitmap(this, 0, 0, width, height, transform, true)
    }

    fun saveToPictures(context: Context, sourcePath: String, displayName: String): Uri? {
        val source = File(sourcePath)
        if (!source.exists() || source.length() <= 0L) return null

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveViaMediaStore(context, source, displayName)
            } else {
                saveViaPublicDirectory(context, source, displayName)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun saveViaMediaStore(context: Context, source: File, displayName: String): Uri? {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/$PICTURES_SUBDIR",
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val uri = resolver.insert(collection, values) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { output ->
                source.inputStream().use { input -> input.copyTo(output) }
            } ?: run {
                resolver.delete(uri, null, null)
                return null
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        } catch (_: Exception) {
            resolver.delete(uri, null, null)
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun saveViaPublicDirectory(context: Context, source: File, displayName: String): Uri? {
        val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        val outDir = File(picturesDir, PICTURES_SUBDIR).apply { mkdirs() }
        val outFile = File(outDir, displayName)
        source.inputStream().use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        }
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DATA, outFile.absolutePath)
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        }
        return context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: Uri.fromFile(outFile)
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var inSampleSize = 1
        val longest = maxOf(width, height)
        while (longest / inSampleSize > maxDimension) {
            inSampleSize *= 2
        }
        return inSampleSize
    }
}
