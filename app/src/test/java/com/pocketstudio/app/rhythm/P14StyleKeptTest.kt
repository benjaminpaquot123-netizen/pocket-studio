package com.pocketstudio.app.rhythm

import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.TrackKind
import com.pocketstudio.model.track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** P-14, C18-rythme-293: « Je renomme mon morceau puis j'ajoute une mélodie : elle garde le son du style choisi au départ. » */
@RunWith(RobolectricTestRunner::class)
class P14StyleKeptTest : P14Vm() {
    /** An Acid house song (made by the assistant) called [name]: the track [make] adds. */
    private fun made(name: String, style: String? = "acid_house", make: (RhythmViewModel) -> Int): InstrumentTrack {
        val vm = open()
        vm.session.edit { it.copy(style = style) }
        vm.renameProject(name)
        val id = make(vm)
        return vm.project.value.track(id)
    }

    private fun added(vm: RhythmViewModel, write: Boolean): Int {
        vm.addTrackOf(TrackKind.Melody, write = write)
        return vm.project.value.tracks.last().id
    }

    @Test
    fun aRenamedSongKeepsItsStyleForANewMelody() = assertEquals(made("Acid house") { added(it, false) }.synth, made("Pour Lou") { added(it, false) }.synth)

    @Test
    fun aRenamedSongKeepsItsStyleForAWrittenMelody() = assertEquals(made("Acid house") { added(it, true) }.notes, made("Pour Lou") { added(it, true) }.notes)

    @Test
    fun aRenamedSongKeepsItsStyleForMyMelody() = assertEquals(made("Acid house") { it.simpleMelodyTrack()!! }.synth, made("Pour Lou") { it.simpleMelodyTrack()!! }.synth)

    /** A song older than the style kept with it: its name still says it, as before. */
    @Test
    fun controlASongWithoutAStyleGoesByItsName() {
        assertEquals(made("Acid house") { added(it, false) }.synth, made("Acid house 2", style = null) { added(it, false) }.synth)
        assertNotEquals("the two sounds are the same: the test sees nothing", made("Acid house") { added(it, true) }.notes, made("Pour Lou", style = null) { added(it, true) }.notes)
    }
}
