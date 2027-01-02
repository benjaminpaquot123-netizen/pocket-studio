package com.pocketstudio.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot F08, DIALOG-18 (grave): « Simple ou Pro ? » on the bench's wide portrait screens (an 8-inch tablet, an unfolded
 * foldable) put its cards side by side across the whole width: the far card was out of the other hand's thumb
 * ([SeatOptions.reachable]). Both cards' centres are now within either thumb there too, as on the phones ([ModeStepThumbTest]).
 */
@RunWith(RobolectricTestRunner::class)
class F08ModeStepThumbWideTest {
    @get:Rule
    val compose = createComposeRule()

    private fun cardsWithinReach(fontScale: Float, tuto: Boolean) {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale)) {
                PocketStudioTheme { ModeStep(choose = {}, back = {}, tuto = tuto) }
            }
        }
        compose.waitForIdle()
        val root = compose.onRoot().getBoundsInRoot()
        val density = compose.density.density
        val w = ((root.right - root.left).value * density).toInt()
        val h = ((root.bottom - root.top).value * density).toInt()
        for (card in listOf("mode_card_simple", "mode_card_pro")) {
            val b = compose.onNodeWithTag(card).getBoundsInRoot()
            val x = (b.left.value + b.right.value) / 2 * density
            val y = (b.top.value + b.bottom.value) / 2 * density
            for (hand in listOf(SeatOptions.Hand.LEFT, SeatOptions.Hand.RIGHT)) {
                assertTrue(
                    "$card (${fontScale * 100} %, tuto=$tuto) at ${(x / density).toInt()},${(y / density).toInt()} dp on " +
                        "${(w / density).toInt()}x${(h / density).toInt()} dp: out of the ${hand.word} thumb",
                    SeatOptions.reachable(hand, x, y, w, h, density),
                )
            }
        }
    }

    @Test @Config(qualifiers = "w600dp-h1006dp-port-hdpi")
    fun tabletBothCardsWithinEitherThumb() = cardsWithinReach(1f, tuto = false)

    @Test @Config(qualifiers = "w600dp-h1006dp-port-hdpi")
    fun tabletTutorialAtBigText() = cardsWithinReach(1.3f, tuto = true)

    @Test @Config(qualifiers = "w690dp-h829dp-port-hdpi")
    fun foldableBothCardsWithinEitherThumb() = cardsWithinReach(1f, tuto = false)

    @Test @Config(qualifiers = "w690dp-h829dp-port-hdpi")
    fun foldableTutorialAtBigText() = cardsWithinReach(1.3f, tuto = true)
}
