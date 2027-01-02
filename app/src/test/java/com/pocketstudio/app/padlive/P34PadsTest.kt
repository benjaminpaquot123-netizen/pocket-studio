package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.PadMode
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Lot P-34: a pad's length through its modes and « Annuler » (S-26-3), the pages left before their sounds come (S-26-4), a
 * second finger on a hit that waits (S-50-7), a hit of a group over as the next one is touched (S-20-4).
 */
@RunWith(RobolectricTestRunner::class)
class P34PadsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The pads as ClipLauncher switches them; [stale]: what is still read of a hit that just ended. */
    private class Engine : CommandSink {
        val states = IntArray(NativeEngine.LIVE_PADS)
        var stale: Int? = null
        val struck = mutableListOf<Pair<Int, Float>>()
        private val oneShot = BooleanArray(NativeEngine.LIVE_PADS) { true }
        private var next = 1L

        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == CLIP_PARAM && b == 1) oneShot[a] = value > 0.5f
            if (type != TOGGLE_CLIP || a !in states.indices) return
            stale = null
            when {
                states[a] == 2 && !oneShot[a] -> states[a] = 0
                states[a] == 1 -> states[a] = 0
                else -> {
                    states[a] = 1
                    struck += a to value
                }
            }
        }

        override fun clipStates(out: IntArray) {
            states.copyInto(out)
            stale?.let { out[it] = 2 }
        }

        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val engine = Engine()

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = engine
    }

    @After
    fun tearDown() {
        ClosingSaves.awaitIdleBlocking(10_000)
        NativeEngine.sink = null
    }

    private fun idle(ms: Long = 0) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            idle(50)
            Thread.sleep(5)
        }
    }

    private fun settle() = repeat(60) { idle(50); Thread.sleep(5) }

    private fun live(vararg pads: Pair<Int, LiveClip>): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.session.edit { p ->
            val n = PadLive.newProject()
            p.copy(name = n.name, live = pads.fold(n.live) { l, (i, c) -> l.withAt(i, c) }, padLive = PadLiveSet(home = true, page = 0))
        }
        idle()
    }

    private val hit = LiveClip("a.wav", "Coup", 1, oneShot = true)
    private fun RhythmViewModel.mode(vararg modes: PadMode) = modes.forEach { padLive.setMode(0, it) }
    private fun RhythmViewModel.beats() = project.value.live.at(0)?.beats

    // --- S-26-3 -------------------------------------------------------------------------------------------------------

    @Test
    fun aHitUndonePastAChosenBeatStillMakesABar() {
        val vm = live(0 to hit)
        vm.mode(PadMode.HOLD, PadMode.LOOP)
        vm.padLive.setBeats(0, 1)
        repeat(2) { vm.session.undo(); idle() }
        assertEquals("back to held", true, vm.project.value.live.at(0)?.hold)
        vm.mode(PadMode.LOOP)
        assertEquals("a bar, nobody chose the beat", 4, vm.beats())
    }

    @Test
    fun aHitUndoneTakesTheLengthItHadThen() {
        val vm = live(0 to LiveClip("a.wav", "Boucle", 8))
        vm.mode(PadMode.SHOT, PadMode.LOOP)
        vm.padLive.setBeats(0, 2)
        vm.mode(PadMode.SHOT)
        repeat(3) { vm.session.undo(); idle() }
        assertEquals("back to the hit", true, vm.project.value.live.at(0)?.oneShot)
        vm.mode(PadMode.LOOP)
        assertEquals("the length it had before that hit", 8, vm.beats())
    }

    @Test
    fun aHitKeepsItsLengthAfterTheAppWasStartedAgain() {
        val vm = kept("p34-long", LiveClip("a.wav", "Boucle", 8))
        vm.mode(PadMode.SHOT)
        val back = again(vm)
        assertEquals("still a hit", true, back.project.value.live.at(0)?.oneShot)
        back.mode(PadMode.LOOP)
        assertEquals("its own length", 8, back.beats())
    }

    @Test
    fun aHitMadeHeldMakesABarAfterTheAppWasStartedAgain() {
        val vm = kept("p34-held", hit)
        vm.mode(PadMode.HOLD)
        val back = again(vm)
        assertEquals("still held", true, back.project.value.live.at(0)?.hold)
        back.mode(PadMode.LOOP)
        assertEquals("a bar", 4, back.beats())
    }

    private fun kept(id: String, clip: LiveClip): RhythmViewModel {
        val n = PadLive.newProject()
        ProjectStore(File(app.filesDir, "projects")).save(id, n.copy(live = n.live.withAt(0, clip)))
        CurrentProject.set(app, id)
        return RhythmViewModel(app).also { idle(100) }
    }

    private fun again(vm: RhythmViewModel): RhythmViewModel {
        idle(100)
        var saved = false
        vm.viewModelScope.launch { saved = vm.session.flush() }
        waitFor("saved") { saved }
        ClosingSaves.awaitIdleBlocking(10_000)
        return RhythmViewModel(app).also { idle(100) }
    }

    // --- S-26-4 -------------------------------------------------------------------------------------------------------

    private fun filled(p: Project) = (0..3).map { PadLive.filled(p.live, it) > 0 }

    private fun gated(vm: RhythmViewModel) = CompletableDeferred<Unit>().also { gate ->
        vm.padLive.makerForTest = PackMaker { _, _, _ ->
            gate.await()
            listOf(PackSound(0, Pcm(FloatArray(9_600) { 0.2f }, 1, 48_000), "Neuf") { file -> LiveClip(file, "Neuf", 4) })
        }
    }

    private fun RhythmViewModel.open(page: Int) {
        padLive.setPage(page)
        padLive.fillShownPage { emptyMap() }
        idle(50)
    }

    @Test
    fun everyPageLeftBeforeItIsReadyIsFilled() {
        val vm = live()
        val gate = gated(vm)
        (1..3).forEach { vm.open(it) }
        vm.padLive.setPage(0)
        gate.complete(Unit)
        settle()
        assertEquals("pages A to D", listOf(false, true, true, true), filled(vm.project.value))
        assertEquals("the page shown stays", 0, vm.project.value.padLive.shownPage)
    }

    @Test
    fun aPageLeftForAPackOfAnotherPageIsFilledAfterIt() {
        val vm = live()
        val gate = gated(vm)
        vm.open(1)
        vm.padLive.setPage(0)
        vm.padLive.loadPack(PadLive.PACKS.last().id) { emptyMap() }
        gate.complete(Unit)
        settle()
        assertEquals("the pack and the page left", listOf(true, true, false, false), filled(vm.project.value))
        assertEquals(PadLive.PACKS.last().id, vm.project.value.padLive.packOf(0))
    }

    // --- S-50-7 -------------------------------------------------------------------------------------------------------

    @Test
    fun aSecondFingerDoesNotTakeBackTheHitThatWaits() {
        val vm = live(0 to hit, 1 to hit)
        vm.togglePlay()
        waitFor("playing") { vm.transport.value.playing }
        vm.padLive.touch(0, true)
        vm.padLive.touch(0, true)
        assertEquals("the hit still waits for its beat", 1, engine.states[0])
        vm.padLive.touch(0, false)
        // Witness: the finger up, a new touch takes it back, as before.
        vm.padLive.touch(0, true)
        assertEquals("taken back", 0, engine.states[0])
    }

    // --- S-20-4 -------------------------------------------------------------------------------------------------------

    @Test
    fun aHitOverAsTheNextOfItsGroupIsTouchedIsNotHeardAgain() {
        val vm = live(0 to hit.copy(group = 1), 1 to hit.copy(file = "b.wav", group = 1))
        engine.stale = 0
        vm.padLive.touch(1, true)
        assertTrue("struck again: ${engine.struck}", engine.struck.none { it.first == 0 && it.second > 0.001f })
        idle(500)
        assertEquals("it goes off", 0, engine.states[0])
        assertEquals("the pad touched plays at its strength", listOf(1 to 1f), engine.struck.filter { it.first == 1 })
    }

    @Test
    fun aHitTouchedAgainAfterItWasCutStillPlays() {
        val vm = live(0 to hit.copy(group = 1), 1 to hit.copy(file = "b.wav", group = 1))
        engine.states[0] = 2
        vm.padLive.touch(1, true)
        assertEquals("cut", 0, engine.states[0])
        vm.padLive.touch(1, false)
        vm.padLive.touch(0, true)
        idle(500)
        assertEquals("the hit asked for", 1, engine.states[0])
    }

    private companion object {
        /** NativeEngine's CMD_CLIP_PARAM and CMD_TOGGLE_CLIP. */
        const val CLIP_PARAM = 45
        const val TOGGLE_CLIP = 46
    }
}
