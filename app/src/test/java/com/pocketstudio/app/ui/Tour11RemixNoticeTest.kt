package com.pocketstudio.app.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, mo30-Remix: « La boîte "La chanson dépasse la fin…" du remix tient et se lit en entier. » The notice window,
 * at a big font, in a long language, on a phone held either way: its sentence is never cut and both buttons stay.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour11RemixNoticeTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR }

    private fun layoutOf(node: SemanticsNode): TextLayoutResult {
        val out = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
        return out.single()
    }

    private fun readsWhole(lang: Lang, scale: Float) {
        I18n.lang = lang
        val sentence = tr("La chanson dépasse la fin du morceau de %s : sa fin sera coupée.", "1:12")
        compose.setContent {
            PocketStudioTheme { UiScaled(scale) { NoticeDialog(sentence, undoFavorite = false, lengthen = true, onClose = {}, onUndoFavorite = {}, onLengthen = {}) } }
        }
        compose.waitForIdle()
        val node = compose.onAllNodesWithText(sentence, useUnmergedTree = true).fetchSemanticsNodes().single { it.config.getOrNull(SemanticsProperties.Text) != null }
        val l = layoutOf(node)
        val cut = l.didOverflowHeight || (0 until l.lineCount).any { l.isLineEllipsized(it) }
        // Shown, not only laid out: the whole sentence is inside the window or can be scrolled into it.
        val scrolls = generateSequence(node) { it.parent }.any { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null }
        val shownHeight = node.boundsInWindow.height
        assertFalse("« $sentence » is cut ($lang, ×$scale): ${l.lineCount} lines, ${l.size.height} px, ${shownHeight} px shown", cut)
        assertTrue("« $sentence » does not fit its window and cannot scroll ($lang, ×$scale)", scrolls || shownHeight + 1f >= l.size.height)
        for (tag in listOf("notice_close", "notice_lengthen")) {
            val b = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
            assertTrue("$tag is gone ($lang, ×$scale): ${b.boundsInWindow}", b.layoutInfo.isPlaced && b.boundsInWindow.height > 20f && b.boundsInWindow.width > 20f)
            val label = b.children.firstOrNull { it.config.getOrNull(SemanticsProperties.Text) != null } ?: b
            if (label.config.getOrNull(SemanticsActions.GetTextLayoutResult) != null) {
                val bl = layoutOf(label)
                assertFalse("$tag's word is cut ($lang, ×$scale): ${bl.size.width} px for ${bl.multiParagraph.intrinsics.maxIntrinsicWidth}", bl.didOverflowHeight || (0 until bl.lineCount).any { bl.isLineEllipsized(it) } || bl.multiParagraph.intrinsics.maxIntrinsicWidth > bl.size.width + 1f)
            }
        }
    }

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
    fun germanAt200ReadsWhole() = readsWhole(Lang.DE, 1f)

    @Test @Config(qualifiers = "w640dp-h360dp", fontScale = 2f)
    fun germanAt200LyingReadsWhole() = readsWhole(Lang.DE, 1f)

    @Test @Config(qualifiers = "w640dp-h360dp", fontScale = 2f)
    fun germanAt200AndBigInterfaceLyingReadsWhole() = readsWhole(Lang.DE, 1.3f)

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun frenchAtBigInterfaceReadsWhole() = readsWhole(Lang.FR, 1.6f)
}
