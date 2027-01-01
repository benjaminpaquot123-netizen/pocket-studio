package com.pocketstudio.app.rhythm

import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** P-14: another sound on a track keeps what the user set, and a sound played across the keys. */
@RunWith(RobolectricTestRunner::class)
class P14KeptLevelTest : P14Vm() {
    private val RhythmViewModel.shown get() = project.value.track(selectedTrack.value)

    /** The pad's sound on the keys, a sound with no note of its own when [ramp]. */
    private fun RhythmViewModel.onTheKeys(name: String) {
        var sample: PadSample? = null
        viewModelScope.launch {
            val (s, prepared) = withContext(Dispatchers.IO) { padSamples.add(Pcm(FloatArray(1000) { it / 1000f }, 1, 48_000), name) }
            padSamples.register(prepared)
            sample = s
        }
        waitUntil("the pad's sound") { sample != null }
        session.edit { p -> p.copy(drums = p.drums.withSample(0, sample!!)) }
        assertTrue(padToKeyboard())
        waitUntil("« $name » never came on the keys") { shown.sampled.name == name && trackSoundBusy.value?.startsWith(NOT_FOUND) == true }
    }

    /**
     * C18-rythme-392: « « Au hasard » ou un autre son, au synthé comme au clavier échantillonné, change le son mais
     * garde le volume que j'ai réglé. »
     */
    @Test
    fun anotherSynthSoundKeepsTheVolumeISet() {
        val vm = open(Project())
        vm.setSynthParam(SynthPatch.LEVEL, 0.37f)
        val before = vm.shown.synth
        vm.randomSynth()
        assertNotEquals(before, vm.shown.synth)
        assertEquals("« Au hasard »", 0.37f, vm.shown.synth.get(SynthPatch.LEVEL), 0.0001f)
        val other = SoundLibrary.SYNTH[3]
        vm.applySynthPreset(other.sound, name = other.name)
        assertEquals("another sound", 0.37f, vm.shown.synth.get(SynthPatch.LEVEL), 0.0001f)
        assertEquals("it is still that sound", other.sound.with(SynthPatch.LEVEL, 0.37f), vm.shown.synth)
        assertEquals("and it is shown as chosen", other.name, SoundLibrary.synthShown(vm.shown.synth, emptyList()))
    }

    /** C18-rythme-392, by way of a pack's instrument: its fallback takes the synth's place, not the volume set. */
    @Test
    fun aPacksInstrumentKeepsTheVolumeISet() {
        val vm = open(Project())
        vm.setSynthParam(SynthPatch.LEVEL, 0.37f)
        vm.useMultiInstrument("pack-p14", "Piano de test", "")
        assertEquals(com.pocketstudio.model.InstrumentTrack.ENGINE_MULTI, vm.shown.engine)
        assertEquals("under the instrument", 0.37f, vm.shown.synth.get(SynthPatch.LEVEL), 0.0001f)
        val other = SoundLibrary.SYNTH[3]
        vm.applySynthPreset(other.sound, name = other.name)
        assertEquals("back on the synth", 0.37f, vm.shown.synth.get(SynthPatch.LEVEL), 0.0001f)
    }

    /** C18-rythme-392: a sound of the library kept as it is stays a sound of the library when chosen. */
    @Test
    fun aLibrarySoundAlsoKeptKeepsTheVolumeISet() {
        val vm = open(Project())
        val other = SoundLibrary.SYNTH[3]
        vm.applySynthPreset(other.sound, name = other.name)
        vm.keepSynthSound(0, "Gardé")
        vm.setSynthParam(SynthPatch.LEVEL, 0.37f)
        vm.applySynthPreset(other.sound, name = other.name)
        assertEquals(0.37f, vm.shown.synth.get(SynthPatch.LEVEL), 0.0001f)
    }

    /** C18-rythme-392: a kept sound's own volume is not one I set: the next sound does not take it. */
    @Test
    fun theVolumeOfAKeptSoundGoesWithIt() {
        val vm = open(Project())
        val lead = SoundLibrary.SYNTH[3]
        vm.applySynthPreset(lead.sound, name = lead.name)
        vm.setSynthParam(SynthPatch.LEVEL, 0.21f)
        vm.setSynthParam(SynthPatch.CUTOFF, 0.43f)
        val mine = vm.shown.synth
        vm.keepSynthSound(0, "Ma basse")
        // Another project: the volume never touched there.
        vm.session.edit { Project() }
        vm.applySynthPreset(mine, name = "Ma basse")
        assertEquals("the kept sound comes back as it was kept", mine, vm.shown.synth)
        vm.applySynthPreset(lead.sound, name = lead.name)
        assertEquals("the next one has its own volume", lead.sound, vm.shown.synth)
        // A volume set before the kept sound is the one that comes back after it.
        vm.setSynthParam(SynthPatch.LEVEL, 0.37f)
        vm.applySynthPreset(mine, name = "Ma basse")
        vm.applySynthPreset(lead.sound, name = lead.name)
        assertEquals("the volume I set", 0.37f, vm.shown.synth.get(SynthPatch.LEVEL), 0.0001f)
        // Set on the kept sound itself, it is mine again.
        vm.applySynthPreset(mine, name = "Ma basse")
        vm.setSynthParam(SynthPatch.LEVEL, 0.52f)
        vm.applySynthPreset(lead.sound, name = lead.name)
        assertEquals("the volume I set on it", 0.52f, vm.shown.synth.get(SynthPatch.LEVEL), 0.0001f)
    }

    /** A sound of mine, kept at 0.21 on a track of its own: its volume was set there, nowhere else. */
    private fun RhythmViewModel.keptAt(level: Float, name: String): SynthPatch {
        val at = selectedTrack.value
        addTrack()
        applySynthPreset(SoundLibrary.SYNTH[3].sound)
        setSynthParam(SynthPatch.LEVEL, level)
        setSynthParam(SynthPatch.CUTOFF, 0.43f)
        val sound = shown.synth
        keepSynthSound(selectedTrack.value, name)
        selectTrack(at)
        return sound
    }

    /** C18-rythme-392: a song opened, or a track copied, with a kept sound on it already: its volume is still the sound's. */
    @Test
    fun theVolumeOfAKeptSoundAlreadyThereGoesWithIt() {
        val vm = open(Project())
        val mine = vm.keptAt(0.21f, "Ma basse")
        val lead = SoundLibrary.SYNTH[3]
        vm.session.edit { p -> p.withTrack(p.track(0).copy(synth = mine)) }
        vm.applySynthPreset(lead.sound, name = lead.name)
        assertEquals(lead.sound, vm.shown.synth)
    }

    /** C18-rythme-392: one kept sound after another, then « Annuler »: the volume I set before them still comes back. */
    @Test
    fun theVolumeISetComesBackAfterAnUndo() {
        val vm = open(Project())
        val bass = vm.keptAt(0.21f, "Ma basse")
        val other = vm.keptAt(0.61f, "Mon lead")
        val lead = SoundLibrary.SYNTH[3]
        vm.setSynthParam(SynthPatch.LEVEL, 0.37f)
        vm.applySynthPreset(bass, name = "Ma basse")
        vm.applySynthPreset(other, name = "Mon lead")
        vm.undo()
        assertEquals("setup", bass, vm.shown.synth)
        vm.applySynthPreset(lead.sound, name = lead.name)
        assertEquals(0.37f, vm.shown.synth.get(SynthPatch.LEVEL), 0.0001f)
    }

    /** C18-rythme-392: a deleted track's volume does not come back on the next track that takes its number. */
    @Test
    fun theVolumeOfADeletedTrackStaysGone() {
        val vm = open(Project())
        val bass = vm.keptAt(0.21f, "Ma basse")
        val lead = SoundLibrary.SYNTH[3]
        vm.addTrack()
        val id = vm.selectedTrack.value
        vm.setSynthParam(SynthPatch.LEVEL, 0.37f)
        vm.applySynthPreset(bass, name = "Ma basse")
        vm.deleteTrack(id)
        vm.addTrack()
        assertEquals("setup: the same number", id, vm.selectedTrack.value)
        vm.session.edit { p -> p.withTrack(p.track(id).copy(synth = bass)) }
        vm.applySynthPreset(lead.sound, name = lead.name)
        assertEquals(lead.sound, vm.shown.synth)
    }

    /** C18-rythme-392: a library sound at the volume I set, then kept: the volume is still mine for the next sound. */
    @Test
    fun keepingASoundDoesNotLoseTheVolumeISet() {
        val vm = open(Project())
        val lead = SoundLibrary.SYNTH[3]
        val pad = SoundLibrary.SYNTH[6]
        vm.setSynthParam(SynthPatch.LEVEL, 0.37f)
        vm.applySynthPreset(lead.sound, name = lead.name)
        vm.keepSynthSound(0, "Gardé")
        vm.applySynthPreset(pad.sound, name = pad.name)
        assertEquals(0.37f, vm.shown.synth.get(SynthPatch.LEVEL), 0.0001f)
    }

    /** Control: a volume never touched, every sound comes with its own. */
    @Test
    fun aVolumeNeverSetIsTheSoundsOwn() {
        val vm = open(Project())
        SoundLibrary.SYNTH.forEach {
            vm.applySynthPreset(it.sound, name = it.name)
            assertEquals(it.name, it.sound, vm.shown.synth)
        }
    }

    @Test
    fun anotherSampledSoundKeepsTheVolumeISet() {
        val vm = open(Project())
        vm.onTheKeys("Un")
        vm.editSampled("gain") { it.copy(gain = 0.4f) }
        vm.onTheKeys("Deux")
        assertEquals(0.4f, vm.shown.sampled.gain, 0.0001f)
    }

    /** C18-rythme-153: « Je règle la note d'origine : le message « Note d'origine introuvable » disparaît. » */
    @Test
    fun theMessageAboutTheNoteGoesOnceTheNoteIsSet() {
        val vm = open(Project())
        vm.onTheKeys("Rampe")
        vm.editSampled("gain") { it.copy(gain = 0.5f) }
        assertTrue("another setting: the note is still to be set", vm.trackSoundBusy.value?.startsWith(NOT_FOUND) == true)
        vm.editSampled(null) { it.copy(root = it.root + 1f) }
        assertNull(vm.trackSoundBusy.value)
    }

    @Test
    fun theMessageAboutTheNoteDoesNotFollowOntoAnotherTrack() {
        val vm = open(Project())
        vm.onTheKeys("Rampe")
        vm.addTrack()
        assertNotEquals(0, vm.selectedTrack.value)
        assertNull(vm.trackSoundBusy.value)
    }

    /** C18-rythme-153: the track shown goes away with « Annuler »: the message about its note goes too. */
    @Test
    fun theMessageAboutTheNoteGoesWithItsTrack() {
        val vm = open(Project())
        vm.addTrack()
        assertNotEquals(0, vm.selectedTrack.value)
        vm.onTheKeys("Rampe")
        repeat(8) { if (vm.selectedTrack.value != 0) vm.undo() }
        assertEquals("setup: back on the first track", 0, vm.selectedTrack.value)
        assertNull(vm.trackSoundBusy.value)
    }

    /** V2-249: « La piste porte le nom de mon son enregistré. » (a name the user chose stays). */
    @Test
    fun theTrackTakesTheNameOfMySound() {
        val vm = open(Project())
        vm.onTheKeys("Ma voix")
        assertEquals("Ma voix", vm.shown.name)
        vm.renameTrack(0, "Mon refrain")
        vm.onTheKeys("Autre")
        assertEquals("Mon refrain", vm.shown.name)
    }

    private companion object { const val NOT_FOUND = "Note d'origine introuvable" }
}
