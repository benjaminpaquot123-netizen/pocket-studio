package com.pocketstudio.app.live

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V2-035: « Je touche « ■ Tout » pendant la musique : le bouton montre que l'arrêt attend, jusqu'à l'arrêt. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1807StopAllWaitsTest {
    @get:Rule
    val compose = createComposeRule()

    private val p = Project(drums = DrumPattern().toggle(0, 0), tracks = listOf(InstrumentTrack(1, "Basse"))).sanitized()

    private fun said(grid: LiveState, playing: Boolean = true): String? {
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(p, grid, clock = 5, playing = playing), LiveActions()) } }
        compose.waitForIdle()
        return compose.onNodeWithTag("live_stop_all").fetchSemanticsNode().config.getOrElseNullable(SemanticsProperties.StateDescription) { null }
    }

    @Test
    fun theStopOfAllThatWaitsIsShown() = assertEquals(tr("en attente"), said(LiveState.on(0).armed(LiveSlots.ALL, -1)))

    @Test
    fun aLaunchThatWaitsIsNoStop() = assertEquals(null, said(LiveState.on(0).armed(LiveSlots.ALL, 0)))

    @Test
    fun oneTracksStopIsNotTheStopOfAll() = assertEquals(null, said(LiveState.on(0).armed(LiveSlots.mask(LiveSlots.DRUMS), -1)))

    @Test
    fun onceStoppedItWaitsNoMore() = assertEquals(null, said(LiveState.on(0).armed(LiveSlots.ALL, -1), playing = false))
}
