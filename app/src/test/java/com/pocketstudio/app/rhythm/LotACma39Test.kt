package com.pocketstudio.app.rhythm

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.SimpleMelody
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot A (CMA-39): « Ma mélodie enregistrée joue le son que j'ai choisi pour la mélodie (Marimba),
 * pas un piano. » The first take makes « Ma mélodie » with the sound chosen on the melody track,
 * whichever track is shown when ● is touched and whatever the interface's language.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class LotACma39Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        I18n.lang = Lang.FR
        NativeEngine.sink = null
        h.finish()
    }

    private fun firstTakeKeepsTheChosenSound(lang: Lang) {
        I18n.lang = lang
        h.start(simple = true)
        val vm = h.vm
        val melody = vm.project.value.instrumentTracks.last { it.name == "Lead" }.id
        val chosen = SoundLibrary.SYNTH.last()
        compose.runOnIdle {
            vm.selectTrack(melody)
            vm.applySynthPreset(chosen.sound, name = chosen.name)
            // The user then looks at another track (the chords, the bass) before touching ●.
            vm.selectTrack(vm.project.value.instrumentTracks.first { it.id != melody }.id)
        }
        compose.runOnIdle { vm.recordMelodyTake() }
        compose.waitForIdle()
        val mine = SimpleMelody.trackOf(vm.project.value)
        assertNotNull("the first take made « Ma mélodie »", mine)
        assertEquals("« Ma mélodie » plays the sound chosen for the melody", chosen.sound, vm.project.value.track(mine!!).synth)
    }

    @Test
    fun theFirstTakePlaysTheMelodysSound() = firstTakeKeepsTheChosenSound(Lang.FR)

    @Test
    fun theFirstTakePlaysTheMelodysSoundInHindi() = firstTakeKeepsTheChosenSound(Lang.HI)
}
