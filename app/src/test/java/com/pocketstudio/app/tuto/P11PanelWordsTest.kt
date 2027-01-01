package com.pocketstudio.app.tuto

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-n11-3: « Dans le tuto, « Écouter mon morceau » se lit en entier, « Je le fais » a un effet clair, et « case à vider » se comprend. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
internal class P11PanelWordsTest : P65Screen() {
    private fun laid(tag: String): List<TextLayoutResult> {
        fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::all)
        return nodes(tag).flatMap(::all).flatMap { n -> mutableListOf<TextLayoutResult>().also { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) } }
    }

    private fun cut(r: TextLayoutResult) = r.didOverflowHeight || r.multiParagraph.didExceedMaxLines || (0 until r.lineCount).any { r.isLineEllipsized(it) || r.getLineRight(it) - r.getLineLeft(it) > r.size.width + 1 }

    @Test
    fun listenToMySongIsReadWhole() {
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for (f in listOf(1f, 1.15f, 1.3f, 1.6f, 2f)) for (end in listOf(true, false)) {
            val base = ui("acid_house", TutoLevel.Facile) { it.check == "notes:acid" }
            val last = base.chapters[base.chapter].steps
            val u = if (end) base.copy(atEnd = true, open = true)
            else base.copy(progress = base.progress.copy(current = last.last().id, done = last.map { it.id }.toSet()), step = last.lastIndex, bravo = true, open = true)
            show(l, f) { TutoPanel(u, canShow = true, actions = TutoActions(), reducedMotion = true, mine = true) }
            val tag = if (end) "tuto_end_play" else "tuto_play_mine"
            val words = laid(tag).filter { it.layoutInput.text.text.trim().replace("\u2060", "").replace("\uFEFF", "") == tr("Écouter mon morceau") }
            if (words.isEmpty()) wrong += "$l at $f, end $end: not found (${laid(tag).map { it.layoutInput.text.text }})"
            else if (words.any(::cut)) wrong += "$l at $f, end $end: « ${words.first().layoutInput.text.text.trim()} » is cut"
        }
        assertTrue("${wrong.size}:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun theButtonAfterShowMeSaysWhatItDoes() {
        val u = ui("acid_house", TutoLevel.Facile) { it.check.startsWith("volumes") || (it.spot.isNotEmpty() && !it.manual) }
        show { TutoPanel(u.copy(open = false, shown = u.current.id), canShow = true, actions = TutoActions(), reducedMotion = true) }
        assertEquals(listOf("Y aller"), laid("tuto_demo_do").map { it.layoutInput.text.text.trim() })
    }

    @Test
    fun theCellToEmptyIsGivenByItsNumber() {
        assertEquals(
            "Ta ligne 303 n'est pas encore celle demandée. À revoir : case à vider : n° 5. Touche une case barrée pour la vider.",
            TutoController.acidFixText(TutoChecks.AcidFix(0, 0, 0, listOf(4))),
        )
        val two = TutoController.acidFixText(TutoChecks.AcidFix(0, 0, 0, listOf(4, 8)))
        assertTrue(two, "cases à vider : n° 5, n° 9." in two)
    }

    /** S-n11-4: the warning names « Annuler » as the button that takes an edit back, in each language, never « Cancel ». */
    @Test
    fun theWarningNamesTheUndoButton() {
        val wrong = Lang.entries.filter { it != Lang.FR }.mapNotNull { l ->
            val table = I18n.table(l)
            val said = table.entries.single { it.key.startsWith("Ta ligne 303 va être remplacée") }.value
            val name = table.getValue("Annuler (défaire)")
            if ("\u201c$name\u201d" in said || "„$name“" in said || "„$name”" in said || "「$name」" in said || "« $name »" in said || "↶" in said) null else "${l.code}: « $name » is not in « $said »"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
