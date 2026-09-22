package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import java.util.concurrent.atomic.AtomicLong

class PackageChangeVersionTracker(
    appContext: Context,
) {

    private val handler = Handler(Looper.getMainLooper())

    private val counter = AtomicLong(0L)

    private val pendingBump = Runnable { counter.incrementAndGet() }

    val version: Long get() = counter.get()

    init {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) = scheduleBump()
        }

        val filter = IntentFilter().apply {
            OBSERVED_ACTIONS.forEach(::addAction)
            addDataScheme(PACKAGE_SCHEME)
        }

        runCatching {
            ContextCompat.registerReceiver(
                appContext,
                receiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }
    }

    private fun scheduleBump() {
        handler.removeCallbacks(pendingBump)
        handler.postDelayed(pendingBump, DEBOUNCE_MS)
    }

    private companion object {

        const val DEBOUNCE_MS = 700L

        const val PACKAGE_SCHEME = "package"

        val OBSERVED_ACTIONS = listOf(
            Intent.ACTION_PACKAGE_ADDED,
            Intent.ACTION_PACKAGE_REMOVED,
            Intent.ACTION_PACKAGE_REPLACED,
            Intent.ACTION_PACKAGE_CHANGED,
        )
    }
}
