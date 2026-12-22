package com.pocketstudio.app.rhythm

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-TUTO-3. T17-143: the tutorial speaks of « cells 12 and 16 », so each cell of the grid shows its number while
 * a tutorial runs. TUTOA-20: in Arabic at 200 %, the first cell still says where the reading starts (« 1 → »), without
 * a row of its own (RhythmHeadTutoTest: that row pushed the cells under the panel).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class RepTuto3GridTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun noTutorial() {
        TutoHints.active = false
        TutoHints.cells = null
    }

    private fun grid(tuto: Boolean, direction: LayoutDirection, font: Float, project: Project = Project()) {
        TutoHints.active = tuto
        TutoHints.cells = if (tuto) 0 to setOf(0, 11, 15) else null
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalLayoutDirection provides direction, LocalDensity provides Density(d.density, font)) {
                PocketStudioTheme {
                    RhythmScreen(project = project, transport = TransportUi(selectedPad = 0), live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
                }
            }
        }
        compose.mainClock.advanceTimeBy(500)
    }

    private fun drawn(tag: String): TextLayoutResult {
        val out = mutableListOf<TextLayoutResult>()
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
        return out.single()
    }

    private fun everyCellShowsItsNumber(first: String) {
        for (step in 0 until 16) {
            val text = drawn("cell_no_$step")
            assertEquals(if (step == 0) first else "${step + 1}", text.layoutInput.text.text)
            val width = text.multiParagraph.getLineRight(0) - text.multiParagraph.getLineLeft(0)
            assertTrue("cell ${step + 1}: its number is cut ($width in ${text.size})", width <= text.size.width + 1f && text.multiParagraph.height <= text.size.height + 1f)
            assertEquals("cell ${step + 1}: its number wraps", 1, text.lineCount)
            val no = compose.onNodeWithTag("cell_no_$step", useUnmergedTree = true).getBoundsInRoot()
            val cell = compose.onNodeWithTag("step_$step").getBoundsInRoot()
            assertTrue("cell ${step + 1}: $no out of $cell", no.left >= cell.left && no.right <= cell.right && no.top >= cell.top && no.bottom <= cell.bottom)
        }
    }

    @Test
    fun aTutorialNumbersTheCells() {
        grid(tuto = true, LayoutDirection.Ltr, 1f)
        everyCellShowsItsNumber("1")
    }

    @Test
    fun theNumbersStayWholeAt200() {
        grid(tuto = true, LayoutDirection.Ltr, 2f)
        everyCellShowsItsNumber("1")
    }

    /**
     * Packet 47, replay t9-d02-cases-grille: the cells' small numbers were drawn at 3.7 to 4.0:1 (thin strokes, grey), small
     * type asks for 4.5:1. Measured on the pixels, as the bench does.
     */
    private fun everyNumberIsReadable(font: Float, project: Project = Project()) {
        grid(tuto = true, LayoutDirection.Ltr, font, project)
        for (step in 0 until 16) compose.onNodeWithTag("cell_no_$step", useUnmergedTree = true).assertExists()
        val faint = LayoutScan.scan(compose, compose.density.density, setOf(LayoutScan.Kind.CONTRAST)).filter { it.what.toIntOrNull() in 1..16 }
        assertTrue("numbers too faint: $faint", faint.isEmpty())
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi")
    fun theNumbersAreReadable() = everyNumberIsReadable(1f)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi")
    fun theNumbersAreReadableAt200() = everyNumberIsReadable(2f)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi")
    fun theNumbersOverHitsAreReadableAt200() {
        val p = Project()
        everyNumberIsReadable(2f, p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = mapOf(0 to Hit(1f), 5 to Hit(0.4f))) else l })))
    }

    @Test
    fun aRollIsNeverUnderTheNumber() {
        val p = Project()
        val rolls = p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = mapOf(3 to Hit(1f, repeats = 4), 13 to Hit(1f, repeats = 8))) else l }))
        grid(tuto = true, LayoutDirection.Ltr, 2f, rolls)
        for ((step, roll) in listOf(3 to "×4", 13 to "×8")) {
            compose.onNodeWithText(roll, useUnmergedTree = true).assertExists()
            compose.onNodeWithTag("cell_no_$step", useUnmergedTree = true).assertDoesNotExist()
        }
    }

    @Test
    fun aCellATripletCoversHasNoNumberOverIt() {
        val p = Project()
        val spread = p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = mapOf(4 to Hit(1f, repeats = 3, span = 2))) else l }))
        grid(tuto = true, LayoutDirection.Ltr, 1f, spread)
        for (step in 4..5) compose.onNodeWithTag("cell_no_$step", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithTag("cell_no_6", useUnmergedTree = true).assertExists()
    }

    @Test
    fun theArabicFirstCellSaysWhereToStartAt200() {
        grid(tuto = true, LayoutDirection.Rtl, 2f)
        everyCellShowsItsNumber("1 →")
        val text = drawn("cell_no_0")
        assertTrue("the arrow is not right of « 1 »", text.getBoundingBox(0).left < text.getBoundingBox(2).left)
        assertTrue("cell 1 is not the leftmost", compose.onNodeWithTag("step_0").getBoundsInRoot().left < compose.onNodeWithTag("step_1").getBoundsInRoot().left)
        assertEquals("no row of its own", 0, compose.onAllNodesWithTag("grid_reading_dir", useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun withoutATutorialTheGridStaysBare() {
        grid(tuto = false, LayoutDirection.Ltr, 1f)
        assertEquals(0, compose.onAllNodesWithTag("cell_no_0", useUnmergedTree = true).fetchSemanticsNodes().size)
    }
}
