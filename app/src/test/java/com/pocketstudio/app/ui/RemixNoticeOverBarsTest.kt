package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

/**
 * Remix v37.4, n° 2 (Benjamin's report on v37.3): « Le message "la chanson dépasse" ne cache ni ▶ ni les onglets du
 * bas, et part tout seul ou d'un seul "Compris". » It was a window of its own laid on the thumb's bar: ▶ and the tabs
 * were under it. Replaces NoticeThumbTest's window gravity (Lot REMIX-3, DIALOG-134): the notice stays at the bottom,
 * at the thumb, but just above the bars, in the app's own window.
 */
@RunWith(RobolectricTestRunner::class)
class RemixNoticeOverBarsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @Suppress("UNCHECKED_CAST")
    private fun flow(vm: RhythmViewModel, name: String): MutableStateFlow<String?> =
        RhythmViewModel::class.java.getDeclaredField(name).apply { isAccessible = true }.get(vm) as MutableStateFlow<String?>

    private fun bounds(tag: String): Rect = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    @Test @Config(qualifiers = "w360dp-h800dp")
    fun theCutEndNoticeLeavesPlayAndTabsFreeAndGoesWithOneTap() {
        h.start()
        val said = tr("La chanson dépasse la fin du morceau de %s : sa fin sera coupée.", "1:12")
        compose.runOnIdle { flow(h.vm, "_notice").value = said; flow(h.vm, "_noticeLengthen").value = said }
        compose.waitForIdle()
        assertTrue("no « Compris »", compose.onAllNodesWithTag("notice_close", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        assertFalse("the notice is a window laid over the app (and its bars)", ShadowDialog.getLatestDialog()?.isShowing == true)
        val notice = bounds("notice")
        for (tag in listOf("thumb_play", "tab_Sons")) {
            val b = bounds(tag)
            assertFalse("the notice $notice hides $tag $b", notice.overlaps(b))
        }
        assertTrue("the notice is not at the thumb's reach (bottom half): $notice", notice.center.y > compose.onAllNodesWithTag("thumb_play", useUnmergedTree = true).fetchSemanticsNodes().single().boundsInRoot.top / 2f)
        compose.onNodeWithTag("notice_close", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertNull("one « Compris » does not close it", h.vm.notice.value)
        assertTrue("the notice still shows", compose.onAllNodesWithTag("notice", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
    }

    /**
     * CI 1224 (Emulator smoke, JourneyTest: « nothing tagged starter_wizard »): the card is in the app's window now, so
     * it lay over « Que veux-tu faire ? » too (drawn in the same window) and took the touch on « Nouveau morceau ».
     * Under the home screen the studio is covered: its message waits there.
     */
    @Test @Config(qualifiers = "w360dp-h800dp")
    fun theNoticeLeavesTheHomeScreenFree() {
        h.start(launchChoice = true)
        h.awaitTag("launch_new")
        compose.runOnIdle { flow(h.vm, "_notice").value = tr("Ta chanson est enregistrée.") }
        compose.waitForIdle()
        assertTrue("the notice lies over the home screen", compose.onAllNodesWithTag("notice", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
        compose.onNodeWithTag("launch_new", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        h.awaitTag("starter_wizard")
    }

    /**
     * RemixSongEverywhereTest (CI 1224, shard 1/9): the card stays at the bottom of the screen, over what is there; another
     * tab is another screen, and the message (said for the last one) goes by itself (« part tout seul »).
     */
    @Test @Config(qualifiers = "w360dp-h800dp")
    fun anotherTabTakesTheNoticeAway() {
        h.start()
        compose.runOnIdle { flow(h.vm, "_notice").value = tr("Ta chanson est enregistrée.") }
        compose.waitForIdle()
        assertTrue("no notice", compose.onAllNodesWithTag("notice", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithTag("tab_Sons", useUnmergedTree = true).performClick()  // the song opens on Structure
        compose.waitForIdle()
        assertNull("another tab, the notice stays", h.vm.notice.value)
    }
}
