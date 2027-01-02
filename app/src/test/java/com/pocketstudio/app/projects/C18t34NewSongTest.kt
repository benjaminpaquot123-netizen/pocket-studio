package com.pocketstudio.app.projects

import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-34, the « Nouveau morceau » page.
 * V1-048: « Je touche « Autres façons de commencer » : la page remonte et les choix sont visibles. »
 * V1-060: « « Pour quoi faire ? » s'ouvre : mon toucher en cours ne choisit rien, aucun morceau n'est créé. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t34NewSongTest {
    @get:Rule val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val made = mutableListOf<String>()
    private val starters = listOf(
        ProjectStarter("Rythme de départ", "Un rythme", "starter", StarterGroup.Style),
        ProjectStarter("Démo Techno", "Une démo", "demo_0", StarterGroup.Demo),
        ProjectStarter("Projet vide", "Vierge", "empty", StarterGroup.Empty),
    )

    @Before
    fun fresh() { app.getSharedPreferences("project_modes", 0).edit().clear().commit() }

    private fun page() {
        val actions = ProjectsActions(create = { made += "create" }, wizard = { made += "wizard" }, createEmpty = { made += "empty" })
        compose.setContent { PocketStudioTheme { ProjectsScreen(ProjectsUi(loading = false), "p-0", starters, actions, newOnly = true) } }
        compose.waitForIdle()
    }

    private fun bounds(tag: String): Rect = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun theOtherWaysComeUpIntoView() {
        page()
        compose.onNodeWithTag("start_others").performScrollTo().performClick()
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val height = compose.onRoot().fetchSemanticsNode().size.height
        val fold = bounds("start_others")
        assertTrue("the fold is still at ${fold.top} of $height: its choices are under the screen", fold.height > 0f && fold.top <= height * 0.4f)
    }

    /** A way to start whose middle lies on one of the two cards of the step it opens. */
    private fun wayUnderACard(): Offset {
        compose.onNodeWithTag("starter_wizard").performClick()
        compose.waitForIdle()
        val cards = listOf(bounds("mode_card_simple"), bounds("mode_card_pro"))
        compose.onNodeWithTag("mode_step_back").performClick()
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(3_000)
        return listOf("starter_wizard", "start_empty").firstNotNullOf { tag ->
            val b = bounds(tag)
            (b.top.toInt() + 8..b.bottom.toInt() - 8 step 4).map { Offset(b.center.x, it.toFloat()) }.firstOrNull { p -> cards.any { it.deflate(8f).contains(p) } }
        }
    }

    @Test
    fun aSecondTouchAtTheSamePlaceChoosesNoMode() {
        page()
        val at = wayUnderACard()
        compose.onRoot().performTouchInput { click(at) }
        compose.waitForIdle()
        assertTrue("« Simple ou Pro ? » is not asked", shown("mode_step"))
        compose.mainClock.advanceTimeBy(150) // a double touch, as a finger makes one
        compose.onRoot().performTouchInput { click(at) }
        compose.waitForIdle()
        assertEquals("the touch still going on chose a mode", emptyList<String>(), made)
        assertTrue(shown("mode_step"))
    }

    @Test
    fun aFingerStillOnThePageStartsNothingUnderTheStep() {
        page()
        val first = bounds("starter_wizard").center
        val other = bounds("start_empty").center
        compose.onRoot().performTouchInput { down(0, other); down(1, first); up(1) }
        compose.waitForIdle()
        compose.onRoot().performTouchInput { up(0) }
        compose.waitForIdle()
        if (!shown("mode_step")) return // two fingers: nothing opened, nothing to choose
        assertEquals(emptyList<String>(), made)
        compose.mainClock.advanceTimeBy(3_000)
        compose.onNodeWithTag("mode_card_simple").performClick()
        compose.waitForIdle()
        assertEquals("the way touched first", listOf("wizard"), made)
    }

    @Test
    fun controlATouchMadeLaterChooses() {
        page()
        val at = wayUnderACard()
        compose.onRoot().performTouchInput { click(at) }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(700) // the card read at once, touched where the finger already is
        compose.onRoot().performTouchInput { click(at) }
        compose.waitForIdle()
        assertEquals(1, made.size)
    }
}
