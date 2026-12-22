package com.pocketstudio.app.rhythm

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchWindows
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.tuto.TutoTestHooks
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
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
@com.pocketstudio.app.GardeTransverse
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

    @After
    fun noCatalogue() {
        TutoTestHooks.packs = null
    }

    @Test
    fun cellsInSightAt200() {
        val o = SeatOptions.parse(mapOf("lang" to lang, "device" to "phone360", "font" to "200", "mode" to "pro", "amenee" to "tuto:techno:3")).first
        // Lot I (I3): the packs' catalogue is pinned, with techno's packs (as on a phone online): its kit card is there from
        // the start. Left to the network, it came in real time, now and then right after the touch on « Chapitres », and
        // took the panel's head with that button: 120 s of waiting for a list that could not come.
        val s = TutoTarget.of("techno")!!.style
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        TutoTestHooks.packs = MutableStateFlow(PacksUi(IndexState.Ready(PackIndex(ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_500_000, 12) }))))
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
        // Lot TUTO-ECRANS: every language of the sweep must show whole cells (fr, ja: the two-line hint; ar: the tempo
        // strip and the Sons chips took the room).
        fun cases(): List<Array<String>> = listOf("de", "fr", "ja", "ar").map { arrayOf(it) }
    }
}
