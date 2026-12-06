package com.pocketstudio.app.tuto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * L28-TUTO-2, TUTOA-33: on every step of the techno course, on or done, in French and in Chinese (where « Suivant » and
 * « Étape suivante » are the same « 下一步 »), the panel holds one way on only, and « Précédent » is written in words,
 * not an arrow alone (it was an icon with no word beside « Écouter ton résultat » on a step done).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp")
class L28Tuto2OneWayOnTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun reset() {
        I18n.lang = Lang.FR
    }

    private val forward = listOf("tuto_next", "tuto_next_big", "tuto_next_folded", "tuto_chapter_next_folded")

    @Test
    fun oneWayOnAndPreviousInWords() {
        data class Place(val lang: Lang, val level: TutoLevel, val chapter: Int, val step: Int, val done: Boolean)
        val style = "techno"
        val langs = listOf(Lang.FR, Lang.entries.first { it.code == "zh-CN" })
        val all = langs.flatMap { l -> listOf(TutoLevel.Facile, TutoLevel.Pro).flatMap { lv ->
            TutoCourse.of(style)!!.chaptersFor(lv).flatMapIndexed { c, ch -> ch.steps.indices.flatMap { s -> listOf(false, true).map { Place(l, lv, c, s, it) } } }
        } }
        var at by mutableStateOf(all.first())
        compose.setContent {
            key(at) {
                val chapters = TutoCourse.of(style)!!.chaptersFor(at.level)
                val steps = chapters.flatMap { it.steps }
                val here = chapters[at.chapter].steps[at.step]
                val before = steps.takeWhile { it.id != here.id }.map { it.id }.toSet()
                val done = if (at.done) before + here.id else before
                val ui = TutoUi(TutoProgress(style, at.level, done = done, current = here.id), chapters, at.chapter, at.step, bravo = at.done)
                PocketStudioTheme { TutoPanel(ui, canShow = true, actions = TutoActions(), reducedMotion = true, map = tutoMap(style), mine = true) }
            }
        }
        val bad = ArrayList<String>()
        var seen = 0
        for (p in all) {
            I18n.lang = p.lang
            at = p
            compose.waitForIdle()
            val where = "${p.lang.code}/${p.level}/${TutoCourse.of(style)!!.chaptersFor(p.level)[p.chapter].steps[p.step].id}/${if (p.done) "done" else "on"}"
            val ways = forward.sumOf { compose.onAllNodes(hasTestTag(it)).fetchSemanticsNodes().size }
            if (ways > 1) bad += "$where: $ways ways on"
            val prev = compose.onAllNodes(hasTestTag("tuto_prev")).fetchSemanticsNodes().firstOrNull() ?: continue
            seen++
            val words = prev.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text }
            if (tr("Précédent") !in words) bad += "$where: « Précédent » not written (« $words »)"
        }
        assertTrue("only $seen steps with « Précédent »", seen >= 40)
        assertTrue(bad.take(20).joinToString("\n") + "\n(${bad.size})", bad.isEmpty())
    }
}
