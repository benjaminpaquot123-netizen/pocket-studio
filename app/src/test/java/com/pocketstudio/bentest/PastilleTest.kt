package com.pocketstudio.bentest

import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.journey.ComposeRuleDriver
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * C2-D6 (v23): the pill « Partie x/y · Test n / total » for the whole run, over the studio while the robot plays
 * (and on the controls screen): it hides none of the robot's targets, takes no touch, and the robot never reads it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class PastilleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private var harness: AppHarness? = null

    private val here = object : MainThread {
        override fun <T> run(block: () -> T): T = block()
        override fun pause(ms: Long) = ComposeRuleDriver(compose).idle(ms)
    }

    @After
    fun back() {
        Robot.etatEssai(Robot.Etat())
        harness?.finish()
    }

    @Test
    fun theWordsSayThePartAndTheTestOverTheWholeRun() {
        assertEquals("Partie 2/3 · Test 35 / 70", Pastille.texte(35, 70))
        assertEquals("Partie 1/3 · Test 30 / 70", Pastille.texte(30, 70))
        assertEquals("Partie 3/3 · Test 70 / 70", Pastille.texte(70, 70))
        assertEquals("Partie 1/1 · Test 4 / 12", Pastille.texte(4, 12))
        assertNull(Pastille.texte(0, 0))
        // The checklist: numbered over all its controls, not inside the part.
        assertEquals("Partie 2/3 · Test 62 / 120", Pastille.recette(1, listOf(50, 50, 20), 12))
        assertNull(Pastille.duRobot(Robot.Etat(running = false, numero = 3, total = 9)))
        assertEquals("Partie 1/1 · Test 3 / 9", Pastille.duRobot(Robot.Etat(running = true, numero = 3, total = 9)))
        assertEquals("Partie 2/3 · Test 35 / 70", Pastille.duRobot(Robot.Etat(running = true, numero = 35, total = 70, passage = Robot.TOUT)))
        assertEquals("Partie 1/1 · Test 35 / 70", Pastille.duRobot(Robot.Etat(running = true, numero = 35, total = 70)))
    }

    /** Every visible node a robot looks for (a test tag), in window coordinates, the pill's own left out. */
    private fun targets(): List<Pair<String, Rect>> =
        compose.onAllNodes(SemanticsMatcher("tagged") { it.config.getOrNull(SemanticsProperties.TestTag) != null }, useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false)
            .map { n: SemanticsNode -> n.config[SemanticsProperties.TestTag] to n.boundsInWindow }
            .filter { (tag, r) -> !tag.startsWith("bentest_pastille") && r.width > 0f && r.height > 0f }

    @Test
    fun overTheStudioItHidesNoTargetTakesNoTouchAndIsNotRead() {
        val h = AppHarness(compose).also { harness = it }
        h.start()
        val root = compose.activity.findViewById<ViewGroup>(android.R.id.content)
        Pastille.attacher(compose.activity)
        Pastille.attacher(compose.activity)
        // A phone's status bar (32 dp at this density): the studio starts below it, the pill sits in it.
        val bar = (32 * compose.activity.resources.displayMetrics.density).toInt()
        Robot.etatEssai(Robot.Etat(running = true, passage = Robot.SCENARIOS, step = "Scénario", numero = 35, total = 70))
        compose.waitForIdle()
        // Given once the pill listens (as Android gives them again to a view that asks).
        compose.runOnUiThread {
            ViewCompat.dispatchApplyWindowInsets(root, WindowInsetsCompat.Builder().setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, bar, 0, 0)).build())
        }
        compose.waitForIdle()
        assertEquals("one pill", 1, (0 until root.childCount).count { root.getChildAt(it).tag == Pastille.VUE_TAG })
        val driver = InAppDriver(here)
        for ((tab, shot) in listOf("tab_Structure" to "structure", "tab_Sons" to "sons")) {
            // A real touch through the in-app driver, as the robot's: the pill takes none.
            driver.click(tab)
            compose.waitForIdle()
            val pills = compose.onAllNodesWithTag(Pastille.TAG, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
            assertEquals("the pill shows on $tab", 1, pills.size)
            val pill = pills.single().boundsInWindow
            assertTrue("the pill $pill is seen, in the status bar's band (0..$bar)", pill.width > 0f && pill.height > 0f && pill.top >= 0f && pill.bottom <= bar + 1f)
            val hidden = targets().filter { (_, r) -> r.overlaps(pill) }
            assertTrue("the pill $pill hides ${hidden.map { it.first }}", hidden.isEmpty())
            assertTrue("the robot never reads the pill", driver.ecran().none { "Partie 2/3" in it })
            compose.activity.window.decorView.captureRoboImage("build/outputs/roborazzi/c2/pastille_scenario_$shot.png")
        }
        // Over: gone.
        Robot.etatEssai(Robot.Etat(running = false))
        compose.waitForIdle()
        assertEquals(0, compose.onAllNodesWithTag(Pastille.TAG, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).size)
    }

    @Test
    fun theControlsScreenShowsThePill() {
        val parties = Recette.parties()
        val last = parties.lastIndex
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.foundation.layout.Column(
                    androidx.compose.ui.Modifier.fillMaxSize().background(com.pocketstudio.ui.Neon.Background).statusBarsPadding().padding(16.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                ) { RecetteEcran(last, parties, emptyMap(), { _, _ -> }, {}, {}) }
            }
        }
        compose.waitForIdle()
        val expected = Pastille.recette(last, parties.map { it.size }, 1)
        assertTrue(expected, expected.startsWith("Partie ${parties.size}/${parties.size} · Test ${parties.dropLast(1).sumOf { it.size } + 1} / "))
        val pills = compose.onAllNodesWithTag(Pastille.TAG, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
        assertEquals("the controls screen shows the pill", 1, pills.size)
        compose.activity.window.decorView.captureRoboImage("build/outputs/roborazzi/c2/pastille_controle.png")
    }
}
