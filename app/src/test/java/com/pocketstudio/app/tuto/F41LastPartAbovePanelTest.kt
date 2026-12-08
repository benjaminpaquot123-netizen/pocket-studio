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
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * Lot F41, SEA-34 (seat t9-18 a #36-#37, detroit Pro, chapter 9 « song_phrases », pt-BR, foldable): « Quand je veux
 * allonger la dernière partie (Fin), son bouton est visible et répond sans faire défiler. »
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class F41LastPartAbovePanelTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoTestHooks.kitOffer = true
        h.finish()
        TutoHints.reset()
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
    private fun tag(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.TestTag)

    private fun start(q: String, lang: Lang, style: String, level: TutoLevel, chapter: Int, stepId: String) {
        org.robolectric.RuntimeEnvironment.setQualifiers(q)
        val target = TutoTarget.of(style)!!
        val chapters = TutoCourse.of(style)!!.chaptersFor(level)
        val ch = chapters[chapter - 1]
        val index = ch.steps.indexOfFirst { it.id == stepId }
        assertTrue("step $stepId in chapter $chapter", index >= 0)
        val done = chapters.take(chapter - 1).flatMap { it.steps }.map { it.id }.toSet() + ch.steps.take(index).map { it.id }
        TutoTestHooks.kitOffer = false
        h.start(simple = false, lang = lang, build = {
            val built = TutoAnchor.built(target.blank(), style, level, chapter)!!
            // The parts the chapter's first step added, in the order its lengths step names them.
            val names = ch.steps[index].song.orEmpty().split(",").map { it.substringBefore(":").trim() }
            val scenes = names.map { n -> built.allScenes.indexOfFirst { it?.label == n } }
            assertTrue("parts $names in ${built.allScenes.map { it?.label }}", scenes.none { it < 0 })
            session.edit { built.copy(song = scenes.map { com.pocketstudio.model.SongPart(it, 1) }).sanitized() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, done = done, current = ch.steps[index].id))
        })
        settle(2000)
    }

    private fun go() {
        for (t in listOf("tuto_need", "tuto_do")) if (has(t)) { compose.onNodeWithTag(t).performClick(); settle(3000) }
    }

    @Test
    fun theLastPartsButtonsAreAboveThePanelAtTheLengthsStep() {
        start("w690dp-h829dp-port-hdpi", Lang.PT_BR, "detroit", TutoLevel.Pro, 9, "song_phrases")
        go()
        val top = panelTop()
        val menus = all().filter { tag(it)?.matches(Regex("part_menu_\\d+")) == true }
        assertTrue("no part on screen: ${all().mapNotNull { tag(it) }.take(80)}", menus.isNotEmpty())
        val last = menus.maxBy { tag(it)!!.removePrefix("part_menu_").toInt() }
        val b = last.boundsInRoot
        assertTrue(
            "the last part's buttons (${tag(last)}) are cut or under the panel at $top: $b (whole ${last.size}); " +
                "parts ${menus.map { tag(it) + " " + it.boundsInRoot }}",
            b.height >= last.size.height - 1f && b.bottom <= top + 1f,
        )
    }
}
