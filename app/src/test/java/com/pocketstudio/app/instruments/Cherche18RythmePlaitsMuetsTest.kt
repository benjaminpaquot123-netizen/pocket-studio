package com.pocketstudio.app.instruments

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * C18-rythme: nine Plaits models bring their own envelope (voice.cc, `already_enveloped`), so « Déclin » (4) and
 * « Couleur » (5) are never read. A slider still offered there moves and changes nothing heard.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class Cherche18RythmePlaitsMuetsTest {
    @get:Rule
    val compose = createComposeRule()

    /** The knobs a finger can turn on [model]. */
    private fun live(model: Int): List<Int> {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PlaitsPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 1, plaits = PlaitsPatch(model = model)))
                }
            }
        }
        compose.waitForIdle()
        return (1..PlaitsPatch.PARAMS.size).filter { i ->
            compose.onAllNodes(hasTestTag("plaits_param_$i")).fetchSemanticsNodes().any { it.config.getOrNull(SemanticsProperties.Disabled) == null }
        }
    }

    private val all = (1..PlaitsPatch.PARAMS.size).toList()

    /** Green control: a model shaped by Plaits' own gate reads the seven knobs. */
    @Test
    fun control_theAnalogueModelOffersThemAll() = assertEquals(all, live(8))

    @Test
    fun thePluckedStringOffersNoSilentKnob() = assertEquals(all - 4 - 5, live(19))

    @Test
    fun theKickOffersNoSilentKnob() = assertEquals(all - 4 - 5, live(21))

    @Test
    fun theSixOperatorFmOffersNoSilentKnob() = assertEquals(all - 4 - 5, live(2))

    /** The three FM banks, the chiptune, the string, the modal voice and the three drums. */
    @Test
    fun noneOfTheNineModelsOffersASilentKnob() {
        val model = mutableIntStateOf(2)
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PlaitsPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 1, plaits = PlaitsPatch(model = model.intValue)))
                }
            }
        }
        val silent = listOf(2, 3, 4, 7, 19, 20, 21, 22, 23).filter { m ->
            model.intValue = m
            compose.waitForIdle()
            listOf(4, 5).any { i ->
                compose.onAllNodes(hasTestTag("plaits_param_$i")).fetchSemanticsNodes().any { it.config.getOrNull(SemanticsProperties.Disabled) == null }
            }
        }
        assertEquals("models that still offer « Déclin » or « Couleur »", emptyList<Int>(), silent)
    }
}
