package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import com.pocketstudio.model.tuto.TutoMapBlock
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, N13: in Arabic (right to left) the map's parts run from the right; its energy curve ran from the left, so a
 * loud Drop drawn under the quiet Intro. The curve follows the blocks: high where the loud part is, in both directions.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T11N13MapCurveRtlTest {
    @get:Rule
    val compose = createComposeRule()

    private var acid = androidx.compose.ui.graphics.Color.Unspecified

    /** Lit pixels in the curve's top third, on its (left, right) half. */
    private fun highHalves(): Pair<Int, Int> {
        val img = compose.onNode(hasTestTag("tuto_map_curve"), useUnmergedTree = true).captureToImage().toPixelMap()
        var left = 0; var right = 0
        for (y in 0 until img.height / 3) for (x in 0 until img.width) {
            val c = img[x, y]
            val a = acid
            if (kotlin.math.abs(c.red - a.red) + kotlin.math.abs(c.green - a.green) + kotlin.math.abs(c.blue - a.blue) < 0.15f) { if (x < img.width / 2) left++ else right++ }
        }
        return left to right
    }

    @Test
    fun curveRunsWithTheBlocks() {
        // Quiet Intro first, loud Drop second.
        val blocks = listOf(TutoMapBlock("Intro", 8, 0f), TutoMapBlock("Drop", 8, 1f))
        var dir by mutableStateOf(LayoutDirection.Ltr)
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides dir) { PocketStudioTheme { acid = com.pocketstudio.ui.Neon.Acid; SongMap(blocks) } }
        }
        compose.waitForIdle()
        val (ll, lr) = highHalves()
        assertTrue("left to right: the Drop's height on the right ($ll left, $lr right)", lr > 10 * ll)
        dir = LayoutDirection.Rtl
        compose.waitForIdle()
        val (rl, rr) = highHalves()
        assertTrue("right to left: the Drop's height on the left, where its block is ($rl left, $rr right)", rl > 10 * rr)
    }
}
