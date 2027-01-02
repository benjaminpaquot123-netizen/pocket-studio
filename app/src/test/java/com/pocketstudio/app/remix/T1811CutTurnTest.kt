package com.pocketstudio.app.remix

import androidx.compose.material3.Text
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.SongCuts
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * V2-020: « Je touche « Annuler » après une coupe : cette coupe est défaite, et « Rétablir » la remet. » The song cut
 * apart from the library leaves the project alone: the cut itself lights the bars' ↶ and ↷, with nothing else to draw
 * them again.
 */
@RunWith(RobolectricTestRunner::class)
class T1811CutTurnTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        CutHand.open = null
        CutHand.song = null
    }

    private fun says(text: String) {
        compose.waitForIdle()
        compose.onNodeWithTag("turn").assertTextEquals(text)
    }

    @Test
    fun aCutThatLeavesTheProjectAloneLightsTheBars() {
        // A project without a step, whatever is cut.
        CutHand.song = CutHand.Song({ null }, { 0 }, { false }, { true }, {}, {}, {}, { 0 })
        var opened: CutModel? = null
        val model = CutModel("song", 48_000L * 20, 120.0, 0.0, SongCuts("song"), { CutHand.saving(opened, it) {} }, mode = AutoCut.Phrases)
        opened = model
        CutHand.open = CutHand.Open(model, model::undo, model::redo)
        compose.setContent { Text("${CutHand.undoIsCut()} ${CutHand.redoIsCut()}", Modifier.testTag("turn")) }
        says("false false")
        compose.runOnUiThread { assertTrue("the cut is made", model.cutHere(48_000L * 5)) }
        says("true false")
        compose.runOnUiThread { CutHand.undo() }
        says("false true")
        compose.runOnUiThread { CutHand.redo() }
        says("true false")
    }
}
