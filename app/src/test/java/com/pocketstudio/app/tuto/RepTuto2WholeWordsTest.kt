package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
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
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** REP-TUTO-2, T12-27b: « À 130 %, le tuto ne coupe aucun mot en deux (« 第 2 小节 »). » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp")
class RepTuto2WholeWordsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() { I18n.lang = Lang.FR; RuntimeEnvironment.setFontScale(1f); TutoHints.reset() }

    private val latin = Regex("""[\p{IsLatin}\d]""")

    /** The line breaks that cut a word: inside a run of letters or digits, « 第 2 小节 » apart from its number, a hangul word. */
    private fun cuts(l: TextLayoutResult): List<String> {
        // Judged as read: without the zero-width glue, which would hide a cut from the letters on its two sides.
        val drawn = l.layoutInput.text.text
        val t = drawn.replace("\uFEFF", "").replace('\u00A0', ' ')
        return (0 until l.lineCount - 1).mapNotNull { i ->
            val e = drawn.substring(0, l.getLineEnd(i).coerceAtMost(drawn.length)).count { it != '\uFEFF' }
            if (e <= 0 || e >= t.length) return@mapNotNull null
            val a = t[e - 1]; val b = t[e]
            val hangul = a in '가'..'힣' && b in '가'..'힣'
            val word = latin.matches(a.toString()) && latin.matches(b.toString())
            // A number and its counter: 第 2 小节, 8小節.
            val count = Regex("""第 ?$|第 ?\d+ ?$""").containsMatchIn(t.substring(0, e)) || (a.isDigit() || t.substring(0, e).trimEnd().lastOrNull()?.isDigit() == true) && b.code > 0x2E80
            // Inside the counter itself: 第 2 小|节.
            val counter = Regex("""\d ?小$""").containsMatchIn(t.substring(0, e)) && b in "节節"
            if (hangul || word || count || counter) "…${t.substring((e - 14).coerceAtLeast(0), e)} | ${t.substring(e, (e + 10).coerceAtMost(t.length))}…" else null
        }
    }

    @Test
    fun noWordIsCutAt130() {
        RuntimeEnvironment.setFontScale(1.3f)
        var lang by mutableStateOf(Lang.FR)
        var screen by mutableStateOf(0)
        val style = "techno"
        val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
        // Every step of the course, its panel open.
        val places = chapters.flatMapIndexed { c, ch -> ch.steps.indices.map { c to it } }
        compose.setContent {
            key(lang, screen) {
                PocketStudioTheme {
                    if (screen == 0) TutoChooser(
                        start = { _, _ -> }, close = {}, simple = true, fixedLevel = null,
                        others = listOf(TutoResume.UnderWay("p", "House 122 BPM", TutoProgress("house", TutoLevel.Pro, current = ""))),
                    ) else {
                        val (c, st) = places[screen - 1]
                        Column {
                            TutoPanel(TutoUi(TutoProgress(style, TutoLevel.Facile, current = chapters[c].steps[st].id), chapters, c, st, open = true), canShow = true, actions = TutoActions(), reducedMotion = true)
                            Box(Modifier.width(296.dp)) { TutoGridLine(bar = 0, bars = 4, pad = "Kick", here = if (screen % 2 == 0) 0 else 3, elsewhere = 1 to 4, go = {}, copy = null) }
                        }
                    }
                }
            }
        }
        val wrong = LinkedHashSet<String>()
        for (l in listOf(Lang.ZH_CN, Lang.JA, Lang.KO, Lang.IT)) for (s in 0..places.size) {
            I18n.lang = l
            lang = l; screen = s
            compose.waitForIdle()
            compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true).fetchSemanticsNodes().forEach { n ->
                val out = mutableListOf<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
                out.forEach { r -> cuts(r).forEach { wrong += "$l screen $s: $it" } }
            }
        }
        assertTrue("${wrong.size} cuts\n" + wrong.groupBy { it.take(5) }.values.joinToString("\n") { it.take(12).joinToString("\n") }, wrong.isEmpty())
    }
}
