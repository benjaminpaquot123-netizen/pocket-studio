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
 * Tour 11, V10b: at 200 % on a 360 dp phone, the instruction of chapter 11 (« Range tes parties ») and of the sharing
 * chapter (« Partage ton morceau ») reads whole: no word or button label cut by an ellipsis, and words longer than their
 * room always come with « Lire la suite ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T11V10bBigFontWholeTest {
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

    @Test
    fun chapterElevenAndSharingReadWhole() {
        val faults = ArrayList<String>()
        var met = 0
        val plan = TutoLevel.entries.flatMap { level ->
            val chapters = TutoCourse.of("techno")!!.chaptersFor(level)
            val wanted = chapters.indices.filter { c -> chapters[c].steps.any { it.id in setOf("song_order", "song_phrases", "formats", "share") } }
            assertTrue("chapters not found in ${level.code}", wanted.size == 2)
            wanted.flatMap { c -> chapters[c].steps.indices.map { i -> Triple(level, c, i) } }
        }
        var at by mutableStateOf(plan.first())
        compose.setContent {
            val d = LocalDensity.current
            key(at) {
                CompositionLocalProvider(LocalDensity provides Density(d.density, 2f)) {
                    val (level, c, i) = at
                    val chapters = TutoCourse.of("techno")!!.chaptersFor(level)
                    PocketStudioTheme {
                        TutoPanel(TutoUi(TutoProgress("techno", level, current = chapters[c].steps[i].id), chapters, c, i, open = true),
                            canShow = true, actions = TutoActions(), reducedMotion = true)
                    }
                }
            }
        }
        for (p in plan) {
            at = p
            compose.waitForIdle()
            met++
            val (level, c, i) = p
            val where = "${level.code} ch${c + 1}/${TutoCourse.of("techno")!!.chaptersFor(level)[c].steps[i].id}"
            val panel = compose.onNode(hasTestTag("tuto_panel"), useUnmergedTree = true).fetchSemanticsNode()
            texts(panel).filter { cut(it) }.forEach { faults += "$where: cut « ${it.config[SemanticsProperties.Text].joinToString()} »" }
            if (nodes("tuto_text_cut").isNotEmpty() && nodes("tuto_text_more").isEmpty()) faults += "$where: words go on, no « Lire la suite »"
        }
        assertTrue("too few steps: $met", met >= 6)
        assertTrue("${faults.size} faults:\n" + faults.joinToString("\n"), faults.isEmpty())
    }
}
