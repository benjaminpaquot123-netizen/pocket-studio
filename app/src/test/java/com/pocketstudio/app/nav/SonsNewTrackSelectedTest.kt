package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** T12-70 (seat D c): « + Piste » from the drums: the new track is the one selected and shown. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class SonsNewTrackSelectedTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    @Test
    fun aTrackAddedFromTheDrumsIsSelected() {
        h.start()
        compose.onNodeWithTag("tab_Sons").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("sons_Rythme").performScrollTo().performClick()
        compose.waitForIdle()
        val before = h.vm.project.value.tracks.map { it.id }.toSet()
        compose.onNodeWithTag("track_add").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("track_add_bass").performScrollTo().performClick()
        compose.waitForIdle()
        val added = h.vm.project.value.tracks.single { it.id !in before }.id
        assertEquals(added, h.vm.selectedTrack.value)
        // The chip shown selected: only the selected track's chip carries its « Son » button (TrackBar).
        compose.onNodeWithTag("track_sound_$added").assertExists()
    }
}
