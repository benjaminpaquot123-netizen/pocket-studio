package com.pocketstudio.app.synth

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * FIX-T14C: in a right-to-left row the lit chip's « ♪ Son » button sits left of the chip. Its reveal must not
 * fight the chip's (son range, then chip range, then son range…): one placement loop without end froze the screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class TrackBarRevealRtlTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    @Test
    fun soundRevealSettlesRightToLeft() {
        val tracks = (0..5).map { InstrumentTrack(it, listOf("Mélodie", "Basse", "Nappe", "Accords", "Lead", "Arpège")[it]) }
        I18n.lang = Lang.AR
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                PocketStudioTheme {
                    TrackBar(TracksUi(tracks, 3, changeSound = { }, effects = { }, addKind = { _, _ -> }, simple = false))
                }
            }
        }
        repeat(30) { compose.mainClock.advanceTimeByFrame() }
        val settled = RowRevealProbe.writes
        repeat(60) { compose.mainClock.advanceTimeByFrame() }
        val more = RowRevealProbe.writes - settled
        assertTrue("reveal target written $more times after settling (placement loop)", more == 0)
    }
}
