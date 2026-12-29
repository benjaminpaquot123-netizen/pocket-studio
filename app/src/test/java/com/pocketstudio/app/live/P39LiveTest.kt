package com.pocketstudio.app.live

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Channel
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Macros
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.Scene
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot P-39: the Live's brick names, « ■ Tout » on an armed take, « Tout remettre », the ready pads and « → Live ». */
@RunWith(RobolectricTestRunner::class)
class P39LiveTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var made: RhythmViewModel? = null

    private class Still : CommandSink by BenchEngine() {
        override fun transportStep(): Int = 5
        override fun transportPosition(): Double = 5.0
    }

    @Before
    fun fresh() {
        I18n.lang = Lang.FR
        File(app.filesDir, "projects").deleteRecursively()
    }

    @After
    fun quiet() {
        made?.stop()
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun pass() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300))

    private fun vm(engine: Boolean = false): RhythmViewModel {
        if (engine) NativeEngine.sink = Still()
        return RhythmViewModel(app).also { made = it }
    }

    // S-51-2: the brick's name.

    private val song = Project().copy(scenes = listOf(Scene(), Scene()), remix = Remix(setId = "s", name = "Morceau", songBpm = 120.0, seconds = 180.0))
    private fun placed(p: Project, name: String) =
        LiveRemixCells.withBrickFor(p, 1, name).let { it.copy(remix = it.remix.withCell(1, RemixCell(1, "a.wav", name, bars = 4, bpm = 120.0))) }
    private fun whole(p: Project, name: String) =
        LiveRemixCells.withSongFor(p, 1, name, p.remix.name).let { it.copy(remix = it.remix.withCell(1, null)) }
    private fun withNotes(p: Project) =
        p.copy(scenes = p.allScenes.mapIndexed { i, s -> if (i == 1) s.copy(drums = DrumPattern(steps = 16).toggle(0, 0)) else s })
    private fun label(p: Project) = p.allScenes[1].label

    @Test
    fun aBrickOfTheSongGivenNotesTakesTheNameOfItsPassage() {
        val of = whole(placed(song, "Voix"), "Voix")
        assertEquals("control: the song's name", "Morceau", label(of))
        assertEquals("Batterie", label(placed(withNotes(of), "Batterie")))
    }

    @Test
    fun controlANameWrittenByHandStaysOnABrickWithNotes() {
        val mine = withNotes(song).let { p -> p.copy(scenes = p.scenes.mapIndexed { i, s -> if (i == 1) s.copy(label = "Refrain") else s }) }
        assertEquals("Refrain", label(placed(mine, "Batterie")))
    }

    // S-41-4: « ■ Tout » with a take armed.

    private fun armed(): RhythmViewModel = vm().also { vm ->
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.selectScene(0)
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.togglePerformance()
        assertTrue("armed: ${vm.take.value}", vm.take.value is TakeUi.Armed)
    }

    private fun landed(vm: RhythmViewModel, scene: Int, step: Int) { for (k in 0 until LiveSlots.COUNT) vm.liveLaunchedForTest(k, scene, step) }

    private fun nothingTaken(vm: RhythmViewModel) {
        assertFalse("the take still runs: ${vm.take.value}", vm.take.value.running)
        assertFalse("the music is over", vm.transport.value.playing)
        vm.takeClockForTest = 40
        vm.tickPerformance()
        assertFalse("it starts later: ${vm.take.value}", vm.take.value.running)
        assertEquals("nothing is written", 0, vm.project.value.song.size)
    }

    @Test
    fun stopAllCancelsAnArmedTake() {
        val vm = armed()
        vm.stopLiveAll()
        landed(vm, -1, 16)
        nothingTaken(vm)
    }

    /** The take's clock looked at just before the tracks report their stop, on the same line. */
    @Test
    fun stopAllCancelsATakeThatStartsOnTheLineOfTheStop() {
        val vm = armed()
        vm.stopLiveAll()
        vm.takeClockForTest = 16
        vm.tickPerformance()
        landed(vm, -1, 16)
        nothingTaken(vm)
    }

    /** Control: a take on its way for a bar goes on, as before. */
    @Test
    fun controlATakeOnItsWayGoesOnAfterStopAll() {
        val vm = armed()
        vm.launchRow(0)
        landed(vm, 0, 16)
        vm.takeClockForTest = 16
        vm.tickPerformance()
        vm.stopLiveAll()
        landed(vm, -1, 32)
        assertTrue("it goes on: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        assertTrue(vm.transport.value.playing)
    }

    // S-47b-1: the advice of « Tout remettre ».

    private fun RhythmViewModel.said(): String? {
        dismissNotice()
        liveResetAll()
        return notice.value
    }

    @Test
    fun theAdviceIsNotSaidTwiceForTheSameSettings() {
        val vm = vm(engine = true)
        vm.setMacro(0, Macros.COLOR, 0.9f)
        assertTrue("control: said once", "Brillant" in vm.said().orEmpty())
        assertNull("nothing moved since", vm.said())
        vm.setSend(0, 0, 0.6f)
        assertTrue("moved: said again", "Espace" in vm.said().orEmpty())
    }

    /** A style's song made by the assistant, with its mix: the advice is given once, not at each « Tout remettre ». */
    @Test
    fun aStylesMixGivesTheAdviceOnce() {
        val vm = vm(engine = true)
        val made = StarterWizard.STYLES.asSequence()
            .map { style -> StarterWizard.build(style, style.lines.associate { it.role to null }, parts = StarterWizard.Part.entries.associateWith { StarterWizard.soundsFor(it, style).first() }) }
            .first { p -> p.mixer.channels.any { c -> c.sends.any { it > 0f } || c.inserts.any { it.effect == EffectType.PARAM_EQ } } }
        vm.session.edit { made }
        assertTrue("control: the mix sets tracks apart", vm.project.value.mixer.channels.any { c -> c.sends.any { it > 0f } || c.inserts.any { it.effect == EffectType.PARAM_EQ } })
        val said = (1..4).map { vm.said() }
        assertEquals("said: $said", 1, said.count { it != null })
    }

    /** An equaliser that changes nothing is not a setting to take off. */
    @Test
    fun aFlatEqualiserGivesNoAdvice() {
        val vm = vm(engine = true)
        vm.session.edit { p ->
            p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.map { Channel(volume = it.volume, inserts = listOf(Insert(EffectType.PARAM_EQ.ordinal, listOf(0.5f, 0.5f, 0.4f, 0f)))) }))
        }
        assertNull(vm.said())
    }

    // S-rvm-1: the ready pads fail while another sound is on its way.

    @Test
    fun theReadyPadsFailureIsSaidWhileAnotherSoundLoads() {
        val vm = vm(engine = true)
        vm.session.edit { p -> p.copy(live = LivePads()) }
        val busy = SampleTask.Busy("Chargement…", false)
        vm._sampleTask.value = busy
        vm.fillLiveStarter { error("no kit") }
        waitFor("the set given up") { !vm.liveStarting.value }
        pass()
        assertEquals("the other sound keeps its own message", busy, vm.sampleTask.value)
        // Pad Live shows the sound's line, then the failure in the same place (PadLiveRoute: Busy, then Failed).
        vm._sampleTask.value = SampleTask.Idle
        pass()
        val said = vm.sampleTask.value
        assertTrue("nothing said: $said", "pads prêts" in (said as? SampleTask.Failed)?.message.orEmpty())
    }

    // C18-rythme-277: « → Live » on a full grid.

    private val beep = Pcm(FloatArray(96_000) { 0.3f * kotlin.math.sin(it * 0.05f) }, 2, 48_000)

    private fun full(): RhythmViewModel = vm(engine = true).also { vm ->
        waitFor("opened") { vm.sampleTask.value is SampleTask.Idle }
        val size = LivePads.SIZES.first()
        vm.session.edit { p -> p.copy(live = LivePads(size = size).let { l -> (0 until size).fold(l) { a, i -> a.withAt(i, LiveClip("k$i.wav", "Son $i", 4)) } }) }
    }

    @Test
    fun oneUndoTakesTheSoundAndTheBiggerGridBack() {
        val vm = full()
        val before = vm.project.value.live
        val depth = vm.session.undoDepth
        vm.placeOnLive(beep, "Bip")
        waitFor("placed: ${vm.sampleTask.value}") { vm.project.value.live.used > before.used && vm.sampleTask.value is SampleTask.Idle }
        assertTrue("control: the grid grew", vm.project.value.live.size > before.size)
        assertEquals("Bip", vm.project.value.live.at(before.size)?.name)
        assertEquals("one step", depth + 1, vm.session.undoDepth)
        vm.undo()
        assertEquals("the grid of before", before, vm.project.value.live)
    }

    /** The sound cannot be read: the grid stays as it was, and it is said. */
    @Test
    fun aSoundThatFailsLeavesTheGridAlone() {
        val vm = full()
        val before = vm.project.value.live
        NativeEngine.sink = object : CommandSink by BenchEngine() {
            override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = throw OutOfMemoryError("test")
        }
        vm.placeOnLive(beep, "Bip")
        waitFor("said: ${vm.sampleTask.value}") { vm.sampleTask.value is SampleTask.Failed }
        assertEquals(before, vm.project.value.live)
    }
}
