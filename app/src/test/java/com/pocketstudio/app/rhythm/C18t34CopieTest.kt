package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.ProjectsViewModel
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
import org.robolectric.Shadows.shadowOf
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
        val said = opened.notice.orEmpty()
        assertTrue("not said: « $said »", "« Nuit »" in said && "abîmé" in said && "revenu" in said)
    }

    /** Another song than the open one, damaged: the list brings it back from its copy too, and says it. */
    @Test
    fun aDamagedProjectOfTheListComesBackFromItsWholeCopy() {
        val store = ProjectStore(projects, backup = backupMirrors(app))
        store.save("p-jour", Project(name = "Jour"))
        store.save("p-nuit", Project(name = "Nuit"))
        CurrentProject.set(app, "p-jour")
        File(store.folder("p-nuit"), ProjectStore.MAIN).writeText("{\"name\":")
        File(store.folder("p-nuit"), ProjectStore.BACKUP).delete()
        val vm = ProjectsViewModel(app)
        val until = System.currentTimeMillis() + 20_000
        while (vm.state.value.loading || vm.state.value.projects.size < 2) {
            assertTrue("the list never came: ${vm.state.value}", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(5)
        }
        assertEquals(setOf("Jour", "Nuit"), vm.state.value.projects.filterNot { it.unreadable }.map { it.name }.toSet())
        val said = vm.state.value.message.orEmpty()
        assertTrue("not said: « $said »", "« Nuit »" in said && "abîmé" in said && "revenu" in said)
        assertTrue("the damaged file is kept", store.folder("p-nuit").list().orEmpty().any { it.startsWith("${ProjectStore.MAIN}.illisible-") })
    }

    /** The control: a damaged song without any copy stays in the list as it is, nothing written over it. */
    @Test
    fun controlADamagedProjectWithoutCopyStaysAsItIs() {
        val store = ProjectStore(projects)
        store.save("p-nuit", Project(name = "Nuit"))
        val main = File(store.folder("p-nuit"), ProjectStore.MAIN).apply { writeText("{\"name\":") }
        CurrentProject.set(app, "p-jour")
        val vm = ProjectsViewModel(app)
        val until = System.currentTimeMillis() + 20_000
        while (vm.state.value.loading || vm.state.value.projects.isEmpty()) {
            assertTrue("the list never came: ${vm.state.value}", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(5)
        }
        assertTrue(vm.state.value.projects.single().unreadable)
        assertEquals("{\"name\":", main.readText())
    }

    /** No file at all, nothing damaged: the song is said to be back, never « abîmé ». */
    @Test
    fun aProjectWithOnlyItsCopyIsNotCalledDamaged() {
        val store = ProjectStore(projects, backup = backupMirrors(app))
        store.save("p-nuit", Project(name = "Nuit"))
        projects.deleteRecursively()
        val opened = ProjectOpener("p-nuit", store, LiveTakeJournals.of(app)).open()
        assertEquals("Nuit", opened.project.name)
        val said = opened.notice.orEmpty()
        assertTrue("said: « $said »", "« Nuit »" in said && "revenu" in said && "abîmé" !in said)
    }

    /** Damaged twice, with as many bytes each time: both files are kept beside, the same one only once. */
    @Test
    fun twoDamagedFilesOfTheSameLengthAreBothKept() {
        val store = ProjectStore(projects)
        store.save("p-nuit", Project(name = "Nuit"))
        val main = File(store.folder("p-nuit"), ProjectStore.MAIN)
        for (text in listOf("{\"a\":", "{\"b\":", "{\"b\":")) { main.writeText(text); store.keepUnreadable("p-nuit"); Thread.sleep(5) }
        assertEquals(
            setOf("{\"a\":", "{\"b\":"),
            store.folder("p-nuit").listFiles().orEmpty().filter { it.name.startsWith("${ProjectStore.MAIN}.illisible-") }.also { assertEquals(2, it.size) }.map { it.readText() }.toSet(),
        )
    }
}
