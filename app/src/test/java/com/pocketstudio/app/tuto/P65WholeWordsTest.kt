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

/** S-tuto2-3: « Chinois et japonais : un mot du tuto n'est pas coupé en fin de ligne. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp")
internal class P65WholeWordsTest : P65Screen() {
    /** Everyday words of the courses, listed by hand: the judge is not the app's own way to find a word. */
    private val chinese = listOf("音轨", "小节", "旋律", "歌曲", "教程", "音符", "和弦", "虚线", "格子", "部分", "节奏", "混音", "音量", "按钮", "打开", "继续", "声音", "风格", "步骤", "选择", "新手")
    private val japanese = listOf("小節", "曲", "音符", "和音", "点線", "部分", "音量", "画面", "自分", "次", "最初", "全部", "説明").filter { it.length > 1 }
    /** A run of katakana is one word; « エフェクトセンド » (effect send) is two, wider than the chooser's column together. */
    private val katakana = Regex("エフェクト(?=センド)|[ァ-ヺー]{2,}")

    /** The words of [t] no line may cut. */
    private fun words(l: Lang, t: String): List<IntRange> =
        (if (l == Lang.ZH_CN) chinese else japanese).flatMap { w -> Regex(w).findAll(t).map { it.range } } + (if (l == Lang.JA) katakana.findAll(t).map { it.range }.toList() else emptyList())

    @Test
    fun noWordIsCutAtTheEndOfALine() {
        var lines = 0
        val cut = LinkedHashSet<String>()
        for (l in listOf(Lang.ZH_CN, Lang.JA)) for (f in listOf(1f, 1.3f)) {
            val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Facile)
            val screens = listOf<String?>(null) + chapters.flatMap { c -> c.steps.map { it.id } }
            for (s in screens) {
                show(l, f) {
                    if (s == null) TutoChooser(start = { _, _ -> }, close = {}, others = emptyList())
                    else TutoPanel(ui("techno", TutoLevel.Facile) { it.id == s }, canShow = true, actions = TutoActions(), reducedMotion = true)
                }
                for (r in layouts()) {
                    val drawn = r.layoutInput.text.text
                    val read = drawn.replace("\uFEFF", "").replace("\u2060", "")
                    // The places where a line ends, in the words as read (the zero-width glue left out).
                    val ends = (0 until r.lineCount - 1).map { i -> drawn.substring(0, r.getLineEnd(i).coerceAtMost(drawn.length)).count { it != '\uFEFF' && it != '\u2060' } }
                    lines += ends.size
                    for (w in words(l, read)) ends.filter { it > w.first && it <= w.last }.forEach { cut += "$l ${s ?: "chooser"} at $f: ${read.substring(w.first, it)}|${read.substring(it, w.last + 1)}" }
                }
            }
        }
        assertTrue("lines read: $lines", lines > 300)
        assertTrue("${cut.size} words cut:\n" + cut.take(30).joinToString("\n"), cut.isEmpty())
    }
}
