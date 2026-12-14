package com.pocketstudio.app.remix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * F53-C, CMA-23 (Remix part, guard): « après « → Pad » sous le Guide, je lis sur Remix une phrase qui dit quel pad a
 * reçu le son ». The core (RhythmViewModel.cutDone) already words it « « Voix 1 » remplace « Tom médium » sur le pad 3
 * (…) »; this guard keeps that sentence read on the Remix page, whole, under the song's stems.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class F53cCutPadSaidTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun theRemixPageSaysWhichPadGotTheCut() {
        val said = "« Voix 1 » remplace « Tom médium » sur le pad 3 (la flèche retour le remet). Pose-le dans Batterie, sur la partie de ton choix."
        rule.setContent {
            PocketStudioTheme {
                RemixScreen(
                    RemixUi(
                        true, SeparationState.Idle, emptyList(), remix = Remix("set", "Ma chanson", songBpm = 120.0, seconds = 40.0),
                        cut = RemixCutUi(2, said, PadSample("a.wav", "Voix 1"), 2.5, FloatArray(64) { 0.5f }),
                    ),
                    RemixActions(),
                )
            }
        }
        rule.onNodeWithTag("remix_cut_message").performScrollTo().assertIsDisplayed().assertTextContains("sur le pad 3", substring = true)
    }
}
