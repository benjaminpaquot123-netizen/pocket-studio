package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Macros
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.withFx
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L02-MIXAGE: the Mix's acceptance sentences, each proved by a plain Compose finger on a 392 dp phone
 * (no bench): CMA-50 CMA-72 CMA-73 CMA-69 CMA-64 DIALOG-85 DIALOG-87 DIALOG-88 DIALOG-89.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class L02MixTest {
    @get:Rule
    val compose = createComposeRule()

    private val applied = mutableListOf<Pair<Int, String>>()
    private val pairs = mutableListOf<Float>()
    private val sends = mutableListOf<Triple<Int, Int, Float>>()

    private val actions = MixerActions(
        setSend = { ch, bus, v -> sends += Triple(ch, bus, v) },
        quick = QuickFxActions(
            applyFx = { ch, id -> applied += ch to id },
            setMacroPair = { _, _, x, _, _ -> pairs += x },
        ),
    )

    private fun console(
        channels: List<Channel> = Project().mixer.channels, strips: List<StripInfo> = BASIC_STRIPS,
        meters: FloatArray = FloatArray(NativeEngine.METERS), moves: Map<Int, Int> = emptyMap(),
    ) {
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxSize()) { Console(strips, channels, { meters }, actions, moves, {}, {}) } }
        }
        compose.waitForIdle()
    }

    /** CMA-50: « Dans le Mix, quand je touche le nom d'une piste, ses effets et courbes s'ouvrent » (its colour bar on top of it included). */
    @Test
    fun cma50_aTouchOnAStripsHeadColourBarAndNameOpensItsSheet() {
        console()
        compose.onNodeWithTag("strip_0").performTouchInput { click(Offset(centerX, 4f * density)) }
        compose.waitForIdle()
        assertEquals(1, compose.onAllNodesWithTag("strip_sheet").fetchSemanticsNodes().size)
    }

    /** CMA-72: « Dans le Mix, je trouve la tranche du pad (Caisse, Clap) et son envoi de réverb » from the drums' strip. */
    @Test
    fun cma72_theDrumsStripLeadsToEachPadAndItsReverbSend() {
        console()
        compose.onNodeWithTag("strip_more_0").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("strip_pads_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("pad_fx_1").performClick()
        compose.waitForIdle()
        val ch = Mixer.padChannel(1)
        compose.onNodeWithTag("send_${ch}_0").performScrollTo().assertIsDisplayed()
    }

    /** L33-L02 (CMA-72, guard): from the Mix's « Effets du pad », the « Caisse » pad's reverb send is set by a slide. */
    @Test
    fun cma72_theSnaresReverbSendIsSetFromTheMix() {
        console()
        compose.onNodeWithTag("console_pads").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Pad 3 · Caisse").assertIsDisplayed()
        compose.onNodeWithTag("pad_fx_2").performClick()
        compose.waitForIdle()
        val ch = Mixer.padChannel(2)
        compose.onNodeWithTag("send_${ch}_0").performScrollTo().performTouchInput {
            swipe(Offset(width * 0.1f, centerY), Offset(width * 0.8f, centerY), durationMillis = 300)
        }
        compose.waitForIdle()
        assertTrue("no reverb send set on the Caisse pad: $sends", sends.any { it.first == ch && it.second == 0 && it.third > 0.3f })
    }

    /** CMA-73: « je vois qu'il y a d'autres tranches à droite et je peux y aller en glissant » (from a fader too). */
    @Test
    fun cma73_moreStripsAreToldAndASideSlideOnAFaderBringsThem() {
        val strips = BASIC_STRIPS + Mixer.TRACK_STRIPS.drop(4).take(4).mapIndexed { i, ch -> StripInfo(ch, "Piste ${i + 5}") }
        console(strips = strips)
        compose.onNodeWithTag("console_more_right").assertIsDisplayed()
        val last = strips.last().ch
        compose.onNodeWithTag("volume_1").performTouchInput {
            swipe(Offset(width * 0.3f, height * 0.5f), Offset(-width * 6f, height * 0.5f), durationMillis = 300)
        }
        compose.waitForIdle()
        compose.onNodeWithTag("volume_$last").assertIsDisplayed()
    }

    /** CMA-69: « Une piste muette a son vumètre à zéro. » */
    @Test
    fun cma69_aMutedStripsMeterStaysAtZero() {
        val channels = Project().mixer.channels.mapIndexed { i, c -> if (i == 0 || i == 2) c.copy(mute = true) else c }
        val meters = FloatArray(NativeEngine.METERS).also { it[0] = 0.8f; it[1] = 0.8f }
        console(channels = channels, meters = meters)
        compose.mainClock.advanceTimeBy(500)
        fun shot(tag: String) = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()
        val still = shot("volume_2")
        fun diff(b: android.graphics.Bitmap): Int {
            assertEquals(still.width, b.width)
            var n = 0
            for (x in 0 until b.width) for (y in 0 until b.height) if (b.getPixel(x, y) != still.getPixel(x, y)) n++
            return n
        }
        // Control (L33-L02): an unmuted strip at the same level is drawn lit, so the capture does see the meter.
        assertTrue("an unmuted strip at 0.8 draws its level", diff(shot("volume_1")) > 0)
        assertEquals("a muted strip draws no level", 0, diff(shot("volume_0")))
    }

    /** DIALOG-87: « Quand je pose une ambiance, le compteur « effets actifs » montre les effets ajoutés. » */
    @Test
    fun dialog87_anAmbienceOfQuickControlsOnlyIsCountedOnTheStrip() {
        val underwater = FxPresets.byId("underwater")!!
        val channels = Project().mixer.channels.mapIndexed { i, c -> if (i == 0) c.withFx(underwater) else c }
        console(channels = channels)
        compose.onNodeWithTag("strip_fx_0").assertIsDisplayed()
        // L33-L02: the count is the controls the ambience moved, not just a badge.
        val moved = com.pocketstudio.model.Macros.sanitized(channels[0].macros).withIndex()
            .count { (i, v) -> kotlin.math.abs(v - com.pocketstudio.model.Macros.DEFAULTS[i]) > 0.01f }
        assertTrue("« Sous l'eau » moves quick controls", moved > 0)
        compose.onNode(androidx.compose.ui.test.hasTestTag("strip_fx_0") and androidx.compose.ui.test.hasAnyDescendant(androidx.compose.ui.test.hasText("$moved")), useUnmergedTree = true).assertExists()
    }

    /** CMA-64: « À 200 %, je lis en entier « Ce qui bouge… » sous la tranche. » */
    @Test
    @Config(fontScale = 2.0f)
    fun cma64_atTwiceTheTextTheMovesButtonReadsWhole() {
        console(moves = mapOf(0 to 12))
        compose.onNodeWithTag("strip_more_0").performClick()
        compose.waitForIdle()
        val node = compose.onNodeWithText("Ce qui bouge (12)", substring = true).performScrollTo().fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        assertTrue(layouts.isNotEmpty())
        assertFalse("« Ce qui bouge (12) » is cut", layouts.first().hasVisualOverflow)
    }

    /** DIALOG-85: « Quand je choisis une ambiance sur une piste déjà réglée, l'appli me prévient avant d'écraser ma chaîne. » */
    @Test
    fun dialog85_anAmbienceOverAHandSetChainAsksFirst() {
        val mine = Channel(inserts = listOf(Insert(EffectType.EQ.ordinal, listOf(0.9f, 0.1f, 0.7f))) + List(Mixer.INSERTS - 1) { Insert() })
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(1, mine, actions.quick) } } }
        compose.waitForIdle()
        compose.onNodeWithTag("fx_preset_underwater").performClick()
        compose.waitForIdle()
        assertTrue("nothing overwritten before the answer", applied.isEmpty())
        compose.onNodeWithTag("fx_overwrite_ok").performClick()
        compose.waitForIdle()
        assertEquals(listOf(1 to "underwater"), applied)
    }

    /** DIALOG-85: « Annuler » keeps the chain; quick controls set by hand count as a set chain too. */
    @Test
    fun dialog85_cancelKeepsHandSetQuickControls() {
        val mine = Channel(macros = listOf(0.5f, 0.7f, 0f, 0f))
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(1, mine, actions.quick) } } }
        compose.waitForIdle()
        compose.onNodeWithTag("fx_preset_underwater").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("fx_overwrite_cancel").performClick()
        compose.waitForIdle()
        assertTrue("cancel overwrote the chain: $applied", applied.isEmpty())
        assertEquals(0, compose.onAllNodesWithTag("fx_overwrite").fetchSemanticsNodes().size)
    }

    /** DIALOG-85, the other way: a track still as it came (or on a ready-made ambience) takes the next one at once. */
    @Test
    fun dialog85_anAmbienceOverNothingHandSetIsTakenAtOnce() {
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(1, Channel(), actions.quick) } } }
        compose.waitForIdle()
        compose.onNodeWithTag("fx_preset_underwater").performClick()
        compose.waitForIdle()
        assertEquals(listOf(1 to "underwater"), applied)
    }

    /** DIALOG-89: « Quand je fais défiler la feuille d'une piste, mon doigt ne règle pas le pad XY par erreur » (a touch to stop the page). */
    @Test
    fun dialog89_aTouchOnThePadAwayFromItsDotSetsNothing() {
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(1, Channel(), actions.quick) } } }
        compose.waitForIdle()
        compose.onNodeWithTag("xy_pad_1").performScrollTo().performTouchInput { click(Offset(width * 0.9f, height * 0.15f)) }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        assertTrue("the pad moved: $pairs", pairs.isEmpty())
    }

    /** DIALOG-88: « Quand je lis une valeur de macro ou de placement, je vois son unité ou son échelle. » */
    @Test
    fun dialog88_panAndColourValuesShowTheirScale() {
        assertTrue(consolePanLabel(-0.3f), consolePanLabel(-0.3f).contains("%"))
        assertTrue(consolePanLabel(0.45f), consolePanLabel(0.45f).contains("%"))
        assertTrue(macroText(Macros.COLOR, 0.9f), macroText(Macros.COLOR, 0.9f).contains("%"))
        assertTrue(macroText(Macros.COLOR, 0.1f), macroText(Macros.COLOR, 0.1f).contains("%"))
        assertTrue(macroText(Macros.SPACE, 0.4f), macroText(Macros.SPACE, 0.4f).contains("%"))
    }
}
