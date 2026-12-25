package com.pocketstudio.app.l34

import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import com.pocketstudio.app.export.ExportBilan
import com.pocketstudio.app.export.exportDoneText
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.LocalFoldStore
import com.pocketstudio.ui.MemoryFoldStore
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.SectionLabel
import com.pocketstudio.ui.UiScaled
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** L34: what the screens of this lot say and show, whole. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class L34ScreenWordsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    /** LOT-COMPO-MODELE-5: a folding title is said « Replier » or « Déplier », never « Replier, Déplié ». */
    @Test
    fun aFoldingTitleSaysOneWord() {
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalFoldStore provides MemoryFoldStore()) {
                    NeonCard(Modifier.testTag("card")) { SectionLabel("Scènes"); Text("Dedans") }
                }
            }
        }
        val node = compose.onAllNodesWithTag("fold_Scènes", useUnmergedTree = true).fetchSemanticsNodes().first()
        assertNull("no second word after the action", node.config.getOrNull(SemanticsProperties.StateDescription))
        assertEquals("Replier", node.config.getOrNull(SemanticsActions.OnClick)?.label)
    }

    /** T14-N30: at 130 %, « + Pista » shows whole, its words inside the button. */
    @Test
    fun plusPistaIsWholeAt130() {
        val tracks = listOf(InstrumentTrack(0, "Mélodie"), InstrumentTrack(1, "Basse"), InstrumentTrack(2, "Nappe"))
        compose.setContent {
            I18n.lang = Lang.ES
            UiScaled(1.3f) {
                PocketStudioTheme {
                    com.pocketstudio.app.ui.SonsHeader(
                        com.pocketstudio.app.ui.AppTab.Synthe,
                        com.pocketstudio.app.synth.TracksUi(tracks, 0, changeSound = { }, effects = { }, addKind = { _, _ -> }, simple = false),
                        go = { }, audioTracks = 0, simple = false,
                    )
                }
            }
        }
        compose.onNodeWithTag("track_bar").performSemanticsAction(SemanticsActions.ScrollBy) { it(100_000f, 0f) }
        compose.waitForIdle()
        val button = compose.onAllNodesWithTag("track_add", useUnmergedTree = true).fetchSemanticsNodes().first()
        val words = compose.onAllNodesWithTag("track_add_text", useUnmergedTree = true).fetchSemanticsNodes().first()
        val layout = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        words.config[SemanticsActions.GetTextLayoutResult].action!!(layout)
        val text = layout.first()
        // Whole: one line, as wide as its words need, not cut in height (an unbounded row gives the text infinite room,
        // so the layout's own overflow flag cannot be read here).
        val cut = text.lineCount > 1 || text.didOverflowHeight || text.size.width < text.multiParagraph.maxIntrinsicWidth - 1f
        assertFalse("« + Pista » cut: ${text.layoutInput.text} ${text.size} of ${text.multiParagraph.maxIntrinsicWidth} wide", cut)
        assertTrue("words ${words.boundsInRoot} inside ${button.boundsInRoot}",
            words.boundsInRoot.right <= button.boundsInRoot.right + 1f && words.boundsInRoot.bottom <= button.boundsInRoot.bottom + 1f)
    }

    /** T14-N28: the saved file's whole name, on its own line, kept in its order in a right-to-left language. */
    @Test
    fun theSavedFilesNameIsWholeOnItsOwnLine() {
        for (lang in listOf(Lang.FR, Lang.EN, Lang.AR)) {
            I18n.lang = lang
            for (inMusic in listOf(true, false)) {
                val done = exportDoneText(listOf("Mon tube du samedi soir.m4a"), inMusic)
                assertTrue("$lang: $done", done.lines().last().trimEnd('.').trim('⁨', '⁩') == "Mon tube du samedi soir.m4a")
            }
        }
    }

    /** REV-243: « Niveau : à la cible · Auto (style) », never two brackets. */
    @Test
    fun theLevelLineHasNoDoubledBrackets() {
        for (lang in Lang.entries) {
            I18n.lang = lang
            val bilan = ExportBilan(lufs = -8.0, truePeakDb = -1.2, format = "M4A", seconds = 58.0, choice = TargetChoice.AUTO, targetLufs = -8.0)
            val shown = bilan.levelWords()!!
            assertFalse("$lang: $shown", Regex("""[(（][^)）]*[(（]""").containsMatchIn(shown))
        }
        I18n.lang = Lang.FR
        assertEquals("Niveau : à la cible · Auto (style)",
            ExportBilan(lufs = -8.0, truePeakDb = -1.2, format = "M4A", seconds = 58.0, choice = TargetChoice.AUTO, targetLufs = -8.0).levelWords())
    }
}
