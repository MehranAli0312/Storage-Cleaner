package com.phone.cleaner.junk.remover.storage.boost.ads

sealed interface ProRestoreResult {

    data object Restored : ProRestoreResult

    data object NothingFound : ProRestoreResult

    data object Failed : ProRestoreResult
}
