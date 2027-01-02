package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * TUTO-9-V37, T16-07 (dubstep, ch. 14, « automatise la Coupure du filtre de la piste Accords sur la Montée »): the
 * curve's drawing zone was hidden under the tuto's panel. Acceptance: « Je vois et je dessine la courbe demandée (la
 * zone n'est pas sous le panneau du tuto) ». (« "Je le fais" la dessine »: F033 keeps « Je le fais » a navigation.)
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = HumanTester.PHONE)
class T16DubstepCurveAbovePanelTest {
    @get:Rule
    val pristine = BenchPristineRule()
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        h.finish()
        TutoTestHooks.kitOffer = true
        TutoHints.reset()
        androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory::class.java.getDeclaredField("_instance").apply { isAccessible = true }.set(null, null)
    }

    private fun pass(ms: Long) {
        var left = ms
        while (left > 0) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            runCatching { compose.mainClock.advanceTimeBy(50) }
            Thread.sleep(5)
            left -= 50
        }
        runCatching { compose.waitForIdle() }
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { n.performScrollTo() }
        n.performClick()
        pass(1200)
    }

    private fun before(style: String, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }) {
            if (s.id == id) return p
            if (s.listening) continue
            var tries = 0
            while (!TutoChecks.done(s, p, target, null) && tries++ < 8) {
                val need = TutoChecks.need(s, p, target, null)
                val q = need?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: TutoChecks.show(s, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        error("no step $id")
    }

    /** Where the curve's drawing zone is against the panel's top (null: fine). */
    private fun underThePanel(what: String): String? {
        val curves = compose.onAllNodes(SemanticsMatcher("a curve") { it.config.getOrNull(SemanticsProperties.TestTag)?.let { t -> t.startsWith("lane_") || t.startsWith("song_lane_") } == true }, useUnmergedTree = true).fetchSemanticsNodes()
        if (curves.isEmpty()) return "$what: no curve on the screen"
        val panel = compose.onAllNodesWithTag("tuto_panel", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.boundsInRoot ?: return "$what: no tuto panel"
        val c = curves.first().boundsInRoot
        return if (c.bottom > panel.top + 1f || c.top < 0f) "$what: the curve at $c, the panel's top at ${panel.top}" else null
    }

    private fun walk(lang: com.pocketstudio.model.i18n.Lang = com.pocketstudio.model.i18n.Lang.EN) {
        val style = "dubstep"
        val all = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
        val step = all.first { it.id == "riser" }
        val p = before(style, step.id)
        TutoTestHooks.kitOffer = false
        h.start(simple = false, lang = lang, build = {
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Pro, current = step.id, done = all.takeWhile { it.id != step.id }.map { it.id }.toSet()))
        })
        pass(1500)
        if (shown("tuto_need")) tap("tuto_need")
        val pad = TutoChecks.trackFor(p, "pad")!!
        val bad = ArrayList<String>()
        // The step's own way to the curves: its main button (« Je le fais », or the part it needs first, folding the panel).
        if (shown("tuto_do")) tap("tuto_do")
        if (!shown("pick_track_$pad")) tap("automation_add")
        tap("pick_track_$pad")
        tap("pick_filter_$pad")
        underThePanel("the « Coupure » curve made")?.let { bad += it }
        tap("auto_mode_0_${com.pocketstudio.model.AutomationLane.SONG}")
        underThePanel("« Morceau » touched")?.let { bad += it }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun theDubstepCurveIsAboveThePanelOnAPhone() = walk()

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port-xhdpi")
    fun theDubstepCurveIsAboveThePanelOnATablet() = walk()

    @Test
    @Config(fontScale = 1.3f)
    fun theDubstepCurveIsAboveThePanelOnAPhoneInFrenchAt130() = walk(com.pocketstudio.model.i18n.Lang.FR)
}
