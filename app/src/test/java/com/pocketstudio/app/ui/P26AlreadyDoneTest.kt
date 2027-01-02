package com.pocketstudio.app.ui

import android.Manifest
import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.rhythm.AudioRecordingUi
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Lot P-26: the defects found already mended, each held by a test of its own. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp-xhdpi")
class P26AlreadyDoneTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        runCatching { h.vm._audioRecording.value = null }
        h.finish()
    }

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** V2-250: « Je vois partout que la prise tourne. », a take of the voice as well. */
    private fun theTakeShowsOn(simple: Boolean, tabs: List<String>) {
        h.start(simple = simple)
        fun dot() = compose.onNodeWithTag("top_record").fetchSemanticsNode().config[RecPulseKey]
        assertEquals("still before the take", "still", dot())
        h.vm._audioRecording.value = AudioRecordingUi(0, waiting = false, seconds = 3f, beatsLeft = 0)
        compose.waitForIdle()
        tabs.forEach { tab ->
            tap(tab)
            compose.onNodeWithTag("top_record").assertIsDisplayed()
            assertEquals(tab, "pulsing", dot())
            val said = compose.onNodeWithTag("top_record").fetchSemanticsNode().config[SemanticsProperties.ContentDescription].joinToString()
            assertTrue("$tab: « $said »", said.startsWith("Arrêter"))
        }
    }

    @Test
    fun aVoiceTakeShowsOnEveryTabInSimple() = theTakeShowsOn(true, listOf("tab_simple_Morceau", "tab_simple_Rythme", "tab_simple_Clavier", "tab_simple_Mix", "tab_simple_Envoyer"))

    @Test
    fun aVoiceTakeShowsOnEveryTabInPro() = theTakeShowsOn(false, listOf("tab_Sons", "tab_Structure", "tab_Mix", "tab_Plus"))

    /** V2-436: « Un avis est affiché : je touche l'onglet « Rythme » et il s'ouvre. » */
    @Test
    fun theRhythmTabOpensUnderANotice() {
        h.start(simple = true)
        tap("tab_simple_Morceau")
        h.vm._notice.value = "Un avis assez long pour tenir sur deux lignes, posé au-dessus des barres du bas de l'écran."
        compose.waitForIdle()
        val card = compose.onNodeWithTag("notice").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val tab = compose.onNodeWithTag("tab_simple_Rythme").fetchSemanticsNode().boundsInRoot
        assertFalse("the notice $card lies on the tab $tab", card.overlaps(tab))
        tap("tab_simple_Rythme")
        assertEquals(true, compose.onNodeWithTag("tab_simple_Rythme").fetchSemanticsNode().config[SemanticsProperties.Selected])
    }

    /** C18-rythme-327: « … l'appli dit d'abord pourquoi elle refuse, sans demander le micro. » */
    @Test
    fun aPassageOnAFrozenSoundAsksNoMicrophone() {
        val base = Project(tempoBpm = 120.0, synthNotes = NoteClip(16, listOf(Note(0, 24, 60))), song = List(2) { SongPart(0) })
        h.start(simple = false) { session.edit { Freeze.frozen(base, 0, "a.wav", 4.0, "❄ Basse")!! } }
        shadowOf(h.app as Application).denyPermissions(Manifest.permission.RECORD_AUDIO)
        val id = h.vm.project.value.audioTracks.single().id
        openVoicePage()
        if (!has("audio_punch_$id")) {
            compose.onNode(hasContentDescription("Options de", substring = true)).performScrollTo().performClick()
            compose.waitForIdle()
        }
        compose.onNodeWithTag("audio_punch_$id").performScrollTo()
        h.vm._notice.value = null
        tap("audio_punch_$id")
        assertTrue("« ${h.vm.notice.value} »", h.vm.notice.value.orEmpty().contains("Dégeler"))
        val asked = shadowOf(compose.activity).lastRequestedPermission?.requestedPermissions?.toList().orEmpty()
        assertFalse("the microphone was asked for: $asked", Manifest.permission.RECORD_AUDIO in asked)
        assertNotNull(h.vm.project.value.audioTracks.single().clip)
    }

    private fun openVoicePage() {
        tap("tab_Sons")
        tap("sons_Audio")
    }
}
