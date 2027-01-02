package com.pocketstudio.app.rhythm

import com.pocketstudio.model.Insert
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** P-14, V2-345: « Je change un réglage et je lis encore le nom de mon son, avec un signe « modifié ». » */
@RunWith(RobolectricTestRunner::class)
class P14KeptNameTest : P14Vm() {
    /** A synth sound of mine, far from the library's, kept as « Ma basse ». */
    private fun mine(): RhythmViewModel {
        val vm = open(Project())
        for ((i, v) in listOf(SynthPatch.OSC_MIX to 0.21f, SynthPatch.SUB to 0.33f, SynthPatch.CUTOFF to 0.44f, SynthPatch.RESONANCE to 0.62f, SynthPatch.F_DECAY to 0.17f)) vm.setSynthParam(i, v)
        vm.keepSynthSound(0, "Ma basse")
        assertEquals("Ma basse", vm.keptSoundName(0))
        return vm
    }

    @Test
    fun aSettingTurnedKeepsTheNameWithAMark() {
        val vm = mine()
        vm.setSynthParam(SynthPatch.OSC_MIX, 0.27f)
        assertEquals("✎ Ma basse", vm.keptSoundName(0))
        vm.setSynthParam(SynthPatch.SUB, 0.4f)
        assertEquals("two of them", "✎ Ma basse", vm.keptSoundName(0))
        assertNull("it is no longer the kept sound itself: « Garder ce son » still keeps it", vm.keptSynthName(0))
    }

    @Test
    fun aPlaitsSoundTurnedKeepsTheNameWithAMark() {
        val vm = open(Project())
        vm.session.edit { p -> p.withTrack(p.track(0).copy(engine = InstrumentTrack.ENGINE_PLAITS, plaits = PlaitsPatch(model = 5, harmonics = 0.13f, timbre = 0.27f, morph = 0.81f, decay = 0.39f, colour = 0.71f, release = 0.23f))) }
        vm.keepPlaitsSound(0, "Ma cloche")
        assertEquals("Ma cloche", vm.keptSoundName(0))
        vm.session.edit { p -> p.withTrack(p.track(0).copy(plaits = p.track(0).plaits.copy(timbre = 0.35f))) }
        assertEquals("✎ Ma cloche", vm.keptSoundName(0))
    }

    /** Its effects changed: the same sound, changed. */
    @Test
    fun anEffectAddedKeepsTheNameWithAMark() {
        val vm = mine()
        val strip = InstrumentTrack.mixerChannel(0)
        vm.session.edit { p ->
            p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c ->
                if (i == strip) c.copy(inserts = c.inserts.mapIndexed { k, s -> if (k == 0) Insert(type = 1) else s }) else c
            }))
        }
        assertEquals("✎ Ma basse", vm.keptSoundName(0))
    }

    /** Controls: put back it is the kept sound again; another sound, a fresh track's or the library's, never takes its name. */
    @Test
    fun anotherSoundNeverTakesTheName() {
        val vm = mine()
        val was = vm.project.value.track(0).synth
        vm.setSynthParam(SynthPatch.OSC_MIX, 0.27f)
        vm.setSynthParam(SynthPatch.OSC_MIX, was.get(SynthPatch.OSC_MIX))
        assertEquals("Ma basse", vm.keptSoundName(0))
        val other = SoundLibrary.SYNTH[3]
        vm.applySynthPreset(other.sound, name = other.name)
        assertNull(vm.keptSoundName(0))
        vm.session.edit { p -> p.withTrack(p.track(0).copy(synth = SynthPatch())) }
        assertNull(vm.keptSoundName(0))
    }

    /** Control: a library sound as it is keeps its own name, though a kept sound is one setting away with effects of the same kinds. */
    @Test
    fun aLibrarySoundAsItIsNeverTakesTheNameOfAKeptOneNearIt() {
        val vm = open(Project())
        val strip = InstrumentTrack.mixerChannel(0)
        val sound = SoundLibrary.SYNTH[3]
        vm.applySynthPreset(sound.sound, name = sound.name)
        fun delay(type: Int) = vm.session.edit { p ->
            p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c ->
                if (i == strip) c.copy(inserts = c.inserts.mapIndexed { k, s -> if (k == 0) Insert(type = type) else s }) else c
            }))
        }
        delay(1)
        val cutoff = vm.project.value.track(0).synth.get(SynthPatch.CUTOFF)
        vm.setSynthParam(SynthPatch.CUTOFF, if (cutoff > 0.5f) cutoff - 0.2f else cutoff + 0.2f)
        vm.keepSynthSound(0, "Presque lui")
        assertEquals("Presque lui", vm.keptSoundName(0))
        vm.setSynthParam(SynthPatch.CUTOFF, cutoff)
        assertNull(vm.keptSoundName(0))
        // Its volume is no part of what it is: still that library sound (C18-rythme-392).
        vm.setSynthParam(SynthPatch.LEVEL, 0.37f)
        assertNull("only its volume set", vm.keptSoundName(0))
    }
}
