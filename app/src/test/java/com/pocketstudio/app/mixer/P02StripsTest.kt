package com.pocketstudio.app.mixer

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot P-02, the Mix's strips.
 * V2-286: « Je vois le nom de chaque piste avec son curseur en arrivant à l'étape. »
 * V2-165: « Je lis « dB » ou un mot à côté du volume de chaque piste. »
 * V2-417: « Je bouge la Sortie : je lis sa valeur comme sous les autres pistes. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-xhdpi")
class P02StripsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun clear() {
        TutoHints.reset()
        SettingsStore.update(ApplicationProvider.getApplicationContext<Application>()) { it.copy(simpleMode = false) }
    }

    private fun everyVolumeSaysDb(scale: Float) {
        SettingsStore.update(ApplicationProvider.getApplicationContext<Application>()) { it.copy(simpleMode = false) }
        val quiet = Project().mixer.channels.mapIndexed { i, c -> c.copy(volume = if (i == 0) 0.05f else 0.8f) }
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
                    Box(Modifier.fillMaxSize()) { Console(BASIC_STRIPS, quiet, { FloatArray(64) }, MixerActions(), emptyMap(), {}, {}) }
                }
            }
        }
        compose.waitForIdle()
        val said = compose.onAllNodes(SemanticsMatcher("a volume in dB") { n ->
            n.config.getOrNull(SemanticsProperties.Text)?.any { it.text.contains(" dB") } == true
        }, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("strips saying dB: ${said.size}", said.size >= BASIC_STRIPS.size)
        said.forEach { n ->
            val out = mutableListOf<TextLayoutResult>()
            n.config[SemanticsActions.GetTextLayoutResult].action!!(out)
            val l = out.first()
            assertTrue("cut: ${l.layoutInput.text}", !l.hasVisualOverflow && l.lineCount == 1)
        }
    }

    @Test
    fun everyStripsVolumeSaysDb() = everyVolumeSaysDb(1f)

    @Test
    fun everyStripsVolumeSaysDbInBigText() = everyVolumeSaysDb(2f)

    private fun screen(masterDb: Float) = SimpleMixUi("Acid techno", simpleTracks(acidTechnoSong(), mix = true), emptyMap(), masterDb, false, null, null)
    private var ui by mutableStateOf(screen(0f))
    private var height by mutableStateOf(560.dp)

    private fun simple() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.height(height)) {
                    SimpleMixScreen(ui, { FloatArray(64) }, { FloatArray(8) }, SimpleMixActions(), words = { OutputWords.GOOD })
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun theOutputsValueIsReadUnderItsFader() {
        simple()
        compose.onNodeWithTag("mix_out_db", useUnmergedTree = true).assertTextEquals(levelWords(0f))
        ui = screen(3f)
        compose.waitForIdle()
        compose.onNodeWithTag("mix_out_db", useUnmergedTree = true).assertTextEquals(levelWords(3f))
        val value = compose.onNodeWithTag("mix_out_db", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val fader = compose.onNodeWithTag("mix_out_fader").getUnclippedBoundsInRoot()
        assertTrue(value.top >= fader.bottom)
    }

    private fun assertNamesWithFaders() {
        val page = compose.onNodeWithTag("simple_mix").getUnclippedBoundsInRoot()
        val heads = compose.onAllNodes(SemanticsMatcher("a head") { it.config.getOrNull(SemanticsProperties.TestTag) == "mix_head" }, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue(heads.isNotEmpty())
        val px = compose.density.density
        heads.forEach { h ->
            val top = h.positionInRoot.y / px
            assertTrue("a name at $top is out of the page $page", top >= page.top.value - 0.5f && top + h.size.height / px <= page.bottom.value + 0.5f)
        }
        val fader = compose.onNodeWithTag("mix_out_fader").getUnclippedBoundsInRoot()
        assertTrue("the fader $fader starts out of the page $page", fader.top < page.bottom - 100.dp)
    }

    /** The tutorial's panel opens on the Mix's step: the page, slid down before, is shorter. */
    @Test
    fun theTracksNamesStayOverTheirFadersWhenAStepOpens() {
        simple()
        compose.onNodeWithTag("simple_mix").performTouchInput { swipeUp() }
        compose.waitForIdle()
        TutoHints.active = true
        height = 400.dp
        compose.waitForIdle()
        assertNamesWithFaders()
    }

    /** The step already open when the Mix comes up. */
    @Test
    fun theTracksNamesShowWhenTheMixOpensOnAStep() {
        TutoHints.active = true
        height = 400.dp
        simple()
        assertNamesWithFaders()
    }
}
