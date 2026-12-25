package com.pocketstudio.app.tuto

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Scale
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 14, N8 (lo-fi, seat lotA/a #24-#25): « Montre-moi » of the key step showed the scale first on the song's old root,
 * so the sheet read « Tonalité du morceau : Do · Majeure » while the card asks for Fa. Acceptance: « Montre-moi joue et
 * affiche la tonalité que le texte demande. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T14N8ShowMeKeyTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theDemoHalfWayNamesNoOtherKey() {
        val wanted = Harmony(root = 5, scale = Scale.Major, lock = true)
        // The demonstration's middle frame: the scale chosen, the root still the song's (Do).
        compose.setContent { PocketStudioTheme { TutoKeySheetContent(Harmony(root = 0, scale = Scale.Major), wanted, {}, {}, demo = true) } }
        compose.waitForIdle()
        val now = compose.onNodeWithTag("tuto_key_now", useUnmergedTree = true)
        val shown = now.fetchSemanticsNode().config.toString()
        assertTrue("the sheet names Do as the key: $shown", "Do ·" !in shown)
        compose.onNodeWithTag("tuto_root_0").assertIsNotSelected()
        compose.onNodeWithTag("tuto_scale_Major").assertIsSelected()
    }

    @Test
    fun outsideTheDemoTheSongsKeyIsSaid() {
        val wanted = Harmony(root = 5, scale = Scale.Major, lock = true)
        compose.setContent { PocketStudioTheme { TutoKeySheetContent(Harmony(root = 0, scale = Scale.Major), wanted, {}, {}) } }
        compose.waitForIdle()
        compose.onNodeWithTag("tuto_key_now", useUnmergedTree = true).assertTextContains("Do ·", substring = true)
    }
}
