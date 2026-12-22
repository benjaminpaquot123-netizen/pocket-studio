package com.pocketstudio.app.rhythm

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18-rythme: a looping pad never reads « Relâche » (Sampler.cpp, `if (!v.loop)`), the slider is still offered. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h3000dp")
class Cherche18RythmeRelacheBoucleTest {
    @get:Rule
    val compose = createComposeRule()

    /** How many « Attaque » and « Relâche » the envelope of a pad shows. */
    private fun shown(loop: Boolean): Pair<Int, Int> {
        val info = SampleInfo(0.1, PadSamples.peaks(Pcm(FloatArray(4800) { i -> kotlin.math.sin(i * 0.05).toFloat() }, 1, 48000)))
        val project = Project(drums = DrumPattern().withSample(0, PadSample("k.wav", "Son essai", loop = loop)))
        compose.setContent { PocketStudioTheme { Column { PadSoundCard(project, 0, PadSoundUi(mapOf("k.wav" to info)), RhythmActions()) } } }
        compose.onNodeWithTag("edit_sample").performClick()
        compose.onNodeWithText("Enveloppe, volume, groupe d'étouffement").performClick()
        compose.waitForIdle()
        return compose.onAllNodesWithText("Attaque").fetchSemanticsNodes().size to compose.onAllNodesWithText("Relâche").fetchSemanticsNodes().size
    }

    @Test
    fun control_aSoundPlayedOnceHasBoth() = assertEquals(1 to 1, shown(loop = false))

    @Test
    fun aLoopingSoundOffersNoSilentRelease() = assertEquals(1 to 0, shown(loop = true))
}
