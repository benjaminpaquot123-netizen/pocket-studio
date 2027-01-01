package com.pocketstudio.app.sounds

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.library.SoundMarksUi
import com.pocketstudio.app.library.keyOf
import com.pocketstudio.model.Channel
import com.pocketstudio.model.NamedSound
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.SynthPatch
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

/** Lot P-58: the list of the synth's sounds, a sound kept and its button. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P58SoundBrowserTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun french() { I18n.lang = Lang.FR }

    private val ready = SoundLibrary.SYNTH.first()

    private fun show(kept: List<NamedSound<SynthPatch>>, starred: List<NamedSound<SynthPatch>> = emptyList(), keptAs: String? = null, save: () -> Unit = {}) {
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalPresetStars provides SoundMarksUi(favorites = starred.map { keyOf(presetMark(it))!! }, toggle = {})) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, kept, current = null, tag = "synth_sounds", save = save, keptAs = keptAs))
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun favorites() {
        compose.onNodeWithTag("synth_sounds_back").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("synth_sounds_shelf_mine").performClick()
        compose.waitForIdle()
    }

    /** N-approot-2: « J'étoile un son tout fait puis je le garde : il n'est qu'une fois dans « Favoris ». » */
    @Test
    fun aStarredSoundThenKeptIsOnceInFavoris() {
        // Kept off a track whose volume was moved: still that sound.
        show(listOf(ready.copy(sound = ready.sound.with(SynthPatch.LEVEL, 0.3f))), starred = listOf(ready))
        favorites()
        compose.onNodeWithTag("synth_sounds_fav_0").assertExists()
        compose.onAllNodesWithTag("synth_sounds_0").assertCountEquals(0)
    }

    /** Kept with a track's effects, it is another sound to the ear: the starred one stays. */
    @Test
    fun aStarredSoundKeptWithEffectsStaysInFavoris() {
        show(listOf(ready.copy(name = "Mon son 1", fx = Channel())), starred = listOf(ready))
        favorites()
        compose.onNodeWithTag("synth_sounds_fav_0").assertExists()
        compose.onNodeWithTag("synth_sounds_0").assertExists()
    }

    /** « Remplacer » on the sound kept, its name unchanged, the list on screen: the starred one comes back at once. */
    @Test
    fun aKeptSoundReplacedWithEffectsGivesTheStarredOneBack() {
        var kept by mutableStateOf(listOf(ready.copy(name = "Mon son 1")))
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalPresetStars provides SoundMarksUi(favorites = listOf(keyOf(presetMark(ready))!!), toggle = {})) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, kept, current = null, tag = "synth_sounds", save = {}))
                    }
                }
            }
        }
        favorites()
        compose.onAllNodesWithTag("synth_sounds_0").assertCountEquals(0)
        compose.runOnIdle { kept = kept.map { it.copy(fx = Channel()) } }
        compose.waitForIdle()
        compose.onNodeWithTag("synth_sounds_0").assertExists()
    }

    /** Another engine's sounds in the same browser (a layer's choice), a starred one at the same place: its own name shows. */
    @Test
    fun theStarredSoundOfAnotherListHasItsOwnName() {
        val two = SoundLibrary.SYNTH.take(2)
        var sounds by mutableStateOf(two.take(1))
        compose.setContent {
            PocketStudioTheme {
                CompositionLocalProvider(LocalPresetStars provides SoundMarksUi(favorites = two.map { keyOf(presetMark(it))!! }, toggle = {})) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, sounds, emptyList(), current = null, tag = "synth_sounds", save = {}))
                    }
                }
            }
        }
        favorites()
        compose.onNodeWithTag("synth_sounds_0").assertTextContains(two[0].name, substring = true)
        compose.runOnIdle { sounds = two.drop(1) }
        compose.waitForIdle()
        compose.onNodeWithTag("synth_sounds_0").assertTextContains(two[1].name, substring = true)
    }

    /** Another sound starred, or this one kept once changed: both stay. */
    @Test
    fun control_twoSoundsAreTwoInFavoris() {
        show(listOf(ready.copy(sound = SoundLibrary.SYNTH[1].sound)), starred = listOf(ready))
        favorites()
        compose.onNodeWithTag("synth_sounds_fav_0").assertExists()
        compose.onNodeWithTag("synth_sounds_0").assertExists()
    }

    /**
     * S-89-3: « Le bouton pour regarder un ancien son avec ses effets dit ce qu'il fait, pas « Déjà dans tes favoris ». »
     * A sound kept before its effects were: the touch writes down that it has none.
     */
    @Test
    fun anOldSoundsButtonSaysWhatItDoes() {
        var saved = 0
        show(listOf(ready.copy(name = "Mon son 1")), keptAs = "Mon son 1", save = { saved++ })
        compose.onNodeWithTag("synth_sounds_save").performScrollTo().assertTextEquals("Le garder sans effets")
        compose.onNodeWithTag("synth_sounds_save").performClick()
        assertEquals(1, saved)
    }

    @Test
    fun control_aSoundKeptWithOrWithoutItsEffectsIsThereAlready() {
        show(listOf(ready.copy(name = "Mon son 1", dry = true)), keptAs = "Mon son 1")
        compose.onNodeWithTag("synth_sounds_save").performScrollTo().assertTextEquals("Déjà dans tes favoris")
    }

    @Test
    fun control_aSoundKeptWithItsEffectsIsThereAlready() {
        show(listOf(ready.copy(name = "Mon son 1", fx = Channel())), keptAs = "Mon son 1")
        compose.onNodeWithTag("synth_sounds_save").performScrollTo().assertTextEquals("Déjà dans tes favoris")
    }
}
