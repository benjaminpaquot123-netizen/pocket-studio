package com.pocketstudio.app.remix

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixVoice
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Remix (red test, nothing repaired): the strip that says where the song comes in, touched twice. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h850dp-xxhdpi")
class C18t33BandeTest {
    @get:Rule
    val rule = createComposeRule()

    /** Intro 8 bars, Montée 4, Drop 8, Drop 8 again: 448 sixteenths; the song played along lasts 320. */
    private val plan = SongPlan(
        listOf("Intro" to 128, "Montée" to 64, "Drop" to 128, "Drop" to 128), 16,
        listOf(RemixVoice.Place(0, "Intro", 0), RemixVoice.Place(1, "Montée", 128), RemixVoice.Place(2, "Drop", 192)),
    )
    private var at by mutableStateOf(0)

    private fun page() = rule.setContent {
        PocketStudioTheme {
            RemixScreen(
                RemixUi(true, SeparationState.Idle, emptyList(), remix = Remix("set", "Ma chanson", songBpm = 120.0, seconds = 40.0, atStep = at), plan = plan, songSteps = 320),
                RemixActions(setAt = { at = it }),
            )
        }
    }

    /** With the song on the drop (192), the strip shows 192 + 320 = 512 sixteenths. */
    private fun touchBar25() = rule.onNodeWithTag("remix_plan").performScrollTo().performTouchInput { click(Offset(width * 384f / 512f, centerY)) }

    @Test
    fun theFirstTouchLandsUnderTheFinger() {
        page()
        rule.onNodeWithTag("remix_place_2").performScrollTo().performClick()
        assertEquals(192, at)
        touchBar25()
        assertEquals(384, at)
    }

    @Test
    fun aLaterTouchStillLandsUnderTheFinger() {
        page()
        rule.onNodeWithTag("remix_plan").performScrollTo().performTouchInput { click(Offset(2f, centerY)) }
        assertEquals(0, at)
        rule.onNodeWithTag("remix_place_2").performScrollTo().performClick()
        assertEquals(192, at)
        touchBar25()
        assertEquals("the strip still reads the finger on its old scale", 384, at)
    }

    /** The strip does not change its scale under the finger: the same spot touched again is the same place. */
    @Test
    fun theSongStaysUnderTheFingerThatPutIt() {
        page()
        rule.onNodeWithTag("remix_place_2").performScrollTo().performClick()
        repeat(3) {
            touchBar25()
            assertEquals("touch ${it + 1}", 384, at)
        }
    }
}
