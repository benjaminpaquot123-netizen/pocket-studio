package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.mixer.OutputWords
import com.pocketstudio.app.mixer.SimpleMixActions
import com.pocketstudio.app.mixer.SimpleMixScreen
import com.pocketstudio.app.mixer.SimpleMixUi
import com.pocketstudio.app.mixer.outputWords
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V1-245 (seat Ba #107): the song plays, « Sortie » says a level at once, before the engine's loudness window is full. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t16SimpleOutTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val meters = FloatArray(NativeEngine.METERS).also { it[NativeEngine.METER_LIMITER] = 1f }
    private val noLoudness = FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE }

    private fun words() = compose.onNodeWithTag("mix_out_words").performScrollTo().fetchSemanticsNode()
        .config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString { it.text }

    @Test
    fun theLevelReplacesPressPlayAsSoonAsItSounds() {
        // Each reading is a new array in a state, as the app gives it (rhythmVm.meters).
        val read = androidx.compose.runtime.mutableStateOf(meters)
        compose.setContent {
            PocketStudioTheme { SimpleMixScreen(SimpleMixUi("Essai", emptyList(), emptyMap(), 0f, false, null, null), { read.value }, { noLoudness }, SimpleMixActions()) }
        }
        compose.waitForIdle()
        assertEquals("at rest", "Lance ▶", words())
        read.value = meters.copyOf().also { it[NativeEngine.METER_MASTER_IN] = 0.5f }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        assertNotEquals("the song plays", "Lance ▶", words())
    }

    @Test
    fun silenceStillAsksForPlay() {
        assertEquals(OutputWords.NONE, outputWords(noLoudness, meters))
        meters[NativeEngine.METER_MASTER_IN] = 0.0001f
        assertEquals("the end of a tail", OutputWords.NONE, outputWords(noLoudness, meters))
    }
}
