package com.pocketstudio.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot S, mo1 (« En grande police, je lis le nom de chaque partie »), the editors' header: « Partie : C ·
 * Refrain » and its note (« Elle tourne en boucle… », two lines then « … ») read whole (no « … ») with the phone's font at 200 % or Taille 130 %, in every language.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Tour11SPartHeaderWordsTest {
    @get:Rule val compose = createComposeRule()

    @After fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private fun ellipsized(tag: String): TextLayoutResult? {
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        val r = ArrayList<TextLayoutResult>().also { n.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(it) }.first()
        // (A single line's box rounds a half pixel under its words: only « … », a lost line or a line wider than its box.)
        return r.takeIf { (0 until it.lineCount).any { l -> it.isLineEllipsized(l) } || it.didOverflowHeight || (it.lineCount == 1 && it.multiParagraph.intrinsics.maxIntrinsicWidth > it.size.width + 1f) }
    }

    private fun problems(uiScale: Float, label: String): List<String> {
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(uiScale) {
                        PocketStudioTheme {
                            PartHeader(
                                PartHeaderUi(tr("Partie : %s", "C · Refrain"), tr("Elle tourne en boucle pendant que tu la modifies. ⟳ Boucler, en haut, pour reprendre le morceau."), loop = true),
                                parts = listOf("A · Intro", "B · Couplet", "C · Refrain"), current = 2, newPart = {},
                            )
                        }
                    }
                }
            }
        }
        val out = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            for (tag in listOf("part_header_title", "part_header_note")) {
                ellipsized(tag)?.let { out += "$label ${l.code} $tag: « ${it.layoutInput.text} » cut on ${it.lineCount} lines, ellipsized ${(0 until it.lineCount).any { k -> it.isLineEllipsized(k) }}, ${it.size}, intrinsic ${it.multiParagraph.intrinsics.maxIntrinsicWidth}" }
            }
        }
        return out
    }

    @Test
    fun wholeAtTaille130() {
        val p = problems(1.3f, "Taille 130 %")
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test
    fun wholeWithThePhonesFontAt200() {
        RuntimeEnvironment.setFontScale(2f)
        val p = problems(1f, "font 200 %")
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }
}
