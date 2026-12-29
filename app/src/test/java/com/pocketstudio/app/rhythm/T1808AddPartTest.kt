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
import com.pocketstudio.model.partBars
import com.pocketstudio.model.partEnergy
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.After
import org.junit.Assert.assertEquals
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
}
