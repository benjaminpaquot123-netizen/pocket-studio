package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.ProjectCatalog
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot REP-RVM, REV-L680: « Un projet illisible n'est jamais écrasé, même si la mise de côté rate. » */
@RunWith(RobolectricTestRunner::class)
class RepRvmUnreadableTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val projects = File(app.filesDir, "projects")

    @Before
    fun clean() {
        projects.deleteRecursively()
        app.getSharedPreferences("opening", 0).edit().clear().commit()
    }

    @After
    fun back() {
        ProjectOpening.take(CurrentProject.get(app))
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    /** An unreadable project [id] opened, edited and saved; its folder's text afterwards (null: gone from there). */
    private fun openedAndEdited(id: String): Pair<RhythmViewModel, String?> {
        val file = File(File(projects, id).apply { mkdirs() }, "project.json").apply { writeText(BROKEN) }
        CurrentProject.set(app, id)
        runBlocking { ProjectOpening.prepare(app) }
        val vm = RhythmViewModel(app)
        vm.setTempo(91.0)
        runBlocking { vm.session.flush() }
        return vm to file.takeIf { it.exists() }?.readText()
    }

    @Test
    fun aProjectThatCannotBeMovedAsideIsNeverWrittenOver() {
        // Moved aside it would be « <id>-illisible-<13 digits> »: past the 255 bytes of a file name, the move really fails.
        val (vm, text) = openedAndEdited("p".repeat(240))
        assertEquals("the move aside failed: nothing else in the projects", 1, projects.listFiles()!!.size)
        assertEquals("the unreadable project as it was", BROKEN, text)
        assertNotNull("said", vm.notice.value)
        assertTrue("the work goes on in memory", vm.project.value.tempoBpm == 91.0)
    }

    @Test
    fun aProjectMovedAsideIsKeptAndTheNewOneIsSaved() {
        val (_, text) = openedAndEdited("casse")
        val aside = projects.listFiles()!!.single { ProjectCatalog.UNREADABLE in it.name }
        assertEquals(BROKEN, File(aside, "project.json").readText())
        assertTrue("the new project is saved as before", text != null && text != BROKEN)
    }

    private companion object { const val BROKEN = "{ this is not a project" }
}
