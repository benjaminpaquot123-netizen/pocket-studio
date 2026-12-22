package com.pocketstudio.app.human

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.app.tuto.TutoTestHooks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Tour 17, T17-03 (Gc #77, #80, #82): « Quand je touche « Recommencer le tuto », je suis au chapitre 1 avec une chanson vide. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class T17TutoRestartTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() {
        TutoTestHooks.kitOffer = true
        h.finish()
    }

    @Test
    fun restartOpensANewProjectAtTheFirstChapter() {
        val steps = TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
        val done = steps.take(6).map { it.id }.toSet()
        TutoTestHooks.kitOffer = false
        h.start(simple = true, build = {
            session.edit { TutoTarget.of("house")!!.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("house", TutoLevel.Facile, done, steps[6].id, active = false))
        })
        assertTrue("the restart button", shell.reached { shell.has("tuto_restart_quit") })
        val before = h.vm.projectId
        shell.tap("tuto_restart_quit")
        // The song open is read from CurrentProject: another song is another activity and ViewModel, [h]'s one keeps its id.
        // Taken up again (the same activity, the line gone) or started afresh (another song): the tutorial is open once more.
        assertTrue("the tutorial is back", shell.reached {
            // No screen at all while the activity is rebuilt on the new song: not an answer, looked at again.
            CurrentProject.get(h.app) != before || runCatching { !shell.has("tuto_restart_quit") }.getOrDefault(false)
        })
        val opened = CurrentProject.get(h.app)
        val now = PrefsTutoStore(h.app).load(opened)
        assertEquals("steps already done after « Recommencer »", emptySet<String>(), now?.done)
        assertTrue("the same song is still open", opened != before)
    }
}
