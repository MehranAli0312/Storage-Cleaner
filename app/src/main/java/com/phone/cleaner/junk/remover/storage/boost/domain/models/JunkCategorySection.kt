package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class JunkCategorySection(
    val group: JunkCategoryGroup,
    val categories: List<JunkCategory>,
)
