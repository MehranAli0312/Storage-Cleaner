package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.domain.models.SpeedTestPhase
import com.phone.cleaner.junk.remover.storage.boost.domain.models.SpeedTestProgress
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.InternetSpeedRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.math.max

class InternetSpeedRepositoryImpl : InternetSpeedRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    override suspend fun runSpeedTest(
        onProgress: (SpeedTestProgress) -> Unit,
    ) = withContext(Dispatchers.IO) {
        onProgress(SpeedTestProgress(phase = SpeedTestPhase.CONNECTING))

        val downloadMbps = measureDownload { speed ->
            coroutineContext.ensureActive()
            onProgress(
                SpeedTestProgress(
                    phase = SpeedTestPhase.TESTING_DOWNLOAD,
                    currentSpeedMbps = speed,
                ),
            )
        }

        onProgress(
            SpeedTestProgress(
                phase = SpeedTestPhase.TESTING_DOWNLOAD,
                currentSpeedMbps = downloadMbps,
                downloadMbps = downloadMbps,
            ),
        )

        val uploadMbps = measureUpload { speed ->
            coroutineContext.ensureActive()
            onProgress(
                SpeedTestProgress(
                    phase = SpeedTestPhase.TESTING_UPLOAD,
                    currentSpeedMbps = speed,
                    downloadMbps = downloadMbps,
                ),
            )
        }

        onProgress(
            SpeedTestProgress(
                phase = SpeedTestPhase.COMPLETED,
                currentSpeedMbps = downloadMbps,
                downloadMbps = downloadMbps,
                uploadMbps = uploadMbps,
            ),
        )
    }

    private fun measureDownload(onProgress: (Float) -> Unit): Float {
        val request = Request.Builder()
            .url("$CLOUDFLARE_SPEED_BASE/__down?bytes=$DOWNLOAD_BYTES")
            .build()

        val startTime = System.nanoTime()
        var totalBytes = 0L
        var lastUpdate = startTime

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Download test failed: ${response.code}")
            }

            val body = response.body
            val buffer = ByteArray(BUFFER_SIZE)
            body.byteStream().use { inputStream ->
                while (true) {
                    val read = inputStream.read(buffer)
                    if (read == -1) break
                    totalBytes += read

                    val now = System.nanoTime()
                    if (now - lastUpdate >= PROGRESS_INTERVAL_NANOS) {
                        onProgress(calculateMbps(totalBytes, startTime, now))
                        lastUpdate = now
                    }
                }
            }
        }

        val endTime = System.nanoTime()
        return calculateMbps(totalBytes, startTime, endTime)
    }

    private fun measureUpload(onProgress: (Float) -> Unit): Float {
        val uploadBody = object : RequestBody() {
            override fun contentType() = UPLOAD_MEDIA_TYPE

            override fun contentLength() = UPLOAD_BYTES.toLong()

            override fun writeTo(sink: BufferedSink) {
                val buffer = ByteArray(BUFFER_SIZE)
                var written = 0L
                val startTime = System.nanoTime()
                var lastUpdate = startTime

                while (written < UPLOAD_BYTES) {
                    val chunkSize = minOf(BUFFER_SIZE.toLong(), UPLOAD_BYTES - written).toInt()
                    sink.write(buffer, 0, chunkSize)
                    written += chunkSize

                    val now = System.nanoTime()
                    if (now - lastUpdate >= PROGRESS_INTERVAL_NANOS) {
                        onProgress(calculateMbps(written, startTime, now))
                        lastUpdate = now
                    }
                }
            }
        }

        val request = Request.Builder()
            .url("$CLOUDFLARE_SPEED_BASE/__up")
            .post(uploadBody)
            .build()

        val startTime = System.nanoTime()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Upload test failed: ${response.code}")
            }
            response.body?.close()
        }
        val endTime = System.nanoTime()
        return calculateMbps(UPLOAD_BYTES, startTime, endTime)
    }

    private fun calculateMbps(bytes: Long, startNanos: Long, endNanos: Long): Float {
        val elapsedSeconds = max((endNanos - startNanos) / 1_000_000_000.0, 0.001)
        return ((bytes * 8.0) / 1_000_000.0 / elapsedSeconds).toFloat()
    }

    private companion object {
        const val CLOUDFLARE_SPEED_BASE = "https://speed.cloudflare.com"
        const val DOWNLOAD_BYTES = 20_000_000L
        const val UPLOAD_BYTES = 5_000_000L
        const val BUFFER_SIZE = 16 * 1024
        const val PROGRESS_INTERVAL_NANOS = 200_000_000L
        val UPLOAD_MEDIA_TYPE = "application/octet-stream".toMediaType()
    }
}
