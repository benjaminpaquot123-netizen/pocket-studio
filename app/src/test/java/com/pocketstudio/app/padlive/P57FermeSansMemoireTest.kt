package com.pocketstudio.app.padlive

import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.rhythm.bouncePerformancePads
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePadTake
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-57, S-20-7: « … mes pads sont gardés, ou l'appli me prévient » when the memory runs out, with two takes, with a full list. */
@RunWith(RobolectricTestRunner::class)
class P57FermeSansMemoireTest : P57PadBench() {
    private val refused = "Les pads live de cette prise n'ont pas pu être écrits."

    /** Pads of [ends] takes still waiting to be written, the project closed; what is said on the next opening. */
    private fun closedOn(vararg ends: Int, shut: () -> Unit = ::close, next: () -> Unit = {}): Pair<com.pocketstudio.app.rhythm.RhythmViewModel, String> {
        val vm = ready()
        vm.session.edit { it.copy(name = NAME) }
        // Another sound is being made: the pads wait, nothing of them is written before the project closes.
        vm._sampleTask.value = SampleTask.Busy("autre")
        val clips = List<LiveClip?>(2) { vm.project.value.live.at(it) }
        ends.forEachIndexed { i, end ->
            vm.bouncePerformancePads(listOf(LivePadTake.Span(0, 0.0, 16.0)), clips, 0, end, i)
        }
        idle()
        assertEquals("control: waiting", ends.size, vm.padsWritings.count { it.job?.isActive == true })
        shut()
        next()
        val again = open()
        settle { again.sampleTask.value !is SampleTask.Busy }
        return again to again.notice.value.orEmpty()
    }

    @Test
    fun outOfMemoryAtCloseIsSaidAndTheAppStays() {
        val thrown = java.util.concurrent.CopyOnWriteArrayList<Throwable>()
        val handler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { _, e -> thrown += e }
        try {
            // 300 000 steps of sound: more than the memory of any phone (and of this bench).
            val (_, said) = closedOn(300_000)
            assertTrue("not a word: « $said »", refused in said)
            assertEquals("the app falls", emptyList<Throwable>(), thrown.toList())
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(handler)
        }
    }

    @Test
    fun twoTakesStillWrittenAtCloseAreBothKept() {
        // The first one asked for is the shortest: it ends before the other.
        val (again, said) = closedOn(16, 1_600)
        val clips = again.project.value.audioTracks.flatMap { listOfNotNull(it.clip) + it.otherTakes }.filter { it.name == "Pads live" }
        assertEquals("one is lost, said: « $said »", 2, clips.size)
        assertTrue("both are there, and yet: « $said »", refused !in said)
    }

    /** Another project opened next: the word names the one whose pads are lost. */
    @Test
    fun onAnotherProjectTheWordNamesTheOneLeft() {
        val (_, said) = closedOn(300_000) {
            val other = "p57-other-" + System.nanoTime()
            com.pocketstudio.model.ProjectStore(java.io.File(app.filesDir, "projects")).save(other, com.pocketstudio.model.PadLive.newProject().sanitized())
            com.pocketstudio.app.projects.CurrentProject.set(app, other)
        }
        assertTrue("which song? « $said »", "pads live" in said && "« $NAME »" in said)
    }

    /** Swept away while the pads are written: the memory that would have said it is gone too. */
    @Test
    fun theAppKilledWhileThePadsAreWrittenSaysIt() {
        val (again, said) = closedOn(300_000, shut = ::killedAtClose)
        assertEquals("control: the pads are lost", 0, padTracks(again.project.value).size)
        assertTrue("not a word: « $said »", refused in said)
        close()
        val later = open()
        settle { later.sampleTask.value !is SampleTask.Busy }
        assertTrue("said again: « ${later.notice.value} »", refused !in later.notice.value.orEmpty())
    }

    /** The phone full, or the app swept away in the middle of the mark: its words are not there, the loss is. */
    @Test
    fun aMarkCutShortStillSaysIt() {
        val (_, said) = closedOn(300_000, shut = {
            killedAtClose()
            assertEquals("control: one mark", 1, marks().onEach { it.writeText("") }.size)
        })
        assertTrue("not a word: « $said »", refused in said)
        assertEquals("said, the mark goes", 0, marks().size)
    }

    private fun marks(): List<java.io.File> =
        java.io.File(app.filesDir, "projects").walk().filter { it.name.startsWith("pads-closing-") }.toList()

    /** Control: written in time, then the app starts again: nothing to say. */
    @Test
    fun control_writtenThenTheAppStartedAgainNothingIsSaid() {
        val (again, said) = closedOn(16) {
            assertEquals("written: no mark is left", 0, marks().size)
            KeptTake.lastWord("nobody", emptySet())
        }
        assertEquals("the pads are there", 1, padTracks(again.project.value).size)
        assertTrue("yet: « $said »", refused !in said)
    }

    private companion object {
        const val NAME = "Nuit P57"
    }
}
