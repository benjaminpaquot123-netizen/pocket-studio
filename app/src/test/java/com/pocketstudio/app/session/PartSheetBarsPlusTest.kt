package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.partBarCount
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot COMPO-MODELE, C5: « Le + ajoute une mesure ; doubler se fait par un bouton nommé ×2. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class PartSheetBarsPlusTest {
    @get:Rule val compose = createComposeRule()

    /** Intro ×2, Drop ×2 (two-bar scenes): 4 bars each. */
    private fun song(): Project {
        var p = Project(drums = DrumPattern(steps = 32)).sanitized().addTrack("Basse")!!
        p = p.withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36)))))
        p = p.sanitized().renameScene(0, "Intro").copySceneTo(1).renameScene(1, "Drop")
        return p.copy(song = listOf(SongPart(0, 2), SongPart(1, 2))).sanitized()
    }

    private fun sheet(): () -> Project {
        var p by mutableStateOf(song())
        compose.setContent {
            PocketStudioTheme { partSheetUi(p, 1)?.let { ui -> PartSheet(ui, onIntent = { p = it.applyTo(p, 1) }, close = {}, project = p) } }
        }
        return { p }
    }

    @Test
    fun plusAddsOneBar() {
        val p = sheet()
        assertEquals(4, p().partBarCount(1))
        compose.onNodeWithTag("part_longer").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(5, p().partBarCount(1))
        compose.onNodeWithTag("part_shorter").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(4, p().partBarCount(1))
    }

    @Test
    fun timesTwoDoubles() {
        val p = sheet()
        compose.onNodeWithTag("part_double").performScrollTo().assertTextContains("×2").performClick()
        compose.waitForIdle()
        assertEquals(8, p().partBarCount(1))
    }

    /** C6: « Je peux ajouter une partie Couplet à mon morceau » (the model's side is in PartIntentsTest). */
    @Test
    fun aCoupletFromThePartSheet() {
        val p = sheet()
        compose.onNodeWithTag("part_couplet").performScrollTo().assertTextContains("Couplet", substring = true).performClick()
        compose.waitForIdle()
        assertEquals(3, p().song.size)
        assertEquals("Couplet", p().sceneLabel(p().song.last().scene))
        assertEquals(false, partSheetUi(p(), 1)!!.canAddCouplet)
    }
}
