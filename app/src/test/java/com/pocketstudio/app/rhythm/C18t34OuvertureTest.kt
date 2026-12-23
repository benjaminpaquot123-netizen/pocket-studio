package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.backupMirrors
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-34, C18-fichiers-14: the projects of the phone's backup, once there is room to write them. */
@RunWith(RobolectricTestRunner::class)
class C18t34OuvertureTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val projects get() = File(app.filesDir, "projects")

    @Before
    fun clean() {
        projects.deleteRecursively()
        app.getSharedPreferences("opening", 0).edit().clear().commit()
        CurrentProject.set(app, CurrentProject.NONE)
    }

    @After
    fun forget() {
        ProjectOpening.take(CurrentProject.get(app))
        projects.deleteRecursively()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    /**
     * A phone set up again: Android brought the compact copies back, but nothing can be written at the first opening
     * (here « projects » cannot be a folder, as a full phone refuses it). Once there is room, the projects come back.
     */
    @Test
    fun projectsOfTheBackupComeBackOnceThereIsRoomAgain() {
        val store = ProjectStore(projects, backup = backupMirrors(app))
        store.save("p-nuit", Project(name = "Nuit"))
        assertTrue("the copy is in the backup", backupMirrors(app).list().orEmpty().any { it.startsWith("p-nuit") })
        projects.deleteRecursively()
        projects.writeText("no room")
        runBlocking { ProjectOpening.prepare(app) }
        ProjectOpening.take(CurrentProject.NONE)
        // Room again.
        projects.delete()
        val opened = runBlocking { ProjectOpening.prepare(app) }
        assertEquals("said: ${opened.notice}", listOf("Nuit"), projectCatalog(app).list().map { it.name })
        assertTrue("not said: « ${opened.notice} »", "Morceaux retrouvés" in opened.notice.orEmpty())
    }

    /** The same, as a full phone does it: the folder of the project is made, its file is not. */
    @Test
    fun aProjectOfTheBackupHalfWrittenComesBackOnceThereIsRoomAgain() {
        ProjectStore(projects, backup = backupMirrors(app)).save("p-nuit", Project(name = "Nuit"))
        projects.deleteRecursively()
        File(projects, "p-nuit").mkdirs()
        val opened = runBlocking { ProjectOpening.prepare(app) }
        assertTrue("said: ${opened.notice}, listed: ${projectCatalog(app).list().map { it.name }}", "Nuit" in projectCatalog(app).list().map { it.name })
        assertTrue("not said: « ${opened.notice} »", "Morceaux retrouvés" in opened.notice.orEmpty())
    }

    /** The same, the app killed while it wrote: half a file under its temporary name is not a project the phone has. */
    @Test
    fun aProjectOfTheBackupCutInTheMiddleComesBackAtTheNextOpening() {
        ProjectStore(projects, backup = backupMirrors(app)).save("p-nuit", Project(name = "Nuit"))
        projects.deleteRecursively()
        File(projects, "p-nuit").apply { mkdirs() }.resolve(ProjectStore.TMP).writeText("{\"name\":")
        val opened = runBlocking { ProjectOpening.prepare(app) }
        assertEquals("said: ${opened.notice}", listOf("Nuit"), projectCatalog(app).list().map { it.name })
        assertTrue("not said: « ${opened.notice} »", "Morceaux retrouvés" in opened.notice.orEmpty())
    }

    /** The control: with room at the first opening, the same copy does come back. */
    @Test
    fun controlProjectsOfTheBackupComeBack() {
        ProjectStore(projects, backup = backupMirrors(app)).save("p-nuit", Project(name = "Nuit"))
        projects.deleteRecursively()
        runBlocking { ProjectOpening.prepare(app) }
        assertEquals(listOf("Nuit"), projectCatalog(app).list().map { it.name })
    }
}
