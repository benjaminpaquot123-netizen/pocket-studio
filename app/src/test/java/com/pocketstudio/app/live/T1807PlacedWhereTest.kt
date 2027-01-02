package com.pocketstudio.app.live

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.cellHasContent
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** V2-011: « Je pose un son dans une case : il est dans cette case, ou l'appli dit dans quelle colonne il va. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1807PlacedWhereTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun end() {
        try { screens.closeAll() } finally {
            com.pocketstudio.engine.NativeEngine.sink = null
            File(app.filesDir, "mysounds").deleteRecursively()
            kotlinx.coroutines.runBlocking { com.pocketstudio.app.library.MySoundLibrary.refresh(app) }
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "t1807-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p.sanitized())
        CurrentProject.set(app, id)
        return screens.open { RhythmViewModel(app) }
    }

    private val kick = Project(name = "Cases", scenes = listOf(Scene("A", DrumPattern().toggle(0, 0)), Scene("B")), scene = 0, drums = DrumPattern().toggle(0, 0))

    private val tone = Pcm(FloatArray(96_000 * 2) { i -> (0.3 * sin(2 * PI * 220 * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    @Test
    fun aSoundPutInADrumCellSaysTheColumnItWentTo() {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val vm = open(kick)
        assertTrue(vm.placeInCell(SongPart.DRUMS, 1, tone, "Ma boucle"))
        until("the sound never reached a cell") { vm.project.value.audioTracks.any { it.clip != null } }
        val track = vm.project.value.audioTracks.single { it.clip != null }
        until("no word on « ${track.name} »: ${vm.notice.value}") { track.name in vm.notice.value.orEmpty() }
    }

    @Test
    fun inTheCellTouchedNothingIsSaid() {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val vm = open(kick.sanitized().addAudioTrack("Voix")!!)
        val key = SongPart.audio(vm.project.value.audioTracks.single().id)
        assertTrue(vm.placeInCell(key, 1, tone, "Ma boucle"))
        until("the sound never reached the cell") { vm.project.value.cellHasContent(key, 1) }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        assertNull(vm.notice.value)
    }

    @Test
    fun aCopiedSoundOnATakenTrackSaysTheColumnToo() {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val two = kick.sanitized().addAudioTrack("Voix")!!.addAudioTrack("Riff")!!
        val (a, b) = two.audioTracks.map { it.id }
        fun clip(scene: Int) = AudioClip("x$scene.wav", "Son $scene", 2.0, scene = scene)
        val vm = open(two.copy(audioTracks = two.audioTracks.map { it.copy(clip = clip(if (it.id == a) 0 else 1)) }))
        assertTrue(vm.copyCell(SongPart.audio(a), 0, SongPart.audio(b), 0))
        val where = vm.project.value.audioTracks.last { it.clip?.file == "x0.wav" }
        val asked = SongPart.audio(where.id) == SongPart.audio(b)
        assertEquals("said: ${vm.notice.value}", !asked, where.name in vm.notice.value.orEmpty())
    }

    /** A pads' take put « dans une brique » asks for any free audio track (audio(-1)): no cell was touched, nothing to say. */
    @Test
    fun aTakePutInAnyFreeColumnSaysNothing() {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val vm = open(kick)
        assertTrue(vm.placeInCell(SongPart.audio(-1), 1, tone, "Ma prise"))
        until("the take never reached a cell") { vm.project.value.audioTracks.any { it.clip != null } }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        assertNull(vm.notice.value)
    }
}
