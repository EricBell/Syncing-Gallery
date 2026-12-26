package com.localgallery.sync

import com.localgallery.data.local.MediaEntity
import com.localgallery.data.remote.ManifestItem
import kotlin.math.abs

/**
 * Downloads made before 1.21.0 kept the download time as their file date. This picks the ones to correct from the
 * NAS index. Only files this app created are chosen, and a date is only ever moved earlier.
 */
object DateRepair {
    /** MediaStore keeps file dates in whole seconds. */
    private const val TOLERANCE_MILLIS = 2_000L

    data class Fix(val row: MediaEntity, val millis: Long)

    fun select(
        rows: List<MediaEntity>,
        manifest: Map<String, ManifestItem>,
        createdByApp: Set<Long>,
        scope: SyncScope,
    ): List<Fix> = rows.mapNotNull { row ->
        if (row.mediaStoreId !in createdByApp || row.syncState.isDeleted || !scope.contains(row.relativePath)) {
            return@mapNotNull null
        }
        val item = manifest[row.contentHash]?.takeIf { !it.isDeleted } ?: return@mapNotNull null
        val wanted = item.dateTakenMillis
        if (wanted > 0 && wanted <= row.lastModifiedMillis - TOLERANCE_MILLIS) Fix(row, wanted) else null
    }

    fun matches(actual: Long, wanted: Long): Boolean = abs(actual - wanted) < TOLERANCE_MILLIS
}
