package com.pocketstudio.app.projects

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-ACCUEIL: the page « Nouveau morceau » on a 360 dp phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class RepAccueilNewSongTest {
    @get:Rule
    val compose = createComposeRule()

    private val starters = com.pocketstudio.app.ui.PROJECT_STARTERS.map { it.first }

    @Before
    fun clean() {
        NewProjectName.take()
        DemoShortcut.take()
        NewProjectName.suggested = "Mon projet 4"
    }

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun page() {
        compose.setContent { PocketStudioTheme { NewProjectPage(starters, QuickUi(), ProjectsActions(learn = { _, _ -> }), close = {}) } }
        compose.waitForIdle()
    }

    private fun wholeInView(tag: String): Boolean {
        val list = compose.onNodeWithTag("new_project_list").fetchSemanticsNode().boundsInRoot
        val node = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().singleOrNull() ?: return false
        return node.positionInRoot.y >= list.top - 1f && node.positionInRoot.y + node.size.height <= list.bottom + 1f
    }

    /** T17-85: a style's song takes its style's name: the page does not promise « Mon projet 4 » to it. */
    @Test
    fun thePageAnnouncesTheNameTheSongWillHave() {
        page()
        compose.onNodeWithTag("new_project_name").assertTextContains("Nom du morceau : celui du style, ou « Mon projet 4 »", substring = true)
    }

    /** T17-98: « Écouter une démo » opens the page on the demos: the first two whole in view, untouched, and only once each. */
    @Test
    fun theDemosAreInViewAtOnce() {
        DemoShortcut.ask()
        page()
        assertTrue(wholeInView("starter_demo_0"))
        assertTrue(wholeInView("starter_demo_1"))
        assertEquals(0, compose.onNodeWithTag("new_project_list").fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value().toInt())
    }

    /** T17-98: the page's kept state comes back after a song made from it: the demos asked for next are first all the same. */
    @Test
    fun theDemosAreInViewWhenThePageComesBack() {
        val shown = mutableStateOf(true)
        compose.setContent {
            val kept = rememberSaveableStateHolder()
            PocketStudioTheme {
                if (shown.value) kept.SaveableStateProvider("new") { NewProjectPage(starters, QuickUi(), ProjectsActions(learn = { _, _ -> }), close = {}) }
            }
        }
        compose.waitForIdle()
        assertFalse(wholeInView("starter_demo_0"))
        compose.onNodeWithTag("new_project_list").performTouchInput { swipeUp() }
        compose.waitForIdle()
        shown.value = false
        compose.waitForIdle()
        DemoShortcut.ask()
        NewProjectName.suggested = "Mon projet 5"
        shown.value = true
        compose.waitForIdle()
        assertTrue(wholeInView("starter_demo_0"))
        assertTrue(wholeInView("starter_demo_1"))
        compose.onNodeWithTag("new_project_name").assertTextContains("Mon projet 5", substring = true)
        // And the plain « Nouveau morceau » after that is the plain page again.
        shown.value = false
        compose.waitForIdle()
        DemoShortcut.plain()
        shown.value = true
        compose.waitForIdle()
        assertFalse(wholeInView("starter_demo_0"))
    }

    /** T12-16: in Korean on a 360 dp phone, « J'apprends » is whole in view as the page opens. */
    @Test
    fun learnIsInViewInKorean() {
        I18n.lang = Lang.KO
        page()
        assertTrue(wholeInView("start_learn"))
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-port-hdpi")
    fun learnIsInViewInKoreanOnAShortPhone() {
        I18n.lang = Lang.KO
        page()
        assertTrue(wholeInView("start_learn"))
    }
}
