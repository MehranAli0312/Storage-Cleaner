package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import androidx.compose.ui.graphics.Color
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DIndigoEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DTealEnd

internal enum class DuplicateCopyKind(val heroGradient: List<Color>) {
    AUDIO(listOf(Icon3DAmberEnd, Icon3DRoseEnd)),
    FILE(listOf(Icon3DTealEnd, Icon3DIndigoEnd)),
}
