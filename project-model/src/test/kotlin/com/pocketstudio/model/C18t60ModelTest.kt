package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideFacts
import com.pocketstudio.model.guide.GuideLevels
import com.pocketstudio.model.guide.GuideRoles
import com.pocketstudio.model.guide.MixTips
import com.pocketstudio.model.guide.guideTracks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-60: what a track's name, a pad's sound and a muted strip say (292, 296, 358, 360, 365, 376, 387, 430). */
class C18t60ModelTest {
    // --- 292, 296: the names ---------------------------------------------------------------------------

    /** Drums, a bass, and chords on a track called [chords], all playing over one part. */
    private fun song(chords: String): Project {
        var p = Project().sanitized().addTrack("Basse")!!.addTrack(chords)!!
        p = p.copy(drums = DrumPattern().toggle(0, 0).toggle(0, 8))
            .withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 24, 36)))))
            .withTrack(p.track(2).copy(notes = NoteClip(notes = listOf(Note(0, 96, 60), Note(0, 96, 64), Note(0, 96, 67)))))
        return p.copy(song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()
    }

    /** The parts of the chords and of their copy silenced by « Énergie » [level]. */
    private fun silencedChords(name: String, level: Int): List<String> {
        val p = song(name)
        val before = p.tracks.map { it.id }.toSet()
        val q = p.duplicateTrack(2)!!
        val copy = q.tracks.first { it.id !in before }
        assertEquals("$name 2", copy.name)
        val muted = q.withPartEnergy(0, level).song[0].muted
        return listOf(q.track(2), q.track(copy.id)).filter { SongPart.inst(it.id) in muted }.map { it.name }
    }

    @Test
    fun control_theCopyOfAPadKeepsPlayingWhenTheEnergyIsLow() =
        assertEquals(emptyList<String>(), silencedChords("Nappe", 1) + silencedChords("Nappe", 2))

    @Test
    fun theCopyOfThePianoKeepsPlayingWhenTheEnergyIsLow() = assertEquals(
        emptyList<String>(), listOf("Piano", "Orgue", "Clavier", "Stabs").flatMap { silencedChords(it, 1) + silencedChords(it, 2) },
    )

    /** A high melody on a track called [name]: is it muted by « Énergie » 2, does it play in the « Fin » ? */
    private fun treated(name: String): Pair<Boolean, Boolean> {
        var p = song("Nappe").addTrack(name)!!
        val id = p.tracks.last().id
        p = p.withTrack(p.track(id).copy(notes = NoteClip(notes = listOf(Note(0, 24, 72), Note(24, 24, 74), Note(48, 24, 76))))).sanitized()
        val end = p.withEnding()
        assertEquals(3, end.song.size)
        return (SongPart.inst(id) in p.withPartEnergy(0, 2).song[0].muted) to end.song.last().plays(SongPart.inst(id))
    }

    @Test
    fun control_aCelloIsTreatedAsAMelody() = assertEquals(treated("Lead"), treated("Violoncelle"))

    @Test
    fun aBassoonIsTreatedAsAMelody() = assertEquals("muted by the energy 2, plays in the end", treated("Lead"), treated("Basson"))

    @Test
    fun theOtherBassoonNamesAreNoBassEither() {
        for (name in listOf("Basson 2", "Bassoon", "Contrebasson", "bassoons")) assertFalse(name, TrackRoles.isBassName(name))
        for (name in listOf("Basse", "Basse 2", "Sub bass", "Contrebasse", "Bassline", "Basson et basse", "808")) assertTrue(name, TrackRoles.isBassName(name))
    }

    /** The Guide and the Mix's tips: a bassoon does not cover the kick « as a bass ». */
    @Test
    fun theGuideSeesNoBassInABassoon() {
        val p = song("Nappe").addTrack("Basson")!!
        assertFalse(p.guideTracks().first { it.name == "Basson" }.role in setOf(GuideRoles.BASS, GuideRoles.SUB, GuideRoles.BASS2))
        assertEquals(GuideRoles.BASS, p.guideTracks().first { it.name == "Basse" }.role)
    }

    // --- 358, 360, 365, 387: the kits ------------------------------------------------------------------

    private fun line(vararg hits: Pair<Int, Int>) = hits.associate { (step, pitch) -> step to Hit(0.8f, pitch = pitch) }
    private fun drums(vararg lanes: Pair<Int, Map<Int, Hit>>): DrumPattern {
        val by = lanes.toMap()
        return DrumPattern().let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> l.copy(hits = by[i] ?: emptyMap()) }) }
    }

    private fun Project.tune() = padVoices.getValue(StudioDrums.LANE_808).param(PadVoice.TUNE)

    /** « Trap (808) » on a song with a rumble: nothing else plays the rumble's sixteenths. */
    @Test
    fun the808KitDoesNotPlayTheRumblesHitsOnASnare() {
        val p = Project(padVoices = mapOf(3 to PadVoice(PadVoice.RUMBLE)), drums = drums(0 to line(0 to 0), 3 to line(2 to 0, 3 to 0, 6 to 0))).sanitized()
        val q = StudioDrums.with808Kit(p, "trap")!!
        val hits = q.drums.lanes[3].hits.size
        assertTrue("pad 4: voice ${q.padVoices[3]?.kind}, $hits hits", q.padVoices[3]?.kind == PadVoice.RUMBLE || hits == 0)
    }

    /** The 808 written in another part only (the part shown is empty) keeps its notes too; the sound changes. */
    @Test
    fun a808LineOfAnotherPartKeepsItsNotes() {
        val p = StudioDrums.with808Kit(Project().copy(drums = drums(1 to line(0 to 0, 6 to 3))).sanitized(), "trap")!!.sanitized()
        val other = Scene("B", drums = DrumPattern(), acid = p.acid, synthNotes = NoteClip(), trackNotes = emptyMap())
        val two = p.copy(scenes = listOf(p.allScenes[0], other), scene = 1, drums = DrumPattern()).sanitized()
        assertTrue("the part shown is empty", two.drums.lanes[1].hits.isEmpty())
        val q = StudioDrums.with808Kit(two, "drill")!!
        assertEquals(p.tune(), q.tune())
        assertFalse("another sound", p.padVoices[1]!!.param(PadVoice.DECAY) == q.padVoices[1]!!.param(PadVoice.DECAY))
    }

    /** Without a written line, the kit still brings its own key. */
    @Test
    fun control_anEmpty808TakesTheKitsKey() {
        val p = StudioDrums.with808Kit(Project().sanitized(), "trap")!!
        val style = StarterWizard.style("drill")!!
        assertEquals(StudioDrums.voice808(style, Harmony(style.melody.root)).param(PadVoice.TUNE), StudioDrums.with808Kit(p, "drill")!!.tune())
    }

    @Test
    fun theDrumAndBassKitKeepsTheRumbleAndThe808() {
        val p = Project(padVoices = mapOf(0 to PadVoice(PadVoice.KICK_HARD), 1 to PadVoice(PadVoice.BASS_808), 3 to PadVoice(PadVoice.RUMBLE))).sanitized()
        val q = StudioDrums.withDnbKit(p)
        assertEquals(p.padVoices[1], q.padVoices[1])
        assertEquals(p.padVoices[3], q.padVoices[3])
        assertTrue(StudioDrums.isDnbKick(q.padVoices[0]))
    }

    /** The reverb, the echo and the quick controls set on the kick and the snare; the « Punch » effects still come. */
    @Test
    fun theDrumAndBassKitKeepsTheSendsAndTheMacrosOfTheKickAndTheSnare() {
        val base = Project().sanitized()
        val macros = Macros.DEFAULTS.toMutableList().also { it[1] = 0.7f }
        val strips = listOf(StarterWizard.Role.Kick, StarterWizard.Role.Snare).map { Mixer.padChannel(it.lane) }
        val p = base.copy(mixer = base.mixer.copy(channels = base.mixer.channels.mapIndexed { i, c -> if (i in strips) c.copy(sends = listOf(0.6f, 0.3f), macros = macros) else c })).sanitized()
        val q = StudioDrums.withDnbKit(p)
        for (ch in strips) {
            assertEquals("sends of strip $ch", p.mixer.channels[ch].sends, q.mixer.channels[ch].sends)
            assertEquals("macros of strip $ch", p.mixer.channels[ch].macros, q.mixer.channels[ch].macros)
            assertTrue("« Punch » on strip $ch", q.mixer.channels[ch].inserts.any { it.effect != EffectType.NONE })
        }
    }

    // --- 376: « Kick 2 » ---------------------------------------------------------------------------------

    private fun tips(voices: Map<Int, PadVoice>, sample: PadSample? = null, style: String? = null): List<String> {
        val base = Project(padVoices = voices, style = style)
        var drums = DrumPattern().toggle(0, 0).toggle(0, 8).toggle(1, 4).toggle(1, 12)
        drums = drums.copy(lanes = drums.lanes.mapIndexed { i, l -> if (i == 1) l.copy(sample = sample) else l })
        val channels = base.mixer.channels.toMutableList()
        val ch = Mixer.padChannel(1)
        channels[ch] = channels[ch].copy(volume = GuideLevels.faderOf(3f))
        return MixTips.of(base.copy(drums = drums, mixer = base.mixer.copy(channels = channels))).map { "$it" }
    }

    @Test
    fun aSecondKickIsNotCalledTheBass() {
        val said = tips(emptyMap())
        assertFalse(said.joinToString().take(300), said.any { "La basse et le kick" in it })
    }

    @Test
    fun control_an808OnThatPadIsTheBass() = assertTrue(tips(mapOf(1 to PadVoice(PadVoice.BASS_808))).any { "La basse et le kick" in it })

    @Test
    fun aSoundPutOnThatPadIsTheBassOnlyWhenItIsAn808() {
        fun bass(name: String, voices: Map<Int, PadVoice> = emptyMap(), style: String? = null) =
            tips(voices, PadSample("a.wav", name), style).any { "La basse et le kick" in it }
        assertTrue("an 808 of a pack", bass("Longue 808"))
        assertTrue("the bass sound a trap song put there", bass("Deep one", style = "trap"))
        assertTrue("a sound that says bass, in any song", bass("Sub bass"))
        assertFalse("a bass drum is a kick", bass("Bass drum"))
        assertFalse("a kick over the 808 voice", bass("Kick sec", mapOf(1 to PadVoice(PadVoice.BASS_808))))
        assertFalse("a kick in a trap song", bass("Kick sec", style = "trap"))
    }

    // --- 430: a muted bass --------------------------------------------------------------------------------

    /** The assistant's song, its bass 3 dB up, muted or not: the bass tips shown. */
    private fun bassTips(muted: Boolean): List<String> {
        val style = StarterWizard.style("acid_techno")!!
        val p = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
        assertTrue("a fresh song: no tip", MixTips.of(p).isEmpty())
        val roles = setOf(GuideRoles.BASS, GuideRoles.SUB, GuideRoles.BASS2, GuideRoles.ACID)
        val bass = GuideFacts.of(p).tracks.first { it.role in roles && it.channel != Mixer.MASTER }
        val q = p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c ->
            if (i == bass.channel) c.copy(volume = GuideLevels.faderOf(GuideLevels.faderDb(c.volume) + 3f), mute = muted) else c
        }))
        return MixTips.of(q).filter { it.ch == bass.channel }.map { it.text }
    }

    @Test
    fun control_aLoudBassClashesWithTheKick() = assertEquals(listOf("La basse et le kick se gênent."), bassTips(false))

    @Test
    fun aMutedBassDoesNotClashWithTheKick() = assertEquals(emptyList<String>(), bassTips(true))

    /** The whole « Batterie » strip muted: its 808 pad is not heard either. */
    @Test
    fun an808UnderMutedDrumsGetsNoTip() {
        val base = Project(padVoices = mapOf(1 to PadVoice(PadVoice.BASS_808)))
        val ch = Mixer.padChannel(1)
        fun of(muted: Boolean) = MixTips.of(base.copy(
            drums = DrumPattern().toggle(0, 0).toggle(1, 4),
            mixer = base.mixer.copy(channels = base.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = GuideLevels.faderOf(3f)) else if (i == 0) c.copy(mute = muted) else c }),
        ))
        assertNotNull(of(false).firstOrNull { it.ch == ch })
        assertEquals(emptyList<Any>(), of(true))
    }
}
