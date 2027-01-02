package com.pocketstudio.app.remix

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.remix.BoardTestKit.wholeBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REMIX-RETOUCHES, R7 (audit remix 12-15, § 6.2): « Chaque bout montre un nom, pas seulement « 1 » : « Voix 1 », « Batterie 2 »… » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class PieceShowsANameTest {
    @get:Rule
    val compose = createComposeRule()

    @Test fun voice() = check(VOCALS_STEM, "Voix")

    @Test fun drums() = check(0, "Batterie")

    private fun check(stem: Int, name: String) {
        val cuts = CutTestKit.cuts(3, stem)
        val model = CutTestKit.model(cuts, stem)
        compose.setContent { CutTestKit.Screen(CutTestKit.Board(cuts), model, 900) }
        compose.waitForIdle()
        for (i in 1..3) {
            val n = compose.onAllNodesWithText("$name $i", substring = true, useUnmergedTree = true).fetchSemanticsNodes().size
            assertTrue("bout $i shows « $name $i »", n >= 1)
        }
    }
}
