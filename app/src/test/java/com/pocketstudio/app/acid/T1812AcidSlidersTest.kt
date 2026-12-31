package com.pocketstudio.app.acid

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidSound
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** T18-12, V2-023: « Je touche deux fois un curseur de la 303 : il revient au réglage de départ, comme dans le Panneau. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class T1812AcidSlidersTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private var acid by mutableStateOf(AcidPattern(length = 16))
    private val start = AcidSound().values()

    private fun idle(ms: Long) = repeat((ms / 40).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(40)); compose.mainClock.advanceTimeBy(40); compose.waitForIdle()
    }

    private fun show() {
        compose.setContent {
            PocketStudioTheme {
                AcidScreen(acid, playing = false, currentStep = -1, selected = 0, actions = AcidActions(
                    setSound = { i, v -> acid = acid.copy(sound = acid.sound.with(i, v)) },
                    setDensity = { acid = acid.copy(density = it) },
                ))
            }
        }
        idle(200)
        compose.onNodeWithTag("acid_view_sliders").performScrollTo().performClick()
        idle(200)
    }

    private fun value(i: Int) = acid.sound.values()[i]

    @Test
    fun twoTouchesPutASliderBack() {
        show()
        listOf(0, 1, 7).forEach { i ->
            val slider = compose.onNodeWithTag("acid_sound_$i")
            slider.performScrollTo()
            slider.performTouchInput { click(Offset(width * 0.95f, centerY)) }
            idle(600)
            assertNotEquals("a single touch still sets slider $i", start[i], value(i), 0.01f)
            slider.performTouchInput { click(Offset(width * 0.93f, centerY)); advanceEventTime(120); click(Offset(width * 0.93f, centerY)) }
            idle(600)
            assertEquals("slider $i did not come back to its starting value", start[i], value(i), 1e-4f)
        }
    }

    /** Two touches far apart, or a while apart, are two settings: the last one stays. */
    @Test
    fun twoSettingsAreNoDoubleTouch() {
        show()
        val slider = compose.onNodeWithTag("acid_sound_0")
        slider.performScrollTo()
        slider.performTouchInput { click(Offset(width * 0.1f, centerY)); advanceEventTime(120); click(Offset(width * 0.95f, centerY)) }
        idle(600)
        assertNotEquals(start[0], value(0), 0.01f)
        slider.performTouchInput { click(Offset(width * 0.95f, centerY)) }
        idle(800)
        slider.performTouchInput { click(Offset(width * 0.95f, centerY)) }
        idle(600)
        assertNotEquals(start[0], value(0), 0.01f)
    }

    /** Two small touches side by side fine-tune: only the same place twice puts it back. */
    @Test
    fun twoTouchesSideBySideStillSet() {
        show()
        val slider = compose.onNodeWithTag("acid_sound_0")
        slider.performScrollTo()
        slider.performTouchInput { val x = width * 0.9f; click(Offset(x, centerY)); advanceEventTime(120); click(Offset(x - 36 * density, centerY)) }
        idle(600)
        assertNotEquals("two small settings put the slider back", start[0], value(0), 0.01f)
    }

    @Test
    fun twoTouchesPutTheDensityBack() {
        show()
        val slider = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress) and hasContentDescription("Densité", substring = true))
        slider.performScrollTo()
        slider.performTouchInput { click(Offset(width * 0.95f, centerY)) }
        idle(600)
        assertNotEquals("a single touch still sets it", AcidPattern().density, acid.density, 0.01f)
        slider.performTouchInput { click(Offset(width * 0.93f, centerY)); advanceEventTime(120); click(Offset(width * 0.93f, centerY)) }
        idle(600)
        assertEquals("it did not come back to its starting value", AcidPattern().density, acid.density, 1e-4f)
    }
}
