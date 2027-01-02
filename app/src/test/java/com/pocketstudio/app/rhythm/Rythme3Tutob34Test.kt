package com.pocketstudio.app.rhythm

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.app.tuto.tutoNotesStray
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot RYTHME-3, TUTOB-34 (RhythmScreen part, left by L30): « Quand je lis l'étape des coups à effacer, je vois une seule
 * consigne qui dit ce qu'il y a à faire. » On « Tous les pads », the crosses were still said « 4 coups en trop ici
 * (barrés) », like a fault and with another word than the red crosses, while the pad's own line says the step's order.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Rythme3Tutob34Test {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    @Test
    fun allPadsSayTheCrossesAsTheStepsOrder() {
        val lanes = List(DrumPattern().lanes.size) { DrumLane() }.toMutableList()
        lanes[2] = DrumLane(hits = (0 until 16 step 4).associateWith { Hit(1f) })
        val project = Project(drums = DrumPattern(steps = 16, lanes = lanes))
        TutoHints.erase = mapOf(2 to setOf(0, 4, 8, 12))
        compose.setContent { PocketStudioTheme { AllPadsGrid(project, 0, -1, RhythmActions()) } }
        compose.waitForIdle()
        val lines = compose.onAllNodesWithTag("tuto_crosses_said", useUnmergedTree = true).fetchSemanticsNodes()
            .map { it.config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString(" ") { t -> t.text } }
        // Paquet 14 (T11RTutoCrossSaidTest): the one line still says « barré » after the step's order.
        assertEquals("one line, the step's order", listOf(tutoNotesStray(4) + " · " + tr("barré : à enlever")), lines)
        assertFalse(lines.toString(), lines.any { "en trop" in it })
    }
}
