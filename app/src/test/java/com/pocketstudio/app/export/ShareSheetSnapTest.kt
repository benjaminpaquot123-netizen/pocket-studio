package com.pocketstudio.app.export

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.mixer.TargetPick
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot FIX-CV19, C1: in Pro at 130 % on a common phone, the share sheet of a loop (partage/130_loop_pro) lost its whole
 * « Volume visé » line: the line, two rows of chips, was one whole line for [snapHeight], so the edge cut it off at its
 * top and left a band of empty room above the pinned row. It now shows its first row, and the rest (the check,
 * « Vidéo », « Autres fichiers ») comes by scrolling.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class ShareSheetSnapTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun proLoopAt130ShowsTheTargetThenTheRestByScrolling() {
        val ui = ShareSheetUi(
            "Mon morceau", seconds = 32, parts = 0, checks = listOf(ShareCheck.NoSong(16)), projectName = "Mon projet 1",
            loop = LoopPick(16, LoopPick.BARS), format = ExportFormat.Wav, target = TargetPick(TargetChoice.OFF),
        )
        compose.setContent {
            com.pocketstudio.app.ui.UiScaled(1.3f) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxSize().background(Neon.Background)) {
                        ShareSheetContent(ui, ShareSheetActions(sendProject = {}), Modifier.background(Neon.Surface))
                    }
                }
            }
        }
        compose.waitForIdle()
        // In sight as the sheet opens, without scrolling: « Volume visé » and its first chips.
        compose.onNodeWithTag("share_target_${TargetChoice.STREAMING.name}").assertIsDisplayed()
        compose.onNodeWithTag("share_target_${TargetChoice.CLUB.name}").assertIsDisplayed()
        // The rest, by scrolling the sheet.
        for (tag in listOf("share_target_${TargetChoice.OFF.name}", "share_checks", "share_video", "share_other")) {
            compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
        }
    }

    /** A whole line made of rows is cut between two of its rows, never inside one. */
    @Test
    fun aWholeLineOfRowsIsCutBetweenItsRows() {
        val stops = SnapStops(listOf(SnapLine(0, 100, true), SnapLine(110, 310, true, rows = listOf(106))))
        // The edge at 270 falls in the second row (106 + 110 = 216 .. 310): cut at that row's top.
        assertEquals(216, snapHeight(stops, 0, 270))
        // The edge at 200 falls in the first row: cut at the line's top, as before.
        assertEquals(110, snapHeight(stops, 0, 200))
        // A whole line without rows: unchanged.
        assertEquals(110, snapHeight(SnapStops(listOf(SnapLine(0, 100, true), SnapLine(110, 310, true))), 0, 270))
    }
}
