package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C18T-74, beside C18-rythme-22: a loop stretched to the song's tempo is not off the tempo, but no bar
 * can be sung again into it (the passage goes to « Prises »): the screen never promises the contrary.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t74PunchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** « Refaire » is on, and the sentence under it, for a sound at [bpm] in a song at 126. */
    private fun shown(bpm: Double, fit: Boolean): Pair<Boolean, String> {
        val clip = AudioClip("a.wav", "Boucle", seconds = 8.0, bpm = bpm, fit = fit)
        val ui = AudioTracksUi(listOf(AudioTrack(0, "Voix", clip = clip)), tempoBpm = 126.0)
        compose.setContent { PocketStudioTheme { Box(Modifier.size(411.dp, 860.dp)) { AudioTracksScreen(ui, AudioTracksActions()) } } }
        compose.waitForIdle()
        val button = compose.onNodeWithTag("audio_punch_0").performScrollTo().fetchSemanticsNode()
        fun said(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        val sentence = listOf("Recale d'abord la prise", "seul ce passage est remplacé").filter(::said).joinToString()
        return (SemanticsProperties.Disabled !in button.config) to sentence
    }

    @Test
    fun noPassageIsPromisedInAStretchedLoop() = assertEquals(false to "Recale d'abord la prise", shown(120.0, fit = true))

    /** Under half a BPM of difference it is stretched too, and the passage waits in « Prises » all the same. */
    @Test
    fun norWhenItIsStretchedByLittle() = assertEquals(false to "Recale d'abord la prise", shown(125.8, fit = true))

    @Test
    fun control_aLoopAtTheSongsTempoTakesAPassage() = assertEquals(true to "seul ce passage est remplacé", shown(126.0, fit = true))

    @Test
    fun control_aTakeOffTheTempoIsStillRefused() = assertEquals(false to "Recale d'abord la prise", shown(120.0, fit = false))
}
