package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Lot REP-DEMO, C18-rythme-313: « Pendant « Montre-moi », je glisse le doigt sur les cases, je touche « Remplir » ou
 * « Vider · Mesure n » : la démonstration s'arrête, mes coups restent, et « Annuler » rend mon projet d'avant mon geste,
 * jamais la démonstration. » The real screens on the real view model.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RepDemoTraitTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        TutoHints.active = false
        TutoHints.step = null
        TutoHints.cells = null
        TutoHints.demo = false
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun drums(steps: Int, cells: Map<Int, Hit>) =
        DrumPattern(steps = steps, lanes = List(DrumPattern().lanes.size) { if (it == 0) DrumLane(hits = cells) else DrumLane() })

    private fun hits(vararg cells: Int) = cells.associateWith { Hit() }

    /** My project holds [mine] on the first pad, and « Montre-moi » shows [shown] there. */
    private fun demo(mine: Map<Int, Hit>, shown: Map<Int, Hit>, steps: Int = 16): Pair<RhythmViewModel, Project> {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        vm.session.edit { it.copy(drums = drums(steps, mine)) }
        vm.selectPad(0)
        val before = vm.project.value
        vm.tutoDemo(before.copy(drums = drums(steps, shown), tempoBpm = 77.0))
        assertEquals("setup: the demonstration is shown", shown.keys, vm.project.value.drums.lanes[0].hits.keys)
        return vm to before
    }

    private fun pad(vm: RhythmViewModel) {
        val actions = RhythmActions(selectPad = vm::selectPad, paintStep = vm::paintStep, paintEnd = vm::paintEnd, fill = vm::fillPad, toggleStep = vm::toggleStep)
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                RhythmScreen(project = p, transport = TransportUi(selectedPad = 0), live = { LiveUi() }, canUndo = true, canRedo = false, actions = actions)
            }
        }
    }

    private fun allPads(vm: RhythmViewModel) {
        val actions = RhythmActions(selectPad = vm::selectPad, paintStep = vm::paintStep, paintEnd = vm::paintEnd)
        compose.setContent {
            PocketStudioTheme {
                val p by vm.project.collectAsState()
                Box(Modifier.fillMaxSize().testTag("root")) { AllPadsGrid(p, 0, -1, actions) }
            }
        }
    }

    /** A finger drawn from cell [from] to cell [to] of a row of [cols], the picture following it. */
    private fun stroke(tag: String, from: Int, to: Int, cols: Int, rows: Int) {
        fun TouchInjectionScope.at(col: Float) = Offset(width / cols.toFloat() * (col + 0.5f), height / (rows * 2f))
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { node.performScrollTo() }
        node.performTouchInput { down(at(from.toFloat())) }
        for (i in 1..12) node.performTouchInput { moveTo(at(from + (to - from) * i / 12f)) }
        node.performTouchInput { up() }
        compose.waitForIdle()
    }

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** My cells are [cells], the demonstration is over for good, and « Annuler » gives [before] back. */
    private fun RhythmViewModel.holds(cells: Set<Int>, before: Project) {
        assertEquals("the demonstration is over", before.tempoBpm, project.value.tempoBpm, 0.0)
        assertEquals("my cells", cells, project.value.drums.lanes[0].hits.keys)
        val mine = project.value
        tutoDemo(before.copy(tempoBpm = 78.0))
        tutoDemo(null)
        assertEquals("my cells stay once the demonstration is put away", mine, project.value)
        undo()
        assertEquals("« Annuler » gives my project back", before, project.value)
    }

    // --- the pad's own grid

    @Test
    fun aStrokeFromAnEmptyCellPaints() {
        val (vm, before) = demo(mine = hits(8), shown = hits(0, 1, 2, 3))
        pad(vm)
        stroke("step_cells", 0, 2, cols = 8, rows = 2)
        vm.holds(setOf(0, 1, 2, 8), before)
    }

    @Test
    fun aStrokeFromAFullCellErases() {
        val (vm, before) = demo(mine = hits(0, 1, 2, 8), shown = hits(5))
        pad(vm)
        stroke("step_cells", 0, 2, cols = 8, rows = 2)
        vm.holds(setOf(8), before)
    }

    // --- the finger keeps its page, and its grid

    /** The step's cells are on bar 1, all shown by the demonstration; the finger draws on bar 2. */
    private fun demoOfTheFirstBar(): Pair<RhythmViewModel, Project> {
        val shown = demo(mine = hits(24), shown = hits(1, 5), steps = 32)
        TutoHints.active = true
        TutoHints.step = "rep_demo"
        TutoHints.cells = 0 to setOf(1, 5)
        TutoHints.demo = true
        return shown
    }

    @Test
    fun aStrokeOnTheSecondBarKeepsItsPage() {
        val (vm, before) = demoOfTheFirstBar()
        pad(vm)
        tap("drum_page_1")
        stroke("step_cells", 0, 2, cols = 8, rows = 2)
        vm.holds(setOf(16, 17, 18, 24), before)
    }

    @Test
    fun aStrokeOnARowOfTheSecondBarKeepsItsPage() {
        val (vm, before) = demoOfTheFirstBar()
        pad(vm)
        tap("all_pads")
        tap("drum_page_1")
        stroke("all_pads_cells_0", 0, 3, cols = 16, rows = 1)
        vm.holds(setOf(16, 17, 18, 19, 24), before)
    }

    @Test
    fun aCellTouchedOnTheSecondBarKeepsItsPage() {
        val (vm, before) = demoOfTheFirstBar()
        pad(vm)
        tap("drum_page_1")
        fun touch(cell: Int) {
            compose.onNodeWithTag("step_cells", useUnmergedTree = true).performTouchInput { click(Offset(width / 8f * (cell + 0.5f), height / 4f)) }
            compose.waitForIdle()
        }
        touch(0)
        touch(1)
        assertEquals("both cells on the page I was on", setOf(16, 17, 24), vm.project.value.drums.lanes[0].hits.keys)
        assertEquals("the demonstration is over", before.tempoBpm, vm.project.value.tempoBpm, 0.0)
    }

    /** « Montre-moi » waits a moment before its first picture: the finger is already drawing when it comes. */
    private fun firstPictureUnderTheFinger(then: (RhythmViewModel) -> Unit, cells: Set<Int>) {
        val (vm, before) = demo(mine = hits(8), shown = hits(5))
        vm.tutoDemo(null)
        vm.paintStep(0, true)
        vm.paintStep(1, true)
        vm.tutoDemo(before.copy(drums = drums(16, hits(5)), tempoBpm = 77.0))
        then(vm)
        vm.paintEnd()
        vm.holds(cells, before)
    }

    @Test
    fun aStrokeGoesOnOverTheFirstPicture() = firstPictureUnderTheFinger({ it.paintStep(2, true) }, setOf(0, 1, 2, 8))

    @Test
    fun aStrokeEndsOverTheFirstPicture() = firstPictureUnderTheFinger({}, setOf(0, 1, 8))

    /** The bar shown is empty in the demonstration, mine is not: « Vider » is there to be touched. */
    @Test
    fun aClearIsOfferedOverAnEmptyDemonstrationBar() {
        val (vm, before) = demoOfTheFirstBar()
        pad(vm)
        tap("drum_page_1")
        tap("clear_bar")
        vm.holds(emptySet(), before)
    }

    /** The demonstration loops on two bars, my project on one: the grid's length changes under the finger. */
    @Test
    fun aStrokeOverALongerDemonstrationIsWhole() {
        val (vm, _) = demo(mine = hits(8), shown = hits(0, 1, 2, 3))
        val before = vm.project.value.let { vm.tutoDemo(null); vm.project.value }
        vm.tutoDemo(before.copy(drums = drums(32, hits(5, 20)), tempoBpm = 77.0))
        pad(vm)
        stroke("step_cells", 0, 2, cols = 8, rows = 2)
        vm.holds(setOf(0, 1, 2, 8), before)
    }

    // --- « Remplir », « Vider · Mesure n »

    @Test
    fun aFillPlacesTheDottedCells() {
        val (vm, before) = demo(mine = hits(1), shown = hits(0, 4, 8, 12))
        TutoHints.active = true
        TutoHints.cells = 0 to setOf(0, 4, 8, 12)
        pad(vm)
        tap("fill_1")
        vm.holds(setOf(0, 1, 4, 8, 12), before)
    }

    @Test
    fun aClearEmptiesTheBar() {
        val (vm, before) = demo(mine = hits(0, 4, 16, 20), shown = hits(1, 16), steps = 32)
        pad(vm)
        assertNotEquals("setup: two bars", 0, compose.onAllNodesWithTag("clear_bar").fetchSemanticsNodes().size)
        tap("clear_bar")
        vm.holds(setOf(16, 20), before)
    }

    /** A triplet begun in the bar before runs over the first cells of the bar emptied: it is not in it, so it stays. */
    @Test
    fun aClearLeavesTheTripletOfTheBarBefore() {
        val triplet = mapOf(14 to Hit(repeats = 3, span = 4))
        val (vm, before) = demo(mine = triplet + hits(20), shown = hits(18), steps = 32)
        pad(vm)
        tap("drum_page_1")
        tap("clear_bar")
        vm.holds(setOf(14), before)
    }

    // --- « Tous les pads », a row per pad

    @Test
    fun aStrokeOnARowFromAnEmptyCellPaints() {
        val (vm, before) = demo(mine = hits(8), shown = hits(0, 1, 2, 3))
        allPads(vm)
        stroke("all_pads_cells_0", 0, 2, cols = 16, rows = 1)
        vm.holds(setOf(0, 1, 2, 8), before)
    }

    @Test
    fun aStrokeOnARowFromAFullCellErases() {
        val (vm, before) = demo(mine = hits(0, 1, 2, 8), shown = hits(5))
        allPads(vm)
        stroke("all_pads_cells_0", 0, 2, cols = 16, rows = 1)
        vm.holds(setOf(8), before)
    }

    // --- without a demonstration, the finger does what the screen says

    @Test
    fun control_aStrokeWithoutADemonstration() {
        val (vm, before) = demo(mine = hits(0, 1, 2, 8), shown = hits(5))
        vm.tutoDemo(null)
        assertEquals("setup: my project", before, vm.project.value)
        pad(vm)
        stroke("step_cells", 0, 2, cols = 8, rows = 2)
        vm.holds(setOf(8), before)
    }
}
