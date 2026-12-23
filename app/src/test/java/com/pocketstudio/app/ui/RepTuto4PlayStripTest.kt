package com.pocketstudio.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.switchScene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * REP-TUTO-4, T17-30 and TUTOB-35: stopped on another part, the top named « Intro » as if it were the part shown.
 * Acceptance: « Je règle la partie B, à l'arrêt : le haut de l'écran ne me dit pas « A », ou il dit clairement que A est
 * le départ du morceau » ; « Une partie absente du morceau ne fait pas afficher le nom d'une autre en haut. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RepTuto4PlayStripTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR; I18n.everyday = false }

    private val song = Project(
        scenes = listOf(
            Scene("A", DrumPattern(), label = "Intro"), Scene("B", DrumPattern().copy(steps = 32), label = "Refrain"),
            Scene("C", DrumPattern(), label = "Pont"),
        ),
        song = listOf(SongPart(0), SongPart(1, 16), SongPart(1, 16), SongPart(1, 9), SongPart(0)),
    ).sanitized()

    private fun layout(tag: String): Pair<String, TextLayoutResult> {
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        val out = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
        return node.config.getOrNull(SemanticsProperties.Text)!!.joinToString("") { it.text } to out.single()
    }

    private fun cut(l: TextLayoutResult) = l.didOverflowHeight || (0 until l.lineCount).any { l.isLineEllipsized(it) } ||
        (l.lineCount == 1 && l.multiParagraph.intrinsics.maxIntrinsicWidth > l.size.width + 1f)

    private fun show(scene: Int, playing: Boolean = false, lang: Lang = Lang.FR, everyday: Boolean = false) {
        I18n.lang = lang
        I18n.everyday = everyday
        val p = song.switchScene(scene)
        val pos = playPosition(p, playing, songIndex = if (playing) 0 else -1, bar = if (playing) 0 else -1, playFrom = 0, loopPart = false)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides if (lang.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                PocketStudioTheme {
                    PlayStrip(
                        PlayStripUi(120.0, hasSong = true, loopPart = false, playing = playing, position = { pos }, parts = listOf("A", "B", "C"), helpOn = false),
                        PlayStripActions(),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun saysStart() = compose.onAllNodesWithTag("top_position_start_word", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** T17-30: Refrain shown, stopped: « Intro » is said to be where the song starts. */
    @Test @Config(qualifiers = "w360dp-h640dp")
    fun stoppedOnAnotherPartItSaysTheNameIsTheStart() {
        show(1)
        assertTrue("« Intro » shown with nothing saying it is the start", saysStart())
        assertEquals("départ", layout("top_position_start_word").first)
    }

    /** TUTOB-35: Pont is nowhere in the song: the name on top is said to be the start too, not Pont's. */
    @Test @Config(qualifiers = "w360dp-h640dp")
    fun aPartOutOfTheSongDoesNotReadAsAnother() {
        show(2)
        assertTrue("Pont shown, « Intro » on top with nothing saying why", saysStart())
    }

    /** The part shown is the start, or the song plays: nothing more to say. */
    @Test @Config(qualifiers = "w360dp-h640dp")
    fun nothingAddedOnTheStartItself() { show(0); assertFalse(saysStart()) }

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun nothingAddedWhilePlaying() { show(1, playing = true); assertFalse(saysStart()) }

    private fun whole(lang: Lang, everyday: Boolean) {
        show(1, lang = lang, everyday = everyday)
        for (tag in listOf("top_position_start_word", "top_position_bar")) {
            val (s, l) = layout(tag)
            assertTrue("« $s » is empty ($lang)", s.isNotBlank())
            assertFalse("« $s » is cut ($lang): ${l.size}, ${l.layoutInput.style.fontSize}, wants ${l.multiParagraph.intrinsics.maxIntrinsicWidth}, high ${l.didOverflowHeight}", cut(l))
        }
        val s = layout("top_position_bar").first.replace(" ", "")
        assertTrue("« $s » lost a figure", "1/84" in s || "١/٨٤" in s)
    }

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
    fun wholeWithBigText() = whole(Lang.FR, everyday = true)

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
    fun wholeInArabicWithBigText() = whole(Lang.AR, everyday = true)
}
