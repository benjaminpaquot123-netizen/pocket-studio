package com.pocketstudio.app.remix

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot REMIX-BANC-V36, DIALOG-57: « La progression du téléchargement se voit et TalkBack la dit. » The progress line
 * changed in silence: TalkBack said nothing until the user went looking for it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class RemixProgressSpokenTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun reset() = SeparationJob.set(SeparationState.Idle)

    @Test
    fun theProgressIsALiveRegion() {
        SeparationJob.set(SeparationState.DownloadingModel(0.3f, "Ma chanson"))
        compose.setContent {
            PocketStudioTheme {
                val state by SeparationJob.state.collectAsState()
                RemixScreen(RemixUi(true, state, emptyList(), home = true), RemixActions())
            }
        }
        val node = compose.onNodeWithTag("remix_progress", useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(LiveRegionMode.Polite, node.config.getOrNull(SemanticsProperties.LiveRegion))
    }
}
