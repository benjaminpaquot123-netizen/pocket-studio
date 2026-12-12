package com.pocketstudio.app.library

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.StarterWizard
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * REV-106 (L35): the assistant's 303 knobs are the finger's. A knob turned on the 303 step stays where it was
 * left in the song made: the style's curve for that knob no longer takes it back; the knobs left alone keep it.
 */
@RunWith(RobolectricTestRunner::class)
class L35AcidKnobKeptTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun aKnobTurnedInTheAssistantIsNotTakenBackByTheStylesCurve() {
        val style = StarterWizard.STYLES.first { s -> s.melody.acid?.moves.orEmpty().any { it.param == 0 } }
        val vm = SoundLibraryViewModel(app)
        vm.openWizard()
        vm.chooseStyle(style.id)
        vm.stopPreview()
        while (vm.wizard.value.current != StarterWizard.Step.Acid) vm.next()
        val sounds = style.lines.associate { it.role to null as com.pocketstudio.model.PadSample? }
        fun song(w: WizardUi) =
            StarterWizard.build(songStyle(w, style), sounds, w.mood, emptyMap(), acid = w.acidPlays, chosenAcid = w.acidPattern)
        // Untouched: the style's cutoff curve is in the song.
        assertTrue(song(vm.wizard.value).automation.any { it.target == AutoTarget.acid(0) })
        vm.setAcidKnob(0, 0.8f)
        vm.stopPreview()
        val turned = song(vm.wizard.value)
        assertFalse("the cutoff turned by hand has no curve", turned.automation.any { it.target == AutoTarget.acid(0) })
        assertTrue(0.8f == turned.acid.sound.cutoff)
        // The other knobs' curves stay.
        style.melody.acid!!.moves.map { it.param }.filter { it != 0 && it in AutoTarget.ACID_PARAMS }.forEach { p ->
            assertTrue("curve $p kept", turned.automation.any { it.target == AutoTarget.acid(p) })
        }
    }
}
