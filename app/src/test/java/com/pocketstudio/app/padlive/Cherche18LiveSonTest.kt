package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLiveSet
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import kotlinx.coroutines.CompletableDeferred
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.PI
import kotlin.math.sin

/** CHERCHE-18, zone live: « Changer le son » on a pad already set, and a sound put by hand while a pack is prepared. */
@RunWith(RobolectricTestRunner::class)
class Cherche18LiveSonTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    @After
    fun tearDown() {
        com.pocketstudio.engine.NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun tone(seconds: Double, hz: Double) =
        Pcm(FloatArray((seconds * 48_000).toInt() * 2) { i -> (0.3 * sin(2 * PI * hz * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun opened(): RhythmViewModel {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "c18-sound-" + System.nanoTime()
        store.save(id, Project(name = "Fiche", tempoBpm = 120.0, padLive = PadLiveSet(home = true)).sanitized())
        CurrentProject.set(app, id)
        return RhythmViewModel(app)
    }

    private fun put(vm: RhythmViewModel, pad: Int, name: String) {
        assertTrue(vm.placeOnLivePad(pad, tone(0.3, 220.0), name, oneShot = true))
        until("$name never reached pad $pad") { vm.project.value.live.at(pad)?.name == name && vm.sampleTask.value == SampleTask.Idle }
    }

    /** The pad set to a volume and a « Un seul à la fois » group, its sound then changed. */
    private fun changed(): LiveClip {
        val vm = opened()
        put(vm, 0, "Ancien")
        vm.setLiveGain(0, 0.4f)
        vm.padLive.setGroup(0, 2)
        vm.padLive.setSound(0, pitch = -5, reverse = true, attack = 0.2f, release = 0.5f)
        val set = vm.project.value.live.at(0)!!
        assertEquals("the group is set", 2, set.group)
        assertEquals("the sound is set", listOf(-5, true, 0.2f, 0.5f), listOf(set.pitch, set.reverse, set.attack, set.release))
        put(vm, 0, "Nouveau")
        return vm.project.value.live.at(0)!!
    }

    @Test
    fun aNewSoundKeepsThePadsGroup() = assertEquals(2, changed().group)

    @Test
    fun aNewSoundKeepsThePadsVolume() = assertEquals(0.4f, changed().gain, 0.001f)

    /** Its pitch, its direction and its fades stay too. */
    @Test
    fun aNewSoundKeepsThePadsPitchDirectionAndFades() =
        changed().let { assertEquals(listOf(-5, true, 0.2f, 0.5f), listOf(it.pitch, it.reverse, it.attack, it.release)) }

    /** A pack of one sound (first pad) asked, « Mon son » put on pad [pad] before or after it lands. */
    private fun withPack(pad: Int, during: Boolean): RhythmViewModel {
        val vm = opened()
        val gate = CompletableDeferred<Unit>()
        vm.padLive.makerForTest = PackMaker { _, _, _ ->
            gate.await()
            listOf(PackSound(0, tone(0.3, 330.0), "Boucle du pack") { file -> LiveClip(file, "Boucle du pack", 4) })
        }
        vm.padLive.loadPack("techno") { emptyMap() }
        until("the pack being prepared") { vm.padLive.busy.value != null }
        if (during) put(vm, pad, "Mon son")
        gate.complete(Unit)
        until("the pack") { vm.padLive.busy.value == null && vm.project.value.live.at(0)?.name == "Boucle du pack" }
        if (!during) put(vm, pad, "Mon son")
        return vm
    }

    /** Witness: put once the pack is there, my sound stays. */
    @Test
    fun aSoundPutAfterThePackStays() = assertEquals("Mon son", withPack(12, during = false).project.value.live.at(12)?.name)

    /** Put while the pack is prepared, on a pad the pack leaves empty: it stays. */
    @Test
    fun aSoundPutWhileThePackIsPreparedStays() = assertEquals("Mon son", withPack(12, during = true).project.value.live.at(12)?.name)
}
