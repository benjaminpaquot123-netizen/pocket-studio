package com.pocketstudio.app.sounds

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone « rythme »: a kept sound under a ready-made sound's name. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RythmeSonMemeNomTest {
    @get:Rule
    val compose = createComposeRule()

    private fun nappePlays(keptName: String) {
        val nappe = SoundLibrary.SYNTH.indexOfFirst { it.name == "Nappe" }
        val kept = listOf(SoundLibrary.SYNTH.first { it.category == "Basses" }.copy(name = keptName))
        compose.setContent {
            PocketStudioTheme { SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, kept, current = "Nappe", tag = "synth_sounds", rename = { _, _ -> })) }
        }
        compose.onNodeWithTag("synth_sounds_$nappe").assertIsSelected()
        compose.onNodeWithTag("synth_sounds_rename").assertDoesNotExist()
    }

    /** The ready-made « Nappe » plays: « Renommer » is not there for another sound, the kept « Nappe ». */
    @Test
    fun renameIsNotForTheKeptSoundOfTheSameName() = nappePlays("Nappe")

    @Test
    fun control_noRenameForAReadyMadeSound() = nappePlays("Ma basse")
}
