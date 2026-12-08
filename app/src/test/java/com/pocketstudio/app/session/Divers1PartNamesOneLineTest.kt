package com.pocketstudio.app.session

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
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
 * Lot DIVERS-1, SEA-07 (« Quand je regarde la liste des parties (grande police ou tablette), chaque nom de partie
 * tient sur une ligne lisible »): the tester read « H · Groove » / « 2 » / « 7 mes. » at Taille 130 % and a cut
 * « + G · Drop 2 ». Guard on the simple « Morceau » tab with the long names of the wizards: each part's name on one
 * line without « … », each « + X · Name » button drawn whole, on a phone at 130 %, at the phone's font 200 % and on
 * a tablet in Italian.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Divers1PartNamesOneLineTest {
    @get:Rule val compose = createComposeRule()

    @After fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val labels = listOf("Intro", "Intro 2", "Drop", "Break", "Montée", "Faux drop", "Drop 2", "Groove 2")

    private fun layout(n: SemanticsNode): TextLayoutResult =
        ArrayList<TextLayoutResult>().also { n.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(it) }.first()

    private fun problems(uiScale: Float, lang: Lang): List<String> {
        I18n.lang = lang
        // Parts on the first six scenes; the last two are left to add (« + G · Drop 2 », « + H · Groove 2 »).
        val song = List(6) { SongPart(scene = it, repeats = if (it % 2 == 0) 2 else 1) }
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                UiScaled(uiScale) {
                    PocketStudioTheme {
                        SessionScreen(
                            SessionScreenUi(
                                scenes = List(Scene.MAX) { if (it < labels.size) Scene(name = Scene.NAMES[it], label = labels[it], drums = DrumPattern(steps = 112)) else null },
                                current = 0, pending = null, song = song, songIndex = 0, playing = false, tempoBpm = 120.0, upcoming = 1,
                            ),
                            SessionActions(),
                            simple = true,
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val out = ArrayList<String>()
        for (i in song.indices) {
            // A part folded with its pieces (« Intro », « Intro 2 ») reads as one section row.
            val tag = if (compose.onAllNodes(hasTestTag("song_section_open_$i")).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()) "song_section_open_$i" else "part_open_$i"
            val texts = compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false)
            if (texts.isEmpty()) continue
            val name = layout(texts[0])
            if (name.lineCount != 1 || name.isLineEllipsized(0)) out += "$tag: « ${name.layoutInput.text} » on ${name.lineCount} lines"
        }
        if (out.isEmpty() && compose.onAllNodes(hasTestTag("song_section_open_0")).fetchSemanticsNodes(atLeastOneRootRequired = false).isEmpty()) out += "no section row shown"
        for (i in 0 until Scene.MAX) {
            val nodes = compose.onAllNodes(hasAnyAncestor(hasTestTag("add_part_$i")) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false)
            for (n in nodes) {
                val l = layout(n)
                if (l.lineCount != 1 || l.size.width > n.boundsInRoot.width + 1f || n.boundsInRoot.left < screen.left - 1f || n.boundsInRoot.right > screen.right + 1f) {
                    out += "add_part_$i: « ${l.layoutInput.text} » ${l.size.width} px in ${n.boundsInRoot.width} px"
                }
            }
        }
        return out
    }

    @Test @Config(qualifiers = "w411dp-h2400dp-xxhdpi")
    fun phoneAtTaille130() {
        val p = problems(1.3f, Lang.FR)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test @Config(qualifiers = "w360dp-h2400dp-xxhdpi")
    fun phoneFontAt200() {
        RuntimeEnvironment.setFontScale(2f)
        val p = problems(1f, Lang.FR)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun tabletInItalianAt130() {
        val p = problems(1.3f, Lang.IT)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }
}
