package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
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
 * Lot F15-B, LP-32: a touch on « Filtre · grave ↔ aigu » shows on its own button that the filter works (where it
 * stands, a bar), and the filter's name is whole (the button's and the panel's) in every language.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-xxhdpi")
class F15bFilterShownTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
    }

    private val pads: LivePads = PadLive.newProject().live.withAt(0, LiveClip("k.wav", "Kick", 4))

    private val ui = PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "techno", playing = false, tempoBpm = 100.0, beatsPerBar = 4, riserBars = 4)

    private fun text(tag: String): String = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
        .firstOrNull()?.config?.getOrNull(SemanticsProperties.Text)?.joinToString().orEmpty()

    private fun cut(tag: String): Boolean {
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        val results = ArrayList<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        check(results.isNotEmpty()) { "$tag: no text laid out" }
        val r = results.first()
        if (r.lineCount > 1) return !com.pocketstudio.ui.WholeWordsAutoSize.fits(r, r.layoutInput.text.text)
        return r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f || r.didOverflowHeight || r.isLineEllipsized(r.lineCount - 1)
    }

    @Test
    fun theFiltersButtonShowsItWorksWhileTouched() {
        compose.setContent { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(), clockOf = { -1 }, still = true) } }
        compose.waitForIdle()
        val rest = text("padlive_fx_filter_line")
        compose.onNodeWithTag("padlive_fx_filter").performTouchInput { down(center) }
        compose.waitForIdle()
        val held = text("padlive_fx_filter_line")
        assertTrue("held, the line moves: « $rest » → « $held »", held != rest && held.contains("%"))
        assertTrue("held, a bar shows where it stands", compose.onAllNodesWithTag("padlive_fx_filter_progress", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithTag("padlive_fx_filter").performTouchInput { up() }
        compose.waitForIdle()
        assertTrue("let go, all comes back", text("padlive_fx_filter_line") == rest)
    }

    @Test
    fun theFiltersNameIsWholeInEveryLanguage() {
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            androidx.compose.runtime.key(lang) { PocketStudioTheme { PadLiveScreen(ui, PadLiveActions(), clockOf = { -1 }, still = true) } }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            compose.waitForIdle()
            compose.onNodeWithTag("padlive_fx_filter").performTouchInput { down(center) }
            compose.waitForIdle()
            if (cut("padlive_fx_filter_title")) problems += "${l.code}: button"
            if (cut("padlive_held_title")) problems += "${l.code}: panel « ${tr("FILTRE DJ · TANT QUE TU APPUIES")} »"
            compose.onNodeWithTag("padlive_fx_filter").performTouchInput { up() }
            compose.waitForIdle()
        }
        assertTrue("cut: $problems", problems.isEmpty())
    }
}
