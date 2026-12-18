package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * T12-31 (seat Ab): « Je vois la note du haut du piano roll en entier. » A line around Do4-Do5 whose highest notes pass
 * the usual top (Mi5) opens with its highest note's row whole, when the line fits the rows in sight.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T12RollTopNoteWholeTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun topRowWhole(pitches: List<Int>) {
        val clip = NoteClip(16, pitches.mapIndexed { i, p -> Note(start = i * 48, length = 48, pitch = p, velocity = 1f) })
        compose.setContent {
            PocketStudioTheme { PianoRoll(clip, emptyList(), playStep = -1, actions = PianoRollActions(), gridHeight = 380.dp, trackName = "Mélodie") }
        }
        compose.waitForIdle()
        val view = compose.onNodeWithTag("roll_view").getUnclippedBoundsInRoot()
        val key = compose.onNodeWithTag("roll_key_${pitches.max()}", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("top note's row $key not whole in $view", key.top >= view.top && key.bottom <= view.bottom)
    }

    @Test
    fun aLinePassingMi5ShowsItsTopNote() = topRowWhole(listOf(72, 74, 76, 77, 79))

    @Test
    fun aLineUnderMi5StillShowsItsTopNote() = topRowWhole(listOf(60, 64, 67, 76))
}
