package com.pocketstudio.app.sounds

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.AnnotatedString
import com.pocketstudio.app.library.ShelfBrowser
import com.pocketstudio.app.library.ShelfBrowserActions
import com.pocketstudio.app.library.ShelfBrowserUi
import com.pocketstudio.app.library.SoundOption
import com.pocketstudio.app.library.SoundRef
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SoundShelves
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot F32 (BIBLIO 2): the kept sounds' browser and its name dialog. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class F32SoundBrowserTest {
    @get:Rule
    val compose = createComposeRule()

    private val hint = "Touche ☆ sur un son"

    @Before
    fun french() {
        I18n.lang = Lang.FR
    }

    /** A dialog's focused field blinks for ever: the clock moves by hand while one is open. */
    private fun settle() {
        repeat(5) { compose.mainClock.advanceTimeBy(200); shadowOf(Looper.getMainLooper()).idle() }
    }

    @Test
    fun dialog84TheStarHintIsOnlySaidWhereTilesHaveAStar() {
        // The ready-made sounds' browser: its tiles have no ☆, so the hint is not said.
        compose.setContent {
            PocketStudioTheme { SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = null, tag = "synth_sounds")) }
        }
        compose.onNodeWithTag("synth_sounds_back").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("synth_sounds_folder_${SoundCategories.SYNTH.first()}").assertExists()
        compose.onAllNodesWithText(hint, substring = true).assertCountEquals(0)
        compose.onAllNodesWithTag("synth_sounds_sound_fav_0").assertCountEquals(0)
    }

    @Test
    fun dialog84TheStarHintStaysWhereEveryTileHasOne() {
        val kit = (0 until 3).map { SoundOption(SoundRef.Kit(it), "Son $it") }
        compose.setContent {
            PocketStudioTheme {
                ShelfBrowser(ShelfBrowserUi(shelves = listOf(SoundShelves.Shelf("kit", "Kit", emptyList(), kit)), kind = "Kick", tag = "b"), ShelfBrowserActions())
            }
        }
        compose.onAllNodesWithText(hint, substring = true).assertCountEquals(1)
        compose.onNodeWithTag("b_folder_kit").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("b_sound_fav_0").assertExists()
    }

    @Test
    fun dialog83AKeptSoundAsksBeforeReplacingAnUnsavedSound() {
        val kept = listOf(SoundLibrary.SYNTH[0].copy(name = "Ma basse"))
        var picked = -1
        compose.setContent {
            PocketStudioTheme {
                SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, kept, current = null, tag = "synth_sounds", pickFavorite = { picked = it }))
            }
        }
        compose.onNodeWithTag("synth_sounds_back").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("synth_sounds_shelf_mine").performClick()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("synth_sounds_fav_0").performClick()
        settle()
        // Nothing replaced yet: the app asks.
        assertEquals(-1, picked)
        compose.onNodeWithTag("synth_sounds_pick_cancel").performClick()
        settle()
        assertEquals(-1, picked)
        compose.onNodeWithTag("synth_sounds_fav_0").performClick()
        settle()
        compose.onNodeWithTag("synth_sounds_pick_ok").performClick()
        settle()
        assertEquals(0, picked)
        compose.mainClock.autoAdvance = true
    }

    @Test
    fun dialog83AKeptSoundOverASoundOfTheListIsPutOnAtOnce() {
        val kept = listOf(SoundLibrary.SYNTH[0].copy(name = "Ma basse"))
        var picked = -1
        compose.setContent {
            PocketStudioTheme {
                SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, kept, current = SoundLibrary.SYNTH[1].name, tag = "synth_sounds", pickFavorite = { picked = it }))
            }
        }
        compose.onNodeWithTag("synth_sounds_back").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("synth_sounds_shelf_mine").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("synth_sounds_fav_0").performClick()
        compose.waitForIdle()
        assertEquals(0, picked)
    }

    @Test
    fun dialog90ATakenNameOffersToReplaceAndKeepsTheTypedName() {
        val kept = listOf(SoundLibrary.SYNTH[0].copy(name = "Ma basse"), SoundLibrary.SYNTH[1].copy(name = "Pluie"))
        var saved: String? = null
        var removed = -1
        compose.setContent {
            PocketStudioTheme {
                SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, kept, current = null, tag = "synth_sounds",
                    deleteFavorite = { removed = it }, saveNamed = { saved = it }, nextName = "Mon son 1"))
            }
        }
        // A text field in a Compose dialog never lets Compose rest under Robolectric (Tour3RenameIdleTest): no implicit
        // wait while the window is open, frames go by instead.
        compose.runWithoutImplicitWait {
            // Below the folders, off the test window: touched through its action.
            compose.runOnUiThread { node("synth_sounds_save").config[SemanticsActions.OnClick].action!!() }
            frames()
            compose.runOnUiThread { node("synth_sounds_name_field").config[SemanticsActions.SetText].action!!(AnnotatedString("Pluie")) }
            frames()
            compose.runOnUiThread { node("synth_sounds_name_ok").config[SemanticsActions.OnClick].action!!() }
            frames()
            // Not kept, nothing removed: the app says the name is taken, offers to replace, the name typed still there.
            assertEquals(null, saved)
            assertEquals(-1, removed)
            assertEquals("Pluie", node("synth_sounds_name_field").config.getOrNull(SemanticsProperties.EditableText)?.text)
            val said = node("synth_sounds_name_taken").config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text }
            assertTrue(said, said.contains("Pluie"))
            compose.runOnUiThread { node("synth_sounds_name_replace").config[SemanticsActions.OnClick].action!!() }
            frames()
            assertEquals(1, removed)
            assertEquals("Pluie", saved)
        }
    }

    private fun node(tag: String): SemanticsNode =
        compose.onAllNodesWithTag(tag).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull() ?: error("$tag absent")

    private fun frames() = repeat(6) {
        compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idle()
    }
}
