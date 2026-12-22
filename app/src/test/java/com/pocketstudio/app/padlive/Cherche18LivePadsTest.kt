package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.addAudioTrack
import kotlinx.coroutines.CompletableDeferred
import org.junit.After
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.job
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone live: red proofs on Pad Live (pads, packs, challenge stars, « Enregistrer ce que je joue »). */
@RunWith(RobolectricTestRunner::class)
class Cherche18LivePadsTest {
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

    private class Recorder(private val frames: Int) : ResampleSource {
        @Volatile var state = 0
        var refuse = false
        override fun start(seconds: Int): Long { state = 0; return if (refuse) 0L else 7L }
        override fun status(handle: Long): LongArray = longArrayOf(state.toLong(), if (state >= 1) frames.toLong() else 0L)
        override fun stop(handle: Long) { state = 2 }
        override fun finish(handle: Long): FloatArray = FloatArray(frames * 2) { i -> 0.25f * kotlin.math.sin(i * 0.003f) }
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

    private fun record(vm: RhythmViewModel, recorder: Recorder) {
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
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

    /** Stars won stay won: « Annuler » an earlier edit does not take them back. */
    @Test
    fun undoingAnEarlierEditKeepsTheStars() {
        val vm = live(pads = arrayOf(8 to LiveClip("c.wav", "Clap", 1, oneShot = true), 9 to LiveClip("d.wav", "Clap", 1, oneShot = true)))
        vm.padLive.rename(8, "Mon clap")
        val ctl = vm.padLive.challenge
        play(vm, ctl)
        val won = vm.project.value.padLive.stars
        assertTrue("stars won: $won", won.any { it > 0 })
        vm.undo()
        assertEquals("the stars won", won, vm.project.value.padLive.stars)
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

    /** Sixteen bars of 5/4: the pad loops over all of them. */
    @Test
    fun aLongTakeInFiveKeepsAllItsBars() {
        val recorder = Recorder(Math.round(16 * 5 * 60.0 / 200.0 * 48_000).toInt())
        val vm = live(bpm = 200.0, beats = 5)
        vm.padLive.played.sourceForTest = recorder
        record(vm, recorder)
        val bars = (vm.padLive.played.ui.value as PlayedTakeUi.Done).bars
        assertTrue(vm.padLive.played.placeOnPad())
        waitFor("on its pad") { vm.project.value.live.at(0) != null }
        assertEquals("$bars bars of 5 beats", bars * 5, vm.project.value.live.at(0)!!.beats)
    }

    /** Slow tempo, never pressed again: the full minute ends the take in mid-bar; the bar begun is left out, not looped with a hole. */
    @Test
    fun aTakeEndedByTheFullMinuteKeepsWholeBarsOnly() {
        val recorder = Recorder(61 * 48_000)
        val vm = live(bpm = 50.0)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        recorder.state = 2  // the buffer is full: the engine ends the take by itself
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        val bars = (vm.padLive.played.ui.value as PlayedTakeUi.Done).bars
        assertEquals("$bars bars said: as many frames of sound", bars * 230_400, vm.padLive.played.takeForTest!!.frames)
    }

    /** The tempo changed between the take's end and nothing else: a take is counted at the tempo it was played at. */
    @Test
    fun aTempoChangedDuringTheTakeDoesNotMiscountIt() {
        val recorder = Recorder(Math.round(4 * 4 * 60.0 / 100.0 * 48_000).toInt())
        val vm = live(bpm = 100.0)
        vm.padLive.played.sourceForTest = recorder
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        vm.setTempo(150.0)
        vm.padLive.played.press()
        waitFor("the take") { vm.padLive.played.ui.value is PlayedTakeUi.Done }
        assertEquals("four bars played at 100", PlayedTakeUi.Done(4), vm.padLive.played.ui.value)
    }

    /** The phone full: the take is said lost or kept, never a crash, and it can be placed again. */
    @Test
    fun aFullPhoneDoesNotLoseTheTake() {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / 124.0 * 48_000).toInt())
        val vm = live()
        vm.padLive.played.sourceForTest = recorder
        record(vm, recorder)
        val samples = File(File(File(app.filesDir, "projects"), vm.projectId), "samples")
        samples.deleteRecursively()
        samples.parentFile?.mkdirs()
        samples.writeText("not a folder")
        // An error left to viewModelScope closes the app on a phone (no handler there): caught here on the job itself.
        val before = vm.viewModelScope.coroutineContext.job.children.toSet()
        var error: Throwable? = null
        vm.padLive.played.placeOnPad()
        (vm.viewModelScope.coroutineContext.job.children.toSet() - before).forEach { it.invokeOnCompletion { e -> if (e != null) error = e } }
        runCatching { waitFor("the write ended") { error != null || vm.project.value.live.at(0) != null || vm.padLive.played.message.value != null } }
        assertEquals("the app closes on this error, nothing said; the take: ${vm.padLive.played.ui.value}, kept ${vm.padLive.played.takeForTest != null}", null, error)
        assertTrue("the take still waits for a place: ${vm.padLive.played.ui.value}", vm.padLive.played.ui.value is PlayedTakeUi.Done)
    }

    /** Two takes put in bricks: two names. */
    @Test
    fun twoTakesInBricksHaveTwoNames() {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / 124.0 * 48_000).toInt())
        val vm = live()
        vm.padLive.played.sourceForTest = recorder
        repeat(2) { i ->
            record(vm, recorder)
            assertTrue(vm.padLive.played.placeInBrick())
            waitFor("take ${i + 1} in its brick") { vm.project.value.audioTracks.count { it.clip != null } == i + 1 }
            settle()
        }
        val names = vm.project.value.audioTracks.mapNotNull { it.clip?.name }
        assertEquals("$names", names.size, names.toSet().size)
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
        assertNotNull("something said on the screen", vm.padLive.played.message.value)
    }

    /** The name wiped letter by letter: the pad keeps the name it had. */
    @Test
    fun aNameWipedLetterByLetterStays() {
        val vm = live(pads = arrayOf(0 to LiveClip("a.wav", "Kick", 1, oneShot = true)))
        listOf("Kic", "Ki", "K", "").forEach { vm.padLive.rename(0, it) }
        assertEquals("Kick", vm.project.value.live.at(0)?.name)
    }

    /** The eight audio tracks taken: « Dans une brique » is refused in words, the take still waits for a place. */
    @Test
    fun aTakeRefusedByTheBricksIsKept() {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / 124.0 * 48_000).toInt())
        val vm = live()
        vm.session.edit { p ->
            var q = p
            while (true) q = q.addAudioTrack() ?: break
            q.copy(audioTracks = q.audioTracks.mapIndexed { i, t -> t.copy(clip = AudioClip("v$i.wav", "Voix $i", 2.0)) })
        }
        assertEquals("the eight taken", 8, vm.project.value.audioTracks.count { it.clip != null })
        vm.padLive.played.sourceForTest = recorder
        record(vm, recorder)
        vm.padLive.played.placeInBrick()
        waitFor("refused") { vm.sampleTask.value is com.pocketstudio.app.rhythm.SampleTask.Failed }
        assertTrue("in no brick", vm.project.value.audioTracks.none { !it.clip!!.name.startsWith("Voix") })
        assertNotNull("the take is lost, said: « ${vm.padLive.played.message.value} »", vm.padLive.played.takeForTest)
    }

    /** The pad of the challenge emptied during the try: the challenge does not go on asking for a pad that no longer answers. */
    @Test
    fun aChallengePadEmptiedDoesNotLeaveAnEndlessTry() {
        val vm = live(pads = arrayOf(8 to LiveClip("c.wav", "Clap", 1, oneShot = true), 9 to LiveClip("d.wav", "Clap", 1, oneShot = true)))
        val ctl = vm.padLive.challenge
        ctl.open(1)
        val c = (ctl.ui.value as ChallengeUi.Ready).c
        ctl.yourTurn()
        vm.clearLive(c.hits.first().pad)
        ctl.refresh() // what Pad Live's screen calls when the pads change
        c.hits.forEach { h ->
            vm.padLive.touch(h.pad, true)
            vm.padLive.touch(h.pad, false)
        }
        assertTrue("every hit touched, still waiting: ${ctl.ui.value}", ctl.ui.value !is ChallengeUi.YourTurn)
    }

    /** Headphones out, a call, « Arrêter » of the notification: a take being recorded ends and is kept, as with « Tout couper ». */
    @Test
    fun headphonesOutDuringATakeEndsTheTake() {
        val recorder = Recorder(Math.round(2 * 4 * 60.0 / 124.0 * 48_000).toInt())
        val vm = live()
        vm.padLive.played.sourceForTest = recorder
        vm.togglePlay()
        vm.padLive.played.press()
        recorder.state = 1
        waitFor("recording") { vm.padLive.played.ui.value is PlayedTakeUi.Recording }
        val service = org.robolectric.Robolectric.buildService(com.pocketstudio.app.playback.PlaybackService::class.java).create().get()
        service.player.onStop()
        settle()
        assertEquals("the music stopped", false, vm.transport.value.playing)
        assertTrue("still said recording: ${vm.padLive.played.ui.value}", vm.padLive.played.ui.value is PlayedTakeUi.Done)
        service.onDestroy()
    }
}
