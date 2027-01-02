package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.withAudioInCell
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements

/** The phone's library fitting a sound to whole bars: it waits for the test, as a long sound does. */
@Implements(NativeEngine::class)
class WaitingStretch {
    @Implementation
    fun isNative(): Boolean = true

    @Implementation
    fun stretchPcm(data: FloatArray, channels: Int, outFrames: Long, sampleRate: Int): FloatArray {
        asked.countDown()
        check(go.await(20, TimeUnit.SECONDS)) { "never let go" }
        return FloatArray((outFrames * channels).toInt()) { 0.1f }
    }

    companion object {
        @Volatile var asked = CountDownLatch(1)
        @Volatile var go = CountDownLatch(1)
    }
}

/** P-47, S-13-3: two sounds put in the same empty cell at once: each on its own track, and the second says where it went. */
@RunWith(RobolectricTestRunner::class)
// Its own package: a sandbox of its own, where the engine is not yet another test's stand-in (as P41BanquesTest).
@Config(shadows = [WaitingStretch::class], instrumentedPackages = ["com.pocketstudio.engine.NativeEngine", "com.pocketstudio.p47"])
class P47PoseDeuxSonsTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val key = SongPart.audio(0)

    @After
    fun tearDown() {
        WaitingStretch.go.countDown()
        NativeEngine.sink = null
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 25_000
        while (!ok()) {
            assertTrue(what, System.currentTimeMillis() < end)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(3)
        }
    }

    @Test
    fun aSoundPlacedWhileAnotherLandsInItsCellSaysWhereItWent() {
        WaitingStretch.asked = CountDownLatch(1)
        WaitingStretch.go = CountDownLatch(1)
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        val scene = vm.project.value.scene
        assertTrue("placing", vm.placeInCell(key, scene, Pcm(FloatArray(4 * 48_000) { 0.1f }, 1, 48_000), "Boucle", known = 0.0, oneShot = false, bars = 2))
        until("never fitted") { WaitingStretch.asked.count == 0L }
        val before = vm.project.value
        vm.session.edit { it.withAudioInCell(key, scene, AudioClip("autre.wav", "Autre", seconds = 2.0))!! }
        val other = vm.project.value.audioTracks.first { t -> t.clip?.file == "autre.wav" }.id
        assertTrue("control: the cell was empty", before.audioTracks.none { it.clip != null })
        WaitingStretch.go.countDown()
        until("never placed") { vm.project.value.audioTracks.any { it.clip?.name == "Boucle" } && vm.sampleTask.value == SampleTask.Idle }
        val ours = vm.project.value.audioTracks.first { it.clip?.name == "Boucle" }
        assertTrue("each on its track", ours.id != other)
        assertEquals(
            "Cette case ne peut pas garder ce son : il est dans la colonne « ${ours.name} ».",
            vm.notice.value?.replace(Regex("« .* »"), "« ${ours.name} »"),
        )
    }
}
