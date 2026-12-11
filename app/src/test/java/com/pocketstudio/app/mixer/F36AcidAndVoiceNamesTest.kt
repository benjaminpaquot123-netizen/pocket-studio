package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot MIXEUR-1, SONS-54 (« Quand le morceau a une piste Acid 303 et une piste Voix, je les retrouve sous ces noms
 * dans le Mix »): the pro console's strips and the Mode simple's Mix say « Acid 303 » and « Voix ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class F36AcidAndVoiceNamesTest {
    @get:Rule
    val compose = createComposeRule()

    private val song = acidTechnoSong().let {
        it.copy(audioTracks = it.audioTracks + AudioTrack(0, "Voix", clip = AudioClip("voix.wav", "Voix", seconds = 2.0, start = 0, song = true)))
    }
    private val acid = DefaultNames.shown(DefaultNames.ACID)
    private val voice = AudioTrack.mixerChannel(0)

    @Test
    fun theConsoleNamesTheAcidAndTheVoice() {
        val strips = mixerStrips(song)
        compose.setContent { PocketStudioTheme { Box(Modifier.fillMaxSize()) { MixerScreen(song.mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(), strips = strips) } } }
        compose.onAllNodes(hasText(acid) and hasAnyAncestor(hasTestTag("strip_more_1")), useUnmergedTree = true)[0].performScrollTo().assertIsDisplayed()
        compose.onAllNodes(hasText("Voix") and hasAnyAncestor(hasTestTag("strip_more_$voice")), useUnmergedTree = true)[0].performScrollTo().assertIsDisplayed()
    }

    @Test
    fun theSimpleMixNamesTheAcidAndTheVoice() {
        val tracks = simpleTracks(song, mix = true)
        assertEquals(acid, tracks.single { it.key == SongPart.ACID }.name)
        assertEquals("Voix", tracks.single { it.key == SongPart.audio(0) }.name)
    }
}
