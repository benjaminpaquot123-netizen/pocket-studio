package com.pocketstudio.app.remix

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** T17-106: « J'ouvre un autre morceau : l'atelier quitté dans l'ancien n'y revient pas ». */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class RepT17RemixWorkshopTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private var studio by mutableStateOf(true)
    private val context: Context get() = RuntimeEnvironment.getApplication()

    /** AppRoot's frame: the tabs' saved state outlives the studio, as when « Mes projets » opens another one. */
    private fun openTheWorkshop() {
        CurrentProject.set(context, "one")
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder())
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 3)
        val set = WorkshopTestKit.song(tmp.newFolder(), "a", "Chanson A")
        compose.setContent {
            PocketStudioTheme {
                val tabs = rememberSaveableStateHolder()
                if (studio) tabs.SaveableStateProvider("Audio") {
                    RemixScreen(RemixUi(true, SeparationState.Idle, listOf(set)), RemixActions(board = board))
                }
            }
        }
        compose.onNodeWithTag("workshop_door_a").performScrollTo().performClick()
        compose.onNodeWithTag("workshop").assertExists()
    }

    private fun leaveAndComeBack(project: String) {
        studio = false
        compose.waitForIdle()
        CurrentProject.set(context, project)
        studio = true
        compose.waitForIdle()
    }

    @Test
    fun anotherSongOpensWithoutTheOldWorkshop() {
        openTheWorkshop()
        leaveAndComeBack("two")
        compose.onNodeWithTag("workshop").assertDoesNotExist()
        compose.onNodeWithTag("remix_start").assertExists()
        // Nor later, back in the first one: it was left for good; and it opens in the new one.
        compose.onNodeWithTag("workshop_door_a").performScrollTo().performClick()
        compose.onNodeWithTag("workshop").assertExists()
    }

    /** The same project (another tab, the other mode): the workshop is where it was left. */
    @Test
    fun theSameSongFindsItsWorkshopAgain() {
        openTheWorkshop()
        leaveAndComeBack("one")
        compose.onNodeWithTag("workshop").assertExists()
    }
}
