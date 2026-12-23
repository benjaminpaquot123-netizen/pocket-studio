package com.pocketstudio.app.synth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.rhythm.ArpUi
import com.pocketstudio.app.rhythm.PlayUi
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-75, review (C18-rythme-426): the notes view plays keys too, through the same arpeggiator and sustain. */
@RunWith(RobolectricTestRunner::class)
class C18t75NotesPlaySwitchTest {
    @get:Rule
    val compose = createComposeRule()

    private var arp: ArpUi? = null
    private var sustain: Boolean? = null

    private fun show(play: PlayUi) = compose.setContent {
        PocketStudioTheme {
            SynthScreen(
                Project().synth, 4, SynthActions(), play = play, simple = true, startWithNotes = true,
                notes = NotesUi(NoteClip(), emptyList(), -1, PianoRollActions()),
                playActions = PlayActions(setArp = { arp = it }, setSustain = { sustain = it }),
            )
        }
    }

    private fun bothGoOff() {
        show(PlayUi(sustain = true, arp = ArpUi(on = true)))
        compose.onNodeWithTag("arp").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("sustain").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(arp?.on == false && sustain == false)
    }

    @Test
    @Config(qualifiers = "w400dp-h890dp")
    fun bothGoOffFromTheNotes() = bothGoOff()

    @Test
    @Config(qualifiers = "w900dp-h400dp-land")
    fun bothGoOffFromTheNotesLyingDown() = bothGoOff()

    @Test
    @Config(qualifiers = "w800dp-h1280dp")
    fun bothGoOffFromTheNotesOnATablet() = bothGoOff()

    @Test
    @Config(qualifiers = "w400dp-h890dp")
    fun control_nothingOnShowsNothingInTheNotes() {
        show(PlayUi())
        assertTrue(compose.onAllNodes(hasTestTag("arp")).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodes(hasTestTag("sustain")).fetchSemanticsNodes().isEmpty())
    }
}
