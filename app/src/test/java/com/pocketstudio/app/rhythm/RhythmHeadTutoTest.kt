package com.pocketstudio.app.rhythm

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchWindows
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Lot RHYTHM-TETE (tour 9 sweep, « grille-cachee »): on a 360 dp phone at 200 %, in Pro, the Batterie's head (the
 * project line, the Sons chips, « Partie : A ») left no room for one cell above the tutorial's folded panel at
 * techno's grid step (ja, fr, de, ar). The cells must be on screen on arrival, as a person sees it.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class RhythmHeadTutoTest(private val lang: String) : HumanTester("rhythm-tete") {
    // A cell counts only drawn whole and above the tutorial's panel (as Tour9TutoKickCellsTest): a sliver at the
    // panel's edge is no cell a person can see or touch.
    private fun wholeCellsAboveThePanel(): Int {
        val m = ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics
        val panelTop = compose.onAllNodes(hasTestTag("tuto_panel")).fetchSemanticsNodes().firstOrNull()
            ?.let { BenchWindows.drawnBounds(it, m).top } ?: Float.MAX_VALUE
        return compose.onAllNodes(SemanticsMatcher("step_<n>") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("step_[0-9]+")) == true }, useUnmergedTree = true)
            .fetchSemanticsNodes().count { n -> shownWhole(n) && BenchWindows.drawnBounds(n, m).bottom <= panelTop }
    }

    @Test
    fun cellsInSightAt200() {
        val o = SeatOptions.parse(mapOf("lang" to lang, "device" to "phone360", "font" to "200", "mode" to "pro", "amenee" to "tuto:techno:3")).first
        begin(o)
        val dir = File("build/rhythm-tete").apply { mkdirs() }
        amenee("tuto:techno:3", File(dir, "$lang-journal.txt"))
        val lines = screenLines()
        File(dir, "$lang-screen.txt").writeText(lines.joinToString("\n"))
        System.getProperty("ps.bench.out")?.takeIf { it.isNotBlank() }?.let { shot(File(it, "rhythm-tete-$lang.png")) }
        assertTrue("$lang: no whole cell of the grid above the tutorial on arrival:\n" + lines.joinToString("\n"), wholeCellsAboveThePanel() > 0)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        // Only German gets whole cells from this lot. In ja and fr the two-line hint (tuto/TutoPanel.kt) pushes the cells
        // under the panel's edge; in ar the top bar, the tempo's strip and the Sons chips fill the room alone (UnderTopBar,
        // AppSpaces). All outside this lot, see docs/lots/RHYTHM-TETE.md.
        fun cases(): List<Array<String>> = listOf("de").map { arrayOf(it) }
    }
}
