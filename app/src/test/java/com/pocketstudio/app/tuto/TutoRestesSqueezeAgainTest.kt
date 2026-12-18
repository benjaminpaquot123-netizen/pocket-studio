package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot TUTO-RESTES (tuto-sweep, techno ch. 3, 16 « grille-cachee »): unfolded by « Déplier » over the cells, then the
 * same step chosen again from « Chapitres », the panel stayed whole over the grid. Acceptance: quand je choisis un
 * chapitre dans la liste, j'arrive sur l'étape avec des cases de la grille visibles.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class TutoRestesSqueezeAgainTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { TutoHints.reset(); I18n.lang = Lang.FR }

    private fun compact() = compose.onAllNodes(hasTestTag("tuto_compact"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun aChapterChosenAgainSqueezesThePanelOverTheCells() {
        I18n.lang = Lang.FR
        val level = TutoLevel.Pro
        val chapters = TutoCourse.of("techno")!!.chaptersFor(level)
        val c = chapters.indexOfFirst { ch -> ch.steps.any { it.id == "clap_do" || it.id == "clap_2" } }
        val i = chapters[c].steps.indexOfFirst { it.id == "clap_do" || it.id == "clap_2" }
        compose.setContent {
            TutoHints.gridInSight = true
            TutoHints.cells = 0 to setOf(4, 12, 15)
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, 1.3f)) {
                PocketStudioTheme {
                    TutoPanel(TutoUi(TutoProgress("techno", level, current = chapters[c].steps[i].id), chapters, c, i, open = true),
                        canShow = true, actions = TutoActions(), reducedMotion = true,
                        kit = { TutoKitCard("Techno", "6 Mo", progress = null, error = null, download = {}, later = {}) },
                        ceiling = 451.dp - TUTO_SCREEN_LEAST * 1.3f, room = 451.dp)
                }
            }
        }
        compose.waitForIdle()
        assertTrue("the panel squeezes over the cells on arrival", compact())
        compose.onAllNodes(hasTestTag("tuto_fold"), useUnmergedTree = true)[0].performClick()
        compose.waitForIdle()
        assertTrue("« Déplier » gives the panel whole", !compact())
        // « Chapitres », then the same chapter: an arrival on its step again.
        compose.runOnIdle { TutoHints.arrivals++ }
        compose.waitForIdle()
        assertTrue("chosen again from « Chapitres », the panel leaves the cells in sight again", compact())
    }
}
