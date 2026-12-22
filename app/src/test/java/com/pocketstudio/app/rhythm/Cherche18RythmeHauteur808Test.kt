package com.pocketstudio.app.rhythm

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone « rythme »: « Hauteur » on a hit of the 808 pad. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeHauteur808Test {
    @get:Rule
    val compose = createComposeRule()

    private val refusal = tr("Hauteur : seulement pour un son importé, enregistré ou généré (pas pour les sons synthétisés).")

    /** The pad [lane] of a « Trap (808) » kit, one hit, « Hauteur » then the hit touched. */
    private fun pitchOf(lane: Int) {
        val kit = StudioDrums.with808Kit(Project(), "trap")!!
        val p = kit.copy(drums = kit.drums.copy(lanes = kit.drums.lanes.mapIndexed { i, l -> l.copy(hits = if (i == lane) mapOf(0 to Hit(0.8f, pitch = 3)) else emptyMap()) }))
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = p, transport = TransportUi(selectedPad = lane), live = { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions())
            }
        }
        compose.onNodeWithTag("pitch_tool").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("step_0").performScrollTo().performClick()
        compose.waitForIdle()
    }

    @Test
    fun theNoteOfAn808HitCanBeSet() {
        pitchOf(StudioDrums.LANE_808)
        compose.onAllNodesWithText(refusal).assertCountEquals(0)
        compose.onAllNodesWithText(tr("Hauteur du coup %d", 1)).assertCountEquals(1)
    }

    /** A built-in snare has no pitch: the screen says so. */
    @Test
    fun control_aBuiltInSnareSaysItHasNoPitch() {
        pitchOf(4)
        compose.onAllNodesWithText(refusal).assertCountEquals(1)
    }
}
