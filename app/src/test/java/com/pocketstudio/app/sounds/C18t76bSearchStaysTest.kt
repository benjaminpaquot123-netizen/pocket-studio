package com.pocketstudio.app.sounds

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.pocketstudio.model.NamedSound
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot C18T-76B, C18-rythme-380: « J'essaie un résultat de recherche dans « Sons prêts à jouer » : la recherche et ses résultats restent ouverts. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t76bSearchStaysTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var current by mutableStateOf<String?>(null)
    private var owner by mutableStateOf<Int?>(1)

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.waitForIdle() }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun synth(name: String) = "synth_sounds_${SoundLibrary.SYNTH.indexOfFirst { it.name == name }}"

    private fun tap(tag: String) { compose.onNodeWithTag(tag).performClick(); idle() }

    private fun search(playing: String, kept: List<NamedSound<*>> = emptyList()) {
        current = playing
        compose.setContent {
            PocketStudioTheme {
                // As the synth's screen draws it.
                SoundBrowser(com.pocketstudio.app.synth.steadyFamily(SoundBrowserUi(
                    SoundCategories.SYNTH, SoundLibrary.SYNTH, kept, current,
                    pick = { current = SoundLibrary.SYNTH[it].name }, pickFavorite = { current = kept[it].name }, tag = "synth_sounds",
                    family = "Leads", owner = owner,
                )))
            }
        }
        idle()
        tap("synth_sounds_back")
        compose.onNodeWithTag("synth_sounds_search").performTextInput("future"); idle()
        assertTrue("both results before", shown(synth(CHORDS)) && shown(synth(PLUCK)))
    }

    private fun searchThenTouch(playing: String) {
        search(playing)
        tap(synth(CHORDS))
        assertEquals(CHORDS, current)
        compose.onNodeWithTag(synth(CHORDS)).assertIsSelected()
        assertTrue("the search and its other result left the screen after the first was tried", shown("synth_sounds_search") && shown(synth(PLUCK)))
    }

    @Test
    fun aResultTriedLeavesTheSearchOpen() = searchThenTouch(BASS)

    @Test
    fun control_aResultOfTheFamilyAlreadyPlaying() = searchThenTouch("Nappe")

    /** One result after the other, as one compares them. */
    @Test
    fun theSecondResultLeavesItOpenToo() {
        searchThenTouch(BASS)
        tap(synth(PLUCK))
        assertEquals(PLUCK, current)
        compose.onNodeWithTag(synth(PLUCK)).assertIsSelected()
        assertTrue("the search left", shown("synth_sounds_search") && shown(synth(CHORDS)))
    }

    /** A sound I kept, found by the search. */
    @Test
    fun aKeptSoundTriedLeavesTheSearchOpen() {
        val mine = SoundLibrary.SYNTH.first { it.name == PLUCK }.copy(name = "Mon future")
        search(BASS, listOf(mine))
        tap("synth_sounds_fav_0")
        assertEquals("Mon future", current)
        assertTrue("the search left", shown("synth_sounds_search") && shown(synth(CHORDS)))
    }

    /** A sound changed elsewhere (another track) still opens its family, even after a result tried; so does the way back. */
    @Test
    fun aSoundChangedElsewhereStillOpensItsFamily() {
        searchThenTouch(BASS)
        compose.runOnIdle { current = BASS }
        idle()
        compose.onNodeWithTag(synth(BASS)).assertIsSelected()
        assertTrue("still the search", !shown("synth_sounds_search"))
        compose.runOnIdle { current = CHORDS }
        idle()
        compose.onNodeWithTag(synth(CHORDS)).assertIsSelected()
        assertTrue("still the search", !shown("synth_sounds_search"))
    }

    /** A slider moved after a result tried: the sound is none of these now, and nothing leaves from under the finger (SYNTH-6). */
    @Test
    fun aSliderMovedAfterAResultLeavesTheSearchOpen() {
        searchThenTouch(BASS)
        compose.runOnIdle { current = null }
        idle()
        assertTrue("the search left while the slider moved", shown("synth_sounds_search") && shown(synth(CHORDS)) && shown(synth(PLUCK)))
        tap(synth(PLUCK))
        assertEquals(PLUCK, current)
        assertTrue("the search left", shown("synth_sounds_search") && shown(synth(CHORDS)))
    }

    /** Another track shown, playing the very sound just tried, or one of its own: the search was the other track's. */
    @Test
    fun anotherTrackPlayingTheSameSoundOpensItsFamily() {
        searchThenTouch(BASS)
        compose.runOnIdle { owner = 2 }
        idle()
        compose.onNodeWithTag(synth(CHORDS)).assertIsSelected()
        assertTrue("still the search of the track before", !shown("synth_sounds_search"))
    }

    private companion object {
        const val CHORDS = "Accords future bass"
        const val PLUCK = "Pluck future"
        val BASS = SoundLibrary.SYNTH.first { it.category == "Basses" }.name
    }
}
