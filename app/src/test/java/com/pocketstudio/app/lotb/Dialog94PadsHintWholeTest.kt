package com.pocketstudio.app.lotb

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.LiveUi
import com.pocketstudio.app.rhythm.RhythmActions
import com.pocketstudio.app.rhythm.RhythmScreen
import com.pocketstudio.app.rhythm.TransportUi
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * DIALOG-94 (seat t9-25, Turkish, 360 dp at 130 %): « Quand le tuto est ouvert, je peux lire les textes » under the pads.
 * Right after the Tempo sheet closed, the pads' line (« Les pads sonnent… », « Kit ▾ ») stood half under the tutorial's
 * panel, cut in the middle of its words. While the tutorial is on, that line shows whole or not at all (a scroll brings
 * it whole), as the steps' rows already do (T14-TUTO-4).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp", fontScale = 1.3f)
class Dialog94PadsHintWholeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun end() = TutoHints.reset()

    @Test
    fun withTheTutorialOpenThePadsLineIsNeverCutByThePanel() {
        TutoHints.active = true
        var room by mutableStateOf(150.dp)
        compose.setContent {
            PocketStudioTheme {
                // The page's room above the tutorial's panel (it sits in the bottom bar): the page ends where it starts.
                Box(Modifier.fillMaxWidth().height(room)) {
                    RhythmScreen(Project(), TransportUi(), { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions(), simple = true)
                }
            }
        }
        val cut = ArrayList<String>()
        var h = 150
        while (h <= 700) {
            room = h.dp
            compose.waitForIdle()
            for (tag in listOf("pads_hint", "kit_chip")) {
                compose.onAllNodesWithTag(tag).fetchSemanticsNodes().forEach { n ->
                    val c = n.layoutInfo.coordinates
                    val shown = c.boundsInWindow()
                    if (shown.height > 0f && shown.height < c.size.height - 1f) cut += "$tag at ${h}dp: ${shown.height}/${c.size.height}px"
                }
            }
            h += 6
        }
        // Whole (room enough), the line is there to read: the check above is not blind.
        for (tag in listOf("pads_hint", "kit_chip")) assertTrue("$tag not found whole", compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty())
        assertTrue("the pads' line is cut under the panel: $cut", cut.isEmpty())
    }
}
