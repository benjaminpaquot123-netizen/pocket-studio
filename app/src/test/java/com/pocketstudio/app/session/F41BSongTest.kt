package com.pocketstudio.app.session

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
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

/** Lot F41-B (Morceau, parties): SEA-85, SEA-50 (the Morceau side) and TUTOB-54 (guard). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F41BSongTest {
    @get:Rule val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private fun project(labels: List<String>, song: List<SongPart>): Project {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        val scenes = labels.mapIndexed { i, l -> Scene(Scene.NAMES[i], drums, label = l) }
        return Project(drums = drums, scenes = scenes, song = song).sanitized()
    }

    private fun show(p: Project, current: Int = 0) = compose.setContent {
        PocketStudioTheme {
            SessionScreen(
                SessionScreenUi(
                    scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = current, pending = null, song = p.song, songIndex = -1, playing = false,
                    tempoBpm = 120.0, sheetOf = { partSheetUi(p, it) }, project = { p },
                ),
                SessionActions(),
                arrangeOnly = true,
            )
        }
    }

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString(" | ") { it.text }.orEmpty()

    /**
     * SEA-85: « Quand je regarde la liste des parties, elles sont dans l'ordre avec des lettres claires, sans doublons de
     * nom ni « mélange » incompris. » The tester's song: « E · Intro 2 », « A · Intro », « A · Intro · mélange ».
     */
    @Test
    fun thePiecesOfAPartAreNumberedAndTheMixedOneSaysWhatItIs() {
        val p = project(
            listOf("Intro", "Couplet", "Refrain", "Pont", "Intro 2"),
            listOf(SongPart(4), SongPart(0, 7), SongPart(0, 1, from = mapOf(SongPart.DRUMS to 1))),
        )
        show(p)
        compose.onNodeWithTag("song_section_open_0").performScrollTo().performClick()
        compose.waitForIdle()
        val rows = (0..2).map { compose.onNodeWithTag("part_open_$it").performScrollTo(); text("part_open_$it") }
        val titles = rows.map { it.substringBefore(" | ") }
        assertEquals("two pieces read the same: $titles", titles.size, titles.toSet().size)
        // In order: each piece says which one it is.
        titles.forEachIndexed { k, t -> assertTrue("piece ${k + 1} unnumbered: $t", t.startsWith("Bout ${k + 1}")) }
        // The mixed piece says what « mélange » means.
        assertTrue("« mélange » unexplained: ${rows[2]}", rows[2].contains("pistes d'autres parties"))
    }

    /** SEA-50 (Morceau side): « Insérer après » greyed on a full song says why. */
    @Test
    fun aGreyedInsertSaysWhyInTheMorceauSheet() {
        val p = project(listOf("Intro"), List(SongPart.MAX_PARTS) { SongPart(0) })
        show(p)
        compose.onNodeWithTag("song_section_open_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("part_open_0").performScrollTo().performClick()
        compose.waitForIdle()
        val why = text("part_greyed_why_0")
        assertTrue("no reason under the greyed buttons: $why", why.contains("${SongPart.MAX_PARTS} parties"))
    }

    /** TUTOB-54 (guard): « Quand je fais une copie de Drop, la nouvelle partie est bien une copie de Drop. » */
    @Test
    fun theCopyButtonNamesThePartShown() {
        val p = project(listOf("Groove", "Drop"), listOf(SongPart(0), SongPart(1)))
        show(p, current = 1)
        val said = text("add_part_new_copy")
        assertTrue("the copy names another part: $said", said.contains("copie de B · Drop"))
        assertFalse(said.contains("Groove"))
    }
}
