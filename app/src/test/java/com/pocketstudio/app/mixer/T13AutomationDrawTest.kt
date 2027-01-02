package com.pocketstudio.app.mixer

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.click
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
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

/**
 * Tour 13, MIX-EXPORT: P-G1 (« Je trace une courbe d'automation au doigt et elle apparaît », « Ligne » posed only a
 * text) and S-g1 (« Je dessine la courbe d'automation sans que la page défile »). The user's gestures on the Mix's
 * curve card, the lane kept as the app keeps it (each edit lands in the state the card reads).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class T13AutomationDrawTest {
    @get:Rule
    val compose = createComposeRule()

    private val cutoff = AutoTarget(AutoTarget.VOLUME, 5)
    private val lanes = mutableStateOf(listOf<AutomationLane>())
    private lateinit var scroll: ScrollState

    private fun card(mode: Int, rtl: Boolean = false) {
        lanes.value = listOf(AutomationLane(cutoff, mode = mode))
        compose.setContent {
            scroll = rememberScrollState()
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides
                    if (rtl) androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr,
            ) {
            PocketStudioTheme {
                Column(Modifier.height(640.dp).verticalScroll(scroll)) {
                    Spacer(Modifier.height(120.dp))
                    AutomationCard(
                        AutomationUi(lanes.value, 16, songBars = 32, stepsPerBar = 16), List(16) { Channel() }, emptyList(),
                        AutomationActions(
                            setPoint = { i, u, v -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) l.withPoint(u, v, 0) else l } },
                            setSongPoint = { i, u, v -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) l.withSongPoint(u, v) else l } },
                            edit = { i, _, t -> lanes.value = lanes.value.mapIndexed { k, l -> if (k == i) t(l, Project()) else l } },
                        ),
                    )
                    Spacer(Modifier.height(900.dp))
                }
            }
            }
        }
        compose.waitForIdle()
    }

    private fun drawn() = lanes.value[0].let { if (it.mode == AutomationLane.SONG) it.songValues.count { v -> v != null } else it.valuesFor(0).count { v -> v != null } }

    private fun lane(song: Boolean) = compose.onNodeWithTag(if (song) "song_lane_${cutoff.pack()}" else "lane_${cutoff.pack()}")

    /** Seat P lotA #128-132: « Morceau », « Ligne », then a slide over the curve. */
    @Test
    fun pG1_aLineSlidOverASongCurveDrawsTheRamp() {
        card(AutomationLane.SONG)
        compose.onNodeWithTag("auto_tool_line_0").performScrollTo().performClick()
        val curve = lane(true).performScrollTo()
        curve.performTouchInput { swipe(Offset(width * 0.1f, height * 0.8f), Offset(width * 0.8f, height * 0.2f), durationMillis = 500) }
        compose.waitForIdle()
        assertTrue("the ramp drew nothing: ${lanes.value[0].songValues}", drawn() >= 2)
    }

    /** « Ligne » by two touches: the first one lands, the second ends the ramp. */
    @Test
    fun pG1_aLineByTwoTouchesOnASongCurveDrawsTheRamp() {
        card(AutomationLane.SONG)
        compose.onNodeWithTag("auto_tool_line_0").performScrollTo().performClick()
        val curve = lane(true).performScrollTo()
        curve.performTouchInput { click(Offset(width * 0.1f, height * 0.8f)) }
        compose.mainClock.advanceTimeBy(600)
        curve.performTouchInput { click(Offset(width * 0.7f, height * 0.2f)) }
        compose.waitForIdle()
        assertTrue("the ramp drew nothing: ${lanes.value[0].songValues}", drawn() >= 2)
    }

    /** Seat Ad #189-190: « Par partie », a slanted stroke up the curve; the page must stay put. */
    @Test
    fun sG1_aSlantedStrokeUpAPartCurveDrawsAndThePageStaysPut() {
        card(AutomationLane.PER_SCENE)
        val curve = lane(false).performScrollTo()
        val before = scroll.value
        curve.performTouchInput { swipe(Offset(width * 0.05f, height * 0.9f), Offset(width * 0.75f, height * 0.05f), durationMillis = 300) }
        compose.waitForIdle()
        assertEquals("the page scrolled during the stroke", before, scroll.value)
        assertTrue("the stroke drew nothing", drawn() >= 2)
    }

    /** A quick stroke as a hurried finger draws it (the bench's swipe is fast). */
    @Test
    fun sG1_aQuickSteepStrokeDrawsAndThePageStaysPut() {
        card(AutomationLane.PER_SCENE)
        val curve = lane(false).performScrollTo()
        val before = scroll.value
        curve.performTouchInput { swipe(Offset(width * 0.1f, height * 0.95f), Offset(width * 0.3f, height * 0.02f), durationMillis = 80) }
        compose.waitForIdle()
        assertEquals("the page scrolled during the stroke", before, scroll.value)
        assertTrue("the stroke drew nothing", drawn() >= 1)
    }

    private fun scale() = compose.onNodeWithTag("auto_scale_${cutoff.pack()}")

    /**
     * Seat P lotA #129 (x = 81 dp) and seat Ad #189 (x = 130 of 588): the finger lands on the scale left of the curve
     * (« 100 % », « 0 % »), where a curve's first point is. « Ligne »'s first touch there poses the start.
     */
    @Test
    fun pG1_aLineStartedOnTheScaleEdgeDrawsTheRamp() {
        card(AutomationLane.SONG)
        compose.onNodeWithTag("auto_tool_line_0").performScrollTo().performClick()
        lane(true).performScrollTo()
        scale().performTouchInput { click(Offset(width * 0.85f, height * 0.8f)) }
        compose.mainClock.advanceTimeBy(600)
        lane(true).performTouchInput { click(Offset(width * 0.7f, height * 0.2f)) }
        compose.waitForIdle()
        assertTrue("the ramp drew nothing: ${lanes.value[0].songValues}", drawn() >= 2)
    }

    /** Seat Ad #189: a stroke from the scale's edge up into the curve draws, and the page stays put. */
    @Test
    fun sG1_aStrokeFromTheScaleEdgeDrawsAndThePageStaysPut() {
        card(AutomationLane.PER_SCENE)
        lane(false).performScrollTo()
        val before = scroll.value
        scale().performTouchInput { swipe(Offset(width * 0.8f, height * 0.8f), Offset(width * 4f, height * 0.1f), durationMillis = 400) }
        compose.waitForIdle()
        assertEquals("the page scrolled during the stroke", before, scroll.value)
        assertTrue("the stroke drew nothing", drawn() >= 2)
    }

    /** The cells a touch set on the part curve (their indices). */
    private fun cells() = lanes.value[0].valuesFor(0).withIndex().filter { it.value != null }.map { it.index }

    /** A touch in the middle of the drawn curve sets the middle cell (the scale beside it shifts nothing). */
    @Test
    fun pG1_aTouchInTheCurvesMiddleSetsItsMiddleCell() = middleTouch(rtl = false)

    /** The same right to left (Arabic): the curve keeps its left-to-right layout, the touch lands on the cell under it. */
    @Test
    fun pG1_aTouchInTheCurvesMiddleSetsItsMiddleCellRightToLeft() = middleTouch(rtl = true)

    private fun middleTouch(rtl: Boolean) {
        card(AutomationLane.PER_SCENE, rtl)
        val curve = lane(false).performScrollTo()
        // Music reads left to right in every language: the scale stays left of the curve, right to left too.
        assertTrue(
            "the scale left the curve's left side: ${scale().fetchSemanticsNode().boundsInRoot} vs ${curve.fetchSemanticsNode().boundsInRoot}",
            scale().fetchSemanticsNode().boundsInRoot.right <= curve.fetchSemanticsNode().boundsInRoot.left + 1f,
        )
        curve.performTouchInput { click(Offset(width * (8.5f / 16f), height * 0.5f)) }
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        assertEquals("the touch set another cell", listOf(8), cells())
    }
}
