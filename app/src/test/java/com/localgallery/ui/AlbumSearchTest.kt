package com.localgallery.ui

import com.localgallery.data.Album
import com.localgallery.data.MediaItem
import com.localgallery.data.local.MediaSyncState
import com.localgallery.ui.folders.searchAlbums
import org.junit.Assert.assertEquals
import org.junit.Test

class AlbumSearchTest {
    private fun album(name: String): Album {
        val path = "SdCardBackUp/$name/"
        val cover = MediaItem(name, 1, "", "a.jpg", path, "image/jpeg", 1, 1, 0, false, MediaSyncState.SYNCED)
        return Album(path, name, 1, cover)
    }

    private val albums = listOf("Aunt Doris", "Backyard", "Doris retirement luncheon").map(::album)

    @Test
    fun `typed text is found anywhere in the name, names starting with it first`() {
        assertEquals(listOf("Doris retirement luncheon", "Aunt Doris"), searchAlbums(albums, " dor ").map { it.name })
    }

    @Test
    fun `nothing typed lists everything`() {
        assertEquals(albums, searchAlbums(albums, "  "))
    }
}
