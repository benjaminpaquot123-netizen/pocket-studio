package com.pocketstudio.app.padlive

import com.pocketstudio.model.LivePads
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot C18T-N10, point 9: « La durée affichée d'une perf gardée est juste à la seconde. » At 125 bpm a bar lasts 1.92 s. */
@RunWith(RobolectricTestRunner::class)
class C18tN10DureePerfTest {
    private fun song(vararg bars: Int) = Project(name = "Perf", tempoBpm = 125.0, song = bars.map { SongPart(0, bars = it) })

    private fun ui(p: Project, done: Boolean) =
        PadLiveUi(pads = p.live, states = List(LivePads.ALL) { 0 }, page = 0, pack = "", playing = false, tempoBpm = p.tempoBpm, beatsPerBar = 4, canUndo = true, takeDone = done, perfSeconds = perfSeconds(p), reserved = reservedPages(p))

    /** The song [before], then a perf that makes it [after]: the length told. */
    private fun told(before: Project, after: Project): String? = TakeUndo().run {
        follow(ui(before, false))
        follow(ui(after, true))
        what
    }

    private fun line(seconds: Int) = "Annuler efface ta perf (0:%02d) du morceau.".format(seconds)

    /** One bar after one bar: 1.92 s, not the 3.84 s of both less the 1 s shown before (2 s). */
    @Test
    fun aPerfAfterAnotherIsRightToTheSecond() = assertEquals(line(1), told(song(1), song(1, 1)))

    /** Each length the first one may have, the second one's is always the same. */
    @Test
    fun whateverCameBefore() {
        for (first in 1..12) assertEquals("after $first bars", line(7), told(song(first), song(first, 4)))
    }

    /** Control: alone, the song's whole length. */
    @Test
    fun control_aPerfAlone() = assertEquals(line(7), told(Project(name = "Perf", tempoBpm = 125.0), song(4)))
}
