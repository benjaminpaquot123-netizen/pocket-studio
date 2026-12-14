package com.pocketstudio.app.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, MISC-11 (screens review, tour 10): at 200 % text, « Mes fichiers » on « Partager » was cut. At 200 %, its
 * line reads « Mes fichiers » whole: no ellipsis, nothing past its box.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w320dp-h640dp-port-mdpi", fontScale = 2f)
class Tour11ShareMyFilesBigTextTest {
    @get:Rule
    val compose = createComposeRule()

    private val ui = ShareSheetUi(
        name = "Mon morceau", seconds = 158, parts = 4, checks = listOf(ShareCheck.Short(25)), projectName = "Mon morceau", lufs = -12.0,
    )

    @Test
    fun myFilesReadsWholeAtBigText() {
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxWidth().height(460.dp)) { ShareSheetContent(ui, ShareSheetActions(sendProject = {}), page = true, simple = true) } }
        }
        compose.waitForIdle()
        compose.waitForIdle()
        val nodes = compose.onNodeWithTag("share_my_exports", useUnmergedTree = true).fetchSemanticsNode().let { root ->
            buildList { fun walk(n: androidx.compose.ui.semantics.SemanticsNode) { add(n); n.children.forEach(::walk) }; walk(root) }
        }
        val title = nodes.first { n -> n.config.getOrNull(SemanticsProperties.Text)?.any { it.text.contains(tr("Mes fichiers")) } == true }
        val layouts = mutableListOf<TextLayoutResult>()
        title.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        assertTrue("no text layout", layouts.isNotEmpty())
        val l = layouts.first()
        assertFalse("« Mes fichiers » runs past its box (lines ${l.lineCount})", l.hasVisualOverflow)
        assertFalse("« Mes fichiers » ellipsized", (0 until l.lineCount).any { l.isLineEllipsized(it) })
        val words = l.layoutInput.text.text
        assertTrue("« Mes fichiers » broken mid-word: $words", (0 until l.lineCount).none { i ->
            val end = l.getLineEnd(i); end in 1 until words.length && words[end - 1].isLetter() && words[end].isLetter() })
    }
}
