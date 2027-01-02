package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-79 (from CHERCHE-18, zone « rythme »). */
@RunWith(RobolectricTestRunner::class)
class C18t79PrisesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** Three parts, « Jouer depuis » the third, stopped. */
    private fun songFromItsThirdPart(): RhythmViewModel {
        val vm = vm()
        vm.playingForTest = false
        vm.toggleHit(0, 0); vm.duplicateScene()
        vm.toggleHit(0, 4); vm.duplicateScene()
        vm.toggleHit(0, 8); vm.selectScene(0)
        listOf(0, 1, 2).forEach(vm::addSongPart)
        vm.playSongPart(2)
        assertEquals(2, vm.playFrom.value)
        return vm
    }

    private fun threeScenes(p: Project) = p.copy(scenes = listOf(
        Scene("A", p.drums.toggle(0, 0)), Scene("B", p.drums.toggle(1, 4)), Scene("C", p.drums.toggle(2, 8))), scene = 0, drums = p.drums.toggle(0, 0)).sanitized()

    /** A part put in before the start point: ▶ still starts from the same part. */
    @Test
    fun thePlayPointFollowsItsPartWhenOneIsPutInBefore() {
        val vm = songFromItsThirdPart()
        vm.insertSongPart(0, 0)
        assertEquals(listOf(0, 0, 1, 2), vm.project.value.song.map { it.scene })
        assertEquals("▶ starts from the part of scene", 2, vm.project.value.song[vm.playFrom.value].scene)
    }

    /** A part removed before the start point: ▶ still starts from the same part. */
    @Test
    fun thePlayPointFollowsItsPartWhenOneIsRemovedBefore() {
        val vm = songFromItsThirdPart()
        vm.removeSongPart(0)
        val starts = mutableListOf<String>()
        vm.playStartsForTest = starts
        vm.togglePlay()
        assertEquals(listOf("song 1"), starts)
    }

    /** « À partir de la partie … » then this part moved: the take starts from the part chosen. */
    @Test
    fun recordingFromAPartFollowsThisPartOnceMoved() {
        val vm = vm(::threeScenes)
        vm.session.edit { it.copy(song = listOf(SongPart(0), SongPart(1), SongPart(2))) }
        vm.setRecordTarget(RecordTarget(true, 2)); pass(100)
        vm.moveSongPart(2, 0)
        assertEquals("the order of the scenes", listOf(2, 0, 1), vm.project.value.song.map { it.scene })
        pass(100)
        assertEquals("the part the take starts from", 2, vm.project.value.song[runBlocking { vm.recordTarget.first() }.fromPart].scene)
    }
}
