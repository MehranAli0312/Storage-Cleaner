package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

class MlKitImageLabeler(
    private val context: Context,
) {
    private val labeler by lazy {
        ImageLabeling.getClient(
            ImageLabelerOptions.Builder()
                .setConfidenceThreshold(CONFIDENCE_THRESHOLD)
                .build(),
        )
    }

    suspend fun detectPrimaryLabel(imagePath: String): DetectedLabel? = withContext(Dispatchers.IO) {
        val file = File(imagePath)
        if (!file.isFile || !file.exists()) return@withContext null

        val inputImage = runCatching {
            InputImage.fromFilePath(context, Uri.fromFile(file))
        }.getOrNull() ?: return@withContext null

        suspendCancellableCoroutine { continuation ->
            labeler.process(inputImage)
                .addOnSuccessListener { labels ->
                    val best = labels.maxByOrNull { it.confidence }
                    continuation.resume(
                        best?.let { DetectedLabel(text = it.text, confidence = it.confidence) },
                    )
                }
                .addOnFailureListener {
                    continuation.resume(null)
                }
        }
    }

    data class DetectedLabel(
        val text: String,
        val confidence: Float,
    )

    private companion object {
        const val CONFIDENCE_THRESHOLD = 0.65f
    }
}
