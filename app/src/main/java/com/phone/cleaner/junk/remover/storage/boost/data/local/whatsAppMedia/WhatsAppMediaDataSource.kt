package com.phone.cleaner.junk.remover.storage.boost.data.local.whatsAppMedia

import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity

interface WhatsAppMediaDataSource {
    suspend fun scanAll(): List<WhatsAppMediaEntity>
}
