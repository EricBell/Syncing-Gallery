package com.localgallery.sync

import com.localgallery.data.local.MediaEntity
import com.localgallery.data.local.MediaSyncState
import com.localgallery.data.remote.ManifestItem
import org.junit.Assert.assertEquals
import org.junit.Test

class DateRepairTest {
    private fun row(modified: Long, state: MediaSyncState = MediaSyncState.SYNCED, path: String = "DCIM/Camera/") =
        MediaEntity("h", "a.jpg", path, "image/jpeg", 10, modified, modified, 1, state, 1)

    private fun fixes(row: MediaEntity, nasDate: Long, scope: SyncScope = SyncScope.all()) = DateRepair.select(
        listOf(row),
        mapOf("h" to ManifestItem(row.relativePath, "a.jpg", "image/jpeg", 10, nasDate, 1, false, null)),
        setOf(1L),
        scope,
    ).map { it.millis }

    @Test
    fun `a later file date is moved back to the NAS date`() {
        assertEquals(listOf(5_000L), fixes(row(900_000), 5_000))
    }

    @Test
    fun `a date is never moved later, or for a difference under two seconds`() {
        assertEquals(emptyList<Long>(), fixes(row(5_000), 900_000))
        assertEquals(emptyList<Long>(), fixes(row(6_000), 5_500))
        assertEquals(emptyList<Long>(), fixes(row(6_000), 0))
    }

    @Test
    fun `deleted items and folders that are not synced are left alone`() {
        assertEquals(emptyList<Long>(), fixes(row(900_000, MediaSyncState.PENDING_DELETE), 5_000))
        assertEquals(emptyList<Long>(), fixes(row(900_000), 5_000, SyncScope.of(emptySet())))
    }
}
