package com.pocketstudio.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import com.pocketstudio.app.library.SoundMarksUi
import com.pocketstudio.app.library.keyOf
import com.pocketstudio.app.sounds.LocalPresetStars
import com.pocketstudio.app.sounds.SoundBrowser
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.app.sounds.presetMark
import com.pocketstudio.model.NamedSound
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SoundMarks
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-APPROOT, T12-35: the ☆ of the ready-made synth sounds, and their one « Favoris » with the sounds kept. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RepApprootPresetStarsTest {
    @get:Rule
    val compose = createComposeRule()

    private var favorites by mutableStateOf(emptyList<String>())

    @Before
    fun french() {
        I18n.lang = Lang.FR
    }

    /** Every ready-made sound has a mark the notebook takes, and no two share one. */
    @Test
    fun everyReadyMadeSoundHasItsOwnMark() {
        val sounds: List<NamedSound<*>> = SoundLibrary.SYNTH + SoundLibrary.PLAITS + SoundLibrary.ACID
        val keys = sounds.map { keyOf(presetMark(it)) }
        assertEquals(sounds.size, keys.filterNotNull().filter(SoundMarks::isKey).toSet().size)
    }

    /**
     * One « Favoris »: the sound kept (its ✕) and the one starred (its ☆); the last star taken off, the kept one stays. Two
     * sounds here, N-approot-2 wants the same one there once: « J'étoile un son tout fait puis je le garde : il n'est qu'une
     * fois dans « Favoris ». »
     */
    @Test
    fun theKeptAndTheStarredShareOneFolder() {
        val kept = SoundLibrary.SYNTH.last().copy(name = "Mon son 1")
        val picked = mutableListOf<Int>()
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalPresetStars provides SoundMarksUi(favorites = favorites, toggle = { favorites = SoundMarks.toggled(favorites, keyOf(it)!!) })) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, listOf(kept), current = null, tag = "synth_sounds", pick = { picked += it }))
                    }
                }
            }
        }
        val name = SoundLibrary.SYNTH.first { it.category == SoundCategories.SYNTH.first() }
        val index = SoundLibrary.SYNTH.indexOf(name)
        compose.onNodeWithTag("synth_sounds_sound_fav_0", useUnmergedTree = true).performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("a star is no choice of sound", emptyList<Int>(), picked)
        compose.onNodeWithTag("synth_sounds_back").performClick()
        compose.waitForIdle()
        compose.onAllNodesWithText("Favoris").assertCountEquals(1)
        compose.onNodeWithTag("synth_sounds_shelf_mine").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("synth_sounds_fav_0").assertExists()
        compose.onNodeWithTag("synth_sounds_sound_remove_0", useUnmergedTree = true).assertExists()
        compose.onNodeWithTag("synth_sounds_$index").performClick()
        assertEquals("the starred sound is chosen from « Favoris »", listOf(index), picked)
        compose.onNodeWithTag("synth_sounds_sound_fav_1", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("synth_sounds_$index").assertCountEquals(0)
        compose.onNodeWithTag("synth_sounds_fav_0").assertExists()
    }

    /** Trying the starred sounds one after the other: a touch never leaves « Favoris », whatever the family of the sound. */
    @Test
    fun aStarredSoundTouchedStaysInFavoris() {
        val bass = SoundLibrary.SYNTH.first { it.category == "Basses" }
        val leads = SoundLibrary.SYNTH.filter { it.category == "Leads" }.take(2)
        favorites = leads.map { keyOf(presetMark(it))!! }
        var current by mutableStateOf(bass.name)
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalPresetStars provides SoundMarksUi(favorites = favorites, toggle = {})) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = current, tag = "synth_sounds", pick = { current = SoundLibrary.SYNTH[it].name }))
                    }
                }
            }
        }
        compose.onNodeWithTag("synth_sounds_back").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("synth_sounds_shelf_mine").performClick()
        compose.waitForIdle()
        leads.forEach { sound ->
            compose.onNodeWithTag("synth_sounds_${SoundLibrary.SYNTH.indexOf(sound)}").performClick()
            compose.waitForIdle()
            assertEquals(sound.name, current)
            compose.onAllNodesWithText("Favoris").assertCountEquals(1)
        }
        // Chosen elsewhere (another track shown): its family again.
        current = bass.name
        compose.waitForIdle()
        compose.onAllNodesWithText("Favoris").assertCountEquals(0)
    }
}
