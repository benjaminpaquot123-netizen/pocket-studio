package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchPristineRule
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot P-24, S-74-4: « Je recale une boucle pendant la lecture : elle ne se coupe pas. » The engine carries the pass sounding
 * on when the sound is given as the same loop at another length (bit 0x100, AudioTracks.cpp); else it waits for the next one.
 */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [StretchingEngine::class], instrumentedPackages = ["com.pocketstudio.engine.NativeEngine"])
class P24RecalerEnJouantTest {
    @get:Rule
    val pristine = BenchPristineRule()

    @After
    fun tearDown() = P24Voice.close()

    /** What audio track 1 is given, in order: its sound, and whether the pass sounding carries on. */
    private class Given(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        val first = mutableListOf<Pair<Long, Boolean>>()
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target == 0L && kind == CommandSink.Install.AudioClip && index and 0xff == 0) first += sample to (index and 0x100 != 0)
            bench.install(target, kind, index, sample)
        }
    }

    private val given = Given()

    private fun open(follows: Boolean): RhythmViewModel =
        P24Voice.open(AudioClip("a.wav", "Boucle", 4.8, loopSteps = 32, bpm = 100.0, fit = follows), ending(), given)

    /** 4.8 s of a loop whose last 20 ms are marked. */
    private fun ending() = Pcm(FloatArray(230_400) { if (it >= 230_400 - 960) 0.5f else 0.1f }, 1, 48_000)

    /** How the sound [act] makes was given the first time. */
    private fun carried(vm: RhythmViewModel, act: () -> Unit): Boolean {
        P24Voice.pass(300)
        given.first.clear()
        P24Voice.edited(vm, "the sound", act)
        val new = vm.padSamples.native(P24Voice.clip(vm).file)
        return given.first.first { it.first == given.first.last().first }.also { assertTrue("the track plays the new sound", new != null) }.second
    }

    @Test
    fun aLoopRecalledWhilePlayingCarriesOn() {
        val vm = open(follows = true)
        vm.togglePlay()
        assertTrue("the pass sounding is cut", carried(vm) { vm.realignTake(0) })
    }

    @Test
    fun aTakeRecalledWhilePlayingCarriesOn() {
        val vm = open(follows = false)
        vm.togglePlay()
        assertTrue("the pass sounding is cut", carried(vm) { vm.realignTake(0) })
    }

    /** S-74-2: « Une boucle recalée garde ses derniers instants. » */
    @Test
    fun aRecalledLoopKeepsItsLastMoments() {
        for (follows in listOf(true, false)) {
            val vm = open(follows)
            val before = P24Voice.clip(vm)
            P24Voice.edited(vm, "« Recaler »") { vm.realignTake(0) }
            val pcm = vm.padSamples.read(P24Voice.clip(vm).file)
            assertEquals("two bars at 120", 192_000, pcm.frames)
            // 20 ms at 100 BPM, 16.7 at 120: 800 points.
            assertTrue("the end is there ($follows)", (192_000 - 798 until 192_000).all { pcm.data[it] == 0.5f })
            assertEquals("as long in the song", before.loopSteps, P24Voice.clip(vm).loopSteps)
            NativeEngine.sink = given
        }
    }
}
