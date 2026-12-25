package com.pocketstudio.app.session

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Scale
import com.pocketstudio.model.allScenes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** C18T-N12, V2-002: « Accords du morceau » left by « retour » while other chords are being tried asks what to do with them. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18tN12ChordsAskTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private var open by mutableStateOf(true)

    private fun shown(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.addSongPart(0)
        val c = NoteClip(steps = 16, notes = listOf(60, 64, 67).map { Note(0, 16 * NoteClip.TICKS_PER_STEP, it) })
        vm.session.edit { p ->
            p.copy(scenes = p.allScenes.map { it.copy(synthNotes = c) }, synthNotes = c, style = "house", harmony = Harmony(0, Scale.Major))
        }
        compose.setContent { PocketStudioTheme { if (open) SongChordsRoute(vm, close = { open = false }) } }
        compose.waitForIdle()
        return vm
    }

    private fun RhythmViewModel.notes() = project.value.synthNotes.notes.map { it.pitch }.sorted()

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun back() {
        Espresso.pressBack()
        compose.waitForIdle()
    }

    /** Tries « Sad », then « retour »: the question is there, the chords still heard. */
    private fun triedThenBack(): RhythmViewModel {
        val vm = shown()
        touch("song_progression_Sad")
        assertNotEquals(listOf(60, 64, 67), vm.notes())
        val tried = vm.notes()
        back()
        compose.onNodeWithTag("song_chords_ask").assertExists("« retour » with chords being tried must ask")
        assertEquals(tried, vm.notes())
        return vm
    }

    @Test
    fun backAsksAndKeepingKeepsThem() {
        val vm = triedThenBack()
        val tried = vm.notes()
        val depth = vm.session.undoDepth
        touch("song_chords_ask_keep")
        assertEquals(false, open)
        assertEquals(tried, vm.notes())
        assertEquals("one step to undo", depth + 1, vm.session.undoDepth)
    }

    @Test
    fun backAsksAndRefusingPutsTheOldOnesBack() {
        val vm = triedThenBack()
        val depth = vm.session.undoDepth
        touch("song_chords_ask_drop")
        assertEquals(false, open)
        assertEquals(listOf(60, 64, 67), vm.notes())
        assertEquals(depth, vm.session.undoDepth)
    }

    /** « retour » on the question itself: back to the sheet, still trying. */
    @Test
    fun leavingTheQuestionGoesBackToTheSheet() {
        val vm = triedThenBack()
        val tried = vm.notes()
        back()
        compose.onNodeWithTag("song_chords_ask").assertDoesNotExist()
        compose.onNodeWithTag("song_chords_apply").assertExists()
        assertEquals(true, open)
        assertEquals(tried, vm.notes())
    }

    /** Witness: nothing tried, « retour » closes at once. */
    @Test
    fun withNothingTriedBackJustCloses() {
        val vm = shown()
        back()
        compose.onNodeWithTag("song_chords_ask").assertDoesNotExist()
        assertEquals(false, open)
        assertEquals(listOf(60, 64, 67), vm.notes())
    }
}
