package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-74: a frozen track sounds as it did, and says so when what it hears changed (C18-rythme-323, 343, 459). */
class C18t74FreezeTest {
    private fun hits(vararg at: Int) = at.associateWith { Hit() }

    private fun pattern(steps: Int, lane: Int, h: Map<Int, Hit>, length: Int = 0): DrumPattern {
        val d = DrumPattern(steps = steps)
        return d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == lane) l.copy(hits = h, length = length) else l })
    }

    private fun frozenSong(): Project {
        val p = Project(drums = pattern(16, 0, hits(0))).syncScenes()
        val two = p.copy(scenes = listOf(p.allScenes[0], p.allScenes[0].copy(label = "Deux")), song = listOf(SongPart(0), SongPart(1))).sanitized()
        return Freeze.frozen(two, 0, "gel.wav", 4.0, "Gel")!!
    }

    @Test
    fun aFrozenTrackIsSaidStaleWhenAPartGotLonger() {
        val f = frozenSong()
        val longer = f.copy(drums = f.drums.withSteps(32)).syncScenes().sanitized()
        assertEquals("the first part got longer", 2 * f.partSteps(f.song[0]), longer.partSteps(longer.song[0]))
        assertTrue("the song changed since the freeze", Freeze.isStale(longer, 0))
    }

    @Test
    fun control_aFrozenTrackIsSaidStaleWhenTheTempoChanged() {
        val f = frozenSong()
        assertFalse("nothing changed", Freeze.isStale(f, 0))
        assertTrue("another tempo", Freeze.isStale(f.copy(tempoBpm = f.tempoBpm + 10), 0))
    }

    private fun strip(strip: (Channel) -> Channel): Channel {
        val ch = InstrumentTrack.mixerChannel(0)
        val base = Project(synthNotes = NoteClip(16, listOf(Note(0, 24, 60))), song = listOf(SongPart(0)))
        val p = base.copy(mixer = base.mixer.copy(channels = base.mixer.channels.mapIndexed { i, c -> if (i == ch) strip(c) else c }))
        val after = Freeze.frozen(p, 0, "c18.wav", 6.0, "Essai")!!
        return after.mixer.channels[AudioTrack.mixerChannel(after.audioTracks.single { it.frozenFrom == 0 }.id)]
    }

    @Test
    fun control_aTrackHeardIsStillHeardOnceFrozen() = assertEquals(false to false, strip { it }.let { it.mute to it.solo })

    @Test
    fun aMutedTrackStaysMutedOnceFrozen() = assertEquals("muted", true, strip { it.copy(mute = true) }.mute)

    @Test
    fun aTrackHeardAloneStaysHeardOnceFrozen() = assertEquals("alone", true, strip { it.copy(solo = true) }.solo)

    /** One part, a kick on the first step, the first track ducking under pad 1 as a new project does. */
    private fun frozen(ducked: Boolean): Project {
        val d = DrumPattern().toggle(0, 0)
        val p = Project(drums = d).syncScenes()
        val bus = MusicBus(members = setOf(InstrumentTrack.mixerChannel(0)), depth = 0.3f, lowDepth = 1f)
        val mixed = if (ducked) p.copy(mixer = p.mixer.copy(sidechainKey = Mixer.padChannel(0), musicBus = bus)) else p
        return Freeze.frozen(mixed.copy(song = listOf(SongPart(0))).sanitized(), 0, "gel.wav", 2.0, "Gel")!!
    }

    private fun Project.withHit(lane: Int, step: Int) = copy(drums = drums.toggle(lane, step)).syncScenes().sanitized()

    @Test
    fun aFrozenTrackIsSaidStaleWhenTheKickItDucksUnderMoved() {
        assertTrue("the kick it ducks under changed", Freeze.isStale(frozen(true).withHit(0, 6), 0))
    }

    @Test
    fun aFrozenTrackIsSaidStaleWhenTheDuckingChanged() {
        val f = frozen(true)
        val softer = f.copy(mixer = f.mixer.copy(musicBus = f.mixer.musicBus!!.copy(depth = 0f, lowDepth = 0f))).sanitized()
        assertTrue("the ducking changed", Freeze.isStale(softer, 0))
    }

    @Test
    fun control_aFrozenTrackThatDoesNotDuckStaysUpToDate() {
        assertFalse("no ducking, the kick changes nothing", Freeze.isStale(frozen(false).withHit(0, 6), 0))
        assertFalse("another pad changes nothing", Freeze.isStale(frozen(true).withHit(2, 6), 0))
        assertTrue("another tempo", Freeze.isStale(frozen(true).let { it.copy(tempoBpm = it.tempoBpm + 10) }, 0))
    }

    /** Taken back, the notes play as the frozen sound did: muted or alone on it, muted or alone on them. */
    @Test
    fun theMuteAndSoloSetWhileFrozenComeBackWithTheNotes() {
        val f = frozenSong()
        val audio = AudioTrack.mixerChannel(f.audioTracks.single { it.frozenFrom == 0 }.id)
        fun back(q: Project) = Freeze.unfrozen(q, 0).mixer.channels[InstrumentTrack.mixerChannel(0)].let { it.mute to it.solo }
        fun with(e: (Channel) -> Channel) = f.copy(mixer = f.mixer.copy(channels = f.mixer.channels.mapIndexed { i, c -> if (i == audio) e(c) else c }))
        assertEquals(false to false, back(f))
        assertEquals(true to false, back(with { it.copy(mute = true) }))
        assertEquals(false to true, back(with { it.copy(solo = true) }))
    }

    /** A project frozen by an older version says nothing new about its frozen track. */
    @Test
    fun control_aTrackFrozenBeforeIsNotSaidStaleByTheUpdate() {
        val f = frozen(true)
        val old = f.copy(audioTracks = f.audioTracks.map { AudioTrack(it.id, it.name, it.color, it.clip, frozenFrom = it.frozenFrom, frozenSignature = it.frozenSignature) })
        assertFalse(Freeze.isStale(old, 0))
        assertFalse(Freeze.isStale(old.withHit(0, 6), 0))
    }

    /** « Seule » goes to the frozen sound: turned off there, the other tracks are heard again. */
    @Test
    fun aTrackAloneIsTurnedOffWithOneSwitchOnceFrozen() {
        val ch = InstrumentTrack.mixerChannel(0)
        val p = Project(drums = DrumPattern().toggle(0, 0)).syncScenes().copy(song = listOf(SongPart(0))).sanitized()
        val alone = p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(solo = true) else c }))
        val f = Freeze.frozen(alone, 0, "gel.wav", 2.0, "Gel")!!
        assertEquals("strips heard alone", listOf(AudioTrack.mixerChannel(f.audioTracks.single { it.frozenFrom == 0 }.id)), f.mixer.channels.indices.filter { f.mixer.channels[it].solo })
        assertFalse(Freeze.isStale(f, 0))
        assertEquals(listOf(ch), Freeze.unfrozen(f, 0).mixer.channels.let { c -> c.indices.filter { c[it].solo } })
    }
}
