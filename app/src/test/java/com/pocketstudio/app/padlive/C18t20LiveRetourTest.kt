package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** C18T-20, copied from the search tests: ↶ right after a take or a tempo set by a sound, and « Tout couper » during a « Montée ». */
@RunWith(RobolectricTestRunner::class)
class C18t20LiveRetourTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        @Volatile var clock = -1
        @Volatile var mark = -1
        override fun sceneSwaps(): Int = 0
        override fun transportStep(): Int = clock
        override fun transportPosition(): Double = clock.toDouble()
        override fun songMarkStep(): Int = mark
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private var vmUnderTest: RhythmViewModel? = null

    @After
    fun noEngine() {
        vmUnderTest?.let {
            it.livePadsSoundingForTest = emptySet()
            it.stop()
        }
        ClosingSaves.awaitIdleBlocking(15_000)
        shadowOf(Looper.getMainLooper()).idle()
        NativeEngine.sink = null
    }

    private fun settle(done: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (System.currentTimeMillis() < until && !done()) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun shape(p: Project) = Triple(p.audioTracks.map { it.name to it.clip?.file }, p.song.size, p.live.all.map { it?.name })

    private fun hasPads(p: Project) = p.audioTracks.any { it.name == "Pads live" }

    private class Taken(val vm: RhythmViewModel, val before: Triple<*, *, *>)

    /** A take with pads, just ended by its button: its audio track is still being written. */
    private fun takeJustEnded(end: Int = 80): Taken {
        File(app.filesDir, "projects").deleteRecursively()
        val sink = Silent()
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        vmUnderTest = vm
        vm.playingForTest = false
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        val rate = 48_000
        val tone = FloatArray(rate) { i -> 0.5f * kotlin.math.sin(2.0 * Math.PI * 220.0 * i / rate).toFloat() }
        listOf(0, 1).forEach { pad ->
            val (sample, prepared) = vm.padSamples.add(Pcm(tone, 1, rate), "Son $pad")
            vm.padSamples.register(prepared)
            vm.session.edit { it.copy(live = it.live.with(pad, LiveClip(sample.file, "Son $pad", beats = 4))) }
        }
        shadowOf(Looper.getMainLooper()).idle()
        val before = shape(vm.project.value)
        val depth = vm.session.undoDepth

        vm.togglePlay()
        sink.clock = 5
        vm.togglePerformance()
        sink.clock = 16
        sink.mark = 16
        vm.tickPerformance()
        assertTrue(vm.take.value is TakeUi.Recording)
        // Many taps, two pads (each starts on the next bar line): pad 0 plays twice, pad 1 once, all in the same take.
        listOf(17 to 0, 18 to 1, 40 to 0, 50 to 0).forEach { (at, pad) ->
            sink.clock = at
            vm.toggleLive(pad)
        }
        sink.clock = end
        vm.togglePerformance()
        assertTrue("ended: ${vm.take.value}", vm.take.value is TakeUi.Done)
        assertFalse("the pads' track is still being written", hasPads(vm.project.value))
        return Taken(vm, before)
    }

    /** The reference: ↶ once the track is written, then ↷. */
    @Test
    fun undoOnceTheTrackIsWrittenTakesAllAway() {
        val t = takeJustEnded()
        settle { hasPads(t.vm.project.value) }
        assertTrue("written", hasPads(t.vm.project.value))
        t.vm.undo()
        settle { !hasPads(t.vm.project.value) }
        assertEquals(t.before, shape(t.vm.project.value))
        assertTrue("↷", t.vm.session.canRedo.value)
    }

    @Test
    fun undoWhileTheTrackIsWrittenTakesAllAwayToo() {
        val t = takeJustEnded()
        t.vm.undo()
        assertEquals("undone at once", t.before, shape(t.vm.project.value))
        // The writing ends (it takes well under a second here).
        var idle = 0
        settle { if (t.vm.sampleTask.value == null) idle++ else idle = 0; hasPads(t.vm.project.value) || idle > 100 }
        assertFalse("the undone take's pads come back on a track (↷ possible: ${t.vm.session.canRedo.value})", hasPads(t.vm.project.value))
        assertTrue("↷ gives the take back", t.vm.session.canRedo.value)
    }

    @Test
    fun aTakeUndoneIsNoLongerSaidWritten() {
        val t = takeJustEnded()
        settle { hasPads(t.vm.project.value) }
        t.vm.undo()
        settle { !hasPads(t.vm.project.value) }
        assertFalse("the screen still says the take is kept: ${t.vm.take.value}", t.vm.take.value is TakeUi.Done)
    }

    /** A long take's pads still being written while a short new version is played and ended: neither takes the other's place. */
    @Test
    fun aNewVersionPlayedWhileThePadsOfTheTakeBeforeAreWrittenKeepsItsOwn() {
        val t = takeJustEnded(end = 816)
        val vm = t.vm
        val sink = NativeEngine.sink as Silent
        val first = vm.project.value.liveTake
        val firstSong = vm.project.value.song
        vm.setTakeAppend(false)
        if (!vm.transport.value.playing) vm.togglePlay()
        sink.clock = 820
        vm.togglePerformance()
        sink.clock = 832
        sink.mark = 832
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        sink.clock = 833
        vm.toggleLive(1)
        sink.clock = 880
        vm.togglePerformance()
        val second = vm.project.value.liveTake
        assertTrue("two takes", first != second)
        fun tracks() = vm.project.value.audioTracks.filter { it.name == "Pads live" }
        assertTrue("both still being written", tracks().isEmpty())
        // P-57, S-20-8: « Je refais une version avec des pads : elle ne prend pas chaque fois une nouvelle piste audio sur les huit. »
        settle { tracks().sumOf { t -> listOfNotNull(t.clip).size + t.otherTakes.size } == 2 }
        assertEquals("both written, on one track", 1, tracks().size)
        val heard = tracks().filter { it.clip != null }
        assertEquals("one is heard", 1, heard.size)
        assertTrue("the new version's own: ${heard[0].clip!!.seconds} s", heard[0].clip!!.seconds < 20.0)
        assertTrue("the other waits in « Prises »", tracks().single().otherTakes.single().seconds > 60.0)
        assertEquals("« Pistes séparées » is the new version's", heard[0].id, vm.project.value.padLive.take?.track)
        // ↶ until the new version goes: the take before is still the song.
        repeat(4) { if (vm.project.value.liveTake == second) vm.undo() }
        assertEquals("the take before comes back, not the song before both", first, vm.project.value.liveTake)
        assertEquals(firstSong, vm.project.value.song)
        assertTrue("with its pads", tracks().any { it.clip != null && it.clip!!.seconds > 60.0 })
    }

    /** ↶ of the second take while the first one's pads are still being written: they come, and ↷ still gives the second. */
    @Test
    fun thePadsOfATakeWrittenLateLeaveRedoAlone() {
        val t = takeJustEnded(end = 816)
        val vm = t.vm
        val sink = NativeEngine.sink as Silent
        val first = vm.project.value.liveTake
        vm.setTakeAppend(false)
        if (!vm.transport.value.playing) vm.togglePlay()
        sink.clock = 820
        vm.togglePerformance()
        sink.clock = 832
        sink.mark = 832
        vm.tickPerformance()
        sink.clock = 880
        vm.togglePerformance()
        val second = vm.project.value.liveTake
        vm.undo()
        assertEquals(first, vm.project.value.liveTake)
        assertFalse("still being written", hasPads(vm.project.value))
        settle { hasPads(vm.project.value) }
        assertTrue("the first take has its pads", vm.project.value.audioTracks.any { it.name == "Pads live" && it.clip != null })
        assertTrue("↷ is still there", vm.session.canRedo.value)
        vm.redo()
        assertEquals("↷ gives the second take back", second, vm.project.value.liveTake)
        assertTrue("without the first one's pads in it", vm.project.value.audioTracks.none { it.name == "Pads live" && it.clip != null })
    }

    /** ↶ of a change made after a take « à la suite » leaves the writing of the take before alone. */
    @Test
    fun aTakeWrittenAfterDoesNotLoseThePadsOfTheTakeBefore() {
        val t = takeJustEnded(end = 816)
        val vm = t.vm
        val sink = NativeEngine.sink as Silent
        vm.setTakeAppend(true)
        if (!vm.transport.value.playing) vm.togglePlay()
        sink.clock = 820
        vm.togglePerformance()
        sink.clock = 832
        sink.mark = 832
        vm.tickPerformance()
        sink.clock = 880
        vm.togglePerformance()
        assertTrue("ended: ${vm.take.value}", vm.take.value is TakeUi.Done)
        vm.toggleHit(3, 6)
        vm.undo()
        settle { hasPads(vm.project.value) }
        assertTrue("the first take's pads are in the song", vm.project.value.audioTracks.any { it.name == "Pads live" && it.clip != null })
    }

    /** The last audio track taken while the pads were being written: said, never « tes pads sont sur la piste ». */
    @Test
    fun noAudioTrackLeftWhenThePadsAreWrittenIsSaid() {
        val vm = takeJustEnded(end = 816).vm
        // None empty: « Avec huit pistes audio dont une vide, les pads d'une prise Live se posent sur la piste vide »
        // (C18-rythme-79, docs/audits/ultra/c18t-91b-rapport.md). They were eight empty ones here before.
        vm.session.edit { p ->
            val full = generateSequence(p) { it.addAudioTrack("Voix") }.last()
            full.copy(audioTracks = full.audioTracks.map { t -> if (t.clip != null) t else t.copy(clip = AudioClip("voix.wav", "Voix", seconds = 2.0, song = true)) })
        }
        assertFalse("still being written", hasPads(vm.project.value))
        settle { vm.notice.value?.contains("pads live") == true }
        assertEquals("Les pistes audio sont toutes prises : les pads live de cette prise n'ont pas été gardés.", vm.notice.value)
        assertFalse(hasPads(vm.project.value))
    }
}
