package com.pocketstudio.app.synth

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * SYNTH-6 (SONS-35): « Quand je bouge un curseur du son, la liste reste à sa place et le curseur reste sous mon
 * doigt. » Moving a slider makes the sound one of no preset: the browser above the sliders then opened another
 * family (the track's), changed height, and the page jumped under the finger.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h700dp")
class Synth6SliderStaysTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.waitForIdle() }

    private fun browser(current: String?, family: String?) =
        SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = current, family = family)

    @Test
    fun aSliderMovedKeepsThePageInPlace() {
        val counts = SoundLibrary.SYNTH.groupingBy { it.category }.eachCount()
        val few = counts.minByOrNull { it.value }!!.key
        val many = counts.maxByOrNull { it.value }!!.key
        val preset = SoundLibrary.SYNTH.first { it.category == few }.name
        var ui by mutableStateOf(browser(preset, many))
        compose.setContent { PocketStudioTheme { SynthScreen(Project().synth, 4, SynthActions(), browser = ui) } }
        idle()
        repeat(2) { compose.onNodeWithTag("sounds_save").performScrollTo(); idle() }
        repeat(2) { compose.onNodeWithText("Forme d'onde").performScrollTo(); idle() }
        val before = compose.onNodeWithText("Forme d'onde").fetchSemanticsNode().boundsInRoot.top
        // The slider moved: the sound is none of the presets now (AppRoot gives current = null, the track's family).
        ui = browser(null, many)
        idle()
        val after = compose.onNodeWithText("Forme d'onde").fetchSemanticsNode().boundsInRoot.top
        assertEquals("the slider ran away from the finger", before, after, 1f)
    }
}
