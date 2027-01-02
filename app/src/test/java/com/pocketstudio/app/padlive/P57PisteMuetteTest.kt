package com.pocketstudio.app.padlive

import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.Channel
import com.pocketstudio.model.Project
import com.pocketstudio.model.addAudioTrack
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-57, S-91-11: « Je pose ma prise de pads sur une piste vide muette : je l'entends, et aucune ancienne prise ne sort de la liste sans qu'on me le dise. » */
@RunWith(RobolectricTestRunner::class)
class P57PisteMuetteTest : P57PadBench() {
    /** Eight tracks: seven hold a sound, the last is empty but for [others] older takes. */
    private fun full(vm: RhythmViewModel, others: Int = 0, strip: (Channel) -> Channel = { it }) {
        val file = vm.project.value.live.at(1)!!.file
        vm.session.edit { p0 ->
            var p = p0
            repeat(AudioTrack.MAX) { p = p.addAudioTrack("Piste $it") ?: p }
            val last = p.audioTracks.last()
            p = p.copy(audioTracks = p.audioTracks.map { t ->
                if (t.id != last.id) t.copy(clip = AudioClip(file, "Son", 1.0, song = true))
                else List(others) { AudioClip("ancienne$it.wav", "Prise $it", 1.0, song = true) }.let { t.copy(previous = it.firstOrNull(), older = it.drop(1)) }
            })
            val at = AudioTrack.mixerChannel(last.id)
            p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == at) strip(c) else c }))
        }
        idle()
    }

    private fun strip(p: Project) = p.audioTracks.single { it.clip?.name == "Pads live" }.let { p.mixer.channels[AudioTrack.mixerChannel(it.id)] }

    private fun take(vm: RhythmViewModel) {
        begin(vm)
        touch(vm, 17, 0)
        end(vm)
        written(vm)
    }

    @Test
    fun onAMutedTrackThePadsAreHeard() {
        val vm = ready()
        full(vm) { it.copy(mute = true) }
        take(vm)
        assertFalse(strip(vm.project.value).mute)
    }

    @Test
    fun onATrackAtZeroThePadsAreHeard() {
        val vm = ready()
        full(vm) { it.copy(volume = 0f) }
        take(vm)
        assertEquals(0.8f, strip(vm.project.value).volume, 0.001f)
    }

    /** « Annuler » still knows the take as its own step, the track made heard included. */
    @Test
    fun theTakeOnAMutedTrackIsStillUndone() {
        val vm = ready()
        full(vm) { it.copy(mute = true) }
        val before = vm.project.value
        begin(vm)
        touch(vm, 17, 0)
        end(vm)
        val done = vm.project.value
        written(vm)
        assertTrue("the pads are no step of their own", sameStep(done.undoKey(), vm.project.value.undoKey()))
        vm.undo()
        idle()
        assertEquals(before.audioTracks, vm.project.value.audioTracks)
        assertTrue(vm.project.value.mixer.channels[AudioTrack.mixerChannel(before.audioTracks.last().id)].mute)
    }

    /** Its eight takes are kept: the ninth pushes the oldest out, and it is said by its name. */
    @Test
    fun anOldTakePushedOutIsSaid() {
        val vm = ready()
        full(vm, others = 7)
        take(vm)
        assertTrue("control: all eight", vm.project.value.audioTracks.last().otherTakes.any { it.name == "Prise 6" })
        val said = ArrayList<String>()
        val listen = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined).launch { vm.notice.collect { n -> n?.let(said::add) } }
        take(vm)
        listen.cancel()
        val kept = vm.project.value.audioTracks.last().otherTakes.any { it.name == "Prise 6" }
        assertTrue("gone without a word: $said", kept || said.any { "Prise 6" in it && "oubliée" in it })
    }

    /** The same, two takes in a row and the project closed before their pads were written: said on the next opening. */
    @Test
    fun anOldTakePushedOutAtCloseIsSaid() {
        val vm = ready()
        full(vm, others = 7)
        repeat(2) {
            begin(vm)
            touch(vm, 17, 0)
            end(vm)
        }
        assertEquals("control: none is written yet", 0, vm.project.value.audioTracks.last().otherTakes.count { it.name == "Pads live" })
        assertTrue("control: all are there", vm.project.value.audioTracks.last().otherTakes.any { it.name == "Prise 6" })
        close()
        val again = open()
        settle { again.project.value.liveTake.isNotEmpty() }
        assertEquals("both takes are written", 2, again.project.value.audioTracks.last().let { listOfNotNull(it.clip) + it.otherTakes }.count { it.name == "Pads live" })
        val kept = again.project.value.audioTracks.last().otherTakes.any { it.name == "Prise 6" }
        val said = again.notice.value.orEmpty()
        assertTrue("gone without a word: « $said »", kept || ("Prise 6" in said && "oubliée" in said))
    }

    /** Another project opened first: the word names the one whose list lost it. */
    @Test
    fun onAnotherProjectTheOldTakeIsSaidWithItsSong() {
        val vm = ready()
        vm.session.edit { it.copy(name = "Nuit P57") }
        full(vm, others = 7)
        repeat(2) {
            begin(vm)
            touch(vm, 17, 0)
            end(vm)
        }
        close()
        val other = "p57-other-" + System.nanoTime()
        com.pocketstudio.model.ProjectStore(java.io.File(app.filesDir, "projects")).save(other, com.pocketstudio.model.PadLive.newProject().sanitized())
        com.pocketstudio.app.projects.CurrentProject.set(app, other)
        val again = open()
        settle { again.notice.value != null }
        val said = again.notice.value.orEmpty()
        assertTrue("control: « $said »", "Prise 6" in said && "oubliée" in said)
        assertTrue("which song? « $said »", "« Nuit P57 »" in said)
    }
}
