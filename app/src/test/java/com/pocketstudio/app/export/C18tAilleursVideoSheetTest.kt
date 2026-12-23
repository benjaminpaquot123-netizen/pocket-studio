package com.pocketstudio.app.export

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import com.pocketstudio.app.export.video.VideoExportUi
import com.pocketstudio.app.export.video.VideoSheet
import com.pocketstudio.app.export.video.VideoSheetActions
import com.pocketstudio.app.export.video.VideoSheetUi
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-AILLEURS Y4: the video's sheet stays while the video is made. Green on the base: point set aside. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xhdpi")
class C18tAilleursVideoSheetTest {
    @get:Rule val compose = createComposeRule()

    /** How many times the sheet asked to close after a swipe down. */
    private fun closedBySwipe(running: Boolean): Int {
        var closed = 0
        compose.setContent {
            PocketStudioTheme { VideoSheet(VideoSheetUi("Drop", 20.0, run = VideoExportUi(running = running)), VideoSheetActions(close = { closed++ })) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("video_sheet").assertIsDisplayed()
        compose.onNodeWithTag("video_sheet").performTouchInput { swipeDown(startY = 5f, endY = height * 3f, durationMillis = 120) }
        compose.waitForIdle()
        return closed
    }

    @Test
    fun theVideoSheetStaysWhileTheVideoIsMade() = assertEquals(0, closedBySwipe(running = true))

    @Test
    fun controlTheVideoSheetClosesWhenNothingRuns() = assertEquals(1, closedBySwipe(running = false))
}
