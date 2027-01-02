package com.pocketstudio.app.nav

import com.pocketstudio.model.PadSample
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.assert
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-T17-MIX, the Pro's Mix. T17-18: « Ce qui bouge » closed, my track's sheet is still there. T17-78: « Voir ses
 * sons » opens the list of the drums' sounds, under this name, as in the Mode simple.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RepT17MixConsoleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun done() = h.finish()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    @Test
    fun myTracksSheetIsStillThereAfterWhatPlays() {
        h.start(simple = false) { session.edit { acidTechnoSong() } }
        tap("tab_Mix")
        tap("strip_more_1")
        compose.onNodeWithTag("strip_sheet").assertExists()
        tap("strip_moves_1")
        compose.onNodeWithTag("what_plays_close").assertIsDisplayed()
        tap("what_plays_close")
        compose.onNodeWithTag("strip_sheet_title").assertIsDisplayed()
    }

    @Test
    fun seeItsSoundsListsTheDrumSoundsUnderThisName() {
        h.start(simple = false) { session.edit { acidTechnoSong() } }
        tap("tab_Mix")
        tap("console_drums_open")
        compose.onNodeWithTag("pad_sheet_head").assertTextContains(tr("Voir ses sons"))
        val kick = StarterWizard.Role.Kick.lane
        // Each sound with its own level, as the Mode simple's opened drums.
        compose.onNodeWithTag("console_pad_$kick").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("sheet_volume_${com.pocketstudio.model.Mixer.padChannel(kick)}").performScrollTo().assertIsDisplayed()
        // « Effets du pad » keeps its own name.
        tap("pad_sheet_close")
        tap("console_pads")
        compose.onNodeWithTag("pad_sheet_head").assertTextContains(tr("  Effets du pad").trim())
    }

    /** Fresh review, n° 1: a pad whose sound I changed is listed by its own name, not by the kit's. */
    @Test
    fun aSoundIPutOnAPadIsListedByItsName() {
        val kick = StarterWizard.Role.Kick.lane
        h.start(simple = false) {
            session.edit {
                val song = acidTechnoSong()
                song.copy(drums = song.drums.copy(lanes = song.drums.lanes.mapIndexed { i, l -> if (i == kick) l.copy(sample = PadSample("file", "Porte qui claque")) else l }))
            }
        }
        tap("tab_Mix")
        tap("console_drums_open")
        compose.onNodeWithTag("console_pad_$kick").performScrollTo().assert(hasAnyDescendant(hasText("Porte qui claque")))
        // Its effects say the same name, and the list is one touch back.
        tap("console_pad_fx_$kick")
        compose.onNodeWithTag("pad_sheet_title").assertTextContains("Porte qui claque", substring = true)
        tap("pad_sheet_back")
        compose.onNodeWithTag("pad_sheet_head").assertTextContains(tr("Voir ses sons"))
        compose.onNodeWithTag("console_pad_$kick").assertExists()
    }
}
