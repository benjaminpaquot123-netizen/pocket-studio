package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * T12-51 (grave) and T12-57: after « → Pad » or « → Piste », the board's answer and its « Voir » are whole on the screen at
 * once, nothing scrolled, and « Voir » goes where the sound went: the Live for a live pad, the song for a track.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepPlancheBoardTest {
    @get:Rule
    val compose = createComposeRule()

    private var sawLive = 0
    private var sawSong = 0
    private val sel = StemSelection("song", 3, 4 * 48_000L, 12 * 48_000L)
    private val onPad = StemBoardState(message = "« Voix 1 » est sur le pad live 9.", landed = Landing(sel, Landing.Kind.PAD, pad = 8))
    private val onTrack = StemBoardState(
        message = "« Voix 1 » est sur une nouvelle piste audio, à la mesure 5, au début de « Refrain ».",
        placed = 2, landed = Landing(sel, Landing.Kind.TRACK, part = "Refrain"),
    )

    @Test fun aPadInPro() = check(onPad, 1f, 360, BoardTestKit.PRO_GUIDE_HEIGHT_DP, live = 1)

    @Test fun aPadInProLargeText() = check(onPad, 1.3f, 360, BoardTestKit.PRO_GUIDE_HEIGHT_DP, live = 1)

    @Test fun aPadInSimpleLargeText() = check(onPad, 1.3f, 360, 480, live = 1)

    @Test fun aTrackInPro() = check(onTrack, 1f, 360, BoardTestKit.PRO_GUIDE_HEIGHT_DP, song = 1)

    @Test fun aTrackInProLargeText() = check(onTrack, 1.3f, 360, BoardTestKit.PRO_GUIDE_HEIGHT_DP, song = 1)

    /** The largest text of the phone: the message gives way, never « Voir » and « OK ». */
    @Test fun aPadInProLargestText() = check(onPad, 2f, 360, BoardTestKit.PRO_GUIDE_HEIGHT_DP, live = 1)

    @Test fun aTrackInProLargestText() = check(onTrack, 2f, 360, BoardTestKit.PRO_GUIDE_HEIGHT_DP, song = 1)

    @Config(qualifiers = "w640dp-h360dp-land-xxhdpi")
    @Test fun aTrackLyingDownLargestText() = check(onTrack, 2f, 640, 280, song = 1)

    @Config(qualifiers = "w640dp-h360dp-land-xxhdpi")
    @Test fun aPadLyingDown() = check(onPad, 1.3f, 640, 280, live = 1)

    @Config(qualifiers = "w640dp-h360dp-land-xxhdpi")
    @Test fun aTrackLyingDown() = check(onTrack, 1.3f, 640, 280, song = 1)

    private fun check(state: StemBoardState, scale: Float, width: Int, height: Int, live: Int = 0, song: Int = 0) {
        val view = StemBoardView(BoardTestKit.FRAMES)
        val actions = BoardTestKit.Actions()
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme {
                    Box(Modifier.size(width.dp, height.dp).testTag("frame")) {
                        StemBoard(
                            BoardTestKit.ui(), actions, onClose = {}, view = view, onCut = {},
                            onSee = { sawSong++ }, onLive = { sawLive++ },
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.runOnIdle { view.select(sel.stem, sel.startFrame, sel.endFrame) }
        compose.waitForIdle()
        compose.runOnIdle { actions.state.value = state }
        compose.waitForIdle()
        val frame = compose.onNodeWithTag("frame").wholeBox()
        for (tag in listOf("board_message", "board_message_see", "board_message_ok")) {
            // At the largest text a long message scrolls in itself: what is seen of it is what counts.
            val node = compose.onNodeWithTag(tag, useUnmergedTree = true)
            val box = if (tag == "board_message" && scale >= 2f) node.fetchSemanticsNode().boundsInRoot else node.wholeBox()
            assertTrue("$tag $box is not whole in the frame $frame", box.top >= frame.top - 0.5f && box.bottom <= frame.bottom + 0.5f)
            // Squeezed, a button is still « in the frame »: its own height counts too.
            val least = with(compose.density) { (if (tag == "board_message") 16.dp else 36.dp).toPx() }
            assertTrue("$tag is squeezed: $box", box.height >= least)
        }
        compose.onNodeWithTag("board_message_see").performClick()
        compose.runOnIdle { assertEquals("Live, song", live to song, sawLive to sawSong) }
    }
}
