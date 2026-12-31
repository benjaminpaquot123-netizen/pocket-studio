package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import kotlinx.coroutines.CompletableDeferred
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

/** Lot C18T-26: Pad Live's pads keep what they are (a controller's key let go, packs, a pad's length and name). */
@RunWith(RobolectricTestRunner::class)
class C18t26PadsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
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

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun settle() = repeat(60) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    private fun live(bpm: Double = 124.0, beats: Int = 4, vararg pads: Pair<Int, LiveClip>): RhythmViewModel = RhythmViewModel(app).also { vm ->
        vm.livePadsSoundingForTest = emptySet()
        vm.session.edit { p ->
            val n = PadLive.newProject()
            p.copy(name = n.name, tempoBpm = bpm, beatsPerBar = beats, live = pads.fold(n.live) { l, (i, c) -> l.withAt(i, c) }, padLive = PadLiveSet(home = true))
        }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Sink()
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    /** « Tenir » held on a MIDI pad while the page changes: let go, the pad held stops, no other starts. */
    @Test
    fun aMidiPadHeldThroughAPageChangeStopsWhenLetGo() {
        val vm = live(pads = arrayOf(0 to LiveClip("a.wav", "Un", 4, hold = true), 16 to LiveClip("b.wav", "Deux", 4, hold = true)))
        val sent = ArrayList<Int>()
        vm.padLive.toggleForTest = { sent += it }
        vm.padLive.midiPad(0, true)
        vm.livePadsSoundingForTest = setOf(0)
        vm.padLive.setPage(1)
        vm.padLive.midiPad(0, false)
        assertEquals("on, then off", listOf(0, 0), sent)
    }

    /** Page B opened then page C at once: both get their sounds. */
    @Test
    fun aPageOpenedWhileAnotherFillsGetsItsPackToo() {
        val vm = live()
        val gate = CompletableDeferred<Unit>()
        vm.padLive.makerForTest = PackMaker { _, bpm, _ ->
            gate.await()
            listOf(PackSound(0, Pcm(FloatArray(96_000) { 0.2f }, 1, 48_000), "Batterie") { file -> LiveClip(file, "Batterie", 4, bpm = bpm) })
        }
        vm.padLive.setPage(1)
        vm.padLive.fillShownPage { emptyMap() }
        vm.padLive.setPage(2)
        vm.padLive.fillShownPage { emptyMap() }
        gate.complete(Unit)
        waitFor("page B filled") { vm.project.value.live.at(16) != null }
        settle()
        assertNotNull("page C shown and still empty", vm.project.value.live.at(32))
    }

    /** « Coup » tried on a loop, then « Boucle » again: the loop is as before. */
    @Test
    fun aLoopTriedAsAHitKeepsItsLength() {
        val vm = live(pads = arrayOf(0 to LiveClip("a.wav", "Boucle", 8, bpm = 124.0)))
        vm.padLive.setMode(0, com.pocketstudio.model.PadMode.SHOT)
        vm.padLive.setMode(0, com.pocketstudio.model.PadMode.LOOP)
        assertEquals("beats", 8, vm.project.value.live.at(0)?.beats)
    }

    /** A pack that could not be made is told, not only written in the log. */
    @Test
    fun aPackThatFailsIsSaid() {
        val vm = live()
        vm.padLive.makerForTest = PackMaker { _, _, _ -> error("no space left") }
        vm.padLive.loadPack("fete") { emptyMap() }
        settle()
        assertEquals("ended", null, vm.padLive.busy.value)
        assertNotNull("something said on the screen", vm.padLive.said.value)
    }

    /** The name wiped letter by letter: the pad keeps the name it had. */
    @Test
    fun aNameWipedLetterByLetterStays() {
        val vm = live(pads = arrayOf(0 to LiveClip("a.wav", "Kick", 1, oneShot = true)))
        vm.padLive.nameOpen(0)
        listOf("Kic", "Ki", "K", "").forEach { vm.padLive.rename(0, it) }
        assertEquals("Kick", vm.project.value.live.at(0)?.name)
    }

    /** A name typed and its field closed: wiped later, the pad keeps that one, not the older one. */
    @Test
    fun aNameTypedBeforeIsTheOneKept() {
        val vm = live(pads = arrayOf(0 to LiveClip("a.wav", "Kick", 1, oneShot = true)))
        vm.padLive.nameOpen(0)
        vm.padLive.rename(0, "Boum")
        vm.padLive.nameDone()
        vm.padLive.nameOpen(0)
        listOf("Bou", "").forEach { vm.padLive.rename(0, it) }
        assertEquals("Boum", vm.project.value.live.at(0)?.name)
    }

    /** « Coup » → « Tenir » → « Boucle »: a bar, as straight to « Boucle »; a loop through all three modes keeps its length. */
    @Test
    fun aHitGoesThroughHeldToABar() {
        val vm = live(beats = 3, pads = arrayOf(0 to LiveClip("a.wav", "Coup", 1, oneShot = true), 1 to LiveClip("b.wav", "Boucle", 6)))
        for (mode in listOf(com.pocketstudio.model.PadMode.HOLD, com.pocketstudio.model.PadMode.SHOT, com.pocketstudio.model.PadMode.HOLD, com.pocketstudio.model.PadMode.LOOP)) {
            vm.padLive.setMode(0, mode)
            vm.padLive.setMode(1, mode)
        }
        assertEquals("the hit", 3, vm.project.value.live.at(0)?.beats)
        assertEquals("the loop", 6, vm.project.value.live.at(1)?.beats)
    }

    /** Pad Live closed while the controller's pad is held: let go, the pad stops all the same. */
    @Test
    fun aMidiPadHeldWhilePadLiveClosesStops() {
        val vm = live(pads = arrayOf(0 to LiveClip("a.wav", "Un", 4, hold = true)))
        val sent = ArrayList<Int>()
        vm.padLive.toggleForTest = { sent += it }
        vm.padLive.shown = true
        assertTrue(vm.padLive.midi(com.pocketstudio.app.midi.MidiCommand.Pad(0, 1f)))
        vm.livePadsSoundingForTest = setOf(0)
        vm.padLive.shown = false
        assertTrue("let go here", vm.padLive.midi(com.pocketstudio.app.midi.MidiCommand.PadUp(0)))
        assertEquals("on, then off", listOf(0, 0), sent)
        assertTrue("another one is not Pad Live's", !vm.padLive.midi(com.pocketstudio.app.midi.MidiCommand.PadUp(1)))
    }

    /** A page's own pack that fails is told once and not tried for ever; read, the word goes. */
    @Test
    fun aPageWhosePackFailsIsNotAskedForEver() {
        val vm = live()
        var made = 0
        vm.padLive.makerForTest = PackMaker { _, _, _ -> made++; error("no space left") }
        vm.padLive.setPage(1)
        vm.padLive.fillShownPage { emptyMap() }
        vm.padLive.fillShownPage { emptyMap() }
        settle()
        assertTrue("made $made times", made in 1..2)
        assertNotNull(vm.padLive.said.value)
        vm.padLive.saidShown()
        assertEquals(null, vm.padLive.said.value)
    }

    private fun oneSound(bpm: Double) = listOf(PackSound(0, Pcm(FloatArray(96_000) { 0.2f }, 1, 48_000), "Batterie") { file -> LiveClip(file, "Batterie", 4, bpm = bpm) })

    /** Page B's pack fails while page C waits for its own: the failure is still said once C is filled. */
    @Test
    fun aFailedPackIsStillSaidOnceTheNextPageIsFilled() {
        val vm = live()
        val gate = CompletableDeferred<Unit>()
        var made = 0
        vm.padLive.makerForTest = PackMaker { _, bpm, _ ->
            if (made++ == 0) { gate.await(); error("no space left") }
            oneSound(bpm)
        }
        vm.padLive.setPage(1)
        vm.padLive.fillShownPage { emptyMap() }
        settle()
        vm.padLive.setPage(2)
        vm.padLive.fillShownPage { emptyMap() }
        gate.complete(Unit)
        waitFor("page C filled") { vm.project.value.live.at(32) != null }
        settle()
        assertNotNull("page B's failure", vm.padLive.said.value)
    }

    /**
     * Page B left and shown again while its own pack is made: that pack fails, it is not made again by itself.
     * Page C, left too, now gets its own (lot P-34, S-26-4: « Je quitte une page de pads avant qu'elle soit prête : elle se
     * remplit quand même. »; it was one pack made in all).
     */
    @Test
    fun aPageLeftAndBackIsNotFilledTwice() {
        val vm = live()
        val gate = CompletableDeferred<Unit>()
        val made = mutableListOf<String>()
        vm.padLive.makerForTest = PackMaker { pack, _, _ -> made += pack.id; gate.await(); error("no space left") }
        for (page in listOf(1, 2, 1)) {
            vm.padLive.setPage(page)
            vm.padLive.fillShownPage { emptyMap() }
            settle()
        }
        gate.complete(Unit)
        settle()
        assertEquals("packs made", listOf(PadLive.FIRST_PACKS[1], PadLive.FIRST_PACKS[2]), made)
    }
}
