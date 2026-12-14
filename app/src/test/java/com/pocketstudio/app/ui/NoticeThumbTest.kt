package com.pocketstudio.app.ui

import android.view.Gravity
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

/**
 * Lot REMIX-3, DIALOG-134: « Quand l'avertissement "la fin sera coupée" s'affiche, je le ferme du pouce. »
 * The notice window sits at the bottom of the screen, its « Compris » in reach of the thumb, not in the middle of a tall phone.
 */
@RunWith(RobolectricTestRunner::class)
class NoticeThumbTest {
    @get:Rule val compose = createComposeRule()

    @Test @Config(qualifiers = "w360dp-h800dp")
    fun theCutEndNoticeSitsAtTheBottomInReachOfTheThumb() {
        compose.setContent {
            PocketStudioTheme {
                NoticeDialog("La chanson dépasse la fin du morceau de 1:12 : sa fin sera coupée.", undoFavorite = false, lengthen = true, onClose = {}, onUndoFavorite = {}, onLengthen = {})
            }
        }
        compose.waitForIdle()
        val dialog = ShadowDialog.getLatestDialog()
        assertNotNull("no notice window", dialog)
        val gravity = dialog!!.window!!.attributes.gravity and Gravity.VERTICAL_GRAVITY_MASK
        assertEquals("the notice is not at the bottom of the screen (gravity $gravity)", Gravity.BOTTOM, gravity)
    }
}
