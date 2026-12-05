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
 * Tour 9, series 3, N1 (ch. 13, « automatise la Coupure sur le Drop », seats d and e): the curve made from the step's
 * button, the lead's « Coupure » picked, its kind touched (« Par partie »), the drawing zone stayed under the tuto's panel;
 * the seats swiped and found nothing. Acceptance: « La courbe que je dois dessiner est au-dessus du panneau du tuto. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = HumanTester.PHONE)
class T9S3CurveAbovePanelTest {
    @get:Rule
    val pristine = BenchPristineRule()
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        h.finish()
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
        val curves = compose.onAllNodes(SemanticsMatcher("a curve") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("lane_") == true }, useUnmergedTree = true).fetchSemanticsNodes()
        if (curves.isEmpty()) return "$what: no curve on the screen"
        val panel = compose.onAllNodesWithTag("tuto_panel", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.boundsInRoot ?: return "$what: no tuto panel"
        val c = curves.first().boundsInRoot
        return if (c.bottom > panel.top + 1f || c.top < 0f) "$what: the curve at $c, the panel's top at ${panel.top}" else null
    }

    private fun walk(lang: com.pocketstudio.model.i18n.Lang = com.pocketstudio.model.i18n.Lang.FR) {
        val style = "techno"
        val all = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
        val step = all.first { it.check == "automation:" + TutoChecks.LOOP_SHAPE }
        val p = before(style, step.id)
        h.start(simple = false, lang = lang, build = {
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Pro, current = step.id, done = all.takeWhile { it.id != step.id }.map { it.id }.toSet()))
        })
        pass(1500)
        val lead = TutoChecks.trackFor(p, "lead") ?: 6
        val bad = ArrayList<String>()
        tap("tuto_do")
        if (!shown("pick_track_$lead")) tap("automation_add")
        tap("pick_track_$lead")
        tap("pick_filter_$lead")
        underThePanel("the « Coupure » curve made")?.let { bad += it }
        tap("auto_mode_0_${com.pocketstudio.model.AutomationLane.PER_SCENE}")
        underThePanel("« Par partie » touched")?.let { bad += it }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun theCurveIsAboveThePanelOnAPhone() = walk()

    /** Seat d: a phone in Japanese. */
    @Test
    fun theCurveIsAboveThePanelOnAPhoneInJapanese() {
        walk(com.pocketstudio.model.i18n.Lang.JA)
    }

    @Test
    @Config(fontScale = 2.0f)
    fun theCurveIsAboveThePanelOnAPhoneAt200() = walk()

    @Test
    @Config(qualifiers = "w600dp-h1006dp-port-hdpi", fontScale = 1.3f)
    fun theCurveIsAboveThePanelOnATabletInGermanAt130() {
        walk(com.pocketstudio.model.i18n.Lang.DE)
    }
}
