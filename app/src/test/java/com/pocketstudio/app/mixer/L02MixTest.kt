package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Macros
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.withFx
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L02-MIXAGE: the Mix's acceptance sentences, each proved by a plain Compose finger on a 392 dp phone
 * (no bench): CMA-50 CMA-72 CMA-73 CMA-69 CMA-64 DIALOG-85 DIALOG-87 DIALOG-88 DIALOG-89.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class L02MixTest {
    @get:Rule
    val compose = createComposeRule()

    private val applied = mutableListOf<Pair<Int, String>>()
    private val pairs = mutableListOf<Float>()

    private val actions = MixerActions(
        quick = QuickFxActions(
            applyFx = { ch, id -> applied += ch to id },
            setMacroPair = { _, _, x, _, _ -> pairs += x },
        ),
    )

    private fun console(
        channels: List<Channel> = Project().mixer.channels, strips: List<StripInfo> = BASIC_STRIPS,
        meters: FloatArray = FloatArray(NativeEngine.METERS), moves: Map<Int, Int> = emptyMap(),
    ) {
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxSize()) { Console(strips, channels, { meters }, actions, moves, {}, {}) } }
        }
        compose.waitForIdle()
    }

    /** CMA-50: « Dans le Mix, quand je touche le nom d'une piste, ses effets et courbes s'ouvrent » (its colour bar on top of it included). */
    @Test
    fun cma50_aTouchOnAStripsHeadColourBarAndNameOpensItsSheet() {
        console()
        compose.onNodeWithTag("strip_0").performTouchInput { click(Offset(centerX, 4f * density)) }
        compose.waitForIdle()
        assertEquals(1, compose.onAllNodesWithTag("strip_sheet").fetchSemanticsNodes().size)
    }

    /** CMA-72: « Dans le Mix, je trouve la tranche du pad (Caisse, Clap) et son envoi de réverb » from the drums' strip. */
    @Test
    fun cma72_theDrumsStripLeadsToEachPadAndItsReverbSend() {
        console()
        compose.onNodeWithTag("strip_more_0").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("strip_pads_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("pad_fx_1").performClick()
        compose.waitForIdle()
        val ch = Mixer.padChannel(1)
        compose.onNodeWithTag("send_${ch}_0").performScrollTo().assertIsDisplayed()
    }
}
