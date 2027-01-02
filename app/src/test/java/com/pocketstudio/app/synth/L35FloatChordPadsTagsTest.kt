package com.pocketstudio.app.synth

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * REV-39 (L35): the keyboard that follows, in chord pads mode, drew its pads with the same test tags as the
 * pads of the « Clavier » card (« chord_pads », « chord_pad_N » twice on screen). Each tag is now said once.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h700dp")
class L35FloatChordPadsTagsTest {
    @get:Rule
    val compose = createComposeRule()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }

    @Test
    fun theFollowingChordPadsHaveTheirOwnTags() {
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(
                    Project().synth, 4, SynthActions(),
                    browser = com.pocketstudio.app.sounds.SoundBrowserUi(
                        com.pocketstudio.model.SoundCategories.SYNTH, com.pocketstudio.model.SoundLibrary.SYNTH, emptyList(),
                        current = com.pocketstudio.model.SoundLibrary.SYNTH[1].name,
                    ),
                )
            }
        }
        idle()
        compose.onNodeWithTag("chord_pads_switch", useUnmergedTree = true).performScrollTo().performClick()
        idle()
        repeat(2) {
            compose.onNodeWithTag("sounds_save").performScrollTo()
            idle()
        }
        assertTrue("the keyboard that follows", compose.onAllNodesWithTag("float_keyboard", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        val tags = compose.onAllNodes(hasAnyTag(), useUnmergedTree = true).fetchSemanticsNodes()
            .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }
        val twice = tags.groupingBy { it }.eachCount().filter { it.value > 1 }.keys.filter { it.startsWith("chord_pad") }
        assertEquals("chord pad tags said twice", emptyList<String>(), twice.sorted())
        assertTrue("the following pads are there", tags.any { it.startsWith("float_chord_pad_") })
    }

    private fun hasAnyTag() = androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag)
}
