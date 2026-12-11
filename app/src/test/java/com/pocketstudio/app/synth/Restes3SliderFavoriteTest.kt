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
import com.pocketstudio.model.NamedSound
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
 * RESTES-3 (SONS-35, the family left): the sound playing is one of « Favoris »; a slider moved makes it none of
 * them: the list stays on « Favoris » and the slider under the finger (never the track's family opened instead).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h700dp")
class Restes3SliderFavoriteTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.waitForIdle() }

    @Test
    fun aSliderMovedFromAFavoriteKeepsThePageInPlace() {
        val many = SoundLibrary.SYNTH.groupingBy { it.category }.eachCount().maxByOrNull { it.value }!!.key
        val fav = SoundLibrary.SYNTH.first().let { NamedSound("Mon son 1", it.category, it.sound) }
        fun browser(current: String?) =
            SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, listOf(fav), current = current, family = many)
        var ui by mutableStateOf(browser(fav.name))
        compose.setContent { PocketStudioTheme { SynthScreen(Project().synth, 4, SynthActions(), browser = ui) } }
        idle()
        repeat(2) { compose.onNodeWithTag("sounds_save").performScrollTo(); idle() }
        repeat(2) { compose.onNodeWithText("Forme d'onde").performScrollTo(); idle() }
        val before = compose.onNodeWithText("Forme d'onde").fetchSemanticsNode().boundsInRoot.top
        ui = browser(null)
        idle()
        val after = compose.onNodeWithText("Forme d'onde").fetchSemanticsNode().boundsInRoot.top
        assertEquals("the slider ran away from the finger", before, after, 1f)
    }
}
