package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * V2-019: « À la taille 130 %, je vois la courbe et au moins un bout à cocher dans la découpe. »
 * V2-059: « En très grands caractères, je vois et je coche au moins un bout. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class T1803BoutsVisiblesTest {
    @get:Rule
    val compose = createComposeRule()

    private fun seenAndTicked(widthDp: Int, heightDp: Int, scale: Float) {
        val cuts = CutTestKit.cuts(6)
        val model = CutTestKit.model(cuts)
        compose.setContent { T1803Kit.Screen(CutTestKit.Board(cuts), model, heightDp, scale, widthDp) }
        compose.waitForIdle()
        val tags = listOf("cut_wave", "cut_piece_0", "cut_piece_play_0", "cut_to_pads", "cut_to_track", "cut_to_live")
        val room = "$widthDp x $heightDp at $scale"
        assertEquals(room, emptyList<String>(), tags.mapNotNull { T1803Kit.hidden(compose, it) })
        compose.onNodeWithTag("cut_piece_0").performClick().assertIsOn()
        assertEquals("$room, one piece ticked", emptyList<String>(), tags.mapNotNull { T1803Kit.hidden(compose, it) })
        assertEquals(listOf(0), model.chosen)
    }

    @Test
    fun at130OnANarrowShortPhone() = seenAndTicked(360, 450, 1.3f)

    @Test
    fun at130OnAShortPhone() = seenAndTicked(411, 450, 1.3f)

    @Test
    fun at130OnATallerPhone() = seenAndTicked(392, 700, 1.3f)

    @Test
    fun inVeryLargeTextOnANarrowShortPhone() = seenAndTicked(360, 430, 2f)

    @Test
    fun inVeryLargeTextOnAShortPhone() = seenAndTicked(411, 430, 2f)

    @Test
    fun inVeryLargeTextOnATallerPhone() = seenAndTicked(392, 690, 2f)
}
