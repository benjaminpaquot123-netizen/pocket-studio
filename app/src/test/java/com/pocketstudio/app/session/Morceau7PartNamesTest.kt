package com.pocketstudio.app.session

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot MORCEAU-7, SEA-07: « Quand je regarde la liste des parties (grande police ou tablette), chaque nom de partie tient
 * sur une ligne lisible. » (tour 5: « H · Groove » / « 2 » at 130 %; tour 4, tablet: « H · Ritornello » / « 3 ».)
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Morceau7PartNamesTest {
    @get:Rule val compose = createComposeRule()

    private val labels = listOf("Intro", "Couplet", "Refrain", "Hook Milano", "Drop finale", "Ritornello", "Ritornello 3", "Groove 2")

    private fun project(): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val scenes = labels.mapIndexed { i, l -> Scene(Scene.NAMES[i], drums, label = l) }
        // F and G (« Ritornello », « Ritornello 3 ») side by side: one row with its pieces.
        val song = listOf(SongPart(0, 1), SongPart(1, 2), SongPart(2, 2), SongPart(3, 1), SongPart(4, 2), SongPart(5, 1), SongPart(6, 1), SongPart(7, 7))
        return Project(drums = drums, scenes = scenes, song = song).sanitized()
    }

    private fun show(p: Project) = compose.setContent {
        PocketStudioTheme {
            SessionScreen(
                SessionScreenUi(
                    scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = 0, pending = null, song = p.song, songIndex = -1, playing = false, tempoBpm = 120.0,
                    sheetOf = { partSheetUi(p, it) }, project = { p },
                ),
                SessionActions(),
                arrangeOnly = true,
            )
        }
    }

    /** The first text under [tag]: the name of the row or button. */
    private fun name(tag: String): SemanticsNode =
        compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)).or(hasTestTag(tag)), useUnmergedTree = true).fetchSemanticsNodes()
            .first { it.config.getOrNull(SemanticsProperties.Text) != null && it.config.getOrNull(SemanticsActions.GetTextLayoutResult) != null }

    private fun layout(n: SemanticsNode): TextLayoutResult {
        val out = ArrayList<TextLayoutResult>()
        n.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
        return out.first()
    }

    private fun checkNames(fontScale: Float) {
        show(project())
        compose.waitForIdle()
        val folded = (0 until 8).map { "add_part_$it" } +
            (0 until 8).filter { it != 6 }.map { if (it == 5) "song_section_open_5" else "part_open_$it" }
        val bad = bad(folded, fontScale).toMutableList()
        // Unfolded, the pieces say which one they are: « Bout 2 · G · Ritornello 3 ».
        compose.onNodeWithTag("song_section_open_5", useUnmergedTree = true).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        bad += bad(listOf("song_section_open_5", "part_open_5", "part_open_6"), fontScale)
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    private fun bad(tags: List<String>, fontScale: Float): List<String> =
        tags.mapNotNull { tag ->
            val n = name(tag)
            val r = layout(n)
            val text = n.config[SemanticsProperties.Text].joinToString("") { it.text }
            val size = r.layoutInput.style.fontSize.value * fontScale
            val wide = r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f
            if (r.lineCount != 1 || r.isLineEllipsized(0) || wide || size < 12f) "$tag « $text »: ${r.lineCount} lines, ellipsized=${r.isLineEllipsized(0)}, wider=$wide, ${size}dp" else null
        }

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 1.3f)
    fun aPhoneAt130PercentShowsEachNameOnOneLine() = checkNames(1.3f)

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 2.0f)
    fun aPhoneAt200PercentShowsEachNameOnOneLine() = checkNames(2.0f)

    @Test @Config(qualifiers = "w600dp-h960dp", fontScale = 1.3f)
    fun aTabletShowsEachNameOnOneLine() = checkNames(1.3f)
}
