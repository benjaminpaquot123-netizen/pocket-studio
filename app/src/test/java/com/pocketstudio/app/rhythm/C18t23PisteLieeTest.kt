package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.Note
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.sceneView
import com.pocketstudio.model.track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-23: replays of CHERCHE-18. */
@RunWith(RobolectricTestRunner::class)
class C18t23PisteLieeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true }
    }

    private fun RhythmViewModel.at(step: Double) {
        recordPositionForTest = step
        playedClockForTest = step
    }

    private fun RhythmViewModel.play(pitch: Int, from: Double, to: Double) {
        at(from)
        synthNoteOn(pitch, 0.8f)
        at(to)
        synthNoteOff(pitch)
    }

    /** The assistant's song with its « Basse », « Sub » and « Basse 2 »; the bass shown. Its ids: bass, sub. */
    private fun withSub(vm: RhythmViewModel): Pair<Int, Int> {
        val style = StarterWizard.style("jump_up")!!
        val built = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
        vm.session.edit { built }
        val p = vm.project.value
        val bass = p.instrumentTracks.first { it.name == "Basse" }.id
        vm.selectScene(2)
        vm.selectTrack(bass)
        return bass to p.instrumentTracks.first { it.name == StarterWizard.SUB_TRACK }.id
    }

    private fun assertSubFollows(what: String, vm: RhythmViewModel, bass: Int, sub: Int) {
        val p = vm.project.value
        fun sorted(n: List<Note>) = n.sortedWith(compareBy({ it.start }, { it.pitch }))
        p.allScenes.indices.forEach { s ->
            val v = p.sceneView(s)
            assertEquals("$what, part ${s + 1}", StarterWizard.subNotes(sorted(v.track(bass).notes.notes)), sorted(v.track(sub).notes.notes))
        }
    }

    @Test
    fun control_theSubFollowsTheTakeItself() {
        val vm = vm()
        val (bass, sub) = withSub(vm)
        vm.recordTake(TakeSource.KEYS)
        vm.play(43, 5.3, 6.4)
        vm.recordTake(TakeSource.KEYS)
        assertEquals(1, vm.noteTake.value!!.notes)
        assertSubFollows("the take", vm, bass, sub)
    }

    @Test
    fun theSubFollowsTheTakePutInTime() {
        val vm = vm()
        val (bass, sub) = withSub(vm)
        vm.recordTake(TakeSource.KEYS)
        vm.play(43, 5.3, 6.4)
        vm.recordTake(TakeSource.KEYS)
        vm.takeInTime(1f)
        assertSubFollows("« Remettre en rythme »", vm, bass, sub)
    }

    @Test
    fun theSubLetsGoOfTheTakeRedone() {
        val vm = vm()
        val (bass, sub) = withSub(vm)
        vm.recordTake(TakeSource.KEYS)
        vm.play(43, 5.3, 6.4)
        vm.recordTake(TakeSource.KEYS)
        vm.redoTake()
        assertSubFollows("« Refaire »", vm, bass, sub)
    }

    @Test
    fun theSubFollowsWhatIsKeptAfterwards() {
        val vm = vm()
        val (bass, sub) = withSub(vm)
        val before = vm.project.value
        vm.togglePlay()
        vm.play(43, 5.3, 6.4)
        vm.keepPlayed(TakeSource.KEYS)
        assertTrue("the bass got the note", vm.project.value.track(bass).notes != before.track(bass).notes)
        assertSubFollows("« Garder ce que je viens de jouer »", vm, bass, sub)
    }

    /** One ↶ takes back the notes kept and those of the Sub together. */
    @Test
    fun oneUndoTakesBackWhatIsKeptAndTheSubsNotes() {
        val vm = vm()
        withSub(vm)
        val before = vm.project.value
        vm.togglePlay()
        vm.play(43, 5.3, 6.4)
        vm.keepPlayed(TakeSource.KEYS)
        val kept = vm.project.value
        vm.undo()
        assertEquals(before.instrumentTracks, vm.project.value.instrumentTracks)
        vm.redo()
        assertEquals(kept.instrumentTracks, vm.project.value.instrumentTracks)
    }
}
