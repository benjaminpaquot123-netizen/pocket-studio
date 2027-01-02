package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.human.TutoAnchor
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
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
import java.time.Duration

/**
 * Lot TUTO-7, CMA-52 (tour 6, German: « Automatisieren » and « Klub · −8 LUFS » cut by the tuto's panel on the Mix).
 * Acceptance: pendant le tuto, « Automatiser » et les puces de volume cible (Club) restent au-dessus du panneau et
 * répondent. At the loudness step, after the step's button: the « Volume visé » chips and, when in sight, « Automatiser »
 * are never half under the panel; the Club chip answers the touch and the step is ticked.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class Tuto7Cma52MixAbovePanelTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        org.robolectric.RuntimeEnvironment.setFontScale(1f)
        TutoTestHooks.kitOffer = true
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun settle(ms: Long = 1500) { var t = 0L; while (t < ms) { idle(50); compose.mainClock.advanceTimeBy(50); compose.waitForIdle(); t += 50 } }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun panelTop() = compose.onNodeWithTag("tuto_panel").fetchSemanticsNode().boundsInRoot.top
    private fun all(): List<SemanticsNode> {
        val out = ArrayList<SemanticsNode>()
        fun walk(n: SemanticsNode) { out += n; n.children.forEach(::walk) }
        walk(compose.onRoot(useUnmergedTree = true).fetchSemanticsNode())
        return out
    }
    private fun tagged(re: Regex) = all().filter { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.let(re::matches) == true }

    private fun loudnessStep(q: String, font: Float, lang: Lang, style: String) {
        org.robolectric.RuntimeEnvironment.setQualifiers(q)
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        val target = TutoTarget.of(style)!!
        val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro)
        val chapter = chapters.indexOfFirst { c -> c.steps.any { it.check?.startsWith("loudness:") == true } } + 1
        val ch = chapters[chapter - 1]
        val index = ch.steps.indexOfFirst { it.check?.startsWith("loudness:") == true }
        val done = chapters.take(chapter - 1).flatMap { it.steps }.map { it.id }.toSet() + ch.steps.take(index).map { it.id }
        TutoTestHooks.kitOffer = false
        h.start(simple = false, lang = lang, build = {
            val built = TutoAnchor.built(target.blank(), style, TutoLevel.Pro, chapter)!!
            session.edit { built }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Pro, done = done, current = ch.steps[index].id))
        })
        settle(2000)
        for (t in listOf("tuto_need", "tuto_do")) if (has(t)) { compose.onNodeWithTag(t).performClick(); settle(3000) }
    }

    private fun check(what: String) {
        val top = panelTop()
        val cut = tagged(Regex("loudness_target_\\w+|pro_target_free|automation_entry_open"))
            .filter { it.boundsInRoot.height > 0f && it.boundsInRoot.top < top - 1f && it.boundsInRoot.bottom > top + 1f }
        assertTrue("$what: cut by the panel at $top: ${cut.map { it.config.getOrNull(SemanticsProperties.TestTag) to it.boundsInRoot }}", cut.isEmpty())
        val club = tagged(Regex("loudness_target_CLUB")).firstOrNull()
        assertTrue("$what: « Club » not above the panel at $top (${club?.boundsInRoot})", club != null && club.boundsInRoot.bottom <= top + 1f && club.boundsInRoot.height >= club.size.height - 1f)
        compose.onNodeWithTag("loudness_target_CLUB").performClick()
        settle(2000)
        assertTrue("$what: « Club » touched, the step is not ticked", has("tuto_bravo") || has("tuto_step_done") || has("tuto_ticked_toast") || has("tuto_chapter_done"))
    }

    @Test
    fun germanPhoneAt130() { loudnessStep("w392dp-h852dp-port-hdpi", 1.3f, Lang.DE, "house"); check("house (de, phone, 130 %)") }

    @Test
    fun germanSmallPhoneAt200() { loudnessStep("w360dp-h780dp-port-hdpi", 2f, Lang.DE, "techno"); check("techno (de, 360 dp, 200 %)") }
}
