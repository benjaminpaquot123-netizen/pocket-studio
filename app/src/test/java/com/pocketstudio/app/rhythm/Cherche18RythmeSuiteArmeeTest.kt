package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SimpleMelody
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withAudioTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: the song plays, and « Joue dans », « Où elle joue » or a take changes what the next part, already sent to the engine, plays. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeSuiteArmeeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The bench engine, with every command posted kept as (type, value, a, b). */
    private class Recorder(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        val posts = java.util.concurrent.ConcurrentLinkedQueue<List<Number>>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            posts += listOf(type, value, a, b)
            bench.post(target, type, value, a, b)
        }
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun idle(ms: Long = 20) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** [p] opened, the whole song started, the posts of the start forgotten. */
    private fun playing(engine: Recorder, p: Project): RhythmViewModel {
        NativeEngine.sink = engine
        val id = "c18-suite-${System.nanoTime()}"
        File(app.filesDir, "projects").deleteRecursively()
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.song.size != p.song.size) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
        vm.toggleWholeSong()
        while (!vm.transport.value.playing && System.currentTimeMillis() < until) { idle(); Thread.sleep(5) }
        idle(300)
        assertTrue("the song plays", vm.transport.value.playing)
        engine.posts.clear()
        return vm
    }

    /** Two parts of one bar: drums in both, the 303 and the first track in the second only. */
    private fun twoParts(): Project {
        val base = Project()
        val a = Scene("A", drums = base.drums.toggle(0, 0).toggle(1, 4))
        val b = Scene(
            "B",
            drums = base.drums.toggle(0, 0).toggle(1, 8),
            acid = AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = it % 4 == 0) }),
            synthNotes = NoteClip(steps = 16, notes = listOf(Note(0, 96, 60))),
        )
        return base.copy(drums = a.drums, scenes = listOf(a, b), song = listOf(SongPart(0), SongPart(1)))
    }

    /** What the engine is told between [edit], made in the first part of [p], and the second part's first steps. */
    private fun after(p: Project, follow: Boolean = true, edit: (RhythmViewModel) -> Unit): List<List<Number>> {
        val engine = Recorder()
        val vm = playing(engine, p)
        if (!follow) vm.setFollowSong(false)
        assertEquals("still in the first part", 0, vm.sessionUi.value.songIndex)
        edit(vm)
        repeat(4) { idle(50) }
        assertEquals("the song goes on, no loop", false, vm.loopPart.value)
        assertEquals("still in the first part", 0, vm.sessionUi.value.songIndex)
        val told = engine.posts.toList()
        vm.togglePlay(); idle(300)
        return told
    }

    /** The last value of command [type] on [a] (and [b]) sent to the next part's copy (between CMD_STAGING 1 and 0); null: never sent. */
    private fun List<List<Number>>.staged(type: Int, a: Int, b: Int? = null): Float? {
        var staging = false
        var last: Float? = null
        for (post in this) when {
            post[0] == STAGING -> staging = post[1].toFloat() > 0f
            staging && post[0] == type && post[2] == a && (b == null || post[3] == b) -> last = post[1].toFloat()
        }
        return last
    }

    private fun withVoice(scene: Int?): Project {
        val p = twoParts().addAudioTrack("Voix")!!
        return p.withAudioTrack(p.audioTracks.last().copy(clip = AudioClip("a.wav", "Voix", 1.0, loopSteps = 16, bpm = 120.0, scene = scene)))
    }

    private fun RhythmViewModel.voice() = project.value.audioTracks.last().id

    @Test
    fun aVoiceKeptToTheFirstPartIsSilentInTheNext() {
        val p = withVoice(scene = null)
        assertEquals("the voice is off in the next part", 0f, after(p) { it.setAudioScene(it.voice(), 0) }.staged(AUDIO_ON, p.audioTracks.last().id))
    }

    @Test
    fun aVoiceGivenToEveryPartIsHeardInTheNext() {
        val p = withVoice(scene = 0)
        assertEquals("the voice is on in the next part", 1f, after(p) { it.setAudioScene(it.voice(), null) }.staged(AUDIO_ON, p.audioTracks.last().id))
    }

    /** Control: the next part's drums chosen again, the voice goes with them. */
    @Test
    fun control_aNextPartChangedTakesTheVoiceAlong() {
        val p = withVoice(scene = 0)
        assertEquals("sent to the next part, off as it should be", 0f, after(p) { it.setPartScene(1, SongPart.DRUMS, 0) }.staged(AUDIO_ON, p.audioTracks.last().id))
    }

    /** Distortion on the drums; the second part plays the drums of scene [drums]. */
    private fun withDistortion(drums: Int): Project {
        val p = twoParts()
        val song = listOf(SongPart(0), if (drums == 1) SongPart(1) else SongPart(1, play = mapOf(SongPart.DRUMS to drums)))
        val channels = p.mixer.channels.mapIndexed { i, c -> if (i == 0) c.copy(inserts = c.inserts.mapIndexed { k, ins -> if (k == 0) Insert.of(EffectType.DISTORTION) else ins }) else c }
        return p.copy(mixer = p.mixer.copy(channels = channels), song = song)
    }

    @Test
    fun anEffectOfThePartWhoseDrumsAreBorrowedIsHeardInTheNext() =
        assertEquals("the next part plays the first one's drums: their effect too", 1f, after(withDistortion(drums = 0)) { it.setInsertScenes(0, 0, setOf(0)) }.staged(INSERT_ON, 0))

    /** Control: the next part plays its own drums: the first part's effect is off there. */
    @Test
    fun control_anEffectOfTheFirstPartIsOffOverTheNextPartsOwnDrums() =
        assertEquals(0f, after(withDistortion(drums = 1)) { it.setInsertScenes(0, 0, setOf(0)) }.staged(INSERT_ON, 0))

    private fun aMelodyRecordedInTheFirstPart(follow: Boolean) {
        val base = twoParts()
        val p = SimpleMelody.add(base, null, null)!!
        val id = SimpleMelody.trackOf(p)!!
        val long = p.copy(tracks = p.tracks.map { if (it.id == id) it.copy(notes = NoteClip(steps = 64)) else it },
            scenes = p.scenes.map { it.copy(trackNotes = it.trackNotes + (id to NoteClip(steps = 64))) })
        val told = after(long, follow = follow) { vm ->
            vm.recordMelodyTake()
            assertTrue("the take runs", vm.recording.value)
            vm.recordPositionForTest = 1.0; vm.playedClockForTest = 1.0
            vm.synthNoteOn(64, 0.8f)
            vm.recordPositionForTest = 2.0; vm.playedClockForTest = 2.0
            vm.synthNoteOff(64)
            idle(50)
            vm.recordMelodyTake()
            assertEquals("the song's second part now plays the melody", 0, vm.project.value.song[1].sceneFor(SongPart.inst(id)))
        }
        assertTrue("the next part is sent again, with the melody", told.any { it[0] == ARM })
    }

    @Test
    fun aMelodyRecordedInTheFirstPartIsHeardInTheNext() = aMelodyRecordedInTheFirstPart(follow = true)

    @Test
    fun aMelodyRecordedWhileStayingOnThePartIsHeardInTheNext() = aMelodyRecordedInTheFirstPart(follow = false)

    private companion object {
        const val STAGING = 39
        const val ARM = 40
        const val AUDIO_ON = 56
        const val INSERT_ON = 69
    }
}
