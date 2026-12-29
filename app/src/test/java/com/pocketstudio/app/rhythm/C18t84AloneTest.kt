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

/** C18T-84: silence where a sound was asked for (« Écouter seule »). */
@RunWith(RobolectricTestRunner::class)
class C18t84AloneTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The engine's last word per strip and whether each audio track sounds. */
    private class Sink(private val strips: AloneEngineSink = AloneEngineSink()) : CommandSink by strips {
        val audioOn = HashMap<Int, Boolean>()
        /** How many notes each instrument track has. */
        val notes = HashMap<Int, Int>()
        /** The song step the transport started on (-1: outside the song), the song's place now or not, the last mark (every, song step). */
        var from: Int? = null
        var inSong = false
        var mark: Pair<Int, Int>? = null
        val playing get() = strips.playing
        fun heard(track: Int) = strips.heardTrack(InstrumentTrack.mixerChannel(track))
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == AUDIO_ON) audioOn[a] = value > 0.5f
            if (target == 0L && type == AloneListenVmTest.TRANSPORT) {
                from = b.takeIf { value > 0.5f }
                inSong = value > 0.5f && b >= 0
            }
            if (target == 0L && type == NOTE_COUNT) notes[a shr 16] = a and 0xFFFF
            if (target == 0L && type == MARK_SONG) mark = (a to value.toInt()).takeIf { a > 0 }
            if (target == 0L && type == SCENE_SWAP && a < 0 && b == 3) inSong = false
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

    private fun voice(song: Boolean, start: Int = 0): Project {
        val p = Project(song = listOf(SongPart(0), SongPart(0)), drums = DrumPattern().toggle(0, 0)).sanitized().addAudioTrack("Voix")!!
        return p.withAudioTrack(p.audioTracks[0].copy(clip = AudioClip("a.wav", "Voix", 4.0, start = start, loopSteps = 32, song = song)))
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

    /** The engine plays a song's take only at its place in the song: the loop starts on its bar and comes back to it (32 steps from step 36). */
    @Test
    fun aSongsTakeAloneLoopsWhereItIsLaid() {
        val vm = open(voice(song = true, start = 36))
        vm.listenToTakesAlone(0)
        pass(500)
        val heard = Triple(sink.audioOn[0], sink.from, sink.mark)
        vm.listenToTakesAlone(0)
        pass()
        val after = Triple(sink.audioOn[0], sink.playing, sink.mark)
        end(vm)
        assertEquals("heard from its bar, over and over", Triple(true, 32, 48 to 32), heard)
        assertEquals("■: nothing left of it", Triple(false, false, null), after)
    }

    /** The part's loop playing, the song's take alone, then nothing alone: the loop goes on outside the song, that take silent again. */
    @Test
    fun thePartsLoopGoesOnAfterASongsTakeAlone() {
        val vm = open(voice(song = true))
        vm.toggleTransport(songStep = NativeEngine.OUTSIDE_SONG)
        pass()
        vm.listenToTakesAlone(0)
        pass()
        val alone = sink.audioOn[0] to sink.inSong
        vm.stopAlone()
        pass()
        val after = listOf(sink.playing, sink.audioOn[0], sink.inSong)
        end(vm)
        assertEquals("the take", true to true, alone)
        assertEquals("the loop as before", listOf(true, false, false), after)
    }

    /** The same when the take heard alone is deleted: nothing left to hear alone, the part's loop goes on outside the song. */
    @Test
    fun thePartsLoopGoesOnOnceTheSongsTakeIsDeleted() {
        val vm = open(voice(song = true))
        vm.toggleTransport(songStep = NativeEngine.OUTSIDE_SONG)
        pass()
        vm.listenToTakesAlone(0)
        pass()
        val alone = sink.audioOn[0] to sink.inSong
        vm.removeAudioTrack(0)
        pass()
        val after = Triple(vm.alone.value, sink.playing, sink.inSong)
        end(vm)
        assertEquals("the take", true to true, alone)
        assertEquals("the loop as before", Triple(null, true, false), after)
    }

    /** From the song's take alone to the drums alone: the drums loop as always, the take silent. */
    @Test
    fun theDrumsAloneAfterASongsTake() {
        val vm = open(voice(song = true))
        vm.listenToTakesAlone(0)
        pass()
        val take = sink.audioOn[0]
        vm.toggleAlone(AloneTarget.ofKey("pad:0"))
        pass()
        val drums = Triple(sink.audioOn[0], sink.from, sink.mark)
        end(vm)
        assertEquals("the take", true, take)
        assertEquals("the drums", Triple(false, NativeEngine.OUTSIDE_SONG, null), drums)
    }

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

    /** Heard alone, then deleted by [delete]: nothing is left to hear alone, and [others] is heard if it still plays. */
    private fun deletedAlone(p: Project, key: String, others: Int, delete: (RhythmViewModel) -> Unit) {
        val vm = open(p)
        vm.holdAlone()
        vm.toggleAlone(AloneTarget.ofSongKey(key), from = "simple")
        pass()
        assertTrue("it plays", sink.playing)
        assertEquals("the others silent", false, sink.heard(others))
        delete(vm)
        pass(3_000)
        val silent = sink.playing && !sink.heard(others)
        val alone = vm.alone.value
        end(vm)
        assertTrue("the transport runs in silence", !silent)
        assertNull("nothing left to hear alone", alone)
    }

    @Test
    fun deletingTheTakeHeardAloneGivesTheOthersBack() = deletedAlone(voice(song = false), "audio:0", others = 0) { it.removeAudioTrack(0) }

    @Test
    fun deletingTheFirstTrackHeardAloneGivesTheOthersBack() {
        val p = Project(synthNotes = NoteClip(16, listOf(Note(0, 24, 60)))).addTrack("Basse")!!
        deletedAlone(p.copy(tracks = p.tracks.map { it.copy(notes = NoteClip(16, listOf(Note(0, 36, 40)))) }).sanitized(), "inst:0", others = 1) { it.deleteTrack(0) }
    }

    @Test
    fun deletingThe303HeardAloneGivesTheOthersBack() {
        val p = Project(synthNotes = NoteClip(16, listOf(Note(0, 24, 60))))
        val acid = p.acid.copy(steps = p.acid.steps.map { it.copy(gate = true) })
        deletedAlone(p.copy(acid = acid).sanitized(), "acid", others = 0) { it.removeAcidLine() }
    }

    /** The song playing, the kick alone, then the clap alone, then nothing alone: the song goes on, whole. */
    @Test
    fun theSongGoesOnAfterTheKickThenTheClapAlone() {
        val a = Scene("A", drums = DrumPattern().toggle(0, 0))
        val b = Scene("B", drums = DrumPattern().toggle(3, 4))
        val vm = open(Project(drums = a.drums, scenes = listOf(a, b), scene = 0, song = listOf(SongPart(0), SongPart(1))).sanitized())
        vm.toggleWholeSong()
        pass()
        val before = vm.songPlaying()
        vm.toggleAlone(AloneTarget.ofKey("pad:0"))
        pass()
        vm.toggleAlone(AloneTarget.ofKey("pad:3"))
        pass()
        val clap = vm.project.value.scene
        vm.stopAlone()
        pass()
        val after = vm.songPlaying()
        end(vm)
        assertEquals("the song, the clap's part, the song", Triple(true, 1, true), Triple(before, clap, after))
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

    /** A take recorded over part B only, heard alone with part [shown] on screen: the part looped and whether it sounds. */
    private fun partTakeAlone(shown: Int): Pair<Int, Boolean?> {
        val p = Project(scenes = listOf(Scene("A"), Scene("B")), scene = 0, song = listOf(SongPart(0), SongPart(1))).sanitized().addAudioTrack("Voix")!!
        val take = AudioClip("a.wav", "Voix", 4.0, loopSteps = 32, scene = 1)
        val vm = open(p.withAudioTrack(p.audioTracks[0].copy(clip = take)).switchScene(shown))
        vm.toggleAlone(AloneTarget.ofKey("pad:0"))
        pass()
        vm.listenToTakesAlone(0)
        pass()
        assertTrue("it plays", sink.playing)
        val heard = vm.project.value.scene to sink.audioOn[0]
        end(vm)
        return heard
    }

    @Test
    fun control_aTakeAloneInItsPartShown() = assertEquals(1 to true, partTakeAlone(shown = 1))

    @Test
    fun aTakeAloneGoesToItsPart() = assertEquals(1 to true, partTakeAlone(shown = 0))

    /** The song playing part A, a copied track that plays in part B alone, then ↶ takes the copy away: the song goes on with A's own notes. */
    @Test
    fun undoingTheTrackHeardAloneLeavesNoNotesOfItsPart() {
        val notes = NoteClip(16, listOf(Note(0, 24, 60)))
        val b = Scene("B", trackNotes = mapOf(1 to notes))
        val p = Project(scenes = listOf(Scene("A"), b), scene = 0, song = listOf(SongPart(0), SongPart(1))).sanitized().addTrack("Basse")!!
        val vm = open(p.copy(scenes = listOf(p.scenes[0], b)).sanitized())
        vm.duplicateTrack(1)
        pass()
        val copy = vm.project.value.tracks.last().id
        vm.toggleWholeSong()
        pass()
        vm.toggleAlone(AloneTarget.ofSongKey("inst:$copy"))
        pass()
        val alone = vm.project.value.scene to sink.notes[1]
        vm.undo()
        pass()
        val after = listOf(vm.alone.value, vm.songPlaying(), vm.project.value.scene, sink.notes[1])
        end(vm)
        assertEquals("the copy's part", 1 to 1, alone)
        assertEquals("the song on part A, silent track", listOf(null, true, 0, 0), after)
    }

    private companion object {
        const val AUDIO_ON = 56
        const val NOTE_COUNT = 27
        const val MARK_SONG = 75
        const val SCENE_SWAP = 40
    }
}
