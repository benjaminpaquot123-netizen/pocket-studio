package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.ui.fittedTo
import com.pocketstudio.app.ui.routeControl
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongImport
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot T18-15: V2-092 (« Nouveau morceau » when a song is sent), C18-remix-189 (the key said) and C18-notes-20 (a button learnt). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1815ImportTest {
    @get:Rule val compose = createComposeRule()

    private val info = SongInfo(bpm = 113.0, firstBeat = 0.2, root = 9, minor = true)
    private var put = 0
    private var made = 0

    private fun show(new: Boolean) {
        val set = StemSet(File("boys"), "Boys", 200.0, 0L, info)
        compose.setContent {
            PocketStudioTheme {
                SongImportSheet(
                    set, Project(name = "Matin", tempoBpm = 120.0), sections = { emptyList() }, put = { _, _ -> put++ }, cancel = {},
                    toNew = { made++; Unit }.takeIf { new },
                )
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun aSongSentCanGoIntoANewSong() {
        show(true)
        // As before when nothing is touched: the open song.
        compose.onNodeWithTag("import_here").assertIsDisplayed().assertIsSelected()
        compose.onNodeWithTag("import_new").assertIsDisplayed().assertIsNotSelected().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("import_new").assertIsSelected()
        // What only the open song asks is no longer asked.
        compose.onNodeWithTag("import_tempo_mine").assertDoesNotExist()
        compose.onNodeWithTag("import_whole").assertDoesNotExist()
        compose.onNodeWithTag("import_go").performClick()
        // Touched twice, one song.
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        assertEquals("a new song, once", 1, made)
        assertEquals("nothing in the open song", 0, put)
    }

    @Test
    fun theOpenSongStaysTheChoiceMade() {
        show(true)
        compose.onNodeWithTag("import_new").performClick()
        compose.onNodeWithTag("import_here").performClick()
        compose.onNodeWithTag("import_go").performClick()
        compose.waitForIdle()
        assertEquals(1, put)
        assertEquals(0, made)
    }

    /** From the home screen, where the song goes was just asked: not asked again. */
    @Test
    fun fromTheHomeScreenNothingChanges() {
        show(false)
        compose.onNodeWithTag("import_new").assertDoesNotExist()
        compose.onNodeWithTag("import_here").assertDoesNotExist()
        compose.onNodeWithTag("import_whole").performScrollTo().assertIsDisplayed()
    }

    // --- C18-remix-189 ----------------------------------------------------------------------------

    @Test
    fun aKeyNotTakenIsNotSaid() {
        assertEquals(listOf("113 BPM"), fittedTo(info, SongImport(takeTempo = true, setKey = false)))
        assertEquals(listOf("113 BPM", info.keyLabel), fittedTo(info, SongImport(takeTempo = true, setKey = true)))
    }

    // --- C18-notes-20 -----------------------------------------------------------------------------

    @Test
    fun aButtonBeingLearntIsLearntEvenWhenTheAppUsesIt() {
        var learnt = false
        var used = false
        routeControl(learning = true, taken = { used = true; true }) { learnt = true }
        assertTrue("the button is learnt", learnt)
        assertFalse("and does nothing else meanwhile", used)
        learnt = false
        routeControl(learning = false, taken = { true }) { learnt = true }
        assertFalse(learnt)
        routeControl(learning = false, taken = { false }) { learnt = true }
        assertTrue(learnt)
    }
}
