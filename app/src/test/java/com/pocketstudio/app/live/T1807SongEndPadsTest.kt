package com.pocketstudio.app.live

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.songEnded
import com.pocketstudio.app.rhythm.toggleTransport
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import java.io.File
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** V2-080: « Le morceau arrive au bout : mes boucles de pads continuent, ou un mot dit pourquoi elles s'arrêtent. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class T1807SongEndPadsTest {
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

    private fun ended(oneShot: Boolean, sounding: Set<Int>): String? {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val vm = open(kick.copy(live = kick.live.withAt(0, LiveClip("a.wav", "Boucle", 4, oneShot = oneShot))))
        vm.toggleTransport()
        assertTrue(vm.transport.value.playing)
        vm.livePadsSoundingForTest = sounding
        vm.songEnded()
        assertFalse(vm.transport.value.playing)
        return vm.notice.value
    }

    @Test
    fun aLoopCutByTheSongsEndIsSaid() {
        val said = ended(oneShot = false, sounding = setOf(0)).orEmpty()
        assertTrue("said: « $said »", "pads" in said)
    }

    @Test
    fun noPadNoWord() = assertNull(ended(oneShot = false, sounding = emptySet()))

    @Test
    fun aShortSoundIsNoLoop() = assertNull(ended(oneShot = true, sounding = setOf(0)))

    /** One part played once, no song written: the word speaks of no song. */
    @Test
    fun withoutASongNoSongIsNamed() {
        val said = ended(oneShot = false, sounding = setOf(0)).orEmpty()
        assertFalse("said: « $said »", "morceau" in said)
    }
}
