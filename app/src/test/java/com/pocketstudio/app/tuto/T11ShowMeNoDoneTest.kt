package com.pocketstudio.app.tuto

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Scale
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11 (seat Ca, screen 18): « Montre-moi n'affiche jamais « Réussi » pendant la démo. » The demonstration set the
 * key in the sheet, which said « Done! The song's colour is chosen. » before the tutorial put it back as it was.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T11ShowMeNoDoneTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theDemoReachingTheKeyIsNotSaidDone() {
        val wanted = Harmony(root = 5, scale = Scale.Phrygian, lock = true)
        compose.setContent { PocketStudioTheme { TutoKeySheetContent(wanted, wanted, {}, {}, demo = true) } }
        compose.waitForIdle()
        assertFalse("« Réussi » said during the demonstration", compose.onAllNodesWithTag("tuto_key_done", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
    }
}
