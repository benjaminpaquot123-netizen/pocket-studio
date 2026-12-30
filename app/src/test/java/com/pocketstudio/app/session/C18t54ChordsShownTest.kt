package com.pocketstudio.app.session

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Scale
import com.pocketstudio.model.allScenes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** V1-133: « Appliquer à tout le morceau » says the chords are written, and the page under it comes to the song's chords. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t54ChordsShownTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()

    /** False: another page is on the screen (the notes page has « Accords du morceau » too). */
    private var onSong by mutableStateOf(true)

    /** The page left lower than its chords, with the sheet open over it. */
    private fun shown(page: Boolean = true): RhythmViewModel {
        chordsAppliedAt = 0L
        onSong = page
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.addSongPart(0)
        val c = NoteClip(steps = 16, notes = listOf(60, 64, 67).map { Note(0, 16 * NoteClip.TICKS_PER_STEP, it) })
        vm.session.edit { p ->
            p.copy(scenes = p.allScenes.map { it.copy(synthNotes = c) }, synthNotes = c, style = "house", harmony = Harmony(0, Scale.Major))
        }
        var open by mutableStateOf(true)
        compose.setContent {
            PocketStudioTheme {
                Box {
                    if (onSong) Column(Modifier.verticalScroll(rememberScrollState())) {
                        Spacer(Modifier.height(1500.dp))
                        SongChordsStrip(listOf("A" to listOf("Do"))) {}
                        Spacer(Modifier.height(1500.dp))
                    }
                    if (open) SongChordsRoute(vm, close = { open = false })
                }
            }
        }
        compose.waitForIdle()
        if (page) compose.onNodeWithTag("song_chords").assertIsNotDisplayed()
        return vm
    }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    @Test
    fun theChordsAppliedAreBroughtInView() {
        val vm = shown()
        touch("song_progression_Sad")
        touch("song_chords_apply")
        assertTrue("control: said: ${vm.done.value}", vm.done.value.orEmpty().isNotEmpty())
        compose.onNodeWithTag("song_chords").assertIsDisplayed()
    }

    /** Applied from the notes page: the song's page, opened next, shows them. */
    @Test
    fun theChordsAppliedFromAnotherPageAreShownOnceBackOnTheSong() {
        shown(page = false)
        touch("song_progression_Sad")
        touch("song_chords_apply")
        onSong = true
        compose.waitForIdle()
        compose.onNodeWithTag("song_chords").assertIsDisplayed()
        // Once: the page opened again later stays where it opens.
        onSong = false
        compose.waitForIdle()
        onSong = true
        compose.waitForIdle()
        compose.onNodeWithTag("song_chords").assertIsNotDisplayed()
    }

    /** Long after, the song's page opens where it was: nobody waits for the chords any more. */
    @Test
    fun theChordsAppliedLongAgoMoveNothing() {
        shown(page = false)
        touch("song_progression_Sad")
        touch("song_chords_apply")
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMinutes(10))
        onSong = true
        compose.waitForIdle()
        compose.onNodeWithTag("song_chords").assertIsNotDisplayed()
    }

    /** The chords the song already has, applied again: said too, never a sheet that closes without a word. */
    @Test
    fun theSameChordsAppliedAgainAreSaid() {
        val vm = shown()
        touch("song_progression_Sad")
        touch("song_chords_apply")
        val written = vm.project.value
        vm.tryProgression(com.pocketstudio.model.Progression.Sad)
        vm.applyChords()
        assertEquals("control: the same song", written, vm.project.value)
        assertEquals("Accords du morceau : déjà en place", vm.notice.value)
        // Other chords written next: the old word does not stay beside « Fait ».
        vm.tryProgression(com.pocketstudio.model.Progression.Pop)
        vm.applyChords()
        assertTrue("control: other chords", vm.project.value != written)
        assertEquals(null, vm.notice.value)
    }

    /** Another message, not read yet, stays. */
    @Test
    fun theChordsAppliedLeaveTheOtherMessages() {
        val vm = shown()
        vm._notice.value = "La prise s'est arrêtée"
        touch("song_progression_Sad")
        touch("song_chords_apply")
        assertEquals("La prise s'est arrêtée", vm.notice.value)
    }

    /** Witness: chords given up move nothing. */
    @Test
    fun controlChordsGivenUpLeaveThePageWhereItIs() {
        shown()
        touch("song_progression_Sad")
        touch("song_chords_cancel")
        compose.onNodeWithTag("song_chords").assertIsNotDisplayed()
    }
}
