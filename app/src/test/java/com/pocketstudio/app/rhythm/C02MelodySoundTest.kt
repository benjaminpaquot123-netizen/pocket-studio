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
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C02, DIALOG-131 (« Quand j'enregistre ma mélodie, aucune demande de notifications ne coupe la
 * prise et la piste garde le son choisi »), seat hi: « Ma mélodie » made by a first take kept its
 * first sound when Marimba was then chosen on the melody track and a second take recorded.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C02MelodySoundTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        I18n.lang = Lang.FR
        NativeEngine.sink = null
        h.finish()
    }

    @Test
    fun aSecondTakeHasTheSoundChosenOnTheMelody() {
        h.start(simple = true)
        val vm = h.vm
        // A first take made « Ma mélodie » with the melody's sound of that moment.
        compose.runOnIdle { vm.session.edit { p -> SimpleMelody.add(p, p.instrumentTracks.last { it.name == "Lead" }.id, null)!! } }
        val mine = SimpleMelody.trackOf(vm.project.value)
        assertNotNull(mine)
        val melody = vm.project.value.instrumentTracks.last { it.name == "Lead" }.id
        val chosen = SoundLibrary.SYNTH.last()
        assertNotEquals("the sound chosen is a new one", chosen.sound, vm.project.value.track(mine!!).synth)
        compose.runOnIdle {
            vm.selectTrack(melody)
            vm.applySynthPreset(chosen.sound, name = chosen.name)
        }
        compose.runOnIdle { vm.recordMelodyTake() }
        compose.waitForIdle()
        assertEquals("the take goes on « Ma mélodie »", mine, SimpleMelody.trackOf(vm.project.value))
        assertEquals("« Ma mélodie » plays the sound just chosen", chosen.sound, vm.project.value.track(mine).synth)
    }

    @Test
    fun theMelodyIsKnownByItsTranslatedName() {
        I18n.lang = Lang.HI
        assertTrue("« मेलोडी » (Mélodie in Hindi) is the melody", isMelodyName("मेलोडी"))
        assertTrue(isMelodyName("Mélodie"))
    }
}
