package com.pocketstudio.app.instruments

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.app.synth.trackSoundName
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-73: replayed from the search of round 18, red before the repair. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t73SoundNameTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun english() { I18n.lang = Lang.EN }

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun panel(name: String) = compose.setContent {
        PocketStudioTheme {
            Column { SampledPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 2, sampled = SampledPatch(file = "x.wav", name = name), editSampled = { _, _ -> })) }
        }
    }

    private fun track(name: String) = InstrumentTrack(id = 1, name = "Piste 1", engine = 2, sampled = SampledPatch(file = "x.wav", name = name))

    /** The keyboard's panel names the take as the pad does. */
    @Test
    fun theKeyboardPanelNamesTheSoundAsThePadDoes() {
        assertEquals("as the pad shows it", "Mic 21:14:05", DefaultNames.shownSample("Micro 21:14:05"))
        panel("Micro 21:14:05")
        compose.onAllNodesWithText("Mic 21:14:05", substring = true).assertCountEquals(1)
    }

    /** So does the track's own sound name (tab, « Le son »). */
    @Test
    fun theTracksSoundIsNamedAsThePadIs() = assertEquals("Mic 21:14:05", trackSoundName(track("Micro 21:14:05")))

    /** Control: a name the user gave stays as it is. */
    @Test
    fun control_theUsersOwnNameStays() {
        assertEquals("my voice", trackSoundName(track("my voice")))
        panel("my voice")
        compose.onAllNodesWithText("my voice", substring = true).assertCountEquals(1)
    }

    /** A kit's sound too: the pad drops the kit's name, so do the panel and the track. */
    @Test
    fun aKitsSoundIsNamedAsOnThePad() {
        val name = "Drum & bass · Caisse"
        val pad = DefaultNames.shownOnPad(name)
        assertEquals("control: the kit's name is dropped", false, "·" in pad)
        assertEquals(pad, trackSoundName(track(name)))
        panel(name)
        compose.onAllNodesWithText("Drum", substring = true).assertCountEquals(0)
        compose.onAllNodesWithText(pad, substring = true).assertCountEquals(1)
    }
}
