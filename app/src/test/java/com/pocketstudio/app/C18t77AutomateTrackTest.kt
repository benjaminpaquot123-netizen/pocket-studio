package com.pocketstudio.app

import com.pocketstudio.app.rhythm.*
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.InstrumentTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-77 (from the search's own tests): the track « Automatiser un réglage » opens on, once another track is chosen in the same tab. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t77AutomateTrackTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        h.awaitTag(tag)
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun tapTrack(id: Int) {
        h.awaitTag("track_$id")
        compose.onNodeWithTag("track_$id").performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** The channel a volume curve asked for right away lands on, and the channel of the track being worked on. */
    private fun curveAndTrack(switchInTheTab: Boolean): Pair<Int, Int> {
        h.start()
        val (a, b) = h.vm.project.value.tracks.map { it.id }.distinct().takeLast(2)
        tap("tab_Sons")
        if (switchInTheTab) tapTrack(a)
        tapTrack(b)
        tap("tab_Mix")
        h.awaitTag("automation_add")
        compose.onNodeWithTag("automation_add").performScrollTo()
        tap("automation_add")
        h.awaitTag("automation_picker")
        assertEquals("the track being worked on", b, h.vm.selectedTrack.value)
        val shown = InstrumentTrack.mixerChannel(b).let { ch -> listOf(InstrumentTrack.mixerChannel(a), ch) }
            .single { ch -> compose.onNodeWithTag("pick_track_$ch").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Selected) == true }
        return shown to InstrumentTrack.mixerChannel(b)
    }

    @Test
    fun control_thePickerOpensOnTheTrackWorkedOn() = curveAndTrack(false).let { (shown, track) -> assertEquals(track, shown) }

    @Test
    fun thePickerOpensOnTheTrackChosenSinceInTheSameTab() = curveAndTrack(true).let { (shown, track) -> assertEquals(track, shown) }
}
