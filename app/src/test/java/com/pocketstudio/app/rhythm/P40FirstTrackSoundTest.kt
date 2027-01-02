package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.NewTracks
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.model.SimpleMelody
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * P-40, S-89-1: « Je ferme et rouvre l'appli : le son choisi sur ma première piste et mes réglages de la 303 comptent
 * toujours comme mes choix. » S-89-2: « J'ai réglé la 808 ou le sample de ma première piste : « Ma mélodie » prend ce son. »
 */
@RunWith(RobolectricTestRunner::class)
class P40FirstTrackSoundTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        ClosingSaves.awaitIdleBlocking(15_000)
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    /** The app opened on song [id], as [p] when given (else as last saved). */
    private fun open(id: String, p: Project? = null): RhythmViewModel {
        if (p != null) ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.tracks.size == 2 }
        return vm
    }

    /** A song whose first track is its melody, sounding as [sound] makes it, with a « Ma mélodie » already there. */
    private fun song(sound: (InstrumentTrack) -> InstrumentTrack = { it }): Project {
        val p = Project(synthTrackName = "Mélodie").addTrack("Basse")!!
        val melody = SimpleMelody.add(p.copy(tracks = emptyList()), 0, null)!!
        return melody.withTrack(sound(melody.track(0)).copy(name = "Mélodie")).also { check(it.tracks.size == 1) }
            .addTrack("Basse")!!
    }

    /** « ● Enregistrer ma mélodie » asked from the first track: the sound « Ma mélodie » plays then. */
    private fun RhythmViewModel.take(): InstrumentTrack {
        selectTrack(0)
        simpleMelodyTrack()
        return project.value.track(SimpleMelody.trackOf(project.value)!!)
    }

    private fun saved(vm: RhythmViewModel) = kotlinx.coroutines.runBlocking { assertTrue(vm.session.flush()) }

    // S-89-1

    @Test
    fun theSoundChosenOnMyFirstTrackIsStillMyChoiceOnceTheAppIsReopened() {
        val chosen = SoundLibrary.SYNTH.last()
        val vm = open("p40-choix", song())
        vm.selectTrack(0)
        vm.applySynthPreset(chosen.sound, name = chosen.name)
        saved(vm)
        val again = open("p40-choix")
        assertEquals(chosen.sound, again.project.value.track(0).synth)
        assertEquals(chosen.sound, again.take().synth)
    }

    @Test
    fun my303SettingsAreStillMineOnceTheAppIsReopened() {
        val vm = open("p40-acide", song())
        vm.setAcidSound(1, 0.21f)
        vm.setAcidSound(2, 0.87f)
        assertTrue(vm.acidTunedUnkept())
        saved(vm)
        val again = open("p40-acide")
        assertEquals(vm.project.value.acid.sound, again.project.value.acid.sound)
        assertTrue(again.acidTunedUnkept())
    }

    /** Another song with the same sounds, where nothing was chosen, stays without a choice. */
    @Test
    fun controlAnotherSongDoesNotTakeTheseChoices() {
        val chosen = SoundLibrary.SYNTH.last()
        val vm = open("p40-un", song())
        vm.selectTrack(0)
        vm.applySynthPreset(chosen.sound, name = chosen.name)
        vm.setAcidSound(1, 0.21f)
        saved(vm)
        val other = open("p40-deux", vm.project.value)
        assertFalse(other.acidTunedUnkept())
        assertNotEquals(chosen.sound, other.take().synth)
    }

    @Test
    fun controlASongOpenedAsMadeHasNoChoice() {
        val vm = open("p40-neuf", song { it.copy(synth = SoundLibrary.SYNTH.last().sound) })
        assertFalse(vm.acidTunedUnkept())
        assertNotEquals(SoundLibrary.SYNTH.last().sound, vm.take().synth)
    }

    // S-89-2

    private fun bass(voice: PadVoice) = song { it.copy(engine = InstrumentTrack.ENGINE_808, voice808 = voice) }

    @Test
    fun my808SettingsOnTheFirstTrackGoToMyMelody() {
        val mine = PadVoice(PadVoice.BASS_808).with(PadVoice.GLIDE, NewTracks.GLIDE_808).with(PadVoice.TUNE, 3f)
        val t = open("p40-808", bass(mine)).take()
        assertEquals(InstrumentTrack.ENGINE_808, t.engine)
        assertEquals(mine, t.voice808)
    }

    @Test
    fun mySampleSettingsOnTheFirstTrackGoToMyMelody() {
        for ((i, mine) in listOf(
            SampledPatch(file = "p40.wav", attack = 0.3f), SampledPatch(file = "p40.wav", loop = true), SampledPatch(file = "p40.wav", release = 1.1f),
            SampledPatch(file = "p40.wav", start = 0.2f), SampledPatch(file = "p40.wav", glide = 0.33f), SampledPatch(file = "p40.wav", sustain = 0.5f),
        ).withIndex()) {
            val t = open("p40-sample-$i", song { it.copy(engine = InstrumentTrack.ENGINE_SAMPLED, sampled = mine) }).take()
            assertEquals("$mine", InstrumentTrack.ENGINE_SAMPLED, t.engine)
            assertEquals(mine, t.sampled)
        }
    }

    /** As the app itself sets them: no choice of anybody. */
    @Test
    fun controlSoundsTheAppSetItselfAreNoChoice() {
        val own = listOf(
            bass(PadVoice(PadVoice.BASS_808)), bass(PadVoice(PadVoice.BASS_808).with(PadVoice.GLIDE, NewTracks.GLIDE_808)),
        ) + listOf(
            SampledPatch(file = "p40.wav"), SampledPatch(file = "p40.wav", root = 52f, release = 0.4f, gain = 0.7f, fittedFrom = 40f),
            SampledPatch(file = "p40.wav", glide = SampledPatch.SLIDE, release = 0.08f), SampledPatch(file = "p40.wav", release = 0.2f), SampledPatch(file = "p40.wav", release = 0.15f),
        ).map { s -> song { it.copy(engine = InstrumentTrack.ENGINE_SAMPLED, sampled = s) } }
        for ((i, p) in own.withIndex()) {
            assertEquals("n° $i", InstrumentTrack.ENGINE_SYNTH, open("p40-auto-$i", p).take().engine)
        }
    }
}
