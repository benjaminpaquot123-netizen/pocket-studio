package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot F35 (MIXEUR 2): the Mix's strip names, the compressor's reduction, where the page opens, the target chip. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class F35MixTest {
    @get:Rule
    val compose = createComposeRule()

    private fun textOf(tag: String): String =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()

    /** CMA-50: a track named « 808 808 » (a sound's name added to a track's) reads « 808 » once, and its name opens its sheet. */
    @Test
    fun cma50_stripNameNotDoubled_andOpensItsSheet() {
        val strips = BASIC_STRIPS + StripInfo(8, "808 808")
        compose.setContent { PocketStudioTheme { Box(Modifier.fillMaxSize()) { Console(strips, Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(), emptyMap(), {}, {}) } } }
        compose.waitForIdle()
        assertEquals("the strip's head reads its name once", "808", textOf("strip_more_8"))
        compose.onNodeWithTag("strip_more_8").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("strip_sheet_title").assertExists()
        assertEquals("the sheet's title reads its name once", "808", textOf("strip_sheet_title"))
    }

    /** SEA-67-bis: the volume chip near the master names the target chosen (Club, Streaming…) and the level it aims at. */
    @Test
    fun sea67bis_loudnessChipShowsTheTarget() {
        val choice = androidx.compose.runtime.mutableStateOf(com.pocketstudio.model.TargetChoice.CLUB)
        val reading = androidx.compose.runtime.mutableStateOf(-10f)
        val style = -9f
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    MixerScreen(
                        Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(),
                        loudness = { FloatArray(7) { i -> if (i == NativeEngine.LOUDNESS_SHORT_TERM || i == NativeEngine.LOUDNESS_MOMENTARY) reading.value else NativeEngine.LOUDNESS_NONE } },
                        target = choice.value, styleLufs = style,
                    )
                }
            }
        }
        for (c in listOf(com.pocketstudio.model.TargetChoice.CLUB, com.pocketstudio.model.TargetChoice.STREAMING)) {
            for (r in listOf(-10f, NativeEngine.LOUDNESS_NONE)) {
                choice.value = c
                reading.value = r
                compose.mainClock.advanceTimeBy(600)
                compose.waitForIdle()
                val aim = targetChipLabel(c, com.pocketstudio.model.LoudnessTargets.shown(c, style, null), null)
                val chip = textOf("loudness_chip")
                assertTrue("$c, reading $r: the chip « $chip » names the target « $aim »", aim in chip)
            }
        }
        // Without a target, the chip says the volume alone.
        choice.value = com.pocketstudio.model.TargetChoice.OFF
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        assertEquals(loudnessChipText(FloatArray(7) { NativeEngine.LOUDNESS_NONE }), textOf("loudness_chip"))
    }

    /** SEA-53: back on the Mix (its state kept as the tabs keep it), the page opens at its top, on the volume strips. */
    @Test
    fun sea53_mixOpensAtItsTop() {
        val shown = androidx.compose.runtime.mutableStateOf(true)
        compose.setContent {
            PocketStudioTheme {
                val tabs = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
                Box(Modifier.fillMaxSize()) {
                    if (shown.value) tabs.SaveableStateProvider("MIX") {
                        MixerScreen(Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(), loudness = { FloatArray(7) { NativeEngine.LOUDNESS_NONE } })
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("strip_more_0").assertIsDisplayed()
        // The user goes down to the master's « Détails », opens them, then goes to another tab.
        compose.onNodeWithTag("loudness_details").performScrollTo().performClick()
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        shown.value = false
        compose.waitForIdle()
        // Back on the Mix: its top, the strips, is in sight.
        shown.value = true
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        compose.onNodeWithTag("strip_more_0").assertIsDisplayed()
    }

    /** CMA-60: a strong compressor on the master, the music playing: the reduction shown follows the engine's readings. */
    @Test
    fun cma60_compressorReductionMoves() {
        val reductions = kotlinx.coroutines.flow.MutableStateFlow(FloatArray(NativeEngine.INSERT_METERS))
        val master = listOf(com.pocketstudio.model.Insert.of(com.pocketstudio.model.EffectType.COMPRESSOR)) +
            List(com.pocketstudio.model.Mixer.INSERTS - 1) { com.pocketstudio.model.Insert() }
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    MixerScreen(Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(reductions = reductions), master = master)
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("master_effects").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("fx_chip_${MASTER_CHANNEL}_0").performScrollTo().performClick()
        compose.waitForIdle()
        val tag = "fx_gr_${MASTER_CHANNEL}_0"
        compose.onNodeWithTag(tag).performScrollTo()
        val readings = mutableListOf<String>()
        for (db in listOf(0f, -6f, -11.5f, -3f)) {
            reductions.value = FloatArray(NativeEngine.INSERT_METERS).also { it[MASTER_CHANNEL * NativeEngine.INSERTS] = db }
            compose.mainClock.advanceTimeBy(100)
            compose.waitForIdle()
            readings += compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().let { n ->
                n.children.mapNotNull { it.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { t -> t.text } }.joinToString(" ")
            }
        }
        assertTrue("the reduction shown moves: $readings", readings.distinct().size == 4)
        assertTrue(readings.toString(), readings[0].startsWith("Réduction 0") && "6" in readings[1] && "11" in readings[2] && "3" in readings[3])
    }
}
