package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Lot F50 (Découpe): what is seen on arrival on « Découper » (CMA-11) and a touch on a phrase's block in the waveform
 * (CMA-14).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-xxhdpi")
class CutF50Test {
    @get:Rule
    val compose = createComposeRule()

    private val frames = 60L * BOARD_RATE
    private val bar = 4 * 24_000L

    private class Shown(private val cuts: SongCuts) : StemBoardActions by NoStemBoardActions {
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = cuts
    }

    private fun show(height: Int, mode: AutoCut): CutModel {
        val cuts = SongCuts("song", listOf(StemCuts(VOCALS_STEM, (0 until 6).map { CutPiece(it * 4 * bar, (it * 4 + 3) * bar) }, auto = "Phrases")))
        val ui = StemBoardUi("song", "Ma chanson", frames, 120.0, 0.0, StemPeakSource { StemPeaks.of(frames, 1) { _, n -> FloatArray(n) { 0.5f } } }, peaksContext = EmptyCoroutineContext)
        lateinit var model: CutModel
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(height.dp)) {
                    model = remember { CutModel("song", frames, 120.0, 0.0, cuts, mode = mode) }
                    CutScreen(ui, remember { Shown(cuts) }, onClose = {}, model = model)
                }
            }
        }
        compose.waitForIdle()
        return model
    }

    /**
     * CMA-14 (garde): a touch on a phrase's number in the waveform chooses it and « Sur les pads » comes on. On the curve
     * itself it chooses nothing any more (lot P-10, V1-158: « Je touche la courbe : seule la ligne orange bouge, aucun bout
     * n'est coché. »).
     */
    @Test
    fun aTouchOnAPhraseChoosesItAndLightsThePads() {
        val model = show(800, AutoCut.Phrases)
        assertEquals(emptyList<Int>(), model.chosen.toList())
        compose.onNodeWithTag("cut_to_pads", useUnmergedTree = true).assertIsNotEnabled()
        val start = model.pieces[2].start
        val end = model.pieces[2].end
        compose.onNodeWithTag("cut_wave").performTouchInput {
            // The middle of piece 3, on the curve's body (under the numbers' band).
            val x = ((start + end) / 2.0 / frames * width).toFloat()
            click(Offset(x, height * 0.7f))
        }
        compose.waitForIdle()
        assertEquals("the curve only moves the line", emptyList<Int>(), model.chosen.toList())
        compose.onNodeWithTag("cut_wave").performTouchInput {
            click(Offset(((start + end) / 2.0 / frames * width).toFloat(), 12.dp.toPx()))
        }
        compose.waitForIdle()
        assertEquals("the phrase touched is chosen", listOf(2), model.chosen.toList())
        assertEquals(1, model.toSend().size)
        compose.onNodeWithTag("cut_to_pads", useUnmergedTree = true).assertIsEnabled()
    }

    /**
     * CMA-11 (garde): on arrival (« Un bout »), from 640 dp of screen, without a scroll, the « Coupes » choice (which
     * leads to the phrases) and the four destinations are in view. Below (the phone seat's ~492 dp under the app's bars)
     * they stay reached by the scroll: CutLeftThumbD2Test (d2a, d2b, d3b) fixes the curve and the chips there for a left
     * thumb, so there is no room left for the send bar without moving them.
     */
    @Test
    fun onArrivalTheModeChoiceAndTheDestinationsAreInView() {
        show(640, AutoCut.Selection)
        for (tag in listOf("cut_auto", "cut_to_pads", "cut_to_track", "cut_to_live")) {
            compose.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed()
        }
    }
}
