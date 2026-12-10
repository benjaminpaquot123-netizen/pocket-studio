package com.pocketstudio.app.library

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.sounds.SoundBrowser
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.PartySounds
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot SONS-1: the sound list opens on the family asked for (V26-16, T12-34), a live pad's
 * chooser lets each sound be heard (V26-18).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class SonsLotOneTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun pack(id: String, family: String, kind: String) =
        PackManifest(id, id, family, sounds = (1..8).map { PackSound("${kind}_%02d.flac".format(it), kind, "$kind $it") })

    /** V26-16: a family whose kit has no sound yet never opens on « Fête » (klaxon, sifflet…). */
    @Test
    fun aFamilyWithoutSoundsYetDoesNotOpenOnTheParty() {
        for (kind in listOf("kick", "stab", "snare", "hat", "fx")) {
            val shelves = shelvesOf(libraryChoices(kind, emptyList(), null), emptyList(), null, party = true)
            assertNotEquals("$kind: ${shelves.map { it.id to it.count }}", PartySounds.FAMILY, liveStartFolder(shelves))
        }
    }

    /** V26-16: the packs read after the chooser opened: it moves to the family's sounds instead of staying put. */
    @Test
    fun theStartFollowsThePacksReadAfterOpening() {
        val installed = listOf(pack("techno", "Techno", "stab"))
        var shelves by mutableStateOf(shelvesOf(libraryChoices("stab", emptyList(), null), emptyList(), null, party = true))
        compose.setContent {
            PocketStudioTheme {
                ShelfBrowser(
                    ShelfBrowserUi(shelves, "stab", tag = "padlive_pick", start = liveStartFolder(shelves), stateKey = "padlive_pick_stab", live = true),
                    ShelfBrowserActions(preview = {}, choose = {}),
                )
            }
        }
        shelves = shelvesOf(libraryChoices("stab", installed, null), installed, null, party = true)
        compose.waitForIdle()
        assertEquals("Techno", liveStartFolder(shelves))
        // The family's sounds shown (the stabs), not the folders' list nor « Fête ».
        compose.onNodeWithText("stab 1", substring = true).assertExists()
        compose.onNodeWithTag("padlive_pick_folder_Techno").assertDoesNotExist()
    }

    /** V26-16 (fresh review): a folder the user opened himself stays when the packs come in. */
    @Test
    fun aFolderOpenedByHandStays() {
        val installed = listOf(pack("techno", "Techno", "stab"))
        var shelves by mutableStateOf(shelvesOf(libraryChoices("stab", emptyList(), null), emptyList(), null, party = true))
        compose.setContent {
            PocketStudioTheme {
                ShelfBrowser(
                    ShelfBrowserUi(shelves, "stab", tag = "padlive_pick", start = liveStartFolder(shelves), stateKey = "padlive_pick_stab", live = true),
                    ShelfBrowserActions(preview = {}, choose = {}),
                )
            }
        }
        compose.onNodeWithTag("padlive_pick_folder_${PartySounds.FAMILY}").performClick()
        compose.waitForIdle()
        shelves = shelvesOf(libraryChoices("stab", installed, null), installed, null, party = true)
        compose.waitForIdle()
        compose.onNodeWithText("stab 1", substring = true).assertDoesNotExist()
    }

    /** V26-18: every sound of a live pad's chooser has its own « Écouter » button (the preview, no new path). */
    @Test
    fun eachSoundCanBeHeardBeforeItIsPlaced() {
        val installed = listOf(pack("techno", "Techno", "kick"))
        val shelves = shelvesOf(libraryChoices("kick", installed, null), installed, null, party = true)
        val heard = ArrayList<SoundOption>()
        val placed = ArrayList<SoundOption>()
        compose.setContent {
            PocketStudioTheme {
                ShelfBrowser(
                    ShelfBrowserUi(shelves, "kick", tag = "padlive_pick", start = "Techno", use = "Poser", live = true),
                    ShelfBrowserActions(preview = { heard += it }, choose = { placed += it }),
                )
            }
        }
        compose.onNodeWithTag("padlive_pick_sound_listen_0").performClick()
        compose.waitForIdle()
        assertEquals(1, heard.size)
        assertEquals(0, placed.size)
    }

    /** T12-34: a lead track's list opens on « Leads » (its family), not on the first family (« Basses »). */
    @Test
    fun theListOpensOnTheFamilyOfTheTrack() {
        compose.setContent {
            PocketStudioTheme {
                SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = null, tag = "synth_sounds", family = "Leads"))
            }
        }
        val lead = SoundLibrary.SYNTH.indexOfFirst { it.category == "Leads" }
        val bass = SoundLibrary.SYNTH.indexOfFirst { it.category == "Basses" }
        compose.onNodeWithTag("synth_sounds_$lead").assertExists()
        compose.onNodeWithTag("synth_sounds_$bass").assertDoesNotExist()
    }

    /** T12-34 (seat B c): a lead's kept sound: the list reopens on « Favoris », that sound selected. */
    @Test
    fun aKeptSoundReopensOnTheFavourites() {
        val kept = listOf(SoundLibrary.SYNTH.first { it.category == "Leads" }.copy(name = "Serra Escura"))
        compose.setContent {
            PocketStudioTheme {
                SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, kept, current = "Serra Escura", tag = "synth_sounds", family = "Basses"))
            }
        }
        compose.onNodeWithTag("synth_sounds_fav_0").assertIsSelected()
    }
}
