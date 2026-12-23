package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.backupMirrors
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

/** Lot C18T-34, C18-fichiers-35: a damaged project whose whole compact copy is on the phone. */
@RunWith(RobolectricTestRunner::class)
class C18t34CopieTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val projects = File(app.filesDir, "projects")

    @Before
    fun clean() {
        app.getSharedPreferences("opening", 0).edit().clear().commit()
        projects.deleteRecursively()
        backupMirrors(app).deleteRecursively()
    }

    @After
    fun forget() {
        ProjectOpening.take(CurrentProject.get(app))
        projects.deleteRecursively()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    /** The project's two files damaged, its compact copy whole on the phone: the song comes back, not an empty project. */
    @Test
    fun aDamagedProjectComesBackFromItsWholeCopy() {
        val store = ProjectStore(projects, backup = backupMirrors(app))
        store.save("p-nuit", Project(name = "Nuit"))
        CurrentProject.set(app, "p-nuit")
        for (f in listOf(ProjectStore.MAIN, ProjectStore.BACKUP)) File(store.folder("p-nuit"), f).writeText("{\"name\":")
        assertTrue("the compact copy is whole", File(backupMirrors(app), "p-nuit${ProjectStore.MIRROR}").length() > 0)
        val opened = runBlocking { ProjectOpening.prepare(app) }
        assertEquals("said: ${opened.notice}", "Nuit", opened.project.name)
    }
}
