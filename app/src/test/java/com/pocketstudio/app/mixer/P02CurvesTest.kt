package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.learn.LocalSpots
import com.pocketstudio.app.learn.SpotRegistry
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot P-02, a track's curves.
 * V2-342: « Je touche « Lisser » et je lis que toute la courbe a été lissée. »
 * V2-343: « Je lis en entier les numéros de mesure et le mot « Partie ». »
 * V2-344: « Je glisse sur le potard et sa valeur change. »
 * V2-287: « Je vois le bouton « Morceau » quand l'étape me le demande. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class P02CurvesTest {
    @get:Rule
    val compose = createComposeRule()

    private val target = AutoTarget(AutoTarget.VOLUME, 0)
    private var lanes by mutableStateOf(listOf(AutomationLane(target)))
    private val spots = SpotRegistry()
    private val actions = AutomationActions(
        setPoint = { i, u, v -> lanes = lanes.mapIndexed { k, l -> if (k == i) l.withPoint(u, v, 0) else l } },
        edit = { i, _, t -> lanes = lanes.mapIndexed { k, l -> if (k == i) t(l, Project()) else l } },
        clear = { i -> lanes = lanes.mapIndexed { k, l -> if (k == i) l.copy(values = emptyList()) else l } },
        setMode = { i, m -> lanes = lanes.mapIndexed { k, l -> if (k == i) l.copy(mode = m) else l } },
    )

    private fun card(scale: Float = 1f, bars: Int = 32) {
        compose.setContent {
            PocketStudioTheme {
                val d = LocalDensity.current
                CompositionLocalProvider(LocalSpots provides spots, LocalDensity provides Density(d.density, scale)) {
                    Column(Modifier.height(640.dp).verticalScroll(rememberScrollState())) {
                        AutomationCard(AutomationUi(lanes, 16, songBars = bars, parts = listOf(0 to "A", 8 to "B")), List(16) { Channel() }, emptyList(), actions)
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun drawn() = lanes[0].copy(values = List(16) { if (it % 2 == 0) 0.3f else 0.6f })

    private fun layout(n: SemanticsNode): TextLayoutResult = mutableListOf<TextLayoutResult>().also { n.config[SemanticsActions.GetTextLayoutResult].action!!(it) }.first()

    @Test
    fun smoothingSaysTheWholeCurveWasSmoothedAndTheGridStays() {
        lanes = listOf(drawn())
        card()
        val grid = compose.onNodeWithTag("lane_${target.pack()}")
        compose.onNodeWithTag("auto_smooth_0").performScrollTo()
        compose.waitForIdle()
        val before = grid.getUnclippedBoundsInRoot()
        val was = lanes[0].values
        compose.onNodeWithTag("auto_smooth_0").performClick()
        compose.waitForIdle()
        assertNotEquals(was, lanes[0].values)
        compose.onNodeWithText(tr("Toute la courbe est lissée. « Annuler » la remet comme avant.")).assertExists()
        assertEquals("the grid moved", before, grid.getUnclippedBoundsInRoot())
    }

    @Test
    fun aCurveEmptiedAfterSmoothingIsNoLongerSaidSmoothed() {
        lanes = listOf(drawn())
        card()
        compose.onNodeWithTag("auto_smooth_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("auto_smoothed_0", useUnmergedTree = true).assertExists()
        compose.onNodeWithText(tr("Vider")).performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("auto_smoothed_0", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun undoneTwiceTheCurveIsNoLongerSaidSmoothed() {
        val before = lanes
        lanes = listOf(drawn())
        val drawn = lanes
        card()
        compose.onNodeWithTag("auto_smooth_0").performScrollTo().performClick()
        compose.waitForIdle()
        val smoothed = lanes
        compose.onNodeWithTag("auto_smoothed_0", useUnmergedTree = true).assertExists()
        // « Annuler » once takes the smoothing back, twice the stroke before it.
        for (back in listOf(drawn, before)) {
            lanes = back
            compose.waitForIdle()
            compose.onNodeWithTag("auto_smoothed_0", useUnmergedTree = true).assertDoesNotExist()
        }
        // Done again, it is said again.
        lanes = smoothed
        compose.waitForIdle()
        compose.onNodeWithTag("auto_smoothed_0", useUnmergedTree = true).assertExists()
    }

    @Test
    fun smoothingASecondCurveSaysSoUnderItsGrid() {
        val second = AutoTarget(AutoTarget.PAN, 0)
        lanes = listOf(drawn(), drawn().copy(target = second))
        card()
        val grid = compose.onNodeWithTag("lane_${second.pack()}")
        compose.onNodeWithTag("auto_smooth_1").performScrollTo()
        compose.waitForIdle()
        val before = grid.getUnclippedBoundsInRoot()
        compose.onNodeWithTag("auto_smooth_1").performClick()
        compose.waitForIdle()
        val word = compose.onNodeWithTag("auto_smoothed_1", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("the grid moved", before, grid.getUnclippedBoundsInRoot())
        assertTrue("the word is not under the grid", word.top >= before.bottom)
    }

    @Test
    fun everyBarNumberAndTheWordPartAreWhole() = whole(1f)

    @Test
    fun everyBarNumberAndTheWordPartAreWholeInBigText() = whole(2f)

    private fun whole(scale: Float) {
        lanes = listOf(AutomationLane(target, mode = AutomationLane.SONG))
        card(scale, bars = 33)
        compose.onNodeWithTag("auto_time_0").performScrollTo()
        val axis = compose.onNodeWithTag("auto_time_0").fetchSemanticsNode()
        val numbers = axis.children.filter { it.config.getOrNull(SemanticsProperties.Text) != null }
        assertTrue("no number", numbers.size > 1)
        numbers.sortedBy { it.positionInRoot.x }.forEach { n ->
            val words = n.config[SemanticsProperties.Text].first().text
            val right = n.positionInRoot.x + n.size.width
            assertTrue("« $words » leaves the axis by ${right - axis.positionInRoot.x - axis.size.width} px", right <= axis.positionInRoot.x + axis.size.width + 0.5f)
            assertTrue("« $words » is taller (${layout(n).size.height}) than its line (${axis.size.height})", layout(n).size.height <= axis.size.height)
        }
        numbers.sortedBy { it.positionInRoot.x }.zipWithNext().forEach { (a, b) -> assertTrue("two numbers overlap", a.positionInRoot.x + a.size.width <= b.positionInRoot.x + 0.5f) }
        val word = compose.onNodeWithText(tr("partie"), useUnmergedTree = true).fetchSemanticsNode()
        val l = layout(word)
        assertTrue("« partie » is cut", !l.hasVisualOverflow && l.getLineEnd(0, true) == tr("partie").length)
        val letters = compose.onNodeWithTag("auto_parts_0").fetchSemanticsNode().children.filter { it.config.getOrNull(SemanticsProperties.Text) != null }
        assertTrue("no part", letters.isNotEmpty())
        letters.forEach { n ->
            // A simple text's own overflow flag compares with the room, not the drawn size: the measures are read instead.
            val t = layout(n)
            val name = n.config[SemanticsProperties.Text].first().text
            assertTrue("« $name » is cut: ${n.size} for ${t.multiParagraph.maxIntrinsicWidth} x ${t.multiParagraph.height}",
                !t.isLineEllipsized(0) && t.multiParagraph.height <= n.size.height + 1f && t.multiParagraph.maxIntrinsicWidth <= n.size.width + 1f)
        }
    }

    private fun slideTheDial(dy: Float) {
        compose.onNodeWithTag("auto_dial_0").performScrollTo().performTouchInput {
            down(Offset(height / 2f, height / 2f))
            repeat(6) { moveBy(Offset(0f, dy / 6f)) }
            up()
        }
        compose.waitForIdle()
    }

    @Test
    fun aSlideOnTheDialMovesTheWholeCurve() {
        lanes = listOf(drawn())
        card()
        slideTheDial(-60f)
        val v = lanes[0].values
        assertTrue("$v", v[0]!! > 0.31f)
        assertEquals("the curve keeps its shape", 0.3f, v[1]!! - v[0]!!, 0.001f)
    }

    @Test
    fun aSlideOnAnEmptyDialSetsAFlatCurve() {
        card()
        slideTheDial(60f)
        val v = lanes[0].values
        assertEquals("$v", 16, v.take(16).count { it != null })
        assertEquals(1, v.take(16).toSet().size)
    }

    @Test
    fun aSlideOnTheDialMovesTheSongsCurve() {
        lanes = listOf(AutomationLane(target, mode = AutomationLane.SONG, songValues = listOf(0.4f, null, 0.5f)))
        card()
        slideTheDial(-60f)
        val v = lanes[0].songValues
        assertTrue("$v", v[0]!! > 0.41f && v[1] == null)
        assertEquals(0.1f, v[2]!! - v[0]!!, 0.001f)
    }

    @Test
    fun theSongChipCanBeBroughtIntoViewByAStep() {
        card()
        assertNotNull(spots.find("auto_mode_song"))
        assertTrue(spots.reveal("auto_mode_song"))
    }
}
