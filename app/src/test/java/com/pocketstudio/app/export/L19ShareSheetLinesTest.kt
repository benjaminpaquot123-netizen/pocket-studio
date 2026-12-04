package com.pocketstudio.app.export

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L19: the Mode simple's « Partager » page of a remix whose volume target is not reached: the rights line (LOT-C-1)
 * and the volume's word (LOT-AIDE-1) are both on it (app/screenshots/partage/l19_simple_short.png).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class L19ShareSheetLinesTest {
    @get:Rule
    val compose = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun aRemixShortOfItsTargetSaysBoth() {
        val ui = ShareSheetUi(
            "Mon remix", seconds = 96, parts = 3, checks = emptyList(), projectName = "Mon remix",
            rightsProject = Project(remix = Remix("song", "Boys")), lufs = -12.0, exportLufs = -9.0,
            short = shareShortLine(-12.0, -9.0, 6.0, wholeSong = true),
        )
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize().background(Neon.Background)) {
                    ShareSheetContent(ui, ShareSheetActions(toMixer = null, sendProject = {}), page = true, simple = true)
                }
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("share_short").performScrollTo().assertIsDisplayed()
        // The rights line sits in the footer, under « Partager » (it does not scroll).
        compose.onNodeWithTag("share_rights").assertIsDisplayed()
        compose.waitForIdle()
        captureScreenRoboImage("screenshots/partage/l19_simple_short.png")
    }
}
