package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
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
 * Tour 10, lot T10-AIDE, A4-G6 and F105-reste. At 130 % the solo banner said « Solo actif sur Batterie, Acid 303… » (the
 * list cut, no « +n »), and the part's name of the play strip read « Par… »; at 200 % the indicator must stay.
 * Acceptance: « Sur la barre de lecture en grande police, je lis la liste complète des pistes en solo, ou au moins "+n" »
 * and « À 130 %, le libellé « Par… » de la barre de lecture se lit en entier, et à 200 % l'indicateur reste visible ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour10AidePlayStripTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR; I18n.everyday = false }

    private fun layoutOf(node: SemanticsNode): Pair<String, TextLayoutResult> {
        val out = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
        return node.config.getOrNull(SemanticsProperties.Text)!!.joinToString("") { it.text } to out.single()
    }

    private fun cut(l: TextLayoutResult) = l.didOverflowHeight || (0 until l.lineCount).any { l.isLineEllipsized(it) } ||
        (l.lineCount == 1 && l.multiParagraph.intrinsics.maxIntrinsicWidth > l.size.width + 1f)

    private fun soloSaysAll(names: List<String>, lang: Lang) {
        I18n.lang = lang
        compose.setContent { PocketStudioTheme { UiScaled(1.3f) { SoloBanner(names) {} } } }
        compose.waitForIdle()
        val text = compose.onNodeWithText(tr("Solo actif sur %s", "").trim(), substring = true, useUnmergedTree = true).fetchSemanticsNode()
        val (s, l) = layoutOf(text)
        assertFalse("« $s » is cut ($lang)", cut(l))
        val missing = names.map(com.pocketstudio.model.DefaultNames::shown).filter { it !in s }
        assertTrue("« $s » neither names ${missing} nor says « +${missing.size} »", missing.isEmpty() || "+${missing.size}" in s)
    }

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun twoSolosReadWhole() = soloSaysAll(listOf("Batterie", "Acid 303"), Lang.FR)

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun fourSolosSayTheRest() = soloSaysAll(listOf("Batterie", "Acid 303", "Lead", "Voix"), Lang.FR)

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun fourSolosSayTheRestInDutch() = soloSaysAll(listOf("Batterie", "Acid 303", "Lead", "Voix"), Lang.NL)

    private fun stripName(name: String, scale: Float) {
        val pos = PlayPosition(name, 1, 8, loop = true)
        compose.setContent {
            PocketStudioTheme {
                UiScaled(scale) {
                    Column {
                        PlayStrip(
                            PlayStripUi(120.0, hasSong = true, loopPart = true, playing = false, position = { pos }, parts = listOf("A", "B"), helpOn = false),
                            PlayStripActions(),
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        val pane = compose.onNodeWithTag("top_position", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue("the position is gone: ${pane.boundsInRoot}", pane.layoutInfo.isPlaced && pane.boundsInRoot.width > 40f)
        val (s, l) = layoutOf(compose.onNodeWithText(name, useUnmergedTree = true).fetchSemanticsNode())
        assertFalse("the part's name « $s » is cut (${l.size.width} px of room)", cut(l))
    }

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun thePartNameReadsWholeAt130() = stripName("Pré-refrain 2", 1.3f)

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun aLongPartNameReadsWholeAt130() = stripName("Partie 12", 1.3f)

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
    fun theIndicatorStaysAt200() = stripName("Refrain", 1f)
}
