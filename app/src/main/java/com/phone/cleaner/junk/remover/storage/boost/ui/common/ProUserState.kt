package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.phone.cleaner.junk.remover.storage.boost.premium.ProStatusStore
import org.koin.compose.koinInject

@Composable
fun isProUser(): Boolean {
    val proStatusStore: ProStatusStore = koinInject()
    val isPro by proStatusStore.status.collectAsState()
    return isPro
}
