package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot F21, DIALOG-52 (tour 5): in « Que faire de … ? » the recommended way was the first card, at the top of the
 * window, out of the thumb's reach. It is now the last one, right above « Annuler », the closest to the thumb.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class F21RecommendedAtThumbTest {
    @get:Rule
    val compose = createComposeRule()

    private val set = StemSet(File("/tmp/stems/f21"), "Ma chanson", 214.0, 0L, SongInfo(98.0, 0.25, 9, true))

    @Test
    fun theRecommendedWayIsTheLowestChoice() {
        compose.setContent {
            PocketStudioTheme {
                RemixDestinationDialog(
                    set, listOf(ProjectInfo("p1", "Mon morceau", 0L, 120.0, 4, 2, hasRemix = false)), "p1",
                    onWay = {}, onProject = {}, onDismiss = {},
                )
            }
        }
        val build = compose.onNodeWithTag("remix_dest_build").assertIsDisplayed().getBoundsInRoot()
        val back = compose.onNodeWithTag("remix_dest_back").assertIsDisplayed().getBoundsInRoot()
        listOf("remix_dest_new", "remix_dest_existing").forEach { other ->
            val o = compose.onNodeWithTag(other).assertIsDisplayed().getBoundsInRoot()
            assertTrue("« Conseillé » (${build.top}) under « $other » (${o.bottom})", build.top >= o.bottom)
        }
        assertTrue("« Conseillé » right above « Annuler »", build.bottom <= back.top)
        com.github.takahirom.roborazzi.captureScreenRoboImage("build/f21/remix_dest.png", roborazziOptions = com.github.takahirom.roborazzi.RoborazziOptions(taskType = com.github.takahirom.roborazzi.RoborazziTaskType.Record))
    }
}
