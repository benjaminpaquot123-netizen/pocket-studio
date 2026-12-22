package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** DIALOG-51: « À l'import, le choix du tempo ne s'affiche que si celui de la chanson diffère de celui du morceau. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RepPlancheImportTest {
    @get:Rule
    val compose = createComposeRule()

    private val set = StemSet(File("boys"), "Boys", 200.0, 0L, SongInfo(bpm = 113.0, firstBeat = 0.2, root = 9, minor = true))

    private fun show(bpm: Double) {
        compose.setContent { PocketStudioTheme { SongImportSheet(set, Project(tempoBpm = bpm), sections = { emptyList() }, put = { _, _ -> }, cancel = {}) } }
        compose.waitForIdle()
    }

    private fun count(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().size

    @Test
    fun theSameTempoAsksNothing() {
        show(113.0)
        assertEquals(0, count("import_tempo_song"))
        assertEquals(0, count("import_tempo_mine"))
        // The rest is still said, not a tempo that changes to itself.
        compose.onNodeWithTag("import_notes").assertTextContains("Ton morceau va s'allonger", substring = true)
        assertTrue(importNotes(set, Project(tempoBpm = 113.0), com.pocketstudio.model.SongImport.defaults(Project(tempoBpm = 113.0))).none { "BPM" in it })
    }

    /** Two tempos that read the same (« 113 BPM » twice) are no choice either. */
    @Test
    fun aTempoThatReadsTheSameAsksNothing() {
        show(113.2)
        assertEquals(0, count("import_tempo_song"))
    }

    @Test
    fun anotherTempoStillAsks() {
        show(120.0)
        assertEquals(1, count("import_tempo_song"))
        assertEquals(1, count("import_tempo_mine"))
    }
}
