package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.projects.backupMirrors
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addTrack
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
import java.time.Duration

/** CHERCHE-18, zone « fichiers »: a whole copy left aside, a kept sound not kept. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18FichiersCopieTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val projects = File(app.filesDir, "projects")

    private class Sink : CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 0L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = 1000L + next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 15_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    @Before
    fun clean() {
        app.getSharedPreferences("opening", 0).edit().clear().commit()
        projects.deleteRecursively()
        backupMirrors(app).deleteRecursively()
        File(app.filesDir, "favorites.json").delete()
    }

    @After
    fun forget() {
        ProjectOpening.take(CurrentProject.get(app))
        NativeEngine.sink = null
        projects.deleteRecursively()
        File(app.filesDir, "favorites.json.tmp").deleteRecursively()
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

    /** A kept sound that could not be written (a full phone) is not said kept. */
    @Test
    fun aKeptSoundThatCouldNotBeWrittenIsSaid() {
        val store = ProjectStore(projects)
        val p = Project(name = "Nuit").addTrack("Lead")!!
        store.save("p-nuit", p)
        CurrentProject.set(app, "p-nuit")
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.tracks.size == p.tracks.size }
        File(app.filesDir, "favorites.json.tmp").apply { deleteRecursively(); mkdirs(); File(this, "x").writeText("in the way") }
        vm.saveSynthFavorite("Mon lead")
        val first = vm.notice.value
        repeat(40) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(10) }
        assertTrue("the test's own hypothesis: nothing on the phone", "Mon lead" !in (File(app.filesDir, "favorites.json").takeIf { it.isFile }?.readText() ?: ""))
        val said = vm.notice.value
        assertTrue("said « $first », then « $said »: the sound is lost at the next opening", said != null && said != first)
    }
}
