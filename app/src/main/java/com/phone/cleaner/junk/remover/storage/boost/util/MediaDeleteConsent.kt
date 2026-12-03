package com.phone.cleaner.junk.remover.storage.boost.util

import android.app.Activity
import android.content.IntentSender
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

object MediaDeleteConsent {

    private val mutex = Mutex()
    private var launcher: ActivityResultLauncher<IntentSenderRequest>? = null
    private var pending: CompletableDeferred<Boolean>? = null

    fun bind(resultLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        launcher = resultLauncher
    }

    fun unbind(resultLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        if (launcher !== resultLauncher) return
        launcher = null
        pending?.complete(false)
        pending = null
    }

    fun onResult(result: ActivityResult) {
        pending?.complete(result.resultCode == Activity.RESULT_OK)
        pending = null
    }

    suspend fun request(intentSender: IntentSender): Boolean = mutex.withLock {
        withContext(Dispatchers.Main) {
            val activeLauncher = launcher ?: return@withContext false
            val deferred = CompletableDeferred<Boolean>()
            pending = deferred
            val launched = runCatching {
                activeLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
            }.isSuccess
            if (!launched) {
                pending = null
                return@withContext false
            }
            deferred.await()
        }
    }
}
