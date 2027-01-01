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

/** N-5-partage-2: « En arabe, « 84 BPM » se lit dans le bon ordre dans le tuto. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp")
internal class P65ArabicTempoTest : P65Screen() {
    private val tempo = Regex("(\\d+)[ \u00A0]BPM")

    /** The tempos drawn with their unit at the left of the number, and how many tempos were read. */
    private fun turned(where: String): Pair<Int, List<String>> {
        var read = 0
        val wrong = ArrayList<String>()
        for (r in layouts()) {
            val t = r.layoutInput.text.text
            for (m in tempo.findAll(t)) {
                read++
                val unit = r.getBoundingBox(m.range.last - 2)
                val number = r.getBoundingBox(m.range.first)
                if (unit.top == number.top && unit.left < number.left) wrong += "$where: « ${m.value} » reads « BPM ${m.groupValues[1]} »"
            }
        }
        return read to wrong
    }

    @Test
    fun theChooserSaysEachTempoInOrder() {
        for (l in listOf(Lang.FR, Lang.AR)) {
            show(l) { TutoChooser(start = { _, _ -> }, close = {}, others = emptyList()) }
            val (read, wrong) = turned("$l chooser")
            assertTrue("$l tempos read: $read", read >= 20)
            assertEquals(emptyList<String>(), wrong)
        }
    }

    @Test
    fun theStepsSayEachTempoInOrder() {
        var read = 0
        val wrong = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val step = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.firstOrNull { it.check == "tempo" } ?: continue
            show(Lang.AR) { TutoPanel(ui(style, level) { it.id == step.id }, canShow = true, actions = TutoActions(), reducedMotion = true) }
            turned("$style $level").let { read += it.first; wrong += it.second }
        }
        assertTrue("tempos read: $read", read >= 20)
        assertTrue("${wrong.size} turned: " + wrong.take(20).joinToString("\n"), wrong.isEmpty())
    }
}
