package com.pocketstudio.app.padlive

import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot C18T-31: « Annuler » offered after a pack that failed. */
class C18t31LivePackTest {
    /** A pack that fails while a pad is set by hand: nothing says « Pads du pack ». */
    @Test
    fun aFailedPackIsNotOfferedBack() {
        val before = LivePads().withAt(0, LiveClip("a.wav", "A", 4))
        val undo = PackUndo()
        undo.chose("techno", before)
        undo.follow(busy = true, pads = before, canUndo = true, tempoBpm = 120.0)
        val byHand = before.withAt(1, LiveClip("b.wav", "B", 4))
        undo.follow(busy = true, pads = byHand, canUndo = true, tempoBpm = 120.0)
        undo.follow(busy = false, pads = byHand, canUndo = true, tempoBpm = 120.0)
        assertEquals("the pack brought nothing", null, undo.offered?.pack)
    }
}
