package com.pocketstudio.app.rhythm

import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.app.session.t1808Model
import com.pocketstudio.app.session.t1808Project
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.partBars
import com.pocketstudio.model.partEnergy
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** T18-08: what « Ajouter » puts in the song (V2-055, V2-079). */
@RunWith(RobolectricTestRunner::class)
class T1808AddPartTest {
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    /** V2-055: « J'ajoute une partie déjà réglée : elle reprend la longueur et l'énergie de la première. » */
    @Test
    fun aPartAddedAgainTakesTheLengthAndTheEnergyOfTheFirst() {
        val vm = screens.t1808Model(t1808Project(listOf(SongPart(1), SongPart(0))))
        vm.partIntent(0, PartIntent.Bars(6))
        vm.partIntent(0, PartIntent.Energy(4))
        vm.addSongPart(1)
        val p = vm.project.value
        assertEquals(3, p.song.size)
        assertEquals("the length", 6, p.partBars(2))
        assertEquals("the energy", 4, p.partEnergy(2))
        assertEquals("the first is as it was", p.song[0], p.song[2])
        vm.undo()
        assertEquals("one undo step", 2, vm.project.value.song.size)
    }

    @Test
    fun aPartInsertedTakesTheRepeatsOfTheFirst() {
        val vm = screens.t1808Model(t1808Project(listOf(SongPart(1, 4), SongPart(0), SongPart(1, 2), SongPart(0))))
        vm.insertSongPart(2, 1)
        assertEquals(listOf(SongPart(1, 4), SongPart(0), SongPart(1, 4), SongPart(1, 2), SongPart(0)), vm.project.value.song)
    }

    @Test
    fun controlAPartNotInTheSongYetPlaysOnce() {
        val vm = screens.t1808Model(t1808Project(listOf(SongPart(1, 4))))
        vm.addSongPart(0)
        assertEquals(SongPart(0), vm.project.value.song.last())
    }

    /** V2-079: « La brique dure autant que ma boucle. » (a loop of notes, three bars over one bar of drums) */
    @Test
    fun aPartLastsAsLongAsItsLoopOfNotes() {
        var p = t1808Project(emptyList()).addTrack("Basse")!!
        p = p.withTrack(p.track(1).copy(notes = NoteClip(steps = 48, notes = listOf(Note(0, 4, 36), Note(40, 4, 40))))).sanitized()
        val vm = screens.t1808Model(p)
        vm.addSongPart(0)
        assertEquals(48, vm.project.value.let { it.partSteps(it.song[0]) })
    }

    /** V2-079: the same with a recorded loop of three bars that belongs to the part. */
    @Test
    fun aPartLastsAsLongAsItsRecordedLoop() {
        val clip = AudioClip("loop.wav", "Boucle", seconds = 6.0, loopSteps = 48, scene = 0)
        val vm = screens.t1808Model(t1808Project(emptyList()).copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Boucle", clip = clip))).sanitized())
        vm.addSongPart(0)
        assertEquals(48, vm.project.value.let { it.partSteps(it.song[0]) })
    }

    /** V2-055, the part's first bar cut from it by the assistant (its cymbal): the whole part comes, on its own drums. */
    @Test
    fun aPartCutByItsCrashIsAddedWhole() {
        val p = t1808Project(emptyList()).copySceneTo(3).renameScene(3, "Crash")
        val inst = SongPart.inst(0)
        val vm = screens.t1808Model(p.copy(song = listOf(SongPart(1, bars = 1, play = mapOf(SongPart.DRUMS to 3)), SongPart(1, bars = 7, from = mapOf(SongPart.DRUMS to 1, inst to 1)), SongPart(0))).sanitized())
        vm.addSongPart(1)
        val q = vm.project.value
        assertEquals(4, q.song.size)
        assertEquals("the length of the whole", 8, q.partBars(3))
        assertEquals("its own drums, not the crash's", 1, q.song[3].sceneFor(SongPart.DRUMS))
    }

    /** V2-055, a fill at its end: the length the row says. */
    @Test
    fun aPartWithAFillIsAddedWhole() {
        val vm = screens.t1808Model(t1808Project(listOf(SongPart(1, 4), SongPart(0))))
        vm.partIntent(0, PartIntent.Fill)
        assertEquals("cut in two", 3, vm.project.value.song.size)
        vm.addSongPart(1)
        assertEquals(4, vm.project.value.partBars(3))
        // The one added is a part of its own: the next one is no longer for it.
        vm.addSongPart(1)
        assertEquals(4, vm.project.value.partBars(4))
    }

    /** V2-055, a voice cut short in the first: the new part lets it be heard whole, at the energy of the first. */
    @Test
    fun aPartWhoseVoiceIsCutKeepsItsEnergy() {
        val clip = AudioClip("voix.wav", "Voix", seconds = 6.0, scene = 1, once = true)
        val p = t1808Project(listOf(SongPart(1), SongPart(0))).copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))).sanitized()
        val vm = screens.t1808Model(p)
        vm.partIntent(0, PartIntent.Energy(4))
        vm.addSongPart(1)
        val q = vm.project.value
        assertEquals("the voice is heard whole", 3, q.partBars(2))
        assertEquals("the energy", 4, q.partEnergy(2))
    }

    /** V2-079: a new part made as a copy lasts as long as the loop copied with it. */
    @Test
    fun aNewPartCopiedLastsAsLongAsItsLoop() {
        val clip = AudioClip("loop.wav", "Boucle", seconds = 6.0, loopSteps = 48, scene = 0)
        val vm = screens.t1808Model(t1808Project(emptyList()).copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Boucle", clip = clip))).sanitized())
        vm.newSongPart(copy = true)
        val q = vm.project.value
        // T18-09, V2-014: « Le morceau est vide, je copie B : le morceau joue A, B et C. » (every part written comes, was the one shown alone)
        assertEquals("every part written, then the copy", listOf(3, 1, 1, 3), q.song.indices.map { q.partBars(it) })
    }

    /** V2-033: notes being recorded hold back neither the copy of a simple part nor that of a folded one. */
    @Test
    fun aFoldedPartIsCopiedWhileNotesAreRecorded() {
        val vm = screens.t1808Model(t1808Project(listOf(SongPart(1), SongPart(2), SongPart(0))))
        vm._recording.value = true
        vm.partIntent(0, PartIntent.DuplicateWhole)
        vm._recording.value = false
        assertEquals(listOf(1, 2, 1, 2, 0), vm.project.value.song.map { it.scene })
    }
    /** V2-055, a fill made a part of its own (« Variation »): added again, it plays the drums written in it. */
    @Test
    fun aFillMadeItsOwnKeepsItsDrumsWhenAdded() {
        val vm = screens.t1808Model(t1808Project(listOf(SongPart(1, 4), SongPart(0))))
        vm.partIntent(0, PartIntent.Fill)
        vm.partIntent(1, PartIntent.Variation)
        val own = vm.project.value.song[1]
        assertTrue("a scene of its own", own.scene != 1)
        vm.addSongPart(own.scene)
        val q = vm.project.value
        assertEquals(own.sceneFor(SongPart.DRUMS), q.song.last().sceneFor(SongPart.DRUMS))
        assertEquals(q.partBars(1), q.partBars(q.song.lastIndex))
    }

    /** V2-055, a voice silenced in a first part longer than it: the new part is as long as that first one. */
    @Test
    fun aPartLongerThanItsSilentVoiceKeepsItsLength() {
        val clip = AudioClip("voix.wav", "Voix", seconds = 6.0, scene = 1, once = true)
        val vm = screens.t1808Model(t1808Project(listOf(SongPart(1, 8), SongPart(0))).copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))).sanitized())
        vm.togglePartTrack(0, SongPart.audio(0))
        assertTrue(SongPart.audio(0) in vm.project.value.song[0].muted)
        vm.addSongPart(1)
        assertEquals(8, vm.project.value.partBars(2))
    }

    /** V2-079: a loop longer than a part's sixteen passes is not cut either in a part made as a copy. */
    @Test
    fun aNewPartCopiedHoldsAVeryLongLoop() {
        val clip = AudioClip("loop.wav", "Boucle", seconds = 40.0, loopSteps = 320, scene = 0)
        val vm = screens.t1808Model(t1808Project(emptyList()).copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Boucle", clip = clip))).sanitized())
        vm.newSongPart(copy = true)
        val q = vm.project.value
        // T18-09, V2-014: « Le morceau est vide, je copie B : le morceau joue A, B et C. » (every part written comes, was the one shown alone)
        assertEquals(listOf(20, 1, 1, 20), q.song.indices.map { q.partBars(it) })
    }

    /** V2-055, a first part longer than sixteen passes, its voice silent: one part as long, not two. */
    @Test
    fun aVeryLongPartWithASilentVoiceComesInOnePart() {
        val clip = AudioClip("voix.wav", "Voix", seconds = 6.0, scene = 1, once = true)
        val vm = screens.t1808Model(t1808Project(listOf(SongPart(1, bars = 32), SongPart(0))).copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))).sanitized())
        vm.togglePartTrack(0, SongPart.audio(0))
        vm.addSongPart(1)
        val q = vm.project.value
        assertEquals(listOf(32, 1, 32), q.song.indices.map { q.partBars(it) })
    }

    /** V2-055, the same when the part is just as long as its silent voice. */
    @Test
    fun aPartJustAsLongAsItsSilentVoiceComesInOnePart() {
        val clip = AudioClip("voix.wav", "Voix", seconds = 40.0, scene = 1, once = true)
        val vm = screens.t1808Model(t1808Project(listOf(SongPart(1, bars = 20), SongPart(0))).copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))).sanitized())
        vm.togglePartTrack(0, SongPart.audio(0))
        vm.addSongPart(1)
        val q = vm.project.value
        assertEquals(listOf(20, 1, 20), q.song.indices.map { q.partBars(it) })
    }

    /** V2-055, the same when the very long part was cut after its first bar, as a crash cuts it. */
    @Test
    fun aVeryLongPartCutByACrashComesInOnePart() {
        val clip = AudioClip("voix.wav", "Voix", seconds = 6.0, scene = 1, once = true)
        val song = listOf(SongPart(1), SongPart(1, bars = 31, from = mapOf(SongPart.DRUMS to 1, SongPart.inst(0) to 1)), SongPart(0))
        val vm = screens.t1808Model(t1808Project(song).copy(tempoBpm = 120.0, audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))).sanitized())
        vm.togglePartTrack(0, SongPart.audio(0))
        vm.togglePartTrack(1, SongPart.audio(0))
        vm.addSongPart(1)
        val q = vm.project.value
        assertEquals(listOf(1, 31, 1, 32), q.song.indices.map { q.partBars(it) })
    }
}
