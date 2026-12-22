package com.pocketstudio.app.live

import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.model.LiveState
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone live: red proof on the names of the 303's sliders with a big font. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Cherche18LiveAcideMotsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() = RuntimeEnvironment.setFontScale(1f)

    /** The sliders' texts cut with the phone's font at [scale]. */
    private fun cuts(scale: Float): List<String> {
        RuntimeEnvironment.setFontScale(scale)
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(acidTechnoSong(), LiveState.on(0), clock = 0, playing = true), LiveActions(), initialTab = LivePanelTab.Acide) } }
        return CutWords.under(compose, "live_acid").filter { c -> c.tags.any { it.startsWith("live_acid_") && it.last().isDigit() } }.map { it.toString() }
    }

    /** Witness: the usual font. */
    @Test
    fun theSlidersNamesAreWholeAtTheUsualSize() = assertEquals(emptyList<String>(), cuts(1f))

    @Test
    fun theSlidersNamesAreWholeAt130() = assertEquals(emptyList<String>(), cuts(1.3f))

    @Test
    fun theSlidersNamesAreWholeAt200() = assertEquals(emptyList<String>(), cuts(2f))
}
