package com.pocketstudio.app.padlive

import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadTakeRecord
import com.pocketstudio.model.Project
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withPadsTrack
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

    private val home: Project = PadLive.newProject().let { it.copy(live = it.live.withAt(0, LiveClip("a.wav", "A", 4))) }

    private fun Project.packed(pack: String, file: String) = copy(live = live.withAt(0, LiveClip(file, "Neuf", 4)), padLive = padLive.withPack(0, pack))

    private fun PackUndo.told(song: Project, busy: Boolean = false) = follow(busy, song.live, canUndo = true, tempoBpm = 120.0, song = song)

    /** With the song told, as the app does: a pack of one pad that took its page is offered back, a failed one is not. */
    @Test
    fun thePageSaysWhetherThePackCame() {
        val undo = PackUndo()
        undo.chose("techno", home.live, home)
        undo.told(home, busy = true)
        val byHand = home.copy(live = home.live.withAt(1, LiveClip("b.wav", "B", 4)))
        undo.told(byHand, busy = true)
        undo.told(byHand)
        assertEquals("the pack failed, a pad put by hand meanwhile", null, undo.offered?.pack)
        undo.chose("techno", byHand.live, byHand)
        undo.told(byHand, busy = true)
        undo.told(byHand.packed("techno", "t.wav"))
        assertEquals("the pack is there", "techno", undo.offered?.pack)
    }

    /** The same pack chosen again, one pad changed only: seen coming once the wait is over, it is the pack's. */
    @Test
    fun aPackOfOnePadChosenAgainIsOfferedBack() {
        val undo = PackUndo()
        val first = home.packed("techno", "t.wav")
        undo.chose("techno", first.live, first)
        undo.told(first, busy = true)
        undo.told(first.packed("techno", "t2.wav"))
        assertEquals("techno", undo.offered?.pack)
    }

    private fun ui(song: Project, takeDone: Boolean) = PadLiveUi(
        song.live, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 120.0, beatsPerBar = 4,
        canUndo = true, takeDone = takeDone, perfSeconds = 42, played = PlayedTakeUi.Ready, message = null, reserved = reservedPages(song),
    )

    private fun Project.padsWritten() =
        withPadsTrack("p.wav", 4.0, 0, PadTakeRecord(-1, 0, 16, 120.0))!!

    /** The pads of a performance are written a moment after it, without a step of their own: « Annuler » still erases the performance, and says so. */
    @Test
    fun thePadsWrittenAfterATakeKeepItsQuestion() {
        val undo = TakeUndo()
        undo.follow(ui(home, takeDone = false))
        undo.follow(ui(home, takeDone = true))
        assertEquals("the question is ready", true, undo.what != null)
        val written = home.padsWritten()
        undo.follow(ui(written, takeDone = true))
        assertEquals("the question stays", true, undo.what != null)
        undo.follow(ui(written.addAudioTrack()!!, takeDone = true))
        assertEquals("a track added by hand since ends it", null, undo.what)
    }

    /** The same while a pack is offered back. */
    @Test
    fun thePadsWrittenAfterAPackKeepItsOffer() {
        val undo = PackUndo()
        undo.chose("techno", home.live, home)
        undo.told(home, busy = true)
        val packed = home.packed("techno", "t.wav")
        undo.told(packed)
        undo.told(packed.padsWritten())
        assertEquals("techno", undo.offered?.pack)
        undo.told(packed.padsWritten().addAudioTrack()!!)
        assertEquals("a track added by hand since ends it", null, undo.offered)
    }
}
