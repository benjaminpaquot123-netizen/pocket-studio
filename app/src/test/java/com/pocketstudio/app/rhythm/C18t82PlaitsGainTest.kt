package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.track
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-82: what the search found, played again on the repaired screen model. */
@RunWith(RobolectricTestRunner::class)
class C18t82PlaitsGainTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The hidden gain of the model « Analogique » (8) tapped after the ready-made sound [name], in dB. */
    private fun analogueAfter(name: String): Float {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        val sound = SoundLibrary.PLAITS.first { it.name == name }
        vm.applyPlaits(sound.sound, sound.name)
        vm.setPlaitsModel(8)
        val patch = vm.project.value.track(0).plaits
        assertEquals(8, patch.model)
        return SynthPatch.gainDb(patch.gain)
    }

    @Test
    fun aModelTappedAfterThePluckedBassDoesNotKeepItsCorrection() = assertEquals("dB left from « Basse pincée »", 0f, analogueAfter("Basse pincée"), 0.1f)

    /** The model already playing, tapped again: nothing changes. */
    @Test
    fun theSameModelTappedAgainKeepsItsCorrection() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        val sound = SoundLibrary.PLAITS.first { it.name == "Basse pincée" }
        vm.applyPlaits(sound.sound, sound.name)
        vm.setPlaitsModel(sound.sound.model)
        assertEquals(SynthPatch.gainDb(sound.sound.gain), SynthPatch.gainDb(vm.project.value.track(0).plaits.gain), 0.01f)
    }

    @Test
    fun control_aModelTappedAfterASoundWithoutCorrectionHasNone() = assertEquals(0f, analogueAfter("Basse FM"), 0.1f)
}
