package com.pocketstudio.app.c10

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.sounds.SoundBrowser
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.app.sounds.familyOfTrack
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot C10 (SONS-47): « Quand je change le son d'une piste mélodique, le choix s'ouvre sur les sons de cette famille,
 * pas sur les basses. » Seen: « Piste 2 » (a name that says no family) opened on « Basses ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class TrackSoundFamilyTest {
    @get:Rule
    val compose = createComposeRule()

    private fun track(name: String, vararg pitches: Int) =
        InstrumentTrack(2, name, notes = NoteClip(notes = pitches.mapIndexed { i, p -> Note(i * 4, 4, p) }))

    @Test
    fun aMelodicTrackNamedPiste2OpensOnItsFamilyNotTheBasses() {
        val piste2 = track("Piste 2", 64, 67, 71, 72)
        compose.setContent {
            PocketStudioTheme {
                SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = null, tag = "synth_sounds", family = familyOfTrack(piste2)))
            }
        }
        compose.waitForIdle()
        val lead = SoundLibrary.SYNTH.indexOfFirst { it.category == "Leads" }
        val bass = SoundLibrary.SYNTH.indexOfFirst { it.category == "Basses" }
        compose.onNodeWithTag("synth_sounds_$lead").assertExists()
        compose.onNodeWithTag("synth_sounds_$bass").assertDoesNotExist()
    }

    @Test
    fun theNameFirstThenTheNotes() {
        // The name says it (unchanged): a « Basse » stays on the basses, whatever its notes.
        assertEquals("Basses", familyOfTrack(track("Basse", 64, 67)))
        assertEquals("Nappes", familyOfTrack(track("Accords", 40)))
        // A name that says nothing: its notes. Low: the basses; else (or none yet) a melodic family, never the basses.
        assertEquals("Basses", familyOfTrack(track("Piste 3", 33, 36, 40, 31)))
        assertEquals("Leads", familyOfTrack(track("Piste 2", 64, 67, 71)))
        assertEquals("Leads", familyOfTrack(track("Piste 2")))
    }
}
