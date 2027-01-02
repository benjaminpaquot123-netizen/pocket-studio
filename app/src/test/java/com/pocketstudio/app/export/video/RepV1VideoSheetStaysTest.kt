package com.pocketstudio.app.export.video

import androidx.activity.ComponentActivity
import androidx.activity.ComponentDialog
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.ScaledBottomSheet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog

/**
 * REP-V1-GRAVES, V1-002: Retour while a video is made hid the sheet before the app refused to close it: the sheet
 * stayed, invisible, over the whole screen, and took every touch. Acceptance: « I press Retour while the video is
 * made: the sheet stays with its progress and « Annuler », which answers », and the same for a swipe down and a
 * touch beside the sheet.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepV1VideoSheetStaysTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var run by mutableStateOf(VideoExportUi(running = true, stage = VideoExportUi.Stage.Sound))
    private var open by mutableStateOf(true)
    private var cancels = 0

    private fun video() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    if (open) {
                        VideoSheet(
                            VideoSheetUi(part = "Drop", seconds = 15.0, run = run),
                            VideoSheetActions(cancel = { cancels++; run = VideoExportUi() }, close = { open = false }),
                        )
                    }
                }
            }
        }
        settle()
        compose.onNodeWithTag("video_cancel").assertIsDisplayed()
    }

    private fun settle() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(2_000)
        compose.waitForIdle()
    }

    /** Retour as the phone sends it: to the window in front, the sheet's own. */
    private fun backInTheSheet() {
        compose.runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        settle()
    }

    private fun swipeDown(tag: String) {
        compose.onNodeWithTag(tag).performTouchInput { swipe(Offset(centerX, top + 4f), Offset(centerX, top + 4f + 1_500f), 150) }
        settle()
    }

    private fun touchBeside() {
        compose.onNodeWithContentDescription("Fermer le panneau").performTouchInput { click(Offset(centerX, 8f)) }
        settle()
    }

    private fun staysAndCancelAnswers(gesture: String) {
        assertTrue("$gesture closed the sheet while the video is made", open)
        compose.onNodeWithTag("video_progress").assertIsDisplayed()
        compose.onNodeWithTag("video_cancel").assertIsDisplayed().performClick()
        settle()
        assertEquals("$gesture: « Annuler » does not answer", 1, cancels)
    }

    @Test
    fun backInTheSheetWhileTheVideoIsMadeKeepsIt() {
        video()
        backInTheSheet()
        staysAndCancelAnswers("Retour")
    }

    @Test
    fun backSentToTheStudioWhileTheVideoIsMadeKeepsIt() {
        video()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        settle()
        staysAndCancelAnswers("Retour (studio window)")
    }

    @Test
    fun swipingDownWhileTheVideoIsMadeKeepsIt() {
        video()
        swipeDown("video_sheet")
        staysAndCancelAnswers("a swipe down")
    }

    @Test
    fun touchingBesideWhileTheVideoIsMadeKeepsIt() {
        video()
        touchBeside()
        staysAndCancelAnswers("a touch beside")
    }

    /** The refusal lasts as long as the video is made, no longer: the three gestures close the sheet again. */
    @Test
    fun onceTheVideoStopsRetourClosesTheSheet() {
        video()
        backInTheSheet()
        run = VideoExportUi()
        settle()
        backInTheSheet()
        assertFalse("Retour no longer closes the sheet", open)
    }

    @Test
    fun onceTheVideoStopsASwipeClosesTheSheet() {
        video()
        run = VideoExportUi()
        settle()
        swipeDown("video_sheet")
        assertFalse("a swipe down no longer closes the sheet", open)
    }

    @Test
    fun onceTheVideoStopsATouchBesideClosesTheSheet() {
        video()
        run = VideoExportUi()
        settle()
        touchBeside()
        assertFalse("a touch beside no longer closes the sheet", open)
    }

    /**
     * The brick shared by every sheet from the bottom: Material keeps, for a swipe on a content that scrolls, the
     * close it was first given, so a sheet whose owner's answer changed while it was open was hidden and never closed. The answer of now counts.
     */
    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun aSwipeAsksTheOwnerOfNowNotTheOneOfTheOpening() {
        var owner by mutableStateOf("opening")
        val asked = mutableListOf<String>()
        compose.setContent {
            PocketStudioTheme {
                val now = owner
                ScaledBottomSheet(onDismissRequest = { asked += now }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
                    Box(Modifier.fillMaxWidth().height(300.dp).verticalScroll(rememberScrollState()).testTag("any_sheet"))
                }
            }
        }
        settle()
        owner = "now"
        settle()
        swipeDown("any_sheet")
        assertEquals(listOf("now"), asked)
    }
}
