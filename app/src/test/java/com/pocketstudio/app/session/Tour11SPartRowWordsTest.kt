package com.pocketstudio.app.session

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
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
 * Tour 11, lot S, mo1 (« En grande police, je lis le nom de chaque partie ») and mo10 (« Le mot d'état de chaque
 * ligne de Session se lit en entier, dans toutes les langues »): at Taille 130 % on a 411 dp phone, the part's name
 * read « B · Cou… » and its status stood one word a line (« × 2 · / 4 mes. · / ensuite »), squeezed between ▶ and
 * the three buttons −, +, ⋮. Each name reads on one line without « … »; each status keeps whole words on two lines
 * at most (three with the phone's font at 200 %).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour11SPartRowWordsTest {
    @get:Rule val compose = createComposeRule()

    @After fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val labels = listOf("Intro", "Couplet", "Refrain", "Pont")

    private fun layout(n: SemanticsNode): TextLayoutResult =
        ArrayList<TextLayoutResult>().also { n.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(it) }.first()

    private fun problems(uiScale: Float, label: String, statusLines: Int = 2): List<String> {
        var lang by mutableStateOf(Lang.FR)
        val song = List(4) { SongPart(scene = it, repeats = 2) }
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(uiScale) {
                        PocketStudioTheme {
                            SessionScreen(
                                SessionScreenUi(
                                    scenes = List(Scene.MAX) { if (it < labels.size) Scene(name = Scene.NAMES[it], label = labels[it], drums = DrumPattern(steps = 64)) else null },
                                    current = 0, pending = null, song = song, songIndex = 0, playing = true, tempoBpm = 120.0, upcoming = 1,
                                ),
                                SessionActions(),
                                arrangeOnly = true,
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
            for (i in song.indices) {
                val texts = compose.onAllNodes(hasAnyAncestor(hasTestTag("part_open_$i")) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                    .fetchSemanticsNodes(atLeastOneRootRequired = false)
                if (texts.size < 2) { out += "$label ${l.code} part $i: ${texts.size} texts"; continue }
                val name = layout(texts[0])
                val status = layout(texts[1])
                if (name.lineCount != 1 || (0 until name.lineCount).any { name.isLineEllipsized(it) }) {
                    out += "$label ${l.code} part $i: name « ${name.layoutInput.text} » on ${name.lineCount} lines, ellipsized ${name.isLineEllipsized(name.lineCount - 1)}"
                }
                if (status.lineCount > statusLines) out += "$label ${l.code} part $i: status « ${status.layoutInput.text} » on ${status.lineCount} lines"
                CutWords.under(compose, "part_open_$i").forEach { out += "$label ${l.code} part $i: $it" }
            }
        }
        return out.distinct()
    }

    @Test @Config(qualifiers = "w411dp-h1600dp-xxhdpi")
    fun wholeAtTaille130() {
        val p = problems(1.3f, "Taille 130 %")
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test @Config(qualifiers = "w360dp-h1600dp-xxhdpi")
    fun wholeWithThePhonesFontAt200() {
        RuntimeEnvironment.setFontScale(2f)
        // Its third line (FitText's own room) is meant at 200 %: Hindi's « बज रहा है » needs it on 360 dp.
        val p = problems(1f, "font 200 %", statusLines = 3)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }
}
