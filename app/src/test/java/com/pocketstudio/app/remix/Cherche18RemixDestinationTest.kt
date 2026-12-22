package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): « Que faire de cette chanson ? » and the projects it leaves out. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixDestinationTest {
    @get:Rule val compose = createComposeRule()

    private val set = StemSet(File("build/c18/song"), "Chanson A", 60.0, 1L)
    private fun info(id: String, unreadable: Boolean) = ProjectInfo(id, "Morceau $id", 1L, 120.0, 8, 1, hasRemix = false, unreadable = unreadable)

    @Test
    fun projectsThatCannotBeReadAreNotSaidToBeNone() {
        compose.setContent { PocketStudioTheme { RemixDestinationDialog(set, listOf(info("un", true), info("deux", true)), null, {}, {}, {}) } }
        compose.onAllNodesWithText("Aucun morceau pour l'instant.", substring = true, useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun aProjectLeftOutOfTheListIsSaid() {
        compose.setContent { PocketStudioTheme { RemixDestinationDialog(set, listOf(info("un", false), info("deux", true)), null, {}, {}, {}) } }
        compose.onNodeWithTag("remix_dest_existing").performClick()
        compose.waitForIdle()
        val said = listOf("Morceau deux", "illisible", "abîmé", "pas pu être lu")
        assertTrue(
            "« Morceau deux » cannot be read: missing from the list, and not one word about it",
            said.any { compose.onAllNodesWithText(it, substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() },
        )
    }

    private fun lineOf(usedBy: List<String>) {
        val playing = ProjectInfo("un", "Morceau un", 1L, 120.0, 8, 1, hasRemix = true, unreadable = false)
        compose.setContent { PocketStudioTheme { RemixDestinationDialog(set.copy(usedBy = usedBy), listOf(playing), null, {}, {}, {}) } }
        compose.onNodeWithTag("remix_dest_existing").performClick()
        compose.waitForIdle()
    }

    @Test
    fun aProjectThatPlaysThisVerySongIsNotSaidToLoseIt() {
        lineOf(listOf("Morceau un"))
        compose.onAllNodesWithText("a déjà une chanson : elle sera remplacée", substring = true, useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun aProjectThatPlaysAnotherSongIsSaidToLoseIt() {
        lineOf(emptyList())
        compose.onAllNodesWithText("a déjà une chanson : elle sera remplacée", substring = true, useUnmergedTree = true).assertCountEquals(1)
    }
}
