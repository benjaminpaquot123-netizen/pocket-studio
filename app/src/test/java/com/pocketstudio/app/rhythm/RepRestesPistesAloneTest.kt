package com.pocketstudio.app.rhythm

import com.pocketstudio.model.guide.GuideTrack
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Two leftovers of C18T-84 on a take laid on the song heard alone, C18-rythme-191 and 243. */
@RunWith(RobolectricTestRunner::class)
class RepRestesPistesAloneTest : RepRestesPistesBase() {
    private fun voice(): Project {
        val p = Project(song = List(6) { SongPart(0) }, drums = DrumPattern().toggle(0, 0)).sanitized().addAudioTrack("Voix")!!
        return p.withAudioTrack(p.audioTracks[0].copy(
            clip = AudioClip("a.wav", "Voix", 4.0, start = 0, loopSteps = 32, song = true),
            previous = AudioClip("b.wav", "Voix 2", 2.0, start = 64, loopSteps = 16, song = true)))
    }

    private fun aloneFromALoop(): RhythmViewModel {
        val vm = open(voice())
        vm.toggleTransport(songStep = NativeEngine.OUTSIDE_SONG)
        pass()
        vm.listenToTakesAlone(0)
        pass(500)
        assertNotNull("the take loops at its place", sink.mark)
        assertEquals(0, sink.from)
        return vm
    }

    /** « Une partie du morceau lancée pendant l'écoute seule d'une prise : le morceau joue, sans revenir à la prise. » */
    @Test
    fun aPartOfTheSongLaunchedIsNotPulledBackToTheTake() {
        val vm = aloneFromALoop()
        vm.playSongPart(1)
        pass(500)
        assertNull("the song would jump back to the take", sink.mark)
        end(vm)
    }

    /** « … et quand j'arrête l'écoute seule, le morceau continue. » */
    @Test
    fun theSongGoesOnWhenTheTakeIsNoLongerAlone() {
        val vm = aloneFromALoop()
        vm.playSongPart(1)
        pass(500)
        vm.stopAlone()
        pass()
        assertTrue("the song was left", sink.inSong)
        assertTrue(sink.playing)
        end(vm)
    }

    @Test
    fun control_theLoopLeavesTheSongWhenNothingElseWasAsked() {
        val vm = aloneFromALoop()
        vm.stopAlone()
        pass()
        assertFalse(sink.inSong)
        assertNull(sink.mark)
        end(vm)
    }

    /** « Une autre prise choisie pendant l'écoute seule s'entend tout de suite, à sa place dans le morceau. » */
    @Test
    fun anotherTakeChosenIsHeardAtItsOwnPlace() {
        val vm = aloneFromALoop()
        vm.chooseTake(0, 0)
        pass(500)
        assertNotNull("still alone", vm.alone.value)
        assertTrue(sink.playing)
        assertEquals("it starts where the take chosen is", 64, sink.from)
        assertEquals(16 to 64, sink.mark)
        vm.stopAlone()
        pass()
        assertTrue("the music that played goes on", sink.playing)
        end(vm)
    }

    /** « « Écouter seul » sur un pad sans aucun coup : l'appli dit qu'il n'a pas de coup, jamais « Joue en boucle » dans le silence. » */
    @Test
    fun aPadWithoutAHitIsNotLoopedInSilence() {
        val vm = open(Project(drums = DrumPattern().toggle(0, 0)))
        vm.toggleAlone(AloneTarget.ofKey(GuideTrack.pad(6)))
        pass()
        assertNull(vm.alone.value)
        assertFalse(sink.playing)
        assertEquals(tr("Ce pad n'a pas encore de coup : pose-en un dans la grille pour l'écouter seul."), vm.notice.value)
        end(vm)
    }

    @Test
    fun control_aPadWithAHitIsHeardAlone() {
        val vm = open(Project(drums = DrumPattern().toggle(0, 0)))
        vm.toggleAlone(AloneTarget.ofKey(GuideTrack.pad(0)))
        pass()
        assertNotNull(vm.alone.value)
        assertTrue(sink.playing)
        end(vm)
    }

    private val bass = InstrumentTrack.mixerChannel(1)

    /** A kick and a bass the project keeps soloed, the bass heard alone. */
    private fun bassAlone(): RhythmViewModel {
        var p = Project(song = listOf(SongPart(0))).addTrack("Basse")!!
        p = p.copy(tracks = p.tracks.map { it.copy(notes = NoteClip(notes = listOf(Note(0, 36, 40)))) }, drums = p.drums.setHit(0, 0, true))
        p = p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == bass) c.copy(solo = true) else c }))
        val vm = open(p)
        vm.toggleAlone(AloneTarget.ofSongKey("inst:1"), from = "mix")
        pass()
        assertTrue(sink.heardTrack(bass))
        assertFalse(sink.heardPad(0))
        return vm
    }

    private fun stillAlone(vm: RhythmViewModel) {
        pass()
        assertFalse("the project's solo is gone", vm.project.value.mixer.channels.any { it.solo })
        assertNotNull(vm.alone.value)
        assertTrue(sink.heardTrack(bass))
        assertFalse("« Écouter seule » still lit, and the kick is heard", sink.heardPad(0))
        end(vm)
    }

    /** C18-rythme-243: « Tout désactiver » leaves the track heard alone alone. */
    @Test
    fun theBannerLeavesTheTrackHeardAloneAlone() = bassAlone().let { it.clearSolos(); stillAlone(it) }

    @Test
    fun control_theTracksOwnButtonLeavesItAlone() = bassAlone().let { it.toggleSolo(bass); stillAlone(it) }

    /** « Je vide le morceau pendant l'écoute seule de sa prise, puis je l'arrête : la boucle repart hors du morceau. » */
    @Test
    fun aSongEmptiedMeanwhileIsLeft() {
        val vm = aloneFromALoop()
        repeat(vm.project.value.song.size) { vm.removeSongPart(0) }
        assertTrue(vm.project.value.song.isEmpty())
        pass(500)
        assertTrue("still the take's place", sink.inSong)
        vm.stopAlone()
        pass()
        assertTrue("the loop goes on", sink.playing)
        assertFalse("the loop keeps the song's place", sink.inSong)
        end(vm)
    }

    /** « … le morceau continue », the take heard alone from silence too: the song was asked for since. */
    @Test
    fun theSongAskedForMeanwhileGoesOnWhenTheTakeWasBegunFromSilence() {
        val vm = open(voice())
        vm.listenToTakesAlone(0)
        pass(500)
        assertTrue(sink.playing)
        vm.playSongPart(1)
        pass(500)
        vm.stopAlone()
        pass()
        assertTrue("the song asked for was stopped", sink.playing)
        assertTrue("the song was left", sink.inSong)
        end(vm)
    }

    /** Begun from silence and nothing asked for since: the loop stops, as before. */
    @Test
    fun control_aTakeBegunFromSilenceStops() {
        val vm = open(voice())
        vm.listenToTakesAlone(0)
        pass(500)
        assertTrue(sink.playing)
        vm.stopAlone()
        pass()
        assertFalse(sink.playing)
        end(vm)
    }
}
