package com.pocketstudio.app.rhythm

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.SimpleMelody
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « rythme »: « Ma mélodie » when the song's melody is its first track. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Cherche18RythmeMelodiePisteUnTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        NativeEngine.sink = null
        h.finish()
    }

    /** A take made « Ma mélodie » from the melody on track [first] or on « Lead »; another sound chosen there; a second take. */
    private fun secondTake(first: Boolean) {
        h.start(simple = true)
        val vm = h.vm
        if (first) compose.runOnIdle { vm.session.edit { it.copy(synthTrackName = "Mélodie") } }
        val melody = if (first) 0 else vm.project.value.instrumentTracks.last { it.name == "Lead" }.id
        compose.runOnIdle { vm.session.edit { p -> SimpleMelody.add(p, melody, null)!! } }
        val mine = SimpleMelody.trackOf(vm.project.value)!!
        val chosen = SoundLibrary.SYNTH.last()
        assertNotEquals("the sound chosen is a new one", chosen.sound, vm.project.value.track(mine).synth)
        compose.runOnIdle {
            vm.selectTrack(melody)
            vm.applySynthPreset(chosen.sound, name = chosen.name)
        }
        compose.waitForIdle()
        assertEquals("chosen on the melody", chosen.sound, vm.project.value.track(melody).synth)
        compose.runOnIdle { vm.recordMelodyTake() }
        compose.waitForIdle()
        assertEquals("the take goes on « Ma mélodie »", mine, SimpleMelody.trackOf(vm.project.value))
        assertEquals("« Ma mélodie » plays the sound just chosen", chosen.sound, vm.project.value.track(mine).synth)
    }

    @Test
    fun aSecondTakeHasTheSoundChosenOnTheFirstTracksMelody() = secondTake(first = true)

    @Test
    fun control_onAnAddedMelodyItDoes() = secondTake(first = false)
}
