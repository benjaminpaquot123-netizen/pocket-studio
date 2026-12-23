package com.pocketstudio.app.synth

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.TrackColors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.pocketstudio.model.InstrumentTrack

/** C18T-AILLEURS D6: « Couleur » of an instrument track, read by TalkBack. Red on the base. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18tAilleursTrackColourTest {
    @get:Rule
    val compose = createComposeRule()

    private fun openColours() {
        compose.setContent { PocketStudioTheme { TrackBar(TracksUi(listOf(InstrumentTrack(0, "Basse")), 0)) } }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Options de Basse").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Couleur").performClick()
        compose.waitForIdle()
    }

    /** The six discs are there, and the dialog's own button has its word. */
    @Test
    fun controlTheColoursAreShown() {
        openColours()
        compose.onNodeWithTag("track_color_0").fetchSemanticsNode()
        compose.onNodeWithText("Fermer").fetchSemanticsNode()
    }

    @Test
    fun everyColourHasAName() {
        openColours()
        val discs = TrackColors.indices.map { compose.onNodeWithTag("track_color_$it").fetchSemanticsNode() }
        assertEquals("colours without a name", 0, discs.count { SemanticsProperties.ContentDescription !in it.config })
    }
}
