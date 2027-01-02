package com.pocketstudio.app.instruments

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 9, series 3, N8 (seat lotT/d, ch. 7, Japanese): the melody's Plaits sound showed drum buttons (kick, snare, hi-hat)
 * among its sounds. Acceptance: « Le réglage du son de la mélodie ne montre pas de boutons de batterie d'emblée. » Plaits'
 * drum models stay one touch away: their family starts folded, open when the sound is already one of them.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T9S3PlaitsDrumsFoldedTest {
    @get:Rule
    val compose = createComposeRule()

    private val drums = PlaitsPatch.FAMILIES.first { it.first == "Batterie" }.second

    private fun shown() = drums.count { compose.onAllNodes(hasTestTag("plaits_model_$it")).fetchSemanticsNodes().isNotEmpty() }

    private fun panel(model: Int) = compose.setContent {
        PocketStudioTheme {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                PlaitsPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 1, plaits = PlaitsPatch(model = model)))
            }
        }
    }

    @Test
    fun aMelodySoundShowsNoDrumButtonsUntilAsked() {
        panel(8)
        compose.waitForIdle()
        assertEquals("drum buttons shown on a melody sound", 0, shown())
        compose.onNodeWithTag("fold_Plaits : Batterie").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("drum buttons after opening their family", drums.size, shown())
    }

    @Test
    fun aDrumSoundShowsItsFamilyOpen() {
        panel(drums[0])
        compose.waitForIdle()
        assertEquals(drums.size, shown())
    }
}
