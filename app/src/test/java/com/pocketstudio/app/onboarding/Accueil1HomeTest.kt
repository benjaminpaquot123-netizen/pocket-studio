package com.pocketstudio.app.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.tuto.TutoResume
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot ACCUEIL-1: the home screen (SEA-76). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class Accueil1HomeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    /** SEA-76: the chapter a course under way is at, its first one with a step left. */
    @Test
    fun theChapterOfACourseUnderWay() {
        val chapters = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Facile)
        val firstDone = chapters[0].steps.map { it.id }.toSet()
        val u = TutoResume.UnderWay("p-1", "Ma techno", TutoProgress("techno", TutoLevel.Facile, done = firstDone))
        val t = launchTuto(listOf(u), current = "p-0")!!
        assertEquals(2, t.chapter)
        assertEquals(chapters.size, t.chapters)
        assertEquals("p-1", t.projectId)
        assertNull("no course under way: no line", launchTuto(emptyList(), current = "p-0"))
    }

    /** SEA-76: « Reprendre le tuto : chapitre N » on the home; one touch takes it up. */
    @Test
    fun theHomeOffersTheTutoUnderWay() {
        var resumed: String? = null
        val tuto = LaunchTuto(projectId = "p-1", chapter = 3, chapters = 12, title = "La basse")
        compose.setContent {
            PocketStudioTheme {
                LaunchScreen(LaunchUi(name = "Ma chanson", tuto = tuto), LaunchActions(learn = {}, resumeTuto = { resumed = it }))
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("launch_tuto_resume").performScrollTo().assertIsDisplayed()
        val words = compose.onNodeWithTag("launch_tuto_resume").fetchSemanticsNode().let { n ->
            n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.joinToString(" ")
        }
        assertTrue("« Reprendre le tuto » said: $words", "Reprendre le tuto" in words)
        assertTrue("its chapter said: $words", "Chapitre 3/12" in words)
        compose.onNodeWithTag("launch_tuto_resume").performClick()
        compose.waitForIdle()
        assertEquals("p-1", resumed)
    }
}
