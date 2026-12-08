package com.pocketstudio.app.remix

import android.os.SystemClock
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertTextContains
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * REMIX-R, CMA-19 (tour 6, three seats: « separando… », « splitting… 90% », « 분리 중 15% » left waiting): « Quand je
 * sépare une chanson de 40 s, j'attends quelques minutes avec une seule barre et le temps restant. » Reading the song,
 * the model and the tempo were three bars one after the other (two of them going back and forth with no end in
 * sight), and nothing said how long was left. One bar now goes from the reading to the tempo, only forward, and the
 * model's part says the time left.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class RemixOneBarTest {
    @get:Rule
    val compose = createComposeRule()

    private fun bar(): ProgressBarRangeInfo {
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).fetchSemanticsNodes()
        assertEquals("bars on the Remix while it separates", 1, nodes.size)
        return nodes.single().config[SemanticsProperties.ProgressBarRangeInfo]
    }

    @Test
    fun oneBarOnlyForwardFromTheReadingToTheTempoWithTheTimeLeft() {
        val state = mutableStateOf<SeparationState>(SeparationState.Decoding("Ma chanson"))
        compose.setContent { PocketStudioTheme { RemixScreen(RemixUi(true, state.value, emptyList()), RemixActions()) } }
        val seen = mutableListOf<Float>()
        fun step(s: SeparationState) {
            state.value = s
            compose.waitForIdle()
            val b = bar()
            assertNotEquals("a bar with no end in sight ($s)", ProgressBarRangeInfo.Indeterminate, b)
            seen += b.current
        }
        step(SeparationState.Decoding("Ma chanson"))
        // A quarter of the model done in a minute: about three minutes still to go.
        step(SeparationState.Separating("Ma chanson", 0.25f, startedAt = SystemClock.elapsedRealtime() - 60_000))
        compose.onNodeWithTag("remix_progress").assertTextContains("encore environ 3 min", substring = true)
        step(SeparationState.Separating("Ma chanson", 0.9f, startedAt = SystemClock.elapsedRealtime() - 60_000))
        compose.onNodeWithTag("remix_progress").assertTextContains("encore moins d'une minute", substring = true)
        step(SeparationState.Analysing("Ma chanson"))
        assertTrue("the bar went back: $seen", seen.zipWithNext().all { (a, b) -> b > a })
    }
}
