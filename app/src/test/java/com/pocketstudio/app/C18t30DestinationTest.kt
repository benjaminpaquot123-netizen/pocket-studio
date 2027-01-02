package com.pocketstudio.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.remix.RemixDestinationDialog
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18-remix-26: « Que faire de cette chanson ? » and the projects that cannot be read. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t30DestinationTest {
    @get:Rule val compose = createComposeRule()

    private val set = StemSet(File("build/c18/song"), "Chanson A", 60.0, 1L)
    private fun info(id: String, unreadable: Boolean) = ProjectInfo(id, "Morceau $id", 1L, 120.0, 8, 1, hasRemix = false, unreadable = unreadable)

    @Test
    fun projectsThatCannotBeReadAreNotSaidToBeNone() {
        compose.setContent { PocketStudioTheme { RemixDestinationDialog(set, listOf(info("un", true), info("deux", true)), null, {}, {}, {}) } }
        compose.onAllNodesWithText("Aucun morceau pour l'instant.", substring = true, useUnmergedTree = true).assertCountEquals(0)
        compose.onAllNodesWithText("Tes morceaux sont abîmés", substring = true, useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun aProjectLeftOutOfTheListIsSaid() {
        compose.setContent { PocketStudioTheme { RemixDestinationDialog(set, listOf(info("un", false), info("deux", true)), null, {}, {}, {}) } }
        compose.onNodeWithTag("remix_dest_existing").performClick()
        compose.waitForIdle()
        listOf("Morceau deux", "Ce morceau est abîmé").forEach {
            assertTrue(
                "« Morceau deux » cannot be read, and « $it » is not said",
                compose.onAllNodesWithText(it, substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
            )
        }
    }
}
