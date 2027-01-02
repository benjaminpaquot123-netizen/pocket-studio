package com.pocketstudio.app.instruments

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-75 (C18-rythme-229): « Glisse (808) » switched off to compare, then on again: the time set comes back. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t75GlideTest {
    @get:Rule
    val compose = createComposeRule()

    private var patch by mutableStateOf(SampledPatch(file = "x.wav", name = "808", glide = 0.3f))

    private fun open() = compose.setContent {
        PocketStudioTheme {
            Column { SampledPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 2, sampled = patch, editSampled = { _, t -> patch = t(patch) })) }
        }
    }

    private fun tap(tag: String) { compose.onNodeWithTag(tag).performClick(); compose.waitForIdle() }

    @Test
    fun theGlideTimeComesBackWithTheGlide() {
        open()
        tap("sampled_glide")
        assertEquals("glide off", 0f, patch.glide, 0f)
        tap("sampled_glide")
        assertEquals("the time I had set", 0.3f, patch.glide, 0.001f)
    }

    @Test
    fun control_theOtherSwitchKeepsTheGlideTime() {
        open()
        tap("sampled_loop")
        tap("sampled_loop")
        assertEquals(0.3f, patch.glide, 0.001f)
    }

    /** The time is its own track's and its own sound's: never given to another. */
    @Test
    fun theTimeNeverGoesToAnotherTrackNorSound() {
        var track by mutableStateOf(1)
        compose.setContent {
            PocketStudioTheme {
                Column { InstrumentPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 2, sampled = patch, editSampled = { _, t -> patch = t(patch) }), track) }
            }
        }
        tap("sampled_glide")
        track = 2
        compose.waitForIdle()
        tap("sampled_glide")
        assertEquals("another track", SampledPatch.SLIDE, patch.glide, 0.001f)
        patch = SampledPatch(file = "y.wav", name = "autre")
        track = 1
        compose.waitForIdle()
        tap("sampled_glide")
        assertEquals("another sound", SampledPatch.SLIDE, patch.glide, 0.001f)
        patch = SampledPatch(file = "x.wav", name = "808")
        compose.waitForIdle()
        tap("sampled_glide")
        assertEquals("back on the first one", 0.3f, patch.glide, 0.001f)
    }
}
