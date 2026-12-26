package com.localgallery.ui

import com.localgallery.data.MediaItem
import com.localgallery.data.folderNameOf
import com.localgallery.data.local.MediaSyncState
import com.localgallery.ui.gallery.groupByDay
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DayGroupingTest {
    private val utc: ZoneId = ZoneOffset.UTC
    private val today = LocalDate.of(2026, 12, 22)

    private fun item(name: String, takenUtc: ZonedDateTime) = MediaItem(
        contentHash = name,
        mediaStoreId = name.hashCode().toLong(),
        uri = "content://fake/$name",
        displayName = name,
        relativePath = "DCIM/Camera/",
        mimeType = "image/jpeg",
        sizeBytes = 1,
        dateTakenMillis = takenUtc.toInstant().toEpochMilli(),
        durationMs = 0,
        isVideo = false,
        syncState = MediaSyncState.SYNCED,
    )

    private fun at(y: Int, m: Int, d: Int, h: Int = 12) = ZonedDateTime.of(y, m, d, h, 0, 0, 0, utc)

    private fun group(items: List<MediaItem>, zone: ZoneId = utc) =
        groupByDay(items, today = today, zone = zone, locale = Locale.ENGLISH)

    @Test
    fun `labels are Today, Yesterday, then the date, with the year only before this year`() {
        val sections = group(
            listOf(
                item("a", at(2026, 12, 22)),
                item("b", at(2026, 12, 21)),
                item("c", at(2026, 12, 20)),
                item("d", at(2025, 12, 24)),
            ),
        )
        assertEquals(
            listOf("Today", "Yesterday", "Sun, December 20", "Wed, December 24, 2025"),
            sections.map { it.label },
        )
    }

    @Test
    fun `items on the same day share one section and keep their order`() {
        val sections = group(
            listOf(item("a", at(2026, 3, 9, 20)), item("b", at(2026, 3, 9, 12)), item("c", at(2026, 3, 9, 1))),
        )
        assertEquals(1, sections.size)
        assertEquals(listOf("a", "b", "c"), sections.single().items.map { it.contentHash })
        assertEquals("2026-03-09", sections.single().key)
    }

    @Test
    fun `same day of a different year is a separate section`() {
        val sections = group(listOf(item("a", at(2026, 3, 1)), item("b", at(2025, 3, 1))))
        assertEquals(listOf("2026-03-01", "2025-03-01"), sections.map { it.key })
    }

    @Test
    fun `yesterday can fall in the previous year`() {
        val sections = groupByDay(
            listOf(item("a", at(2025, 12, 31))),
            today = LocalDate.of(2026, 1, 1),
            zone = utc,
            locale = Locale.ENGLISH,
        )
        assertEquals("Yesterday", sections.single().label)
    }

    @Test
    fun `day boundaries follow the device time zone`() {
        val lateUtc = item("a", ZonedDateTime.of(2026, 12, 21, 23, 30, 0, 0, utc))
        assertEquals("Yesterday", group(listOf(lateUtc), utc).single().label)
        // 23:30 UTC on Dec 21 is already Dec 22 at UTC+5, which is today.
        assertEquals("Today", group(listOf(lateUtc), ZoneOffset.ofHours(5)).single().label)
    }

    @Test
    fun `empty input gives no sections`() {
        assertTrue(group(emptyList()).isEmpty())
    }

    @Test
    fun `folder name is the last path segment with a fallback`() {
        assertEquals("Camera", folderNameOf("DCIM/Camera/"))
        assertEquals("Screenshots", folderNameOf("Pictures/Screenshots"))
        assertEquals("Internal storage", folderNameOf(""))
    }
}
