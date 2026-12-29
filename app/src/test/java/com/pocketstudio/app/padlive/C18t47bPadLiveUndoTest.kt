package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot C18T-47B (C18-live-97, C18-live-07): what Annuler of something else leaves alone in Pad Live (pads, page, stars). */
@RunWith(RobolectricTestRunner::class)
class C18t47bPadLiveUndoTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var last: RhythmViewModel? = null

    /** In the engine's place: renders as many frames as asked, keeps each sound's real length. */
    private class Sink : CommandSink {
        private val lengths = ArrayList<Long>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            lengths += (data.size / channels).toLong()
            return lengths.size.toLong()
        }
        @Synchronized override fun sampleFrames(handle: Long): Long = lengths[handle.toInt() - 1]
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 1L
        override fun exportCreatePreview(): Long = 1L
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray =
            FloatArray(((frames + tailFrames) * 2).toInt()) { 0.1f * kotlin.math.sin(it * 0.05f) }
        override fun exportDestroy(target: Long) = Unit
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun quiet() {
        last?.stop()
        ClosingSaves.awaitIdleBlocking(15_000)
        shadowOf(Looper.getMainLooper()).idle()
        NativeEngine.sink = null
    }

    private fun vm() = RhythmViewModel(app).also { it.livePadsSoundingForTest = emptySet(); last = it }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    /** The tempo changed, the live pads opened (they fill by themselves), Annuler: the tempo goes back, the pads stay. */
    @Test
    fun undoingAnOlderChangeKeepsTheReadyPads() {
        val vm = vm()
        val tempo = vm.project.value.tempoBpm
        vm.setTempo(tempo + 7)
        vm.fillLiveStarter(SoundLibraryViewModel(app)::liveStarter)
        waitFor("the pads filled") { vm.project.value.live.at(0) != null }
        vm.undo()
        assertEquals("undone", tempo, vm.project.value.tempoBpm, 0.001)
        assertNotNull("the ready pads stay", vm.project.value.live.at(0))
    }

    /** Witness: a change made once the pads are there, undone, leaves them. */
    @Test
    fun controlUndoingAChangeMadeAfterThemKeepsTheReadyPads() {
        val vm = vm()
        vm.fillLiveStarter(SoundLibraryViewModel(app)::liveStarter)
        waitFor("the pads filled") { vm.project.value.live.at(0) != null }
        vm.setTempo(vm.project.value.tempoBpm + 7)
        vm.undo()
        assertNotNull(vm.project.value.live.at(0))
    }

    /** A setting changed on page A, page C shown, Annuler: the setting goes back, page C stays. */
    @Test
    fun undoingAnOlderChangeKeepsThePageShown() {
        val vm = vm()
        val tempo = vm.project.value.tempoBpm
        vm.setTempo(tempo + 7)
        vm.padLive.setPage(2)
        vm.undo()
        assertEquals("undone", tempo, vm.project.value.tempoBpm, 0.001)
        assertEquals("page C stays", 2, vm.project.value.padLive.page)
    }

    /** Witness: the page chosen before the change stays. */
    @Test
    fun controlUndoingAChangeMadeOnThePageShownKeepsIt() {
        val vm = vm()
        vm.padLive.setPage(2)
        vm.setTempo(vm.project.value.tempoBpm + 7)
        vm.undo()
        assertEquals(2, vm.project.value.padLive.page)
    }

    /** Stars won stay won: « Annuler » an earlier edit does not take them back. */
    @Test
    fun undoingAnEarlierEditKeepsTheStars() {
        val vm = live(arrayOf(8 to LiveClip("c.wav", "Clap", 1, oneShot = true), 9 to LiveClip("d.wav", "Clap", 1, oneShot = true)))
        vm.padLive.rename(8, "Mon clap")
        val ctl = vm.padLive.challenge
        play(vm, ctl)
        val won = vm.project.value.padLive.stars
        assertTrue("stars won: $won", won.any { it > 0 })
        vm.undo()
        assertEquals("the stars won", won, vm.project.value.padLive.stars)
    }

    /** The same through Rétablir: the step made again takes neither the stars nor the page. */
    @Test
    fun redoingKeepsTheStarsAndThePage() {
        val vm = vm()
        vm.setTempo(vm.project.value.tempoBpm + 7)
        vm.undo()
        vm.padLive.setPage(2)
        vm.session.editQuietly { it.copy(padLive = it.padLive.withStars(1, 3)) }
        vm.redo()
        assertEquals("page C stays", 2, vm.project.value.padLive.page)
        assertEquals("the stars won", listOf(3), vm.project.value.padLive.stars)
    }

    /** Control: a step that had emptied the stars gives them back when undone. */
    @Test
    fun controlUndoingAStepThatEmptiedTheStarsGivesThemBack() {
        val vm = vm()
        vm.session.editQuietly { it.copy(padLive = it.padLive.withStars(1, 3)) }
        vm.session.edit { it.copy(padLive = PadLiveSet()) }
        vm.undo()
        assertEquals(listOf(3), vm.project.value.padLive.stars)
    }

    private fun live(pads: Array<Pair<Int, LiveClip>>): RhythmViewModel = vm().also { vm ->
        vm.session.edit { p ->
            val n = PadLive.newProject()
            p.copy(name = n.name, tempoBpm = 124.0, live = pads.fold(n.live) { l, (i, c) -> l.withAt(i, c) }, padLive = PadLiveSet(home = true))
        }
    }

    private fun play(vm: RhythmViewModel, ctl: ChallengeController) {
        var t = 1_000L
        ctl.now = { t }
        ctl.open(1)
        val c = (ctl.ui.value as ChallengeUi.Ready).c
        ctl.yourTurn()
        val from = 1_000L
        c.hits.forEach { h ->
            t = from + Math.round((h.beat - c.hits[0].beat) * c.beatMs)
            vm.padLive.touch(h.pad, true)
            vm.padLive.touch(h.pad, false)
        }
        assertTrue("done: ${ctl.ui.value}", ctl.ui.value is ChallengeUi.Done)
    }
}
