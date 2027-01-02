package com.pocketstudio.app.remix

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** S-35-1: « Je transcris un son puis je change de partie ou de morceau : les notes vont là où j'ai lancé la demande. » */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [C18t35HeldPitch::class, C18t35OneSecond::class], instrumentedPackages = ["com.pocketstudio.separation", "com.pocketstudio.app.audio"])
class P40TranscribeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = ViewModelStore()

    @Before
    fun hold() {
        File(app.filesDir, "projects").deleteRecursively()
        C18t35HeldPitch.started = CountDownLatch(1)
        C18t35HeldPitch.gate = CountDownLatch(1)
    }

    @After
    fun close() {
        C18t35HeldPitch.gate.countDown()
        screens.clear()
    }

    /** A sound given on the first track of the part shown, the notes held back until [letGo]. */
    private fun asked(): RhythmViewModel {
        val vm = ViewModelProvider(screens, ViewModelProvider.AndroidViewModelFactory.getInstance(app))[RhythmViewModel::class.java]
        vm.selectTrack(0)
        vm.transcribeFile(Uri.parse("content://test/tune"))
        assertTrue("the notes are being heard", C18t35HeldPitch.started.await(30, TimeUnit.SECONDS))
        return vm
    }

    private fun until(what: String, done: () -> Boolean) {
        val end = System.currentTimeMillis() + 15_000
        while (!done()) {
            assertTrue(what, System.currentTimeMillis() < end)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun letGo(vm: RhythmViewModel) {
        C18t35HeldPitch.gate.countDown()
        until("${vm.transcription.value}") { vm.transcription.value == SampleTask.Idle || vm.transcription.value is SampleTask.Failed }
    }

    private fun Project.tune(scene: Int) = sceneView(scene).track(0).notes.notes.map { it.pitch }

    @Test
    fun theNotesGoInThePartTheyWereAskedFor() {
        val vm = asked()
        vm.selectScene(1)
        vm.addNote(MINE)
        letGo(vm)
        val p = vm.project.value
        assertEquals("the part shown stays", 1, p.scene)
        assertEquals("the part asked from", listOf(72, 74), p.tune(0))
        assertEquals("the part gone to keeps its own tune", listOf(48), p.tune(1))
        vm.undo()
        assertEquals("one step undone", emptyList<Int>(), vm.project.value.tune(0))
        assertEquals(listOf(48), vm.project.value.tune(1))
    }

    @Test
    fun controlThePartShownGetsThem() {
        val vm = asked()
        letGo(vm)
        assertEquals(1, vm.project.value.allScenes.size)
        assertEquals(listOf(72, 74), vm.project.value.tune(0))
    }

    @Test
    fun theNotesGoInTheSongTheyWereAskedForIn() {
        val vm = asked()
        val id = vm.projectId
        vm.addNote(MINE)
        CurrentProject.set(app, "another-song")
        screens.clear()
        shadowOf(Looper.getMainLooper()).idle()
        C18t35HeldPitch.gate.countDown()
        val store = ProjectStore(File(app.filesDir, "projects"))
        until("the notes reach the song left") { store.load(id)?.tune(0)?.containsAll(listOf(72, 74)) == true }
        assertEquals("nothing in the other song", null, store.load("another-song"))
    }

    /** That song open again before the end: its screen would write over the notes, so nothing is written and it is said. */
    @Test
    fun theSongOpenedAgainMeanwhileIsNotWrittenOverAndItIsSaid() {
        val vm = asked()
        val id = vm.projectId
        vm.addNote(MINE)
        CurrentProject.set(app, id)
        screens.clear()
        shadowOf(Looper.getMainLooper()).idle()
        C18t35HeldPitch.gate.countDown()
        until("it is said") { ShadowToast.getTextOfLatestToast().orEmpty().startsWith("Les notes entendues") }
        ClosingSaves.awaitIdleBlocking(5_000)
        assertEquals(listOf(48), ProjectStore(File(app.filesDir, "projects")).load(id)?.tune(0))
    }

    private companion object {
        val MINE = Note(4 * NoteClip.TICKS_PER_STEP, NoteClip.TICKS_PER_STEP, 48)
    }
}
