package com.pocketstudio.app.tuto

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.ProjectsViewModel
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** CHERCHE-18: the copy of a song whose tutorial is under way keeps its tutorial, as it keeps its Simple/Pro mode. */
@RunWith(RobolectricTestRunner::class)
class C18t29CopieTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    private fun waitFor(what: String, condition: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "waited too long for $what" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
    }

    @Test
    fun laCopieDunMorceauEnTutoGardeSonTuto() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Mon tuto"))
        val store = PrefsTutoStore(app)
        store.save(id, TutoProgress("house", TutoLevel.Facile, done = setOf("tempo"), current = "kick"))
        val vm = ProjectsViewModel(app)
        vm.duplicate(catalog.info(id)!!)
        waitFor("the copy") { catalog.list().size == 2 && !vm.state.value.busy }
        val copy = catalog.list().first { it.id != id }.id
        assertEquals("the copy's tutorial", "house", store.load(copy)?.style)
    }

    @Test
    fun laVersionDAvantLaSeanceGardeSonModeEtSonTuto() {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Mon tuto"))
        catalog.store.keepOpening(id)
        PrefsTutoStore(app).save(id, TutoProgress("house", TutoLevel.Pro, done = setOf("tempo"), current = "kick"))
        com.pocketstudio.app.settings.ProjectModes.set(app, id, false)
        val vm = ProjectsViewModel(app)
        vm.restoreOpening(catalog.info(id)!!)
        waitFor("the copy") { catalog.list().size == 2 && !vm.state.value.busy }
        val copy = catalog.list().first { it.id != id }.id
        assertEquals("Pro kept, tutorial kept", "false house", "${com.pocketstudio.app.settings.ProjectModes.of(app, copy)} ${PrefsTutoStore(app).load(copy)?.style}")
    }

    /** The version of before the session is an older song: a step it does not hold is not ticked there, one read is. */
    @Test
    fun laVersionDAvantLaSeanceNeCochePasCeQuElleNaPas() {
        val course = com.pocketstudio.model.tuto.TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }
        val kick = course.first { it.check == "lane:kick" }.id
        val read = course.first { it.manual }.id
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Mon tuto"))
        catalog.store.keepOpening(id)
        PrefsTutoStore(app).save(id, TutoProgress("house", TutoLevel.Facile, done = setOf(read, kick), current = kick))
        val vm = ProjectsViewModel(app)
        vm.restoreOpening(catalog.info(id)!!)
        waitFor("the copy") { catalog.list().size == 2 && !vm.state.value.busy }
        val copy = catalog.list().first { it.id != id }.id
        assertEquals("no kick in that song: its step is still to do", setOf(read), PrefsTutoStore(app).load(copy)?.done)
        assertEquals("the original keeps its ticks", setOf(read, kick), PrefsTutoStore(app).load(id)?.done)
    }
}
