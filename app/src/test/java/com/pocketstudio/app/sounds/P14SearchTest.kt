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

/**
 * P-14, N-76b-1: « Sur un son réglé à la main, je touche « Annuler » après un essai, ou « Au hasard » : la recherche de
 * sons reste ouverte. » And, C18-rythme-380's rest: the search of a track is never left open on another one's page.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P14SearchTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var current by mutableStateOf<String?>(null)
    private var owner by mutableStateOf<Int?>(1)

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(80)); compose.waitForIdle() }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun synth(name: String) = "synth_sounds_${SoundLibrary.SYNTH.indexOfFirst { it.name == name }}"

    private fun tap(tag: String) { compose.onNodeWithTag(tag).performClick(); idle() }

    private fun search(playing: String?) {
        current = playing
        compose.setContent {
            PocketStudioTheme {
                // As the synth's screen draws it.
                SoundBrowser(com.pocketstudio.app.synth.steadyFamily(SoundBrowserUi(
                    SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current,
                    random = { current = null }, pick = { current = SoundLibrary.SYNTH[it].name }, pickFavorite = {}, tag = "synth_sounds",
                    family = "Leads", owner = owner,
                )))
            }
        }
        idle()
        tap("synth_sounds_back")
        compose.onNodeWithTag("synth_sounds_search").performTextInput("future"); idle()
        assertTrue("both results before", shown(synth(CHORDS)) && shown(synth(PLUCK)))
    }

    private fun searchThenTouch(playing: String?) {
        search(playing)
        tap(synth(CHORDS))
        assertEquals(CHORDS, current)
        compose.onNodeWithTag(synth(CHORDS)).assertIsSelected()
        assertTrue("the search and its other result left the screen after the first was tried", shown("synth_sounds_search") && shown(synth(PLUCK)))
    }

    private fun searchIsOpen() = shown("synth_sounds_search") && shown(synth(CHORDS)) && shown(synth(PLUCK))

    /** A sound set by hand (it is none of the list's), a result tried, « Annuler »: the sound by hand is back. */
    @Test
    fun annulerBackToASoundSetByHandLeavesTheSearchOpen() {
        searchThenTouch(null)
        compose.runOnIdle { current = null }
        idle()
        assertTrue("the search left with « Annuler »", searchIsOpen())
        tap(synth(PLUCK))
        assertEquals(PLUCK, current)
        assertTrue("the search left", searchIsOpen())
    }

    /** « Au hasard » makes a sound that is none of the list's. */
    @Test
    fun auHasardLeavesTheSearchOpen() {
        searchThenTouch(null)
        tap("synth_sounds_random")
        assertEquals(null, current)
        assertTrue("the search left with « Au hasard »", searchIsOpen())
    }

    /** A slider moved after a try, then another track, its sound set by hand too: its own page, not the first one's search. */
    @Test
    fun anotherTrackSetByHandDoesNotShowTheSearchOfTheFirst() {
        searchThenTouch(BASS)
        compose.runOnIdle { current = null }
        idle()
        compose.runOnIdle { owner = 2 }
        idle()
        assertTrue("still the search of the track before", !shown("synth_sounds_search"))
        assertTrue("its own family (Leads) is open", shown(synth(LEAD)))
    }

    private companion object {
        const val CHORDS = "Accords future bass"
        const val PLUCK = "Pluck future"
        val LEAD = SoundLibrary.SYNTH.first { it.category == "Leads" }.name
        val BASS = SoundLibrary.SYNTH.first { it.category == "Basses" }.name
    }
}
