package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18-rythme-97, 137, 294 and 305: tracks added, duplicated, renamed, and the melody known in every language. */
@RunWith(RobolectricTestRunner::class)
class C18t90TracksTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Silent : CommandSink {
        private var next = 1L
        /** The curves' targets the live engine was told, in order (CMD_AUTOMATION_TARGET of the bridge). */
        val curves = java.util.concurrent.CopyOnWriteArrayList<Int>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L && type == 37) curves += b }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    @After
    fun noEngine() {
        I18n.lang = Lang.FR
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun open(p: Project): RhythmViewModel {
        val file = "c18t90-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(file, p.copy(name = file))
        CurrentProject.set(app, file)
        NativeEngine.sink = Silent()
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (vm.project.value.name != file) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        return vm
    }

    private fun full(): Project = (1..7).fold(Project()) { p, i -> p.addTrack("P$i", 0)!! }

    private fun RhythmViewModel.withoutTheFirstOfEight() = apply {
        deleteTrack(0)
        assertTrue("seven tracks are left", project.value.firstTrackDeleted && project.value.tracks.size == 7)
        dismissNotice()
    }

    /** Seven tracks left: « + Piste » makes the eighth, empty, shown and heard. */
    @Test
    fun aTrackIsAddedAfterTheFirstOfEightIsDeleted() {
        val vm = open(full()).withoutTheFirstOfEight()
        vm.addTrack()
        val p = vm.project.value
        assertNull("refused", vm.notice.value)
        assertFalse("the eighth track is there", p.firstTrackDeleted)
        assertEquals(8, p.instrumentTracks.size)
        assertEquals("the new one is shown", 0, vm.selectedTrack.value)
        assertTrue("it is empty", p.track(0).notes.notes.isEmpty())
        assertEquals("the others are kept", (1..7).map { "P$it" }, p.tracks.map { it.name })
        vm.undo()
        assertTrue("undone in one step", vm.project.value.firstTrackDeleted)
    }

    /** Seven tracks left: « Dupliquer » makes the eighth too, with the notes. */
    @Test
    fun aTrackIsDuplicatedAfterTheFirstOfEightIsDeleted() {
        val note = listOf(Note(0, 40, 2))
        val vm = open(full().let { p -> p.withTrack(p.track(3).copy(notes = p.track(3).notes.copy(notes = note))) }).withoutTheFirstOfEight()
        vm.duplicateTrack(3)
        val p = vm.project.value
        assertNull("refused", vm.notice.value)
        assertFalse("the eighth track is there", p.firstTrackDeleted)
        assertEquals("the copy holds the notes", note, p.track(0).notes.notes)
        assertEquals("the copy is shown", 0, vm.selectedTrack.value)
    }

    /** The copy's curve reaches the engine at once, without waiting for another change (C18-rythme-97). */
    @Test
    fun aDuplicatedTracksCurveIsHeardAtOnce() {
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, InstrumentTrack.mixerChannel(1)), List(AutomationLane.STEPS) { 0.2f })
        val vm = open(Project().addTrack("Basse")!!.copy(automation = listOf(lane)))
        val sink = NativeEngine.sink as Silent
        sink.curves.clear()
        vm.duplicateTrack(1)
        val copy = AutoTarget(AutoTarget.VOLUME, InstrumentTrack.mixerChannel(2)).pack()
        assertTrue("the engine never heard of the copy's curve: ${sink.curves}", copy in sink.curves)
    }

    /** Eight tracks that are all there: the ninth is still refused. */
    @Test
    fun control_aNinthTrackIsRefused() {
        val vm = open(full())
        vm.addTrack()
        assertEquals(7, vm.project.value.tracks.size)
        assertTrue("said", vm.notice.value != null)
    }

    @Test
    fun control_aTrackIsAddedAfterAnotherOfEightIsDeleted() {
        val vm = open(full())
        vm.deleteTrack(3)
        assertEquals(6, vm.project.value.tracks.size)
        vm.addTrack()
        assertEquals(7, vm.project.value.tracks.size)
    }

    private fun melodyTracksAfterRenaming(lang: Lang): Int {
        val vm = open(Project().addTrack("Lead")!!)
        I18n.lang = lang
        val mine = vm.simpleMelodyTrack()!!
        // « Renommer », then OK: the field holds the name shown.
        vm.renameTrack(mine, DefaultNames.shown(vm.project.value.track(mine).name))
        val before = vm.project.value.tracks.size
        vm.simpleMelodyTrack()
        return vm.project.value.tracks.size - before
    }

    @Test
    fun control_inFrenchMyMelodyIsFoundAgain() = assertEquals(0, melodyTracksAfterRenaming(Lang.FR))

    @Test
    fun inEnglishMyMelodyIsFoundAgainAfterAnUntouchedRename() = assertEquals("a second « My melody »", 0, melodyTracksAfterRenaming(Lang.EN))

    /** A name really typed is kept. */
    @Test
    fun control_aNewNameIsWritten() {
        val vm = open(Project().addTrack("Lead")!!)
        I18n.lang = Lang.EN
        vm.renameTrack(1, " Solo ")
        assertEquals("Solo", vm.project.value.track(1).name)
    }

    /** A track called « Melody » (typed in English), the app in German: it reads « Melodie », and is the melody track. */
    @Test
    fun aMelodyTrackNamedInAnotherLanguageIsStillTheMelody() {
        val (p, id) = Project(tempoBpm = 120.0).addTrack("Melody")!!.let { it to it.instrumentTracks.last().id }
        I18n.lang = Lang.EN
        assertEquals("the control: in English", id, open(p).melodyTrackId())
        I18n.lang = Lang.DE
        assertEquals("the screen says", tr("Mélodie"), DefaultNames.shown("Melody"))
        assertEquals(id, open(p).melodyTrackId())
    }

    /** « Ma mélodie » made next to a track « Melody » with a sound of its own, the app in [lang]: has it that sound? */
    private fun myMelodyTakesItsSound(lang: Lang): Boolean {
        val p = Project(tempoBpm = 120.0).addTrack("Melody")!!
        val id = p.instrumentTracks.last().id
        val sound = SynthPatch().with(0, 0.13f)
        I18n.lang = lang
        val vm = open(p.withTrack(p.track(id).copy(synth = sound)))
        vm.selectTrack(0)
        val mine = vm.simpleMelodyTrack()!!
        assertNotEquals(id, mine)
        return vm.project.value.track(mine).synth == sound
    }

    @Test
    fun myMelodyTakesTheSoundOfTheMelodyNamedInEnglish() = assertTrue("a French app gives another sound", myMelodyTakesItsSound(Lang.FR))

    @Test
    fun control_inEnglishMyMelodyTakesThatSound() = assertTrue(myMelodyTakesItsSound(Lang.EN))
}
