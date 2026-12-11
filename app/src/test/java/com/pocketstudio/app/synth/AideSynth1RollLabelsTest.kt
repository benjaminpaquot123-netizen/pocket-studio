package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * SONS-37 (reste français). Acceptance: « Quand je vois Legato ou Humaniser dans le piano roll, une aide ou une
 * étiquette me dit ce qu'ils font. » The selection's buttons say it on their label, in French as in English.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w480dp-h900dp")
class AideSynth1RollLabelsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
    }

    private fun selectOneBar() {
        val t = NoteClip.TICKS_PER_STEP
        val clip = NoteClip(32, listOf(Note(0, 2 * t, 60), Note(4 * t, 2 * t, 64)))
        compose.setContent {
            PocketStudioTheme { PianoRoll(clip, emptyList(), playStep = -1, actions = PianoRollActions(), gridHeight = 300.dp) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("roll_bar_0").performClick()
        compose.waitForIdle()
    }

    @Test
    fun frenchLabelsSayWhatTheyDo() {
        I18n.lang = Lang.FR
        selectOneBar()
        compose.onNode(hasText("Legato (notes liées)")).assertExists()
        compose.onNode(hasText("Humaniser (temps moins raide)")).assertExists()
    }

    @Test
    fun englishLabelsStayExplained() {
        I18n.lang = Lang.EN
        selectOneBar()
        compose.onNode(hasText("Legato (join notes)")).assertExists()
        compose.onNode(hasText("Humanize (loosen timing)")).assertExists()
    }
}
