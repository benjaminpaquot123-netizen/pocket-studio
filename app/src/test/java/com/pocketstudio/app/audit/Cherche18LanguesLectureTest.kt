package com.pocketstudio.app.audit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.instruments.InstrumentPanel
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.app.rhythm.LibraryState
import com.pocketstudio.app.synth.PianoRoll
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Scale
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Searcher round 18, zone « langues »: what TalkBack says and what stays untranslated. Red on purpose (nothing
 * repaired here): docs/audits/ultra/cherche-18/langues.md.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class Cherche18LanguesLectureTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun back() {
        I18n.lang = Lang.FR
    }

    /** Notes chosen in the piano roll: « ◀ » and « ▶ » move them, and must say so to someone who does not see. */
    @Test
    fun everyButtonOfTheChosenNotesHasASpokenName() {
        val step = Note(0, 24, 60).length
        val clip = NoteClip(32, notes = listOf(Note(0, step, 60), Note(step, step, 64)))
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    PianoRoll(clip, emptyList(), -1, PianoRollActions(), gridHeight = 300.dp, harmony = Harmony(0, Scale.Major), initialSelection = clip.notes.toSet())
                }
            }
        }
        compose.onNodeWithTag("sel_up").assertExists()
        val mute = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().map { n ->
            (n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }).joinToString(" ")
        }.filter { said -> said.isNotBlank() && said.none { it.isLetterOrDigit() } && said.trim() != "?" }
        assertEquals("buttons read as a bare symbol", emptyList<String>(), mute)
    }

    /** The catalogue has the engine's name in every language (« Plaits-Synth »); the chip keeps the bare word. */
    @Test
    fun theEngineChipUsesTheCataloguesName() {
        I18n.lang = Lang.JA
        val name = I18n.table(Lang.JA).getValue("Plaits")
        compose.setContent { PocketStudioTheme { InstrumentPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 1)) } }
        compose.onNodeWithTag("source_plaits", useUnmergedTree = false).assertTextContains(name, substring = true)
    }

    /** « Tes chansons séparées » sends to « Garder »: the cut screen must have that button. */
    @Test
    fun theSeparatedSongsCardNamesAButtonOfTheCutScreen() {
        val source = java.io.File("src/main/java/com/pocketstudio/app/library/LibraryScreen.kt").readText()
        val card = source.substringAfter("private fun SeparatedSongs(").substringBefore("songs.forEach")
        val named = Regex("« ([^»]+) »").findAll(card.substringAfter("SectionLabel(")).map { it.groupValues[1] }.toList()
        val cut = java.io.File("src/main/java/com/pocketstudio/app/remix").listFiles().orEmpty().filter { it.name.startsWith("Cut") }.joinToString("\n") { it.readText() }
        assertTrue("the card names no button any more: test to update", named.isNotEmpty() || "Garder" !in card)
        assertEquals("buttons named by the card and absent from the cut screen", emptyList<String>(), named.filter { "tr(\"$it\")" !in cut })
    }
}
