package com.pocketstudio.app.midi

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.app.instruments.PlaitsPanel
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.Project
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-N8 (rest of C18-rythme-344): a controller's knobs offer « Déclin » and « Couleur » only on the Plaits models
 * that listen to them, as the panel does.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class C18tN8KnobPagesTest {
    @get:Rule
    val compose = createComposeRule()

    private fun project(model: Int) = Project().let { p -> p.withTrack(p.track(0).copy(engine = 1, plaits = PlaitsPatch(model = model))) }

    private fun params(slots: List<KnobSlot>) = slots.map { it.target.target }.filter { it.kind == AutoTarget.PLAITS }.map { it.param }

    private val ownDecay = listOf(2, 3, 4, 7, 19, 20, 21, 22, 23)

    @Test
    fun theEightKnobsLeaveOutTheOnesTheModelDoesNotHear() = ownDecay.forEach { m ->
        val p = project(m)
        val slots = KnobPages.slots(KnobScreen.Synthe, p, 0, mixerStrips(p))
        assertEquals("model $m", listOf(1, 2, 3, 6, 7), params(slots))
        assertEquals("model $m: eight knobs, each its own", 8, slots.map { it.target }.toSet().size)
        assertEquals(AutoTarget(AutoTarget.VOLUME, InstrumentTrack.mixerChannel(0)), slots.last().target.target)
        // The knobs that stay are where the other models have them.
        assertEquals(AutoTarget.plaits(0, 6), slots[5].target.target)
    }

    @Test
    fun changerDoesNotOfferThemEither() = ownDecay.forEach { m ->
        val p = project(m)
        assertEquals("model $m", listOf(1, 2, 3, 6, 7), params(KnobPages.candidates(KnobScreen.Synthe, p, 0, mixerStrips(p))))
    }

    /** « Déclin » chosen for a knob on another model: here the knob is the app's again, not a silent one. */
    @Test
    fun aKnobSetToDecayFallsBackOnTheseModels() {
        val decay = mapOf(0 to KnobTarget(AutoTarget.plaits(0, 4)).key)
        fun first(m: Int) = project(m).let { p -> KnobPages.resolved(KnobScreen.Synthe, p, 0, mixerStrips(p), decay).first().target.target }
        assertEquals(AutoTarget.plaits(0, 4), first(8))
        assertEquals(AutoTarget.plaits(0, 1), first(21))
    }

    /** The two lists of models say the same: what the panel turns off, the knobs leave out, on all 24. */
    @Test
    fun theKnobsAgreeWithThePanelOnEveryModel() {
        val model = mutableIntStateOf(0)
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PlaitsPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 1, plaits = PlaitsPatch(model = model.intValue)))
                }
            }
        }
        PlaitsPatch.MODELS.indices.forEach { m ->
            model.intValue = m
            compose.waitForIdle()
            val panel = (1..7).filter { i ->
                compose.onAllNodes(hasTestTag("plaits_param_$i")).fetchSemanticsNodes().any { it.config.getOrNull(SemanticsProperties.Disabled) == null }
            }
            val p = project(m)
            assertEquals("model $m", panel, params(KnobPages.slots(KnobScreen.Synthe, p, 0, mixerStrips(p))))
        }
    }
}
