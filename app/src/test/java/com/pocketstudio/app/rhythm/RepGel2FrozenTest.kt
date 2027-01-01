package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * REP-GEL-2, S-85-1: « Un instrument est gelé, le morceau joue ; la partie se met à tourner en boucle par un de ces trois
 * chemins (fin d'une prise du morceau, reprise en main en direct, fin d'une écoute seule) : l'instrument gelé s'entend
 * toujours. » Outside the song its frozen sound is gone: the instrument itself has its notes back.
 */
@RunWith(RobolectricTestRunner::class)
class RepGel2FrozenTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The engine's last word per strip, whether each audio track sounds, and the notes sent. */
    private class Sink(private val strips: AloneEngineSink = AloneEngineSink()) : CommandSink by strips {
        val audioOn = HashMap<Int, Boolean>()
        /** How many notes the first track is left with in the part playing now (null: nothing sent). */
        @Volatile var notes: Int? = null
        private var staging = false

        /** The music goes on outside the song: the engine lets every song clip go, a frozen sound included. */
        var songLeft = false
        /** The transport's step, moved on by the test (-1: stopped). */
        @Volatile var step = -1
        val playing get() = strips.playing
        fun heard(track: Int) = strips.heardTrack(InstrumentTrack.mixerChannel(track))
        override fun transportStep(): Int = step
        override fun transportPosition(): Double = step.toDouble()
        /** Where a take marked the song (-1: nowhere), at once. */
        private var mark = -1
        override fun songMarkStep(): Int = mark
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == AUDIO_ON) audioOn[a] = value > 0.5f
            if (target == 0L && type == STAGING) staging = value > 0.5f || a != 0
            if (target == 0L && type == ARM_SCENE_SWAP && b == LEAVES_SONG) songLeft = true
            if (target == 0L && type == MARK_SONG) mark = if (a <= 0) -1 else if (step < 0) 0 else (step / a + 1) * a
            if (target == 0L && type == SYNTH_NOTE_COUNT && !staging && a shr 16 == 0) notes = a
            if (target == 0L && type == AloneListenVmTest.TRANSPORT) step = if (value > 0.5f) 0 else -1
            strips.post(target, type, value, a, b)
        }
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long = 100) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project): RhythmViewModel {
        val id = "repgel2-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
        vm.engineStarted()
        pass()
        return vm
    }

    private fun end(vm: RhythmViewModel) {
        vm.stop()
        pass(500)
    }

    /** A (two notes), B (three), A, the first instrument frozen into audio track 0 when [ice]; the second part is [second]. */
    private fun song(ice: Boolean, second: SongPart = SongPart(1)): Project {
        val a = NoteClip(16, listOf(Note(0, 24, 60), Note(96, 24, 64)))
        val b = NoteClip(16, listOf(Note(0, 24, 60), Note(96, 24, 64), Note(192, 24, 67)))
        val scenes = listOf(Scene("A", synthNotes = a), Scene("B", synthNotes = b))
        val p = Project(synthNotes = a, scenes = scenes, scene = 0, song = listOf(SongPart(0), second, SongPart(0))).sanitized().addTrack("Lead")!!
        return if (ice) Freeze.frozen(p, 0, "a.wav", 6.0, "Synthé")!! else p
    }

    /** The song plays its part [part]; its frozen instrument's synth is silent there, as its frozen sound plays. */
    private fun playing(ice: Boolean, part: Int = 0, second: SongPart = SongPart(1)): RhythmViewModel {
        val vm = open(song(ice, second))
        vm.playSongPart(part)
        vm.setFollowSong(false)
        pass(1_000)
        assertTrue("the song plays", sink.playing)
        if (ice) assertEquals("the frozen sound plays, its synth is silent", 0, sink.notes)
        if (ice) assertEquals("the frozen sound plays", true, sink.audioOn[0])
        sink.songLeft = false
        return vm
    }

    /** The notes the first instrument is left with once the music goes on outside the song; the music stops. */
    private fun left(vm: RhythmViewModel, ice: Boolean = true): Int? {
        assertTrue("the music goes on", sink.playing)
        assertTrue("outside the song", sink.songLeft)
        if (ice) assertEquals("still frozen", setOf(0), Freeze.frozenIds(vm.project.value))
        return sink.notes.also { end(vm) }
    }

    // Path b: a pad of the Live launched while the song plays.

    private fun tookOver(ice: Boolean, part: Int = 0, second: SongPart = SongPart(1)): Int? {
        val vm = playing(ice, part, second)
        vm.launchPad(SongPart.DRUMS, 1)
        pass()
        return left(vm, ice)
    }

    @Test
    fun control_aPadLaunchedLeavesAnInstrumentItsNotes() = assertEquals(2, tookOver(ice = false))

    @Test
    fun aPadLaunchedLeavesTheFrozenInstrumentHeard() = assertEquals("nothing is heard", 2, tookOver(ice = true))

    /** The part heard is the second one: its own notes, not those of the scene shown. */
    @Test
    fun aPadLaunchedInAnotherPartGivesThatPartsNotes() = assertEquals("B's notes", 3, tookOver(ice = true, part = 1))

    /** « Couper » in that part: silent before, silent after. */
    @Test
    fun control_aTrackCutInThePartStaysSilent() =
        assertEquals(0, tookOver(ice = true, part = 1, second = SongPart(1, muted = setOf(SongPart.inst(0)))))

    @Test
    fun aTrackOfTheLiveStoppedLeavesTheFrozenInstrumentHeard() {
        val vm = playing(ice = true)
        vm.stopLiveTrack(SongPart.DRUMS)
        pass()
        assertEquals("nothing is heard", 2, left(vm))
    }

    // Path a: the end of a song take.

    private fun take(vm: RhythmViewModel) {
        vm.togglePerformance()
        pass(200)
        sink.step = 16
        pass(300)
        sink.step = 40
        pass(300)
        assertTrue("it records: ${vm.take.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Recording)
        // The take puts the music back on the song: the frozen sound would come back there.
        assertEquals("during the take: the instrument", 2, sink.notes)
        assertEquals("during the take: its frozen sound, not on top of it", false, sink.audioOn[0])
        sink.songLeft = false
        vm.togglePerformance()
        pass(500)
        assertTrue("it is written: ${vm.take.value}", vm.take.value is com.pocketstudio.app.live.TakeUi.Done)
    }

    /** Begun while the song plays. */
    @Test
    fun theEndOfATakeOverTheSongLeavesTheFrozenInstrumentHeard() {
        val vm = playing(ice = true)
        take(vm)
        assertEquals("nothing is heard", 2, left(vm))
    }

    /** Begun while the part loops after the song (« ⟳ Partie »): the song was already left. */
    @Test
    fun theEndOfATakeOverTheLoopedPartLeavesTheFrozenInstrumentHeard() {
        val vm = playing(ice = true)
        vm.setLoopPart(true)
        pass(500)
        assertTrue("the part loops", sink.songLeft)
        take(vm)
        assertEquals("nothing is heard", 2, left(vm))
    }

    /** Begun from silence: the take plays the scene shown from its start. */
    @Test
    fun theEndOfATakeBegunFromSilenceLeavesTheFrozenInstrumentHeard() {
        val vm = open(song(ice = true))
        take(vm)
        assertEquals("nothing is heard", 2, left(vm))
    }

    // Path c: the end of a sound heard alone, its place being on the song.

    private fun heardAlone(vm: RhythmViewModel): Int? {
        vm.toggleAlone(AloneTarget.ofSongKey("audio:0"), from = "simple")
        pass(500)
        assertTrue("heard alone", vm.alone.value != null && sink.playing)
        sink.songLeft = false
        vm.stopAlone()
        pass(500)
        return left(vm)
    }

    /** Begun while the part loops. */
    @Test
    fun theEndOfTheFrozenSoundHeardAloneLeavesTheInstrumentHeard() {
        val vm = open(song(ice = true))
        vm.toggleTransport(songStep = NativeEngine.OUTSIDE_SONG)
        pass()
        assertEquals("nothing is heard", 2, heardAlone(vm))
    }

    /** Begun from the song, whose part was changed meanwhile: the song does not go on, the part loops. */
    @Test
    fun theEndOfASoundHeardAloneOverTheSongLeavesTheInstrumentHeardInTheLoop() {
        val vm = playing(ice = true)
        vm.toggleAlone(AloneTarget.ofSongKey("audio:0"), from = "simple")
        pass(500)
        assertTrue("heard alone", vm.alone.value != null && sink.playing)
        vm.setLoopPart(true)
        pass(500)
        sink.songLeft = false
        vm.stopAlone()
        pass(500)
        assertEquals("nothing is heard", 2, left(vm))
    }

    private companion object {
        const val AUDIO_ON = 56
        const val SYNTH_NOTE_COUNT = 27
        const val STAGING = 39
        const val ARM_SCENE_SWAP = 40
        const val LEAVES_SONG = 3
        const val MARK_SONG = 75
    }
}
