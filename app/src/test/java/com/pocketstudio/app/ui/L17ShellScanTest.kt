package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L17 COQUILLE, read on the whole app (360 dp), every tab of the bottom bar in both modes:
 * - REV-40: « Toutes les cibles à toucher font au moins 48 dp » (a musical keyboard's keys excepted, WCAG « essential »);
 * - LOT-AUDIT-1-1 / REV-223: the shell's own screens (the timeline, Sons, the Acid 303) read AA. The words still under AA
 *   on a tab are drawn by other lots' files (record/, live/, mixer/): listed in docs/lots/L17.md, not judged here.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
@com.pocketstudio.app.GardeTransverse
class L17ShellScanTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private val density get() = compose.activity.resources.displayMetrics.density

    private fun open(tag: String) {
        compose.onAllNodesWithTag(tag)[0].performClick()
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
    }

    /** A key of the musical keyboard (« Do 4 … Jouer »): exempt from the 48 dp rule. */
    private fun key(f: LayoutScan.Finding) = f.what.endsWith("Jouer")

    private fun tabs() = compose.onAllNodes(SemanticsMatcher("a tab") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("tab_") == true })
        .fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }

    private fun targets(simple: Boolean) {
        h.start(simple = simple)
        val small = mutableListOf<String>()
        for (t in listOf("") + tabs()) {
            if (t.isNotEmpty()) open(t)
            small += LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.TARGET)).filterNot(::key).map { "$t: $it" }
        }
        assertTrue("targets under 48 dp: $small", small.isEmpty())
    }

    @Test fun proTargets() = targets(simple = false)

    @Test fun simpleTargets() = targets(simple = true)

    @Test
    fun theShellReadsAA() {
        h.start(simple = false)
        val low = LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CONTRAST)).map { "timeline: $it" }.toMutableList()
        for (t in listOf("tab_Sons", "sons_Acide")) {
            open(t)
            low += LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CONTRAST)).map { "$t: $it" }
        }
        assertTrue("words under AA: $low", low.isEmpty())
    }
}
