package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import com.pocketstudio.separation.Demucs
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REMIX-RETOUCHES, R1 (retour 12-15): « En Pro, Guide ouvert, sur un téléphone de 640 dp de haut, je lis en entier
 * Voix, Batterie, Basse et Reste sur le tableau des pistes. » Each track keeps at least 48 dp and its name lies wholly in
 * its own track: the next one never covers it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h640dp-xxhdpi")
class BoardNamesReadableTest {
    @get:Rule
    val compose = createComposeRule()

    @Test fun atTheNormalSize() = check(1f)

    @Test fun atTheLargeText() = check(1.3f)

    private fun check(scale: Float) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme {
                    Box(Modifier.size(411.dp, BoardTestKit.PRO_GUIDE_HEIGHT_DP.dp)) {
                        StemBoard(BoardTestKit.ui(), BoardTestKit.Actions(), onClose = {}, onCut = {})
                    }
                }
            }
        }
        compose.waitForIdle()
        val px = compose.density.density
        Demucs.STEMS.forEachIndexed { i, stem ->
            val name = StemStore.label(stem)
            val track = compose.onNodeWithTag("board_track_$i").wholeBox()
            val label = compose.onNodeWithText(name, useUnmergedTree = true).wholeBox()
            assertTrue("$scale $name: track ${track.height / px} dp", track.height / px >= 47.5f)
            assertTrue(
                "$scale $name: label ${label.top}..${label.bottom}, track ${track.top}..${track.bottom}",
                label.top >= track.top - 0.5f && label.bottom <= track.bottom + 0.5f,
            )
        }
    }
}
