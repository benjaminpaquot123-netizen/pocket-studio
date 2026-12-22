package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.ui.SoundChooserSheet
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** CHERCHE-18, zone « rythme »: a kept sound made of a ready-made one, in « Changer le son ». Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xhdpi")
class Cherche18RythmeSonGardeRepriseTest {
    @get:Rule
    val compose = createComposeRule()

    /** The first track's sound, a compressor on it, kept as « Ma basse »; then its sounds are opened. */
    private fun keptThenOpened(sound: SynthPatch) {
        val app: Application = ApplicationProvider.getApplicationContext()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        while (vm.favorites.value.synth.isNotEmpty()) vm.deleteSynthFavorite(0)
        val at = InstrumentTrack.mixerChannel(0)
        vm.session.edit { p ->
            p.withTrack(p.track(0).copy(synth = sound, engine = 0, instrument = null)).let { q ->
                q.copy(mixer = q.mixer.copy(channels = q.mixer.channels.mapIndexed { i, c ->
                    if (i == at) c.copy(inserts = listOf(Insert(EffectType.COMPRESSOR.ordinal, EffectType.COMPRESSOR.defaults)) + c.inserts.drop(1)) else c
                }))
            }
        }
        vm.saveSynthFavorite("Ma basse")
        assertEquals("Ma basse", vm.keptSynthName(0))
        compose.setContent { PocketStudioTheme { SoundChooserSheet(vm, 0, close = {}) } }
        compose.waitForIdle()
        compose.onNodeWithText("Déjà dans tes favoris").assertExists()
    }

    private val ready = SoundLibrary.SYNTH.first { it.category == "Basses" }.sound

    /** Control: a sound tuned by hand, kept: it is the one marked, and it can be renamed. */
    @Test
    fun control_aHandTunedKeptSoundIsMarkedAndRenamed() {
        keptThenOpened(ready.with(SynthPatch.RESONANCE, 0.777f))
        compose.onNodeWithTag("synth_sounds_fav_0").assertIsSelected()
        compose.onNodeWithTag("synth_sounds_rename").assertExists()
    }

    @Test
    fun aKeptReadyMadeSoundCanBeRenamed() {
        keptThenOpened(ready)
        compose.onNodeWithTag("synth_sounds_rename").assertExists()
    }

    @Test
    fun aKeptReadyMadeSoundIsTheOneMarked() {
        keptThenOpened(ready)
        compose.onNodeWithTag("synth_sounds_fav_0").assertIsSelected()
    }
}
