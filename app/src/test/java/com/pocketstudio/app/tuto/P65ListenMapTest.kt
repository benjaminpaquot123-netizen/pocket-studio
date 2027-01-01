package com.pocketstudio.app.tuto

import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-parties-2: « Pendant une étape d'écoute, le bloc de la partie s'allume sur la carte du morceau. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h1600dp")
internal class P65ListenMapTest : P65Screen() {
    private val named = Regex("^Écoute (?:l'|la |le )([^:(]+?) ?[:(].*")

    @Test
    fun theBlockOfThePartHeardIsLit() {
        var read = 0
        val wrong = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) for (c in TutoCourse.of(style)!!.chaptersFor(level).filter { it.map }) for (s in c.steps.filter { it.listening }) {
            val said = named.find(s.textFor(level).substringBefore('\n'))?.groupValues?.get(1) ?: continue
            // A step that plays a part as it is, or two one after the other (grime: « Couplet », then « Couplet 2 »), names it itself.
            val part = if (Regex("(part|vs):.*").matches(s.listen)) s.listen.substringAfterLast(':') else said.substringBefore(", ")
            read++
            show { TutoPanel(ui(style, level) { it.id == s.id }, canShow = true, actions = TutoActions(), reducedMotion = true, map = tutoMap(style)) }
            val lit = tutoMap(style).indices.filter { nodes("tuto_map_lit_$it").isNotEmpty() }.map { nodes("tuto_map_name_$it").single().words() }
            // A part that comes back (two Drops) has two blocks, both it.
            if (lit.distinct() != listOf(part)) wrong += "$style $level ${s.id}: « $part » heard, lit $lit"
        }
        assertTrue("listening steps read: $read", read > 100)
        assertTrue("${wrong.size} of $read\n" + wrong.take(40).joinToString("\n"), wrong.isEmpty())
    }
}
