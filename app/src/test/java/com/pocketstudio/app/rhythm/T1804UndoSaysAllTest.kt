package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.i18n.listComma
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** V2-021: « Je touche Annuler : le message nomme tout ce qui est défait, tempo et structure compris. » */
@RunWith(RobolectricTestRunner::class)
class T1804UndoSaysAllTest {
    private val kick = DrumPattern(steps = 16).toggle(0, 0)
    private val snare = DrumPattern(steps = 16).toggle(1, 4)
    private val two = Project(drums = kick, scenes = listOf(Scene("A", kick), Scene("B", snare)), scene = 0, song = listOf(SongPart(0), SongPart(1))).sanitized()

    private fun words(vararg w: String) = w.joinToString(listComma()) { tr(it) }

    @Test
    fun theTempoAndTheStructureAreBothNamed() =
        assertEquals(words("le tempo", "la structure du morceau"), undoneWhat(two.copy(tempoBpm = 90.0, song = emptyList()), two))

    @Test
    fun aStepOverEverythingNamesEverything() {
        val after = two.copy(tempoBpm = 90.0, song = listOf(SongPart(0)), drums = snare, synthNotes = NoteClip(16, listOf(Note(0, 24, 60))), mixer = two.mixer.copy(masterDb = -3f))
        assertEquals(words("le tempo", "la structure du morceau", "la batterie", "les notes", "le mixage"), undoneWhat(after, two))
    }

    /** The second fresh review: the swing, the metre and the automation curves are said beside the tempo. */
    @Test
    fun theSwingTheMetreAndTheCurvesAreNamed() {
        val after = two.copy(tempoBpm = 90.0, swing = 0.3, beatsPerBar = 3, automation = listOf(com.pocketstudio.model.AutomationLane(com.pocketstudio.model.AutoTarget(com.pocketstudio.model.AutoTarget.VOLUME, 1))))
        assertEquals(words("le tempo", "le swing", "la mesure", "l'automation"), undoneWhat(after, two))
    }

    /** Nothing named that did not change: a part copied holds the drums of its model. */
    @Test
    fun aPartCopiedIsTheStructureAlone() =
        assertEquals(tr("la structure du morceau"), undoneWhat(two.copy(scenes = two.scenes + Scene("C", snare)), two))

    @Test
    fun control_thePartsMovedAreTheStructureAlone() =
        assertEquals(tr("la structure du morceau"), undoneWhat(two.copy(scenes = two.scenes.reversed(), scene = 1, song = listOf(SongPart(1), SongPart(0))), two))

    /** Another part shown in between is not a change. */
    @Test
    fun control_anotherPartShownIsNotADrumEdit() =
        assertEquals(tr("le tempo"), undoneWhat(two.copy(scene = 1, drums = snare, tempoBpm = 90.0), two))

    /** A sound chosen sets its strip too: said the sound alone, as before. */
    @Test
    fun control_aSoundAndItsStripAreTheSoundAlone() {
        val strip = two.mixer.copy(channels = two.mixer.channels.mapIndexed { i, c -> if (i == 2) c.copy(volume = 0.3f) else c })
        assertEquals(tr("le son"), undoneWhat(two.copy(synth = SoundLibrary.SYNTH.last().sound, mixer = strip), two))
    }

    @Test
    fun control_aTrackAddedKeepsItsWord() = assertEquals(tr("les notes"), undoneWhat(two.addTrack("Deux")!!, two))
}
