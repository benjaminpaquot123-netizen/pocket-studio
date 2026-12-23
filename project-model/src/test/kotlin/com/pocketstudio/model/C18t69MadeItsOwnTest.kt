package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-69, what C18T-68 left: the takes over a new part, a fill or an « Énergie » 4 made its own, and the name the first part keeps. */
class C18t69MadeItsOwnTest {
    private val kick = 0
    private val snare = 2
    private val hat = 5

    // --- A take over an ending or a break.

    /** Four bars of kick and bass, a take of [seconds] on the song (120 BPM: a bar lasts 2 s) from [start], [channel] its strip. */
    private fun withTake(seconds: Double, gain: Float = 1f, start: Int = 0, channel: (Channel) -> Channel = { it }): Project {
        val base = Project(tempoBpm = 120.0, drums = DrumPattern().toggle(kick, 0)).sanitized().addTrack("Basse")!!.addAudioTrack("Voix")!!
        val track = base.audioTracks.last()
        val at = AudioTrack.mixerChannel(track.id)
        return base.withTrack(base.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36)))))
            .withAudioTrack(track.copy(clip = AudioClip("v.wav", "Prise 1", seconds = seconds, song = true, gain = gain, start = start)))
            .let { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == at) channel(c) else c })) }
            .copy(song = listOf(SongPart(0, 4))).sanitized()
    }

    private fun Project.bassInTheEnd() = withEnding().let { it.song.size == 2 && it.partView(it.song[1]).track(1).notes.notes.isNotEmpty() }

    @Test
    fun aTakeThatRunsALittleOverTheEndingLeavesItsBass() = assertTrue("the ending lost its bass", withTake(8.5).bassInTheEnd())

    @Test
    fun aMutedTakeLeavesTheEndingItsBass() {
        assertTrue("strip muted", withTake(16.0) { it.copy(mute = true) }.bassInTheEnd())
        assertTrue("strip at zero", withTake(16.0) { it.copy(volume = 0f) }.bassInTheEnd())
        assertTrue("take at zero", withTake(16.0, gain = 0f).bassInTheEnd())
    }

    @Test
    fun control_aTakeOverTheWholeEndingIsItsMusic() = assertTrue("the bass stayed under a voice", !withTake(16.0).bassInTheEnd())

    // --- A fill made its own.

    private fun Project.drumsOf(part: Int) = allScenes[song[part].sceneFor(SongPart.DRUMS)].drums

    private fun filled(): Project = Project(drums = DrumPattern().toggle(kick, 0).toggle(snare, 4).toggle(snare, 12).toggle(hat, 2)).sanitized()
        .renameScene(0, "Drop").copy(song = listOf(SongPart(0, 4))).sanitized().fillAtEnd(0, null).sanitized()

    private fun beat(p: Project, part: Int) = p.drumsOf(part).lanes.mapIndexed { i, l -> if (i < 2) emptySet() else l.hits.keys }

    @Test
    fun control_theBreakAfterAFillPlaysThePartsBeat() = filled().let { p -> assertEquals(beat(p, 0), beat(p.breakAfter(1), 2)) }

    @Test
    fun theBreakAndTheEndingAfterAFillMadeItsOwnPlayThePartsBeat() {
        val p = filled().variationOfPart(1).sanitized()
        assertNotEquals("the fill is still heard", beat(p, 0), beat(p, 1))
        assertEquals("the break repeats the roll", beat(p, 0), beat(p.breakAfter(1), 2))
        assertEquals("the ending repeats the roll", beat(p, 0), beat(p.withEnding(), 2))
    }

    /** Four bars made its own after a fill keep the drums written in them. */
    @Test
    fun control_aPartMadeItsOwnKeepsItsBeatInTheBreak() {
        val p = filled().let { it.copy(song = it.song + SongPart(0, 4)) }.sanitized().variationOfPart(2).sanitized()
            .let { it.copy(drums = it.drums.toggle(hat, 7)) }.sanitized()
        assertTrue(7 in p.breakAfter(2).drumsOf(3).lanes[hat].hits)
    }

    // --- A part at energy 4 made its own.

    @Test
    fun aPartAtEnergyFourMadeItsOwnPlaysItsOwnDrums() {
        val p = Project(drums = DrumPattern().toggle(kick, 0).toggle(snare, 4)).sanitized().renameScene(0, "Drop")
            .copy(song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized().withPartEnergy(1, 4).sanitized()
        assertEquals(4, p.partEnergy(1))
        val v = p.variationOfPart(1).sanitized()
        assertEquals("it sounds as before", p.drumsOf(1).lanes.map { it.hits }, v.drumsOf(1).lanes.map { it.hits })
        val e = v.copy(drums = v.drums.toggle(kick, 7)).sanitized()
        assertTrue("a hit written in it is not heard", 7 in e.drumsOf(1).lanes[kick].hits)
        assertTrue("the other part moved", 7 !in e.drumsOf(0).lanes[kick].hits)
    }

    /** Two bars of drums that start on their second bar (a part cut in two) at energy 4: made its own, it starts on that bar still. */
    @Test
    fun aPartAtEnergyFourThatStartsOnItsSecondBarStillDoes() {
        val p = Project(drums = DrumPattern(steps = 32).toggle(kick, 0).toggle(snare, 20)).sanitized().renameScene(0, "Drop")
            .copy(song = listOf(SongPart(0, bars = 3, from = mapOf(SongPart.DRUMS to 1)))).sanitized().withPartEnergy(0, 4).sanitized()
        assertEquals("control: it starts on its second bar", 1, p.song[0].from[SongPart.DRUMS])
        val v = p.variationOfPart(0).sanitized()
        assertTrue("its drums are its own", SongPart.DRUMS !in v.song[0].play)
        assertEquals("its drums moved by a bar", 1, v.song[0].from[SongPart.DRUMS])
    }

    private fun with808(): Project =
        Project(padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), drums = DrumPattern().toggle(kick, 0).toggle(1, 0).toggle(1, 14).toggle(snare, 4)).sanitized()
            .renameScene(0, "Drop").copy(song = listOf(SongPart(0, 4))).sanitized()

    /** « 2 », « 3 », « 2 »…: one layer, not a new scene each time. */
    @Test
    fun goingBackAndForthTakesOneSceneOnly() {
        for (level in listOf(2, 4)) {
            var p = with808().withPartEnergy(0, level).sanitized()
            val scenes = p.allScenes.count { it.label.isNotBlank() }
            repeat(4) { p = p.withPartEnergy(0, 3).sanitized().withPartEnergy(0, level).sanitized() }
            assertEquals("« $level » takes a scene each time", scenes, p.allScenes.count { it.label.isNotBlank() })
            assertEquals(level, p.partEnergy(0))
        }
    }

    /** A fill at « 2 · + basse » (its 808 alone) is still the fill of its part. */
    @Test
    fun aFillAtEnergyTwoIsStillAFill() {
        val p = with808().fillAtEnd(0, null).sanitized().withPartEnergy(1, 2).sanitized()
        assertTrue("control: the 808 alone", p.drumsOf(1).lanes.withIndex().all { (i, l) -> i == 1 || l.hits.isEmpty() } && p.drumsOf(1).lanes[1].hits.isNotEmpty())
        assertTrue("no longer a fill", p.isFillPart(p.song[1]))
        assertTrue("a second fill is offered", p.endsOnFill(0))
        assertEquals("the break plays the fill's bar", beat(p, 0), beat(p.breakAfter(1), 2))
    }

    /** A fill at « 2 » made its own: « 3 » brings its roll back. */
    @Test
    fun aFillAtEnergyTwoMadeItsOwnGetsItsRollBack() {
        val filled = with808().fillAtEnd(0, null).sanitized()
        val v = filled.withPartEnergy(1, 2).sanitized().variationOfPart(1).sanitized()
        assertTrue("« 2 »: the 808 alone", v.drumsOf(1).lanes.withIndex().all { (i, l) -> i == 1 || l.hits.isEmpty() })
        assertEquals(filled.drumsOf(1).lanes.map { it.hits.keys }, v.withPartEnergy(1, 3).sanitized().drumsOf(1).lanes.map { it.hits.keys })
    }

    /** A part at « 2 » on the drums of another scene keeps the 808 it was playing. */
    @Test
    fun aPartOnTheDrumsOfAnotherKeepsIts808WhenMadeItsOwn() {
        val p = with808().copySceneTo(1).renameScene(1, "Couplet").let { it.editScene(1) { s -> s.copy(drums = s.drums.toggle(1, 6)) } }
            .copy(song = listOf(SongPart(0, 4), SongPart(1, 4, play = mapOf(SongPart.DRUMS to 0)))).sanitized().withPartEnergy(1, 2).sanitized()
        assertEquals(setOf(0, 14), p.drumsOf(1).lanes[1].hits.keys)
        assertEquals(setOf(0, 14), p.variationOfPart(1).sanitized().drumsOf(1).lanes[1].hits.keys)
    }

    /** The same fill made its own when the scene has no name. */
    @Test
    fun theBreakAfterAFillMadeItsOwnInASceneWithoutANamePlaysThePartsBeat() {
        val p = Project(drums = DrumPattern().toggle(kick, 0).toggle(snare, 4).toggle(snare, 12).toggle(hat, 2)).sanitized()
            .copy(song = listOf(SongPart(0, 4))).sanitized().fillAtEnd(0, null).sanitized().variationOfPart(1).sanitized()
        assertNotEquals("the fill is still heard", beat(p, 0), beat(p, 1))
        assertEquals("the break repeats the roll", beat(p, 0), beat(p.breakAfter(1), 2))
    }

    /** At « 2 » with the 808 alone, « 3 » brings back the drums of the part made its own, those written since too. */
    @Test
    fun aPartOnThe808AloneMadeItsOwnGetsItsDrumsBack() {
        val p = Project(padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)), drums = DrumPattern().toggle(kick, 0).toggle(1, 0).toggle(snare, 4)).sanitized().renameScene(0, "Drop")
            .copy(song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized().withPartEnergy(1, 2).sanitized()
        val v = p.variationOfPart(1).sanitized()
        assertEquals(2, v.partEnergy(1))
        val e = v.copy(drums = v.drums.toggle(kick, 7)).sanitized().withPartEnergy(1, 3).sanitized()
        assertEquals(3, e.partEnergy(1))
        assertEquals(setOf(0, 7), e.drumsOf(1).lanes[kick].hits.keys)
        assertEquals(setOf(4), e.drumsOf(1).lanes[snare].hits.keys)
    }

    // --- V1-184: the song starts on « Intro ».

    private fun named(p: Project) = p.song.map { p.sceneLabel(it.scene) }

    @Test
    fun theFirstPartKeepsItsNameWhenItIsMadeItsOwn() {
        val p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().renameScene(0, "Intro").copySceneTo(1).renameScene(1, "Drop")
            .copy(song = listOf(SongPart(0, 4), SongPart(1, 4), SongPart(0, 2))).sanitized()
        val v = p.variationOfPart(0).sanitized()
        assertEquals(listOf("Intro", "Drop", "Intro 2"), named(v))
        assertNotEquals(p.song[0].scene, v.song[0].scene)
        assertEquals("the scene shown is the part's own", v.song[0].scene, v.scene)
        assertEquals("the others keep their scene", p.song[2].scene, v.song[2].scene)
        assertEquals("two « Intro » more", listOf("Intro", "Drop", "Intro 2"), named(p.variationOfPart(2)))
    }

    /** The part left behind (« Intro 2 » now) at energy 4 finds its own drums again at « 3 », not those of the new « Intro ». */
    @Test
    fun theEnergyOfThePartLeftBehindFindsItsOwnDrums() {
        val p = Project(drums = DrumPattern().toggle(kick, 0).toggle(snare, 4)).sanitized().renameScene(0, "Intro")
            .copy(song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized().withPartEnergy(1, 4).sanitized()
        val v = p.variationOfPart(0).sanitized()
        val e = v.copy(drums = v.drums.toggle(kick, 7)).sanitized().withPartEnergy(1, 3).sanitized()
        assertEquals(listOf("Intro", "Intro 2"), named(e))
        assertEquals(3, e.partEnergy(1))
        assertEquals(setOf(0), e.drumsOf(1).lanes[kick].hits.keys)
    }

    /** « Drop 2 » set to play the drums of « Drop »: energy 4 then 3 gives them back. */
    @Test
    fun control_aPartOnTheDrumsOfAnotherGetsThemBack() {
        val p = Project(drums = DrumPattern().toggle(kick, 0)).sanitized().renameScene(0, "Drop").copySceneTo(1).renameScene(1, "Drop 2")
            .let { it.editScene(1) { s -> s.copy(drums = s.drums.toggle(kick, 9)) } }
            .copy(song = listOf(SongPart(0, 4), SongPart(1, 4, play = mapOf(SongPart.DRUMS to 0)))).sanitized()
        assertEquals(setOf(0), p.withPartEnergy(1, 4).sanitized().withPartEnergy(1, 3).sanitized().drumsOf(1).lanes[kick].hits.keys)
    }
}
