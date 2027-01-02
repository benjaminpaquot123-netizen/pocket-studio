package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.journey.ComposeRuleDriver
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C2, D7: the robot's report v23 left three recipes unfinished (« open_timeline introuvable » in P-G2 and
 * P-g10, « top_scene_text sans texte » in REV-73). Each recipe is walked here on the real app, through the
 * in-app driver, with the app's own tags, up to its last measure.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class RecettesV23Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val here = object : MainThread {
        override fun <T> run(block: () -> T): T = block()
        // The test clock moves only one frame per idle step: a held press must move it by its whole length,
        // as a phone's clock would, or the long-press timeout is never reached.
        override fun pause(ms: Long) {
            runCatching { compose.mainClock.advanceTimeBy(ms) }
            ComposeRuleDriver(compose).idle(minOf(ms, 200L))
        }
    }
    private val driver = InAppDriver(here)
    private var harness: AppHarness? = null

    @After
    fun back() {
        harness?.finish()
    }

    private fun recette(liste: List<Scenarios.Scenario>, prefixe: String, id: String) =
        liste.first { it.id == id }.geste!!.removePrefix(prefixe)

    /** Walks [recette]'s touches, checks and memos as jouerRecette does; the steps it went through, in order. */
    private fun walk(recette: String): List<String> {
        val j = Journey(driver)
        var memo: String? = null
        val done = ArrayList<String>()
        for (step in recette.split(';').map { it.trim() }.filter { it.isNotEmpty() }) {
            val (op, arg) = step.substringBefore('=') to step.substringAfter('=', "")
            when (op) {
                "studio" -> Unit
                "tap" -> runCatching { j.tap(arg) }.onFailure { throw AssertionError("$step: introuvable after $done", it) }
                "vu" -> runCatching { j.await(arg) }.onFailure { throw AssertionError("$step: not seen after $done", it) }
                "long" -> runCatching { j.longPress(arg) }.onFailure { throw AssertionError("$step: introuvable after $done", it) }
                "pause" -> here.pause(arg.toLong())
                "memo" -> memo = driver.texte(arg) ?: throw AssertionError("$step: sans texte")
                "change" -> assertNotEquals("$step: unchanged", memo, driver.texte(arg) ?: throw AssertionError("$step: sans texte"))
                else -> throw AssertionError("unknown step $step")
            }
            done += step
        }
        return done
    }

    @Test
    fun pG2ReachesTheTimelineFromStructureAndMeasures() {
        AppHarness(compose).also { harness = it }.start()
        val r = recette(ScenariosV15.LISTE, ScenariosV15.PREFIXE, "v15_fix_p_g2")
        assertEquals(r.split(';').last(), walk(r).last())
    }

    @Test
    fun pG10ReachesThePartSheetFromTheTimeline() {
        AppHarness(compose).also { harness = it }.start()
        val r = recette(ScenariosV15.LISTE, ScenariosV15.PREFIXE, "v15_fix_p_g10")
        assertEquals(r.split(';').last(), walk(r).last())
    }

    @Test
    fun rev73ReadsTheSceneChipsName() {
        AppHarness(compose).also { harness = it }.start()
        val r = recette(ScenariosV19.LISTE, ScenariosV19.PREFIXE, "v19_fix_rev_73")
        assertEquals(r.split(';').last(), walk(r).last())
    }
}
