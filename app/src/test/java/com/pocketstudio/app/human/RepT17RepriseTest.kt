package com.pocketstudio.app.human

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.app.tuto.TutoTestHooks
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 17, T17-03: « Quand je touche « Recommencer le tuto », je suis au chapitre 1 avec une chanson vide. » The two
 * buttons [T17TutoRestartTest] does not touch: the chapters' list, and the end's card with the same course under way in
 * an older song.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepT17RepriseTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private val steps = TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }

    /** The song left holds a kick: the new one must not. */
    private fun started(): Project = TutoTarget.of("house")!!.blank().let { p -> p.copy(drums = p.drums.fill(0, 4)) }

    private fun hits(p: Project): Int = p.drums.lanes.sumOf { it.hits.size }

    @After
    fun back() {
        TutoTestHooks.kitOffer = true
        h.finish()
    }

    /** [button] touched: a new song, blank, at the first step; the songs [kept] keep their own progress. */
    private fun restartsAfresh(button: String, kept: Map<String, TutoProgress>) {
        val before = h.vm.projectId
        shell.tap(button)
        assertTrue("$button: the same song is still open", shell.reached { h.vm.projectId != before })
        assertTrue("$button: an older song opened instead of a new one", h.vm.projectId !in kept)
        shell.idle(1500)
        val now = PrefsTutoStore(h.app).load(h.vm.projectId)
        assertNotNull("$button: no tutorial in the new song", now)
        assertEquals("$button: steps already done", emptySet<String>(), now!!.done)
        assertTrue("$button: not at the first chapter: ${now.current}", now.current.isEmpty() || now.current == steps.first().id)
        assertEquals("$button: another course", "house" to TutoLevel.Facile, now.style to now.level)
        assertTrue("$button: the song is not empty", hits(h.vm.project.value) == 0 && TutoChecks.blankFirst(h.vm.project.value))
        for ((id, p) in kept) assertEquals("$button: progress lost in the song left", p.done, PrefsTutoStore(h.app).load(id)?.done)
    }

    @Test
    fun theChaptersListRestartsAfresh() {
        val left = TutoProgress("house", TutoLevel.Facile, steps.take(6).map { it.id }.toSet(), steps[6].id)
        TutoTestHooks.kitOffer = false
        h.start(simple = true, build = {
            session.edit { started() }
            PrefsTutoStore(h.app).save(projectId, left)
        })
        assertTrue("the tutorial's chapters button", shell.reached { shell.has("tuto_chapters") })
        shell.tap("tuto_chapters")
        assertTrue("the chapters' list", shell.reached { shell.has("tuto_restart") })
        restartsAfresh("tuto_restart", mapOf(h.vm.projectId to PrefsTutoStore(h.app).load(h.vm.projectId)!!))
    }

    @Test
    fun theEndCardRestartsAfreshWithTheSameCourseUnderWayElsewhere() {
        val older = TutoProgress("house", TutoLevel.Facile, steps.take(6).map { it.id }.toSet(), steps[6].id, active = false)
        TutoTestHooks.kitOffer = false
        h.start(simple = true, build = {
            session.edit { started() }
            ProjectStore(File(h.app.filesDir, "projects")).save("older", TutoTarget.of("house")!!.blank().copy(name = "Older"))
            PrefsTutoStore(h.app).save("older", older)
            PrefsTutoStore(h.app).save(projectId, TutoProgress("house", TutoLevel.Facile, steps.map { it.id }.toSet(), steps.last().id))
        })
        assertTrue("the end's card", shell.reached { shell.has("tuto_restart_finished") })
        restartsAfresh("tuto_restart_finished", mapOf("older" to older))
    }
}
