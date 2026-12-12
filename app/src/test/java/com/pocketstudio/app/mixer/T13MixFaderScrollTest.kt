package com.pocketstudio.app.mixer

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 13, MIX-EXPORT. S-G4 (seat Ad #192, Pro, font 130 %: « glisse 300 300 300 650 » landed on the Basse fader, which
 * fell to −∞ dB): « Faire défiler le Mix ne bouge aucun fader. » A slide that lands beside the cap (a little below it, or
 * on the meter at the cap's height) scrolls the page. S-g11 (seat Ac): « Toucher FX ouvre les effets de la piste. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-xxhdpi", fontScale = 1.3f)
class T13MixFaderScrollTest {
    @get:Rule
    val compose = createComposeRule()

    private val changes = mutableListOf<Float>()
    private lateinit var scroll: ScrollState

    private fun page() {
        compose.setContent {
            scroll = rememberScrollState()
            PocketStudioTheme {
                Column(Modifier.height(640.dp).verticalScroll(scroll)) {
                    Spacer(Modifier.height(300.dp))
                    var v by remember { mutableFloatStateOf(0.8f) }
                    VerticalFader(v, { v = it; changes += it }, { 0f }, "Volume de Basse", "fader")
                    Spacer(Modifier.height(900.dp))
                }
            }
        }
        compose.waitForIdle()
    }

    /** A quick slide down the page (the seat's), from [x] dp across and [below] dp under the cap at 0 dB. */
    private fun pageSlide(x: Float, below: Float): Int {
        page()
        compose.onNodeWithTag("fader").performScrollTo()
        compose.waitForIdle()
        // Scroll the page a little first, so that a slide down has room to bring it back.
        compose.runOnIdle { kotlinx.coroutines.runBlocking { scroll.scrollTo(scroll.value + 200) } }
        compose.waitForIdle()
        val before = scroll.value
        changes.clear()
        compose.onNodeWithTag("fader").performTouchInput {
            val start = Offset(x * density, height * 0.2f + below * density)
            swipe(start, start + Offset(0f, 150 * density), durationMillis = 250)
        }
        compose.waitForIdle()
        assertTrue("the fader moved while the page was slid: $changes", changes.isEmpty())
        return scroll.value - before
    }

    @Test
    fun sG4_aSlideLandingJustUnderTheCapScrollsAndMovesNoFader() {
        assertNotEquals("the page did not scroll", 0, pageSlide(x = 23f, below = 24f))
    }

    @Test
    fun sG4_aSlideLandingOnTheMeterAtTheCapsHeightScrollsAndMovesNoFader() {
        assertNotEquals("the page did not scroll", 0, pageSlide(x = 52f, below = 0f))
    }

    @Test
    fun sG4_aSlideFromTheCapStillMovesTheFader() {
        page()
        compose.onNodeWithTag("fader").performScrollTo()
        compose.waitForIdle()
        changes.clear()
        compose.onNodeWithTag("fader").performTouchInput {
            val start = Offset(23f * density, height * 0.2f)
            swipe(start, start + Offset(0f, 40 * density), durationMillis = 400)
        }
        compose.waitForIdle()
        assertTrue("the fader did not follow the finger: $changes", changes.isNotEmpty() && changes.last() < 0.8f)
    }

    /** S-g11: a strip with one effect shows its badge; a touch on it opens the strip's effects. */
    @Test
    fun sg11_aTouchOnAStripsEffectsBadgeOpensItsEffects() {
        val list = Project().mixer.channels.toMutableList()
        list[1] = list[1].copy(inserts = list[1].inserts.toMutableList().also { it[0] = Insert(EffectType.EQ.ordinal, EffectType.EQ.defaults) })
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxSize()) { MixerScreen(list, { FloatArray(NativeEngine.METERS) }, MixerActions(), strips = BASIC_STRIPS) } }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("strip_fx_1").performScrollTo().performTouchInput { click() }
        compose.waitForIdle()
        compose.onNodeWithTag("strip_sheet").assertExists()
        compose.onNodeWithTag("effects_box_1", useUnmergedTree = true).assertExists()
    }
}
