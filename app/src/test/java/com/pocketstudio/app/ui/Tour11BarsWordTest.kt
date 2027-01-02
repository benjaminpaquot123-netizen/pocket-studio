package com.pocketstudio.app.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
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
 * Tour 11, mo26 and MISC-20: « Le nombre de mesures tient dans la bande de lecture (BarsFitting) », « En mode Simple, je ne
 * lis ni … "mes." » and « En grande police, la mesure s'écrit en entier sous la barre du haut. » In the Mode simple the bar
 * says « mesure 1/84 » (smaller if need be), never « mes. », and its figures are whole.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour11BarsWordTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR; I18n.everyday = false }

    private fun simpleBars(lang: Lang = Lang.FR) {
        I18n.lang = lang
        I18n.everyday = true
        val pos = PlayPosition("Refrain", 1, 84)
        compose.setContent {
            PocketStudioTheme {
                PlayStrip(
                    PlayStripUi(120.0, hasSong = true, loopPart = false, playing = false, position = { pos }, parts = listOf("A", "B"), helpOn = false),
                    PlayStripActions(),
                )
            }
        }
        compose.waitForIdle()
        val node = compose.onNodeWithTag("top_position_bar", useUnmergedTree = true).fetchSemanticsNode()
        val out = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
        val l = out.single()
        val s = node.config.getOrNull(SemanticsProperties.Text)!!.joinToString("") { it.text }
        assertFalse("« $s » abbreviates the bar in the Mode simple", "mes." in s)
        assertTrue("« $s » does not say the bar whole", s.startsWith("mesure") && "1/84" in s.replace(" ", ""))
        val cut = l.didOverflowHeight || (0 until l.lineCount).any { l.isLineEllipsized(it) } ||
            l.multiParagraph.intrinsics.maxIntrinsicWidth > l.size.width + 1f
        assertFalse("« $s » is cut (${l.size.width} px for ${l.multiParagraph.intrinsics.maxIntrinsicWidth})", cut)
    }

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 1.3f)
    fun simpleAt130SaysTheWholeWord() = simpleBars()

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
    fun simpleAt200SaysTheWholeWord() = simpleBars()
}
