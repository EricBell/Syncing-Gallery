package com.localgallery.ui

import com.localgallery.data.AlbumMove
import com.localgallery.data.MoveOutcome
import com.localgallery.ui.gallery.MoveNotice
import org.junit.Assert.assertEquals
import org.junit.Test

class MoveNoticeTest {
    private val move = AlbumMove(MoveOutcome(moved = 1))
    private val moved = MoveNotice("Moved 1.", move, "Pictures/Before/")

    @Test
    fun `a move that changed nothing keeps the last Undo`() {
        val notice = MoveNotice("Already there.").keepingUndo(moved)

        assertEquals(MoveNotice("Already there.", move, "Pictures/Before/"), notice)
    }

    @Test
    fun `a new move replaces the last Undo`() {
        val next = MoveNotice("Moved 2.", AlbumMove(MoveOutcome(moved = 2)))

        assertEquals(next, next.keepingUndo(moved))
    }
}
