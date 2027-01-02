package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot ACID-REMIX-1, DIALOG-55: « Quand je veux réutiliser une chanson déjà séparée, le bouton « Utiliser cette
 * chanson » est à portée du pouce. » On the home's Remix, the song's « Faire un morceau avec cette chanson » sat
 * in its card at the top of the screen; it is now in the thumb row, in the screen's lower third, under
 * « Choisir une chanson ». The card keeps « Autres choix… ».
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class AcidRemix1BuildAtThumbTest {
    @get:Rule
    val compose = createComposeRule()

    private val set = StemSet(File("/tmp/stems/dialog55"), "Ma chanson", 214.0, 0L, SongInfo(98.0, 0.25, 9, true))

    @Test
    fun theSeparatedSongIsUsedFromTheThumb() {
        var built = 0
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(true, SeparationState.Idle, listOf(set), home = true), RemixActions(buildSong = { built++ })) }
        }
        compose.waitForIdle()
        val root = compose.onRoot().getBoundsInRoot()
        compose.onAllNodesWithTag("build_${set.id}").assertCountEquals(1)
        val build = compose.onNodeWithTag("build_${set.id}").assertIsDisplayed().getBoundsInRoot()
        val third = root.top + (root.bottom - root.top) * 2 / 3
        assertTrue("the button in the screen's lower third (${build.top} vs $third)", build.top >= third)
        assertTrue("the button whole on screen (${build.bottom} of ${root.bottom})", build.bottom <= root.bottom)
        val pick = compose.onNodeWithTag("remix_pick_thumb").assertIsDisplayed().getBoundsInRoot()
        assertTrue("« Choisir une chanson » above it, not on it (${pick.bottom} vs ${build.top})", pick.bottom <= build.top)
        compose.onNodeWithTag("use_${set.id}").assertIsDisplayed()
        compose.onNodeWithTag("build_${set.id}").performClick()
        assertEquals(1, built)
        com.github.takahirom.roborazzi.captureScreenRoboImage("build/acid-remix-1/remix_home.png", roborazziOptions = com.github.takahirom.roborazzi.RoborazziOptions(taskType = com.github.takahirom.roborazzi.RoborazziTaskType.Record))
    }

    /** The model away: the thumb row offers its download, the song's button stays in its card (one only). */
    @Test
    fun withoutTheModelTheButtonStaysInTheCard() {
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(false, SeparationState.Idle, listOf(set), home = true), RemixActions()) }
        }
        compose.waitForIdle()
        compose.onAllNodesWithTag("build_${set.id}").assertCountEquals(1)
        val build = compose.onNodeWithTag("build_${set.id}").getBoundsInRoot()
        val card = compose.onNodeWithTag("stems_${set.id}").getBoundsInRoot()
        assertTrue("the button in the song's card", build.top >= card.top && build.bottom <= card.bottom)
    }
}
