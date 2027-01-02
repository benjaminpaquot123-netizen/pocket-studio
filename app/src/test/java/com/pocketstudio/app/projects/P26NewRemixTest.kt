package com.pocketstudio.app.projects

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.ProjectStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-26, V1-086: « Je touche « Extraire la voix d'une chanson » dans « Nouveau morceau » : un morceau neuf s'ouvre, l'ancien reste intact. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class P26NewRemixTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    /** The project the app opens next (opening rebuilds the activity, which the harness does not follow). */
    private fun opened(first: String): com.pocketstudio.model.Project? {
        val end = System.currentTimeMillis() + 10_000
        while (CurrentProject.get(h.app) == first && System.currentTimeMillis() < end) {
            Thread.sleep(50)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            compose.waitForIdle()
        }
        val id = CurrentProject.get(h.app)
        return if (id == first) null else ProjectStore(java.io.File(h.app.filesDir, "projects")).load(id)
    }

    @Test
    fun theVoiceOfASongIsTakenOutInASongOfItsOwn() {
        h.start(simple = false)
        val first = CurrentProject.get(h.app)
        val before = h.vm.project.value
        val store = ProjectStore(java.io.File(h.app.filesDir, "projects"))
        tap("top_projects")
        tap("project_new")
        if (!has("starter_remix")) tap("start_others")
        tap("starter_remix")
        if (has("mode_card_pro")) tap("mode_card_pro")
        val made = opened(first)
        assertTrue("still in the song that was open", made != null)
        assertEquals("Remix", made!!.name)
        assertEquals("the song that was open", before, h.vm.project.value)
        assertEquals("its file", before.scenes, store.load(first)!!.scenes)
    }

    /** With no song left on the phone too: the way is there, as it makes its own. */
    @Test
    fun theWayIsThereWithNoSongOpen() {
        compose.setContent {
            com.pocketstudio.ui.PocketStudioTheme { NewProjectPage(emptyList(), com.pocketstudio.app.library.QuickUi(), ProjectsActions(), close = {}) }
        }
        tap("start_others")
        compose.onNodeWithTag("starter_remix").performScrollTo().assertExists()
    }

    /** And it works from there: the whole app, its last song deleted. */
    @Test
    fun withNoSongLeftItMakesItsOwn() {
        h.start(simple = false, noProject = true)
        if (!has("project_new")) tap("top_projects")
        tap("project_new")
        if (!has("starter_remix")) tap("start_others")
        tap("starter_remix")
        if (has("mode_card_pro")) tap("mode_card_pro")
        val made = opened(CurrentProject.NONE)
        assertEquals("Remix", made?.name)
    }
}
