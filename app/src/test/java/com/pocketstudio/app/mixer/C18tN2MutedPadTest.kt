package com.pocketstudio.app.mixer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Mixer
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * C18T-N2, point 16d: a drum sound cut in the Mode complet, seen in the Mode simple's Mix. On the screen alone: what the
 * app gives it ([SimpleMixUi.padMutes]) is filled where the app builds it, not here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xhdpi")
class C18tN2MutedPadTest {
    @get:Rule val compose = createComposeRule()

    private var cut by mutableStateOf(emptySet<Int>())
    private var volumes by mutableStateOf(emptyMap<Int, Float>())
    private val tracks = simpleTracks(acidTechnoSong(), mix = true)
    private val pads = tracks.flatMap { it.pads }.map { it.lane }

    private fun words(tag: String): String {
        fun all(n: SemanticsNode): String = n.config.filter { it.value !is androidx.compose.ui.semantics.AccessibilityAction<*> && it.value !is Function<*> }
            .joinToString { "${it.key.name}=${it.value}" } + n.children.joinToString("", "[", "]") { all(it) }
        return all(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode())
    }

    private fun openMix() {
        val meters = FloatArray(NativeEngine.METERS)
        val loudness = FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE }
        compose.setContent {
            PocketStudioTheme {
                SimpleMixScreen(
                    SimpleMixUi("Nuit", tracks, volumes, 0f, false, null, null, padMutes = cut),
                    { meters }, { loudness }, SimpleMixActions(), words = { OutputWords.GOOD },
                )
            }
        }
        compose.onNodeWithTag("mix_drums_expand").performClick()
        compose.waitForIdle()
    }

    @Test
    fun aPadCutIsSaidToBeCut() {
        openMix()
        val (one, other) = pads
        val before = words("mix_pad_$one")
        val beside = words("mix_pad_$other")
        cut = setOf(one)
        compose.waitForIdle()
        assertNotEquals("nothing says the sound is cut", before, words("mix_pad_$one"))
        compose.onNode(hasText("coupée") and hasAnyAncestor(hasTestTag("mix_pad_$one")), useUnmergedTree = true).assertTextContains("coupée")
        assertEquals("its neighbour plays: nothing new is said of it", beside, words("mix_pad_$other"))
        cut = emptySet()
        compose.waitForIdle()
        assertEquals("heard again: as before", before, words("mix_pad_$one"))
    }

    @Test
    fun controlAPadTurnedDownIsSaidToBe() {
        openMix()
        val before = words("mix_pad_${pads[0]}")
        volumes = mapOf(pads[0] to Mixer.DEFAULT_VOLUME / 4)
        compose.waitForIdle()
        assertNotEquals(before, words("mix_pad_${pads[0]}"))
    }
}
