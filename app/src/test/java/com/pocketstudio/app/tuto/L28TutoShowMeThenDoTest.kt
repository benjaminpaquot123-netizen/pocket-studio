package com.pocketstudio.app.tuto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L28-TUTO-1, CMA-70 (seat on the Mix, « 示范给我看 »: after it, « à toi maintenant » and an unclear state). « Après
 * « Montre-moi », soit l'étape est validée, soit je peux refaire le geste avec un bouton « Je le fais ». »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class L28TutoShowMeThenDoTest {
    @get:Rule
    val compose = createComposeRule()

    private val style = "house"
    private val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro)

    private fun node(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()

    @Test
    @Config(qualifiers = "w360dp-h800dp")
    fun cma70_afterShowMeTheFoldedLineOffersJeLeFais() {
        // A step done on a screen (its control to touch), like the Mix's volumes.
        val c = chapters.indexOfFirst { ch -> ch.steps.any { it.check.startsWith("volumes") } }.takeIf { it >= 0 }
            ?: chapters.indexOfFirst { ch -> ch.steps.any { it.spot.isNotEmpty() && !it.manual } }
        val s = chapters[c].steps.indexOfFirst { it.check.startsWith("volumes") }.takeIf { it >= 0 }
            ?: chapters[c].steps.indexOfFirst { it.spot.isNotEmpty() && !it.manual }
        val step = chapters[c].steps[s]
        var does = 0
        var ui by mutableStateOf(TutoUi(TutoProgress(style, TutoLevel.Pro, current = step.id), chapters, c, s, open = false, demo = TutoDemoPhase.FADING))
        compose.setContent {
            PocketStudioTheme { TutoPanel(ui, canShow = true, actions = TutoActions(doIt = { does++ }), reducedMotion = true) }
        }
        compose.waitForIdle()
        val wrong = ArrayList<String>()
        // « Voilà ! À toi maintenant. »: the way to do it on the same line.
        if (node("tuto_demo_do") == null) wrong += "« À toi maintenant » folded (${step.id}): no « Je le fais »"
        // The demonstration gone, the step still to do: « Je le fais » kept on the folded line.
        ui = ui.copy(demo = null, shown = step.id)
        compose.waitForIdle()
        if (node("tuto_demo_do") == null) wrong += "after « Montre-moi » folded (${step.id}): no « Je le fais »"
        else {
            compose.onAllNodes(hasTestTag("tuto_demo_do"), useUnmergedTree = true)[0].performClick()
            compose.waitForIdle()
            if (does != 1) wrong += "« Je le fais » touched, $does doIt"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
