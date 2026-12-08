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
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.human.TutoAnchor
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * TUTO-4, TUTOA-19 (tour 5 seat B a#4: « « morceau » coupé par le bas à 200 % » ; tour 6 seat D a#17: « libellé invisible
 * sous le fondu et « 続きを読む » » ; tour 9 seats t9-27, t9-34). Acceptance: when the tutorial's panel is open, its buttons
 * (listen, mark, fold) and the « Mon morceau » tab are whole, nothing cut, on Structure, Sons and Rythme (simple mode).
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class T4PanelButtonsWholeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        org.robolectric.RuntimeEnvironment.setFontScale(1f)
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun settle(ms: Long = 1500) { var t = 0L; while (t < ms) { idle(50); compose.mainClock.advanceTimeBy(50); compose.waitForIdle(); t += 50 } }

    private fun root() = compose.onRoot(useUnmergedTree = true).fetchSemanticsNode()
    private fun all(from: SemanticsNode = root()): List<SemanticsNode> {
        val out = ArrayList<SemanticsNode>()
        fun walk(n: SemanticsNode) { out += n; n.children.forEach(::walk) }
        walk(from)
        return out
    }
    private fun tag(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.TestTag)
    private fun tagged(re: Regex) = all().filter { n -> tag(n)?.let(re::matches) == true }
    private fun rect(n: SemanticsNode) = Rect(n.positionInRoot, androidx.compose.ui.geometry.Size(n.size.width.toFloat(), n.size.height.toFloat()))

    /** Why [n] is not whole on screen (null: it is): clipped, out of the window, a word cut, or under « Lire la suite ». */
    private fun cut(n: SemanticsNode, covers: List<SemanticsNode>): String? {
        val r = rect(n)
        val seen = n.boundsInRoot
        val win = root().boundsInRoot
        if (n.size.height <= 0) return "not laid out"
        if (seen.height < r.height - 1f || seen.width < r.width - 1f) return "clipped: ${seen} of $r"
        if (r.top < win.top - 1f || r.bottom > win.bottom + 1f || r.left < win.left - 1f || r.right > win.right + 1f) return "out of the window: $r"
        covers.filter { it.id != n.id && all(n).none { d -> d.id == it.id } }.firstOrNull { c -> rect(c).overlaps(r) && rect(c).intersect(r).let { it.width > 2f && it.height > 2f } }
            ?.let { return "under « ${tag(it)} » at ${rect(it)}" }
        for (t in all(n)) {
            val layout = ArrayList<TextLayoutResult>()
            t.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layout)
            val l = layout.firstOrNull() ?: continue
            val words = l.layoutInput.text.text
            // didOverflowWidth is no proof: the paragraph is laid at the widest room, the box shrinks to its words.
            val wide = (0 until l.lineCount).maxOf { l.getLineRight(it) }
            if (l.didOverflowHeight || wide > l.size.width + 1f) return "« $words » overflows its box (${l.size}, line right $wide)"
            if (l.isLineEllipsized(l.lineCount - 1) || l.getLineEnd(l.lineCount - 1) < words.length) return "« $words » ends cut"
            val tr = rect(t)
            if (tr.bottom > r.bottom + 1f || tr.top < r.top - 1f) return "« $words » at $tr out of its button $r"
        }
        return null
    }

    private fun start(q: String, font: Float, lang: Lang, simple: Boolean, style: String, level: TutoLevel, chapter: Int, index: Int) {
        org.robolectric.RuntimeEnvironment.setQualifiers(q)
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        val target = TutoTarget.of(style)!!
        val chapters = TutoCourse.of(style)!!.chaptersFor(level)
        val ch = chapters[chapter - 1]
        val id = ch.steps[index].id
        val done = chapters.take(chapter - 1).flatMap { it.steps }.map { it.id }.toSet() + ch.steps.take(index).map { it.id }
        h.start(simple = simple, lang = lang, build = {
            val built = TutoAnchor.built(target.blank(), style, level, chapter)!!
            session.edit { built }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, done = done, current = id))
        })
        settle(2000)
    }

    private fun check(what: String, tab: String) {
        val tabs = compose.onAllNodesWithTag(tab, useUnmergedTree = true).fetchSemanticsNodes()
        check(tabs.isNotEmpty()) { "$what: no $tab" }
        compose.onAllNodesWithTag(tab, useUnmergedTree = true)[0].performClick()
        settle(2000)
        val covers = tagged(Regex("tuto_text_more|tuto_folded_more|tuto_folded_text"))
        val buttons = tagged(Regex("tuto_listen|tuto_mark|tuto_fold|tuto_fold_down"))
        val bad = ArrayList<String>()
        if (buttons.isEmpty()) bad += "no panel button"
        buttons.forEach { b -> cut(b, covers)?.let { bad += "${tag(b)}: $it" } }
        val songTabs = tagged(Regex("tab_simple_Morceau|tab_Structure"))
        if (songTabs.isEmpty()) bad += "no song tab"
        songTabs.forEach { t -> cut(t, emptyList())?.let { bad += "${tag(t)}: $it" } }
        if (bad.isNotEmpty()) throw AssertionError("$what on $tab: " + bad.joinToString(" ; "))
    }


    private val phone = "w360dp-h780dp-port-hdpi"
    private val big = "w392dp-h852dp-port-hdpi"

    @Test
    fun simpleRhythmFrenchAt200() { start(phone, 2f, Lang.FR, true, "techno", TutoLevel.Facile, 1, 0); check("techno ch.1 (fr, 200 %)", "tab_simple_Rythme") }

    @Test
    fun simpleRhythmJapaneseAt130() { start(big, 1.3f, Lang.JA, true, "techno", TutoLevel.Facile, 2, 0); check("techno ch.2 (ja, 130 %)", "tab_simple_Rythme") }

    @Test
    fun simpleRhythmGermanAt200() { start(big, 2f, Lang.DE, true, "acidcore", TutoLevel.Facile, 1, 0); check("acidcore ch.1 (de, 200 %)", "tab_simple_Rythme") }

    @Test
    fun structureIndonesianAt130() { start(phone, 1.3f, Lang.ID, false, "techno", TutoLevel.Pro, 1, 0); check("techno ch.1 (id, 130 %)", "tab_Structure") }

    @Test
    fun structureFrenchAt200() { start(big, 2f, Lang.FR, false, "techno", TutoLevel.Pro, 2, 0); check("techno ch.2 (fr, 200 %)", "tab_Structure") }

    @Test
    fun soundsJapaneseAt130() { start(phone, 1.3f, Lang.JA, false, "techno", TutoLevel.Pro, 1, 0); check("techno ch.1 (ja, 130 %)", "tab_Sons") }

    @Test
    fun soundsGermanAt200() { start(big, 2f, Lang.DE, false, "techno", TutoLevel.Pro, 2, 0); check("techno ch.2 (de, 200 %)", "tab_Sons") }
}
