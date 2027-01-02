package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * REP-MUET-FAVORIS, MUET-GEL: « Une piste gelée puis coupée reste muette quand je reprends la main dans le Live ou quand
 * je lance une prise. » Outside the song the instrument plays instead of its frozen sound: it obeys the switches of the
 * frozen sound's strip, the only ones the screen shows; another track alone silences it, and alone it is the only one heard.
 */
@RunWith(RobolectricTestRunner::class)
class RepMuetGelTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The engine's last word per strip, and the notes the first instrument has. */
    private class Sink(private val strips: AloneEngineSink = AloneEngineSink()) : CommandSink by strips {
        @Volatile var notes = 0
        @Volatile var step = -1
        private var staging = false
        private var mark = -1
        val playing get() = strips.playing

        fun strip(ch: Int) = strips.heardTrack(ch)
        /** Instrument [id] sounds: its strip is open and it has notes to play. */
        fun instrument(id: Int = 0) = strip(InstrumentTrack.mixerChannel(id)) && (id != 0 || notes > 0)
        override fun transportStep(): Int = step
        override fun transportPosition(): Double = step.toDouble()
        override fun songMarkStep(): Int = mark
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == STAGING) staging = value > 0.5f || a != 0
            if (target == 0L && type == MARK_SONG) mark = if (a <= 0) -1 else if (step < 0) 0 else (step / a + 1) * a
            if (target == 0L && type == SYNTH_NOTE_COUNT && !staging && a shr 16 == 0) notes = a
            if (target == 0L && type == AloneListenVmTest.TRANSPORT) step = if (value > 0.5f) 0 else -1
            strips.post(target, type, value, a, b)
        }
    }

    private val sink = Sink()
    private val ice = AudioTrack.mixerChannel(0)
    private val inst = InstrumentTrack.mixerChannel(0)
    private val lead = InstrumentTrack.mixerChannel(1)

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long = 200) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project = song()): RhythmViewModel {
        val id = "repmuetgel-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
        vm.engineStarted()
        pass()
        return vm
    }

    private fun end(vm: RhythmViewModel) {
        vm.stop()
        pass(500)
    }

    /** Two parts; the first instrument frozen into audio track 0, its strip set as [before] ahead of the freeze. */
    private fun song(before: (Channel) -> Channel = { it }): Project {
        val a = NoteClip(16, listOf(Note(0, 24, 60), Note(96, 24, 64)))
        val p = Project(synthNotes = a, scenes = listOf(Scene("A", synthNotes = a), Scene("B", synthNotes = a)), scene = 0, song = listOf(SongPart(0), SongPart(1))).sanitized().addTrack("Lead")!!
        return Freeze.frozen(p.strip(inst, before), 0, "a.wav", 6.0, "Synthé")!!
    }

    private fun Project.strip(ch: Int, f: (Channel) -> Channel) =
        copy(mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == ch) f(c) else c }))

    private fun playSong(vm: RhythmViewModel) {
        vm.playSongPart(0)
        vm.setFollowSong(false)
        pass(1_000)
        assertTrue("the song plays", sink.playing)
    }

    /** A pad of the Live launched while the song plays: the part loops, the instrument has its notes back. */
    private fun takeOver(vm: RhythmViewModel) {
        vm.launchPad(SongPart.DRUMS, 1)
        pass()
        assertTrue("the music goes on", sink.playing)
        assertEquals("the instrument has its notes back", 2, sink.notes)
        assertEquals("still frozen", setOf(0), Freeze.frozenIds(vm.project.value))
    }

    private fun record(vm: RhythmViewModel) {
        vm.togglePerformance()
        pass()
        sink.step = 16
        pass(300)
        sink.step = 40
        pass(300)
        assertTrue("it records: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        assertEquals("the instrument plays the take", 2, sink.notes)
    }

    private fun endTake(vm: RhythmViewModel) {
        vm.togglePerformance()
        pass(500)
        assertTrue("it is written: ${vm.take.value}", vm.take.value is TakeUi.Done)
    }

    @Test
    fun control_aFrozenTrackNotCutIsHeardInTheLive() {
        val vm = open()
        playSong(vm)
        takeOver(vm)
        assertTrue(sink.instrument())
        end(vm)
    }

    @Test
    fun aFrozenTrackCutInTheMixStaysSilentWhenILaunchAPad() {
        val vm = open()
        playSong(vm)
        vm.toggleMute(ice)
        pass()
        assertEquals("its frozen sound is cut", false, sink.strip(ice))
        takeOver(vm)
        assertEquals("the cut track sounds in the Live", false, sink.instrument())
        end(vm)
    }

    /** The project opened with the track already cut. */
    @Test
    fun aFrozenTrackSavedCutStaysSilentWhenILaunchAPad() {
        val vm = open(song().strip(ice) { it.copy(mute = true) })
        playSong(vm)
        takeOver(vm)
        assertEquals("the cut track sounds in the Live", false, sink.instrument())
        end(vm)
    }

    /** During the take, and once it is over. */
    @Test
    fun aFrozenTrackCutStaysSilentInATakeAndAfterIt() {
        val vm = open()
        vm.toggleMute(ice)
        pass()
        record(vm)
        val during = sink.instrument()
        endTake(vm)
        assertEquals("sounds during the take, after it", false to false, during to sink.instrument())
        end(vm)
    }

    /** Cut, then given back while the part loops: heard at once. */
    @Test
    fun aFrozenTrackGivenItsSoundBackIsHeardAtOnceInTheLive() {
        val vm = open()
        vm.toggleMute(ice)
        pass()
        playSong(vm)
        takeOver(vm)
        val cut = sink.instrument()
        vm.toggleMute(ice)
        pass()
        assertEquals("cut, then given back", false to true, cut to sink.instrument())
        end(vm)
    }

    /** Cut before the freeze: « Muet » followed on the frozen sound, where it is taken off. */
    @Test
    fun aTrackCutBeforeItsFreezeIsHeardOnceItsSoundIsGivenBack() {
        val vm = open(song { it.copy(mute = true) })
        assertEquals("the freeze keeps « Muet »", true, vm.project.value.mixer.channels[ice].mute)
        vm.toggleMute(ice)
        pass()
        playSong(vm)
        assertEquals("its frozen sound is heard", true, sink.strip(ice))
        takeOver(vm)
        assertEquals("it sounds in the song, not in the Live", true, sink.instrument())
        end(vm)
    }

    @Test
    fun anotherTrackAloneSilencesTheFrozenOneInTheLive() {
        val vm = open()
        vm.toggleSolo(lead)
        pass()
        playSong(vm)
        takeOver(vm)
        assertEquals("lead, frozen track", true to false, sink.strip(lead) to sink.instrument())
        end(vm)
    }

    @Test
    fun theFrozenTrackAloneIsTheOnlyOneHeardInTheLive() {
        val vm = open()
        playSong(vm)
        vm.toggleSolo(ice)
        pass()
        takeOver(vm)
        assertEquals("frozen track, lead", true to false, sink.instrument() to sink.strip(lead))
        vm.toggleSolo(ice)
        pass()
        assertEquals("no longer alone: both", true to true, sink.instrument() to sink.strip(lead))
        end(vm)
    }

    /** « Dégeler »: the cut goes back to the instrument, where it can be taken off. */
    @Test
    fun aCutTrackThawedStaysSilentThenObeysItsOwnSwitch() {
        val vm = open()
        vm.toggleMute(ice)
        pass()
        vm.unfreezeTrack(0)
        pass()
        assertEquals("thawed", emptySet<Int>(), Freeze.frozenIds(vm.project.value))
        vm.toggleTransport(songStep = NativeEngine.OUTSIDE_SONG)
        pass()
        val thawed = sink.instrument()
        vm.toggleMute(inst)
        pass()
        assertEquals("thawed, then given back", false to true, thawed to sink.instrument())
        end(vm)
    }

    /** The Live column silenced and given back does not undo the cut made in the mix. */
    @Test
    fun theLiveColumnGivenBackDoesNotUndoTheCut() {
        val vm = open()
        vm.toggleMute(ice)
        pass()
        playSong(vm)
        takeOver(vm)
        vm.toggleLiveMute(SongPart.inst(0))
        pass()
        vm.toggleLiveMute(SongPart.inst(0))
        pass()
        assertEquals("the cut track sounds in the Live", false, sink.instrument())
        end(vm)
    }

    /** The columns of the two instruments on the Live page: « coupée » is shown exactly when nothing is heard. */
    private fun assertShownAsHeard(what: String, vm: RhythmViewModel, frozen: Boolean, other: Boolean) {
        val cut = vm.liveMuted.value + vm.liveCutElsewhere()
        assertEquals("$what, heard (frozen, other)", frozen to other, sink.instrument() to sink.strip(lead))
        assertEquals("$what, shown as heard", frozen to other, (SongPart.inst(0) !in cut) to (SongPart.inst(1) !in cut))
    }

    /** « Ce que l'écran montre est toujours ce qu'on entend, gelée ou non, et après dégel. » */
    @Test
    fun theLiveColumnOfAFrozenTrackSaysWhatIsHeard() {
        val vm = open()
        playSong(vm)
        takeOver(vm)
        assertShownAsHeard("nothing touched", vm, frozen = true, other = true)
        vm.toggleMute(ice)
        pass()
        assertShownAsHeard("frozen, cut", vm, frozen = false, other = true)
        vm.toggleMute(ice)
        pass()
        assertShownAsHeard("given back", vm, frozen = true, other = true)
        end(vm)
    }

    @Test
    fun aFrozenTrackAloneIsNeverShownCutInTheLive() {
        val vm = open()
        playSong(vm)
        takeOver(vm)
        vm.toggleSolo(ice)
        pass()
        assertShownAsHeard("frozen, alone", vm, frozen = true, other = false)
        vm.toggleSolo(ice)
        vm.toggleSolo(lead)
        pass()
        assertShownAsHeard("the other alone", vm, frozen = false, other = true)
        end(vm)
    }

    /** « Muet » put before the freeze, taken off the frozen sound: it plays, and its column says so. */
    @Test
    fun aTrackCutBeforeItsFreezeThenGivenBackIsNotShownCutInTheLive() {
        val vm = open(song { it.copy(mute = true) })
        playSong(vm)
        takeOver(vm)
        assertShownAsHeard("cut before its freeze", vm, frozen = false, other = true)
        vm.toggleMute(ice)
        pass()
        assertShownAsHeard("given back", vm, frozen = true, other = true)
        end(vm)
    }

    /** M on a column shown cut gives its sound back, in one undo step. */
    @Test
    fun theLiveColumnOfACutFrozenTrackGivesItsSoundBack() {
        val vm = open()
        playSong(vm)
        takeOver(vm)
        vm.toggleMute(ice)
        pass()
        vm.toggleLiveMute(SongPart.inst(0))
        pass()
        assertShownAsHeard("M on the cut column", vm, frozen = true, other = true)
        assertTrue("said: ${vm.notice.value}", vm.notice.value.orEmpty().contains("coupé dans Mix"))
        vm.undo()
        pass()
        assertEquals("one undo step", true, vm.project.value.mixer.channels[ice].mute)
        assertEquals("shown cut again", true, SongPart.inst(0) in vm.liveCutElsewhere())
        end(vm)
    }

    /** M on the column of the frozen track heard alone silences it, and leaves « Solo » where it is. */
    @Test
    fun theLiveColumnOfAFrozenTrackAloneCutsIt() {
        val vm = open()
        playSong(vm)
        takeOver(vm)
        vm.toggleSolo(ice)
        pass()
        vm.toggleLiveMute(SongPart.inst(0))
        pass()
        assertShownAsHeard("M on the column alone", vm, frozen = false, other = false)
        assertEquals("« Solo » stays", true, vm.project.value.mixer.channels[ice].solo)
        end(vm)
    }

    /** A sound frozen by an older version left « Muet » on the instrument: shown cut, and M gives it back. */
    @Test
    fun aTrackFrozenCutByAnOlderVersionIsGivenBackByItsLiveColumn() {
        val p = song().strip(inst) { it.copy(mute = true) }
        val vm = open(p.withAudioTrack(Freeze.audioOf(p, 0)!!.copy(frozenContext = null)))
        playSong(vm)
        takeOver(vm)
        assertShownAsHeard("frozen by an older version", vm, frozen = false, other = true)
        vm.toggleLiveMute(SongPart.inst(0))
        pass()
        assertShownAsHeard("M on its column", vm, frozen = true, other = true)
        end(vm)
    }

    @Test
    fun theLiveColumnOfAThawedTrackSaysWhatIsHeard() {
        val vm = open()
        vm.toggleMute(ice)
        pass()
        vm.unfreezeTrack(0)
        pass()
        vm.toggleTransport(songStep = NativeEngine.OUTSIDE_SONG)
        pass()
        assertShownAsHeard("thawed, cut", vm, frozen = false, other = true)
        vm.toggleLiveMute(SongPart.inst(0))
        pass()
        assertShownAsHeard("thawed, M on its column", vm, frozen = true, other = true)
        end(vm)
    }

    /** The column cut by M as well, then given back: not a moment of sound goes out. */
    @Test
    fun theLiveColumnGivenBackNeverLetsTheCutTrackOut() {
        val vm = open()
        playSong(vm)
        takeOver(vm)
        vm.toggleLiveMute(SongPart.inst(0))
        vm.toggleMute(ice)
        pass()
        vm.toggleLiveMute(SongPart.inst(0))
        assertEquals("heard for a moment", false, sink.instrument())
        end(vm)
    }

    private companion object {
        const val SYNTH_NOTE_COUNT = 27
        const val STAGING = 39
        const val MARK_SONG = 75
    }
}
