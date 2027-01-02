package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-n11-3: « Dans ma langue, le bouton « Y aller » dit qu'il m'emmène à l'endroit voulu, et les cours l'appellent par ce même nom. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
internal class P11GoThereWordsTest : P65Screen() {
    private val others = Lang.entries.filter { it != Lang.FR }

    /** « Take me there » in each language. */
    private val there = mapOf(
        Lang.EN to "Take me there", Lang.DE to "Bring mich hin", Lang.ES to "Llévame",
        Lang.AR to "خذني إلى هناك", Lang.HI to "वहाँ ले चलो", Lang.ID to "Antar ke sana", Lang.IT to "Portami lì",
        Lang.JA to "案内して", Lang.KO to "데려다주세요", Lang.NL to "Neem me mee", Lang.PL to "Prowadź",
        Lang.PT_BR to "Leve-me lá", Lang.TR to "Oraya götür", Lang.ZH_CN to "带我去",
    )

    @Test
    fun theButtonSaysItTakesMeThere() {
        assertEquals("a word for each language", others.toSet(), there.keys)
        val wrong = others.mapNotNull { l ->
            val t = I18n.table(l)
            val said = t.getValue("Y aller")
            when {
                said == t.getValue("Je le fais moi-même") -> "${l.code}: « $said » is the button « Je le fais moi-même »"
                said != there[l] -> "${l.code}: « $said » does not say « ${there[l]} »"
                else -> null
            }
        }
        assertTrue("${wrong.size}:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }

    /** The courses call the button by the word written on it. */
    @Test
    fun theCoursesNameTheButtonByItsWord() {
        val wrong = ArrayList<String>()
        for (l in others) {
            val t = I18n.table(l)
            val name = t.getValue("Y aller")
            val citing = t.filterKeys { Regex("«\\s*Y aller\\s*»").containsMatchIn(it) }
            assertTrue("${l.code}: only ${citing.size} sentences name the button", citing.size >= 99)
            citing.values.filter { name !in it }.mapTo(wrong) { "${l.code}: « $name » is not in « $it »" }
        }
        assertTrue("${wrong.size}:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }

    private fun laid(tag: String): List<TextLayoutResult> {
        fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::all)
        return nodes(tag).flatMap(::all).flatMap { n -> mutableListOf<TextLayoutResult>().also { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) } }
    }

    private fun cut(r: TextLayoutResult) = r.didOverflowHeight || r.multiParagraph.didExceedMaxLines || (0 until r.lineCount).any { r.isLineEllipsized(it) || r.getLineRight(it) - r.getLineLeft(it) > r.size.width + 1 }

    /** The button and the one of the folded line after « Montre-moi », on a narrow phone, up to the largest text. */
    @Test
    fun theButtonIsReadWholeOnANarrowPhone() {
        val steps = listOf<Pair<String, (TutoStep) -> Boolean>>(
            "key" to { it.spot == TutoController.KEY_SPOT },
            "tempo" to { it.check == "tempo" },
            "grid" to { it.spot == "rhythm.pattern" && !it.manual },
        )
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for (w in listOf(320, 360)) for (f in listOf(1f, 1.3f, 1.6f, 2f)) for ((name, pick) in steps) for (folded in listOf(false, true)) {
            val u = ui("techno", TutoLevel.Facile, pick)
            show(l, f) { Box(Modifier.width(w.dp)) { TutoPanel(u.copy(open = !folded, shown = if (folded) u.current.id else null), canShow = true, actions = TutoActions(), reducedMotion = true) } }
            val tag = if (folded) "tuto_demo_do" else "tuto_do"
            val at = "${l.code}, $w dp at $f, $name, $tag"
            val words = laid(tag).filter { it.layoutInput.text.text.trim().replace("\u2060", "").replace("\uFEFF", "") == tr("Y aller") }
            if (words.isEmpty()) wrong += "$at: not found (${laid(tag).map { it.layoutInput.text.text }})"
            else if (words.any(::cut)) wrong += "$at: « ${words.first().layoutInput.text.text.trim()} » is cut"
            val right = nodes("tuto_panel").first().boundsInRoot
            nodes(tag).filter { it.boundsInRoot.width < it.size.width - 1f || it.boundsInRoot.left < right.left - 1f || it.boundsInRoot.right > right.right + 1f }.mapTo(wrong) { "$at: the button leaves the panel" }
        }
        assertTrue("${wrong.size}:\n" + wrong.take(60).joinToString("\n"), wrong.isEmpty())
    }

    /** On the folded line, the step's words beside the button keep at least the room the longest older word (German) leaves them, within 2 px. */
    @Test
    fun theStepsWordsKeepTheirRoomBesideTheButton() {
        val wrong = ArrayList<String>()
        for (w in listOf(320, 360)) for (f in listOf(1f, 1.3f, 1.6f, 2f)) {
            fun room(l: Lang): Int {
                val u = ui("techno", TutoLevel.Facile) { it.check == "tempo" }
                show(l, f) { Box(Modifier.width(w.dp)) { TutoPanel(u.copy(open = false, shown = u.current.id), canShow = true, actions = TutoActions(), reducedMotion = true) } }
                return laid("tuto_folded_text").first().size.width
            }
            val least = room(Lang.DE)
            for (l in Lang.entries) room(l).let { if (it < least - 2) wrong += "${l.code}, $w dp at $f: ${it} px for the step's words beside « ${tr("Y aller")} », $least in German" }
        }
        assertTrue("${wrong.size}:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }
}
