package com.pocketstudio.app.library

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.live.LatchButton
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.WizardAcid
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/**
 * Tour 11, mo2 (TRI:37, T18): « Le vert ne veut dire que "ça joue" ou "bon niveau" : une puce choisie ou un bouton
 * d'action n'est jamais vert. » The chosen 303 sound of the starter wizard and a lit hold button of the Live's XY pad
 * fill with the accent (orange), never with the « good » green.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-port-hdpi")
class Tour11NoGreenChoiceTest {
    @get:Rule
    val compose = createComposeRule()

    private var green = Color.Unspecified
    private var accent = Color.Unspecified

    private fun near(a: Color, b: Color) = abs(a.red - b.red) < 0.08f && abs(a.green - b.green) < 0.08f && abs(a.blue - b.blue) < 0.08f

    /** How many pixels of [tag]'s picture are the green, and how many the accent. */
    private fun count(tag: String): Pair<Int, Int> {
        val map = compose.onNodeWithTag(tag, useUnmergedTree = true).captureToImage().toPixelMap()
        var g = 0
        var o = 0
        for (x in 0 until map.width) for (y in 0 until map.height) {
            val c = map[x, y]
            if (near(c, green)) g++
            if (near(c, accent)) o++
        }
        return g to o
    }

    private fun assertOrange(tag: String) {
        val (g, o) = count(tag)
        assertTrue("$tag: $g green pixels, $o accent ones: a chosen chip or a lit button is green", o > g && g < 20)
    }

    @Test
    fun theChosenAcidSoundIsNotGreen() {
        compose.setContent {
            PocketStudioTheme {
                green = Neon.Acid
                accent = Neon.Cyan
                val style = StarterWizard.style("acid_house")!!
                val rows = style.lines.associate { l ->
                    val cats = soundCategories(l.role, style.id, emptyList())
                    l.role to WizardRow(true, cats.first().id, cats.first().options.first())
                }
                val ui = WizardUi(true, 0, style.id, rows, StarterWizard.Mood.Dark, emptyMap())
                WizardScreen(
                    ui.copy(step = ui.steps.indexOf(StarterWizard.Step.Acid), acidNotes = ui.acidPattern,
                        acidSound = WizardAcid.sound("Saturée"), acidSoundName = "Saturée"),
                    PacksUi(IndexState.Unavailable), null, WizardActions(),
                )
            }
        }
        compose.onNodeWithTag("wizard_acid_sound_Saturée").performScrollTo()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1000)
        assertOrange("wizard_acid_sound_Saturée")
    }

    @Test
    fun aLitXyButtonIsNotGreen() {
        compose.setContent {
            PocketStudioTheme {
                green = Neon.Acid
                accent = Neon.Cyan
                LatchButton("Filtre", Modifier, "xy_test_latch", locking = true, latched = true, hold = {}, latch = {}, unlatch = {})
            }
        }
        compose.waitForIdle()
        assertOrange("xy_test_latch")
    }
}
