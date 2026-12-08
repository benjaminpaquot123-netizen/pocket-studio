package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.SemanticsProperties
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongSection
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot F53 (Remix 3): before « Mettre dans mon projet », the import screen says what will happen:
 * the tempo chosen (DIALOG-77), a project made longer (DIALOG-76), a song whose end will be cut (SONS-72).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class F53ImportNotesTest {
    @get:Rule
    val compose = createComposeRule()

    // 200 s at 113 BPM: about 94 bars.
    private val set = StemSet(File("boys"), "Boys", 200.0, 0L, SongInfo(bpm = 113.0, firstBeat = 0.2, root = 9, minor = true))
    private val parts = listOf(SongSection("Intro", 0, 8), SongSection("Couplet", 8, 16))

    private fun show(project: Project) {
        compose.setContent { PocketStudioTheme { SongImportSheet(set, project, sections = { parts }, put = { _, _ -> }, cancel = {}) } }
        compose.waitForIdle()
    }

    private fun notes(): String =
        compose.onNodeWithTag("import_notes").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }

    /** DIALOG-77: « Quand je choisis que la chanson suive mon tempo, le message confirme ce choix-là. » */
    @Test
    fun theTempoChosenIsConfirmed() {
        show(Project(tempoBpm = 120.0))
        compose.onNodeWithTag("import_tempo_mine").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("import_notes").assertTextContains("Boys suivra ton tempo (120 BPM)", substring = true)
        compose.onNodeWithTag("import_tempo_song").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("import_notes").assertTextContains("Ton projet passera à 113 BPM", substring = true)
    }

    /** DIALOG-76: « Quand l'import allonge mon projet, un message me le dit. » */
    @Test
    fun aLongerProjectIsSaid() {
        show(Project(tempoBpm = 120.0))
        compose.onNodeWithTag("import_notes").assertTextContains("Ton morceau va s'allonger", substring = true)
    }

    /** SONS-72: « Quand la chanson choisie est plus longue que le projet, l'appli me dit que la fin sera coupée. » */
    @Test
    fun aSongLongerThanTheProjectSaysItsEndIsCut() {
        show(Project(tempoBpm = 120.0, song = listOf(SongPart(scene = 0, bars = 8))))
        compose.onNodeWithTag("import_notes").assertTextContains("sera coupée", substring = true)
        assertFalse(notes(), notes().contains("allonger"))
    }

    /** SONS-72, the other side: a passage shorter than the project is not said cut. */
    @Test
    fun aPassageThatFitsIsNotSaidCut() {
        show(Project(tempoBpm = 120.0, song = listOf(SongPart(scene = 0, bars = 64))))
        compose.onNodeWithTag("import_passage").performClick()
        compose.waitForIdle()
        assertFalse(notes(), notes().contains("coupée"))
    }
}
