package com.pocketstudio.app.mixer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Buses
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.SectionLabel
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 10, G-6 (« Temps 1/8 » printed twice, the echo's sliders piled on each other): the mixer's effects as on a
 * 400 x 1300 dp screen (a track's chain with its EQ open, its sends, then « Réverbe et écho »). Each setting has
 * its own slider, none drawn over another, and the reverb and echo card is whole inside the screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h1300dp-xxhdpi")
class Tour10CouleursEffectsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
    }

    @Test
    fun oneSliderPerSettingAndTheWholeCardOnScreen() {
        val inserts = Mixer.sanitizeInserts(listOf(
            Insert.of(EffectType.COMPRESSOR),
            Insert.of(EffectType.EQ).copy(params = listOf(0.75f, 0.45f, 0.6f, 0f)),
        ))
        val actions = MixerActions()
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize().background(Neon.Background).testTag("screen")) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NeonCard {
                            SectionLabel("Batterie · effets")
                            InsertChain(0, inserts, actions)
                            SendSliders(0, listOf(0.35f, 0.1f), actions)
                        }
                        Box(Modifier.testTag("buses_card")) { BusesCard(Buses.DEFAULTS, actions) }
                    }
                }
            }
        }
        compose.onNodeWithTag("fx_chip_0_1").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        val problems = ArrayList<String>()
        val sliders = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .filter { n -> n.config.getOrElse(SemanticsProperties.TestTag) { "" }.let { it.startsWith("bus_") || it.startsWith("fxp_") } }
            .map { it.config[SemanticsProperties.TestTag] to it.boundsInRoot }
        val buses = sliders.count { it.first.startsWith("bus_") }
        val expected = Buses.PARAMS.sumOf { it.size }
        if (buses != expected) problems += "$buses sliders for the $expected reverb and echo settings"
        for (i in sliders.indices) for (j in i + 1 until sliders.size) {
            val (a, ra) = sliders[i]
            val (b, rb) = sliders[j]
            val overlap = minOf(ra.bottom, rb.bottom) - maxOf(ra.top, rb.top)
            if (overlap > 1f && minOf(ra.right, rb.right) > maxOf(ra.left, rb.left)) problems += "$a $ra over $b $rb"
        }
        // A slider's own height (its 28 dp thumb): less is a slider pressed flat by a too-long page.
        for ((t, r) in sliders) if (r.height < 27f * 3f) problems += "$t squeezed to ${r.height / 3f} dp"
        val screen: Rect = compose.onNodeWithTag("screen").fetchSemanticsNode().boundsInRoot
        val card = compose.onNodeWithTag("buses_card").fetchSemanticsNode().boundsInRoot
        if (card.bottom > screen.bottom + 0.5f) problems += "the reverb and echo card ends at ${card.bottom / 3f} dp, the screen at ${screen.bottom / 3f} dp"
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
