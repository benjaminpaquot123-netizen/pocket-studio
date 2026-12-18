package com.pocketstudio.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot BARRE-1, DIALOG-69: « Quand j'ouvre les réglages d'une piste en Simple, j'y trouve « Renommer ». » (tour 5, A/c#18:
 * Volume, Écouter seule, Changer le son, Supprimer, but no Renommer: it hid in the Clavier tab).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-xhdpi")
class Barre1SimpleTrackRenameTest {
    @get:Rule
    val compose = createComposeRule()

    private val renamed = mutableListOf<Pair<String, String>>()

    private fun card() = compose.setContent {
        PocketStudioTheme {
            SimpleTracksCard(
                listOf(
                    SimpleTrack("drums", 0, "Batterie", Color.Red, 0.8f, mute = false, solo = false),
                    SimpleTrack("inst:1", 2, "Synthé", Color.Cyan, 0.8f, mute = false, solo = false, deletable = true),
                ),
                SimpleTracksActions(rename = { key, name -> renamed += key to name }),
            )
        }
    }

    @Test
    fun aTracksSettingsOfferRenameAndItNamesTheTrack() {
        card()
        compose.onNodeWithTag("simple_volume_inst:1").performClick()
        compose.onNodeWithTag("simple_track_rename").assertExists().performClick()
        compose.onNodeWithTag("simple_track_name_field").performTextReplacement("Ma mélodie")
        compose.onNodeWithTag("simple_track_rename_ok").performClick()
        compose.waitForIdle()
        assertEquals(listOf("inst:1" to "Ma mélodie"), renamed)
    }

    @Test
    fun theDrumsHaveNoNameToChange() {
        card()
        compose.onNodeWithTag("simple_volume_drums").performClick()
        compose.onNodeWithTag("simple_track_sheet").assertExists()
        compose.onNodeWithTag("simple_track_rename").assertDoesNotExist()
    }
}
