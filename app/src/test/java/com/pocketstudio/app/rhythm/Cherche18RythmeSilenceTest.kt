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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: silence where a sound was asked for (« Écouter seule », a frozen track deleted). Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeSilenceTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The engine's last word per strip, whether each audio track sounds, and the notes sent. */
    private class Sink(private val strips: AloneEngineSink = AloneEngineSink()) : CommandSink by strips {
        val audioOn = HashMap<Int, Boolean>()
        /** Notes sent to the part playing now, and to the copy of the next one. */
        @Volatile var notes = 0
        @Volatile var nextNotes = 0
        private var staging = false
        val playing get() = strips.playing
        fun heard(track: Int) = strips.heardTrack(InstrumentTrack.mixerChannel(track))
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == AUDIO_ON) audioOn[a] = value > 0.5f
            if (target == 0L && type == STAGING) staging = value > 0.5f || a != 0
            if (target == 0L && type == SYNTH_NOTE) if (staging) nextNotes++ else notes++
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
        val id = "c18q-${System.nanoTime()}"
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

    /** A, B, A, all with notes, the first instrument frozen into audio track 0. */
    private fun frozen(): Project {
        val notes = NoteClip(16, listOf(Note(0, 24, 60), Note(96, 24, 64)))
        val scenes = listOf(Scene("A", synthNotes = notes), Scene("B", synthNotes = notes))
        val p = Project(synthNotes = notes, scenes = scenes, scene = 0, song = listOf(SongPart(0), SongPart(1), SongPart(0))).sanitized()
        return Freeze.frozen(p, 0, "a.wav", 6.0, "Synthé")!!
    }

    /** The notes [act] sends while the song plays: to the part heard now, to the one waiting. */
    private fun notesSentBy(act: (RhythmViewModel) -> Unit) {
        val vm = open(frozen())
        vm.playSongPart(0)
        pass(1_000)
        assertTrue("the song plays", sink.playing)
        sink.notes = 0
        sink.nextNotes = 0
        act(vm)
        pass(1_000)
        assertTrue("no longer frozen: its notes should play", 0 !in vm.project.value.audioTracks.filter { it.clip != null }.map { it.frozenFrom })
        val sent = listOf(sink.notes > 0, sink.nextNotes > 0)
        end(vm)
        assertEquals("notes back in the part playing, in the next one", listOf(true, true), sent)
    }

    @Test
    fun control_unfreezingInTheSongGivesTheNotesBack() = notesSentBy { it.unfreezeTrack(0) }

    @Test
    fun deletingTheFrozenTrackInTheSongGivesTheNotesBack() = notesSentBy { it.removeAudioTrack(0) }

    @Test
    fun emptyingTheFrozenTrackInTheSongGivesTheNotesBack() = notesSentBy { it.clearAudioClip(0) }

    private fun voice(song: Boolean): Project {
        val p = Project(song = listOf(SongPart(0), SongPart(0)), drums = DrumPattern().toggle(0, 0)).sanitized().addAudioTrack("Voix")!!
        return p.withAudioTrack(p.audioTracks[0].copy(clip = AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, song = song)))
    }

    private fun voiceHeardAlone(song: Boolean): Boolean? {
        val vm = open(voice(song))
        vm.listenToTakesAlone(0)
        pass()
        assertTrue("it plays", sink.playing)
        val on = sink.audioOn[0]
        end(vm)
        return on
    }

    @Test
    fun control_aPartsTakeIsHeardAlone() = assertEquals(true, voiceHeardAlone(song = false))

    /** A take laid on the song (the usual place once there is a song): « Écouter seule » plays it. */
    @Test
    fun aSongsTakeIsHeardAlone() = assertEquals(true, voiceHeardAlone(song = true))

    /** « Écouter seule » then « Supprimer la piste » in the same sheet: the others are heard. */
    @Test
    fun deletingTheTrackHeardAloneGivesTheOthersBack() {
        var p = Project(song = listOf(SongPart(0)), synthNotes = NoteClip(16, listOf(Note(0, 24, 60)))).addTrack("Basse")!!
        p = p.copy(tracks = p.tracks.map { it.copy(notes = NoteClip(16, listOf(Note(0, 36, 40)))) }).sanitized()
        val vm = open(p)
        vm.holdAlone()
        vm.toggleAlone(AloneTarget.ofSongKey("inst:1"), from = "simple")
        pass()
        assertEquals("the bass alone", listOf(false, true), listOf(sink.heard(0), sink.heard(1)))
        vm.deleteTrack(1)
        pass(3_000)
        val stillPlaying = sink.playing
        val others = sink.heard(0)
        val alone = vm.alone.value
        end(vm)
        assertTrue("the transport runs in silence", !stillPlaying || others)
        assertNull("nothing left to hear alone", alone)
    }

    /** The kick plays in part A only, the clap in part B only. */
    private fun clapAlone(afterTheKick: Boolean): Int {
        val a = Scene("A", drums = DrumPattern().toggle(0, 0))
        val b = Scene("B", drums = DrumPattern().toggle(3, 4))
        val vm = open(Project(drums = a.drums, scenes = listOf(a, b), scene = 0, song = listOf(SongPart(0), SongPart(1))).sanitized())
        if (afterTheKick) vm.toggleAlone(AloneTarget.ofKey("pad:0"))
        pass()
        vm.toggleAlone(AloneTarget.ofKey("pad:3"))
        pass()
        val scene = vm.project.value.scene
        assertTrue("it plays", sink.playing)
        end(vm)
        return scene
    }

    @Test
    fun control_theClapAloneGoesToItsPart() = assertEquals(1, clapAlone(afterTheKick = false))

    @Test
    fun theClapAloneAfterTheKickGoesToItsPart() = assertEquals(1, clapAlone(afterTheKick = true))

    private companion object {
        const val AUDIO_ON = 56
        const val SYNTH_NOTE = 26
        const val STAGING = 39
    }
}
