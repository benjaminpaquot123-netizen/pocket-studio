package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.*
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-17, V2-210: « J'ouvre les accords d'une partie vide : l'appli dit qu'il n'y a pas encore de notes. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P17NoNotesYetTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun titles(p: Project): List<String> {
        compose.setContent { PocketStudioTheme { SongChordsContent(songChordsUi(p, null, english = false), SongChordsActions()) } }
        return compose.onAllNodesWithText("  ·  ", substring = true, useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { n -> n.config[SemanticsProperties.Text].map { it.text } }.filter { "notes" in it }
    }

    @Test
    fun anEmptyPartSaysItHasNoNotesYet() {
        val titles = titles(Project(drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 2))).sanitized())
        assertEquals("$titles", 1, titles.size)
        assertTrue("$titles", titles[0].endsWith("pas encore de notes"))
    }

    @Test
    fun aPartWithNotesSaysTheyGaveTheChords() {
        val titles = titles(Project(synthNotes = NoteClip(16, listOf(Note(0, 96, 60), Note(0, 96, 64), Note(0, 96, 67))), song = listOf(SongPart(0, 2))).sanitized())
        assertEquals("$titles", 1, titles.size)
        assertTrue("$titles", titles[0].endsWith("trouvés dans tes notes"))
    }

    /** The 303's line is notes too, for who wrote it. */
    @Test
    fun aPartWithA303LineIsNotSaidEmpty() {
        val acid = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = it % 4 == 0) })
        val titles = titles(Project(acid = acid, song = listOf(SongPart(0, 2))).sanitized())
        assertEquals("$titles", emptyList<String>(), titles.filter { it.endsWith("pas encore de notes") })
    }
}
