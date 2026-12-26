package com.localgallery.ui.gallery

import com.localgallery.data.MediaItem
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** One day header and its items. [key] is stable (`2026-11-30`) and safe to use as a lazy-list key. */
data class DaySection(
    val key: String,
    val label: String,
    val items: List<MediaItem>,
)

/**
 * Groups items by the day they were taken, preserving the incoming order (newest first). Labels read
 * "Today", "Yesterday", "Thu, December 24" for the rest of this year and "Wed, December 24, 2025" before that.
 */
fun groupByDay(
    items: List<MediaItem>,
    today: LocalDate = LocalDate.now(),
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): List<DaySection> {
    val thisYear = DateTimeFormatter.ofPattern("EEE, MMMM d", locale)
    val otherYears = DateTimeFormatter.ofPattern("EEE, MMMM d, yyyy", locale)
    val yesterday = today.minusDays(1)
    val groups = LinkedHashMap<LocalDate, MutableList<MediaItem>>()
    for (item in items) {
        val day = Instant.ofEpochMilli(item.dateTakenMillis).atZone(zone).toLocalDate()
        groups.getOrPut(day) { ArrayList() }.add(item)
    }
    return groups.map { (day, list) ->
        val label = when {
            day == today -> "Today"
            day == yesterday -> "Yesterday"
            day.year == today.year -> day.format(thisYear)
            else -> day.format(otherYears)
        }
        DaySection(key = day.toString(), label = label, items = list)
    }
}
