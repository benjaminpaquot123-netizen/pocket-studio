package com.pocketstudio.app.sounds

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot BIBLIO-2, DIALOG-84: « touche ☆ sur un son » is said only where the tiles have a ☆. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Biblio2StarHintTest {
    @get:Rule
    val compose = createComposeRule()

    private val hint = "Touche ☆ sur un son"

    @Before
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    fun dialog84NoStarHintWhereTheTilesHaveNoStar() {
        compose.setContent {
            PocketStudioTheme { SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = null, tag = "synth_sounds")) }
        }
        compose.onNodeWithTag("synth_sounds_back").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("synth_sounds_folder_${SoundCategories.SYNTH.first()}").assertExists()
        compose.onAllNodesWithText(hint, substring = true).assertCountEquals(0)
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
        compose.onAllNodesWithTag("b_sound_fav_2").assertCountEquals(1)
    }
}
