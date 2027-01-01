package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.AudioRecordingUi
import com.pocketstudio.app.rhythm.RecordTarget
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-24, « Ma voix »: what the page of the audio tracks says and brings into sight. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class P24PageVoixTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun french() { I18n.lang = Lang.FR }

    private val ui = mutableStateOf(AudioTracksUi(emptyList()))

    private fun show(first: AudioTracksUi, fontScale: Float = 1f, high: Int = 520, actions: AudioTracksActions = AudioTracksActions()) {
        ui.value = first
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                PocketStudioTheme { Box(Modifier.size(360.dp, high.dp).testTag("page")) { AudioTracksScreen(ui.value, actions) } }
            }
        }
        compose.waitForIdle()
    }

    private fun inSight(tag: String): Boolean {
        val page = compose.onNodeWithTag("page").getUnclippedBoundsInRoot()
        val b = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()
        return b.top >= page.top && b.bottom <= page.bottom
    }

    private val first = AudioClip("a.wav", "Prise 12:00", seconds = 8.0, take = 1)
    private val second = AudioClip("b.wav", "Prise 12:05", seconds = 8.0, take = 2)

    /** The chips lit in the take's card, by their words (« La partie A » is the next take's own place). */
    private fun lit(): List<String> = compose.onAllNodes(isSelected()).fetchSemanticsNodes()
        .map { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { it.text } } - "La partie A"

    // V2-223: « Je touche ma prise : ses actions apparaissent. »

    private fun myTakeShowsWhatCanBeDone(fontScale: Float, high: Int) {
        var chosen = -1
        show(AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = second, previous = first))), fontScale, high, AudioTracksActions(chooseTake = { _, i -> chosen = i }))
        compose.onNodeWithTag("audio_take_0_2").performScrollTo()
        compose.waitForIdle()
        assertFalse("control: the take's actions are off the screen", inSight("audio_normalize_0"))
        compose.onNodeWithTag("audio_take_0_2").performClick()
        compose.waitForIdle()
        assertTrue("« Normaliser » at ${compose.onNodeWithTag("audio_normalize_0").getUnclippedBoundsInRoot()}", inSight("audio_normalize_0"))
        assertEquals("the take in place is not chosen again", -1, chosen)
    }

    @Test
    fun myTakeTouchedShowsItsActions() = myTakeShowsWhatCanBeDone(1f, 420)

    @Test
    fun myTakeTouchedShowsItsActionsInBigLetters() = myTakeShowsWhatCanBeDone(1.3f, 520)
}
