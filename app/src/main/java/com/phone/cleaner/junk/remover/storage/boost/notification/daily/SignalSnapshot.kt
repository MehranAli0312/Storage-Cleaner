package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

enum class SignalUnit { BYTES, COUNT, PERCENT }

enum class SignalType(val unit: SignalUnit, val isHeavy: Boolean) {
    FREE_STORAGE_PERCENT(SignalUnit.PERCENT, isHeavy = false),
    APP_CACHE_BYTES(SignalUnit.BYTES, isHeavy = false),
    RAM_USED_PERCENT(SignalUnit.PERCENT, isHeavy = false),
    BLOCKED_NOTIFICATIONS_WEEK(SignalUnit.COUNT, isHeavy = false),
    DATA_USAGE_PERCENT(SignalUnit.PERCENT, isHeavy = false),
    UNUSED_APPS_COUNT(SignalUnit.COUNT, isHeavy = false),
    JUNK_TOTAL_BYTES(SignalUnit.BYTES, isHeavy = true),
    DUPLICATE_PHOTO_COUNT(SignalUnit.COUNT, isHeavy = true),
    SCREENSHOT_COUNT(SignalUnit.COUNT, isHeavy = true),
    WHATSAPP_MEDIA_BYTES(SignalUnit.BYTES, isHeavy = true),
    COMPRESSIBLE_SAVINGS_BYTES(SignalUnit.BYTES, isHeavy = true),
}

data class SignalReading(
    val type: SignalType,
    val value: Double,
    val bytes: Long,
    val count: Int,
    val computedAt: Long,
) {

    fun isFresh(nowMs: Long, maxAgeDays: Int): Boolean =
        computedAt > 0L && nowMs - computedAt <= TimeUnit.DAYS.toMillis(maxAgeDays.toLong())

    companion object {

        fun ofBytes(type: SignalType, bytes: Long, atMs: Long) =
            SignalReading(type, bytes.toDouble(), bytes, 0, atMs)

        fun ofCount(type: SignalType, count: Int, atMs: Long) =
            SignalReading(type, count.toDouble(), 0L, count, atMs)

        fun ofPercent(type: SignalType, percent: Int, atMs: Long) =
            SignalReading(type, percent.toDouble(), 0L, percent, atMs)
    }
}

data class SignalSnapshot(val readings: Map<SignalType, SignalReading>) {

    operator fun get(type: SignalType): SignalReading? = readings[type]

    fun mergedWith(newer: SignalSnapshot): SignalSnapshot =
        SignalSnapshot(readings + newer.readings)

    fun withoutStaleHeavyReadings(nowMs: Long, maxAgeDays: Int): SignalSnapshot =
        SignalSnapshot(
            readings.filterValues { reading ->
                !reading.type.isHeavy || reading.isFresh(nowMs, maxAgeDays)
            },
        )

    fun toJson(): String {
        val array = JSONArray()
        readings.values.forEach { reading ->
            array.put(
                JSONObject()
                    .put("type", reading.type.name)
                    .put("value", reading.value)
                    .put("bytes", reading.bytes)
                    .put("count", reading.count)
                    .put("computedAt", reading.computedAt),
            )
        }
        return array.toString()
    }

    companion object {

        val EMPTY = SignalSnapshot(emptyMap())

        fun of(readings: List<SignalReading>): SignalSnapshot =
            SignalSnapshot(readings.associateBy { it.type })

        fun fromJson(json: String): SignalSnapshot = runCatching {
            if (json.isEmpty()) return EMPTY
            val array = JSONArray(json)
            val readings = (0 until array.length()).mapNotNull { index ->
                val item = array.getJSONObject(index)
                val type = runCatching { SignalType.valueOf(item.getString("type")) }.getOrNull()
                    ?: return@mapNotNull null
                SignalReading(
                    type = type,
                    value = item.optDouble("value", 0.0),
                    bytes = item.optLong("bytes"),
                    count = item.optInt("count"),
                    computedAt = item.optLong("computedAt"),
                )
            }
            of(readings)
        }.getOrDefault(EMPTY)
    }
}
