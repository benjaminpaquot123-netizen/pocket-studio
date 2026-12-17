package com.pocketstudio.app.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

/**
 * Lot REMIX-3, DIALOG-134: « Quand l'avertissement "la fin sera coupée" s'affiche, je le ferme du pouce. »
 * Remix v37.4, n° 2 changed how: the notice is no longer a window pinned to the bottom of the screen (it lay on ▶ and
 * the tabs) but a card of the app's own window that AppRoot sets just above the bars (RemixNoticeOverBarsTest checks
 * the place); here, the card alone: no window of its own, and « Compris » closes it in one tap.
 */
@RunWith(RobolectricTestRunner::class)
class NoticeThumbTest {
    @get:Rule val compose = createComposeRule()

    @Test @Config(qualifiers = "w360dp-h800dp")
    fun theCutEndNoticeIsACardClosedInOneTap() {
        var closed = false
        compose.setContent {
            PocketStudioTheme {
                NoticeDialog("La chanson dépasse la fin du morceau de 1:12 : sa fin sera coupée.", undoFavorite = false, lengthen = true, onClose = { closed = true }, onUndoFavorite = {}, onLengthen = {})
            }
        }
        compose.waitForIdle()
        assertFalse("the notice is a window of its own", ShadowDialog.getLatestDialog()?.isShowing == true)
        compose.onNodeWithTag("notice_close", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertTrue("« Compris » does not close the notice", closed)
    }
}
