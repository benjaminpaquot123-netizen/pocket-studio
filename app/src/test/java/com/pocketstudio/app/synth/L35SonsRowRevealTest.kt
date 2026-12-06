package com.pocketstudio.app.synth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * LOT-D-5 replay (L35): in Sons, Basse, Sub, Accords and Mélodie came after Batterie, Acid 303, Voix and Remix, off a
 * phone's screen, and the row did not scroll to the track opened. Opening the last track shows its chip whole.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port")
class L35SonsRowRevealTest {
    @get:Rule
    val compose = createComposeRule()

    private fun bounds(tag: String) =
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot

    @Test
    fun theOpenTracksChipIsInSight() {
        I18n.lang = Lang.FR
        val tracks = listOf("Basse", "Sub", "Accords", "Mélodie").mapIndexed { i, n -> InstrumentTrack(i, n) }
        var selected by mutableIntStateOf(0)
        compose.setContent {
            PocketStudioTheme {
                com.pocketstudio.app.ui.SonsHeader(
                    com.pocketstudio.app.ui.AppTab.Synthe,
                    TracksUi(tracks, selected, changeSound = { }, effects = { }),
                    go = { }, audioTracks = 0,
                )
            }
        }
        compose.waitForIdle()
        for (open in tracks.indices.reversed()) {
            compose.runOnIdle { selected = open }
            compose.mainClock.advanceTimeBy(2_000)
            compose.waitForIdle()
            val bar = bounds("track_bar")
            val chip = bounds("track_$open")
            assertTrue("track $open: chip $chip in the row $bar", chip.left >= bar.left - 1f && chip.right <= bar.right + 1f)
        }
    }
}
