package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, TUTO-M1: techno ch. 3 (« Le clap »), in ja, hi and fr, at 100, 130 and 200 %, grid in sight or not, the
 * instruction reads whole: no word cut by an ellipsis, and words longer than their room come with « Lire la suite ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T11M1ClapWordsWholeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { TutoHints.reset(); I18n.lang = Lang.FR }

    private fun nodes(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()

    private fun texts(n: SemanticsNode): List<SemanticsNode> = listOf(n).filter { it.config.getOrNull(SemanticsProperties.Text) != null } + n.children.flatMap { texts(it) }

    private fun cut(n: SemanticsNode): Boolean {
        val get = n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action ?: return false
        val out = ArrayList<TextLayoutResult>()
        get(out)
        return out.any { r -> (0 until r.lineCount).any { r.isLineEllipsized(it) } }
    }

    private data class Look(val lang: Lang, val scale: Float, val grid: Boolean, val at: Triple<TutoLevel, Int, Int>)

    @Test
    fun clapInstructionReadsWhole() {
        val faults = ArrayList<String>()
        var met = 0
        val plan = TutoLevel.entries.flatMap { level ->
            val chapters = TutoCourse.of("techno")!!.chaptersFor(level)
            val wanted = chapters.indices.filter { c -> chapters[c].steps.any { it.id in setOf("clap_do", "clap_2") } }
            assertTrue("chapters not found in ${level.code}", wanted.size == 1)
            wanted.flatMap { c -> chapters[c].steps.indices.filter { chapters[c].steps[it].id != "ready" }.map { i -> Triple(level, c, i) } }
        }
        val looks = listOf(Lang.FR, Lang.JA, Lang.HI).flatMap { l -> listOf(1f, 1.3f, 2f).flatMap { sc -> listOf(false, true).flatMap { g -> plan.map { Look(l, sc, g, it) } } } }
        var look by mutableStateOf(looks.first())
        compose.setContent {
            val d = LocalDensity.current
            key(look) {
                I18n.lang = look.lang
                TutoHints.gridInSight = look.grid
                TutoHints.cells = if (look.grid) 0 to setOf(0, 4) else null
                CompositionLocalProvider(LocalDensity provides Density(d.density, look.scale)) {
                    val (level, c, i) = look.at
                    val chapters = TutoCourse.of("techno")!!.chaptersFor(level)
                    PocketStudioTheme {
                        TutoPanel(TutoUi(TutoProgress("techno", level, current = chapters[c].steps[i].id), chapters, c, i, open = true),
                            canShow = true, actions = TutoActions(), reducedMotion = true)
                    }
                }
            }
        }
        for (lk in looks) {
            look = lk
            val p = lk.at
            compose.waitForIdle()
            met++
            val (level, c, i) = p
            val where = "${lk.lang.code} ${(lk.scale * 100).toInt()}% grid=${lk.grid} ${level.code} ch${c + 1}/${TutoCourse.of("techno")!!.chaptersFor(level)[c].steps[i].id}"
            val panel = compose.onNode(hasTestTag("tuto_panel"), useUnmergedTree = true).fetchSemanticsNode()
            texts(panel).filter { cut(it) }.forEach { faults += "$where: cut « ${it.config[SemanticsProperties.Text].joinToString()} »" }
            if (nodes("tuto_text_cut").isNotEmpty() && nodes("tuto_text_more").isEmpty()) faults += "$where: words go on, no « Lire la suite »"
        }
        assertTrue("too few steps: $met", met >= 36)
        assertTrue("${faults.size} faults:\n" + faults.joinToString("\n"), faults.isEmpty())
    }
}
