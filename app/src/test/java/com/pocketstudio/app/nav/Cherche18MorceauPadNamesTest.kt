package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.model.PadSample
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: « Effets du pad » names the project's own sounds, as every other screen does. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class Cherche18MorceauPadNamesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun end() = h.finish()

    @Test
    fun thePadsEffectsNameTheSoundOnThePad() {
        h.start(simple = false) {
            songWithTracks()
            session.edit { p ->
                p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 2) l.copy(sample = PadSample("aucun.wav", "Mon bidon")) else l }))
            }
        }
        shell.tap("tab_Mix")
        shell.tap("console_pads")
        val said = shell.textOf("pad_fx_2")
        assertTrue("pad 3 plays « Mon bidon », the sheet says « $said »", "Mon bidon" in said)
    }
}
