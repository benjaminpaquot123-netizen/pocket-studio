package com.pocketstudio.app.library

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * V26-15 (DIALOG-16, « pas de son 3 s après le départ »): « Quand je touche un son de la bibliothèque, je l'entends ».
 * The robot's own path: the library's « Fête » folder, then its first sound. One touch asks its preview, once, and
 * nothing is placed on the pad.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class V26LibraryTouchHeardTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aTouchOnAPartySoundAsksItsPreview() {
        val heard = mutableListOf<SoundRef>()
        val used = mutableListOf<SoundOption>()
        compose.setContent {
            PocketStudioTheme {
                LibraryScreen(
                    LibraryUi(PacksUi(), target = "le pad 1 (Kick)", startKind = "kick"),
                    LibraryActions(preview = { heard += it }, use = { used += it }),
                )
            }
        }
        compose.onNodeWithTag("library_folder_Fête").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("library_sound_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("one touch, one preview", 1, heard.size)
        assertEquals("a touch only listens", 0, used.size)
    }
}
