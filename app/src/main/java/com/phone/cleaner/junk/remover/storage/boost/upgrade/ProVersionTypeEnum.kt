package com.phone.cleaner.junk.remover.storage.boost.upgrade

enum class ProVersionTypeEnum(private val index: Int) {
    WEEKLY(0),
    MONTHLY(1),
    YEARLY(2);

    // Getter for the index
    fun getIndex(): Int {
        return index
    }
}