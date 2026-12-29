package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot C18T-N11, on the whole app: V1-129 at 200 %, the kick step's words and its two rows of cells. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class C18tN11GrandTexteTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        org.robolectric.RuntimeEnvironment.setFontScale(1f)
        TutoTestHooks.kitOffer = true
        TutoHints.reset()
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
    private fun has(tag: String) = nodes(tag).isNotEmpty()
    private fun settle() = repeat(20) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
    private fun click(tag: String) { compose.onAllNodesWithTag(tag).onFirst().performClick(); settle() }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    /** The techno course on step [current], its cells brought into sight by its own buttons, the panel unfolded. */
    private fun open(current: String, font: Float, lang: Lang, level: TutoLevel) {
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        TutoTestHooks.kitOffer = false
        val target = TutoTarget.of("techno")!!
        val done = TutoCourse.of("techno")!!.chaptersFor(level).flatMap { it.steps }.takeWhile { it.id != current }.map { it.id }.toSet()
        h.start(simple = level == TutoLevel.Facile, lang = lang, build = {
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("techno", level, done = done, current = current))
        })
        await("the panel") { has("tuto_panel") }
        if (has("tuto_need")) click("tuto_need")
        if (has("tuto_do")) click("tuto_do")
        await("the dotted cells") { has("tuto_hint") }
        settle()
        if (!has("tuto_text")) { click("tuto_fold") }
        settle()
    }

    private fun whole(n: SemanticsNode) = Rect(n.positionInRoot.x, n.positionInRoot.y, n.positionInRoot.x + n.size.width, n.positionInRoot.y + n.size.height)

    /** What of [n]'s words is not in sight: cut by « … », or out of what shows. */
    private fun cut(n: SemanticsNode): String? {
        val t = mutableListOf<TextLayoutResult>().also { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }.firstOrNull()
        val said = n.config.getOrNull(SemanticsProperties.Text)?.joinToString().orEmpty()
        val seen = n.boundsInRoot
        return when {
            t != null && (t.hasVisualOverflow || t.isLineEllipsized(t.lineCount - 1)) -> "« $said » ends in « … »"
            seen.height < n.size.height - 1f -> "« $said » shows ${seen.height} of ${n.size.height} px"
            else -> null
        }
    }

    /**
     * V1-129 « La consigne du kick se lit en entier et les deux rangées de cases restent visibles », at 200 %: the two rows
     * can be touched, and « Lire la suite » gives the words left (T14-TUTO-4: there the cells keep the room).
     */
    @Test
    fun a200PourCentLesCasesRestentEtLaSuiteSeLit() {
        open("kick_do", 2f, Lang.FR, TutoLevel.Facile)
        fun words() = nodes("tuto_text").ifEmpty { nodes("tuto_folded_text") }.first().let { n -> (listOf(n) + n.children).filter { it.config.getOrNull(SemanticsProperties.Text) != null } }
        val top = nodes("tuto_panel").first().boundsInRoot.top
        val cells = nodes("tuto_hint").map(::whole)
        assertEquals("two rows of dotted cells", 2, cells.groupBy { it.top.toInt() }.size)
        // The panel's own room is TutoPanel's: it lies over the foot of the second row (13 of 37 px measured), never over more.
        val rows = cells.groupBy { it.top.toInt() }.toSortedMap().values.toList()
        assertEquals("the first row is whole, panel at $top", emptyList<Rect>(), rows[0].filter { it.bottom > top + 1f })
        assertEquals("the second row shows its half at least, panel at $top", emptyList<Rect>(), rows[1].filter { top - it.top < it.height / 2 })
        if (words().mapNotNull(::cut).isEmpty()) return
        assertTrue("the words left have their way", has("tuto_text_more"))
        // The words scroll: what shows, touch after touch, from their first line to their last, no line jumped.
        var read = 0f
        var touches = 0
        while (true) {
            val n = words().first { !it.config.getOrNull(SemanticsProperties.Text).isNullOrEmpty() }
            val from = n.boundsInRoot.top - n.positionInRoot.y
            assertTrue("no line jumped: shown from $from, read to $read", from <= read + 1f)
            read = maxOf(read, n.boundsInRoot.bottom - n.positionInRoot.y)
            if (!has("tuto_text_more") || touches++ > 8) { assertEquals("read to the end", n.size.height.toFloat(), read, 1f); break }
            click("tuto_text_more")
            settle()
        }
    }
}
