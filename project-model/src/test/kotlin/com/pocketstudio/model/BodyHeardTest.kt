package com.pocketstudio.model

import com.pocketstudio.model.StarterWizard.Role
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot gr-l1b: what a format v2 style asks for is heard in the app's song: the body's shaker, the
 * layers on their free pads, the loop on its audio track, the vocal chop, the transition's hit on
 * the crash, the chords' pump kept; the song's shape knows the new lines; the drummer's toms leave
 * the Snap's pad alone.
 */
class BodyHeardTest {
    private fun trap() = PlainStyles.plain("trap")

    private fun build(style: StarterWizard.Style, extras: StarterWizard.Extras = StarterWizard.Extras()): Project {
        val parts = StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }
        val sounds = StarterWizard.withBody(style).lines.associate { it.role to PadSample("${it.role.id}.wav", it.role.id) }
        return StarterWizard.build(style, sounds, style.melody.mood, parts, extras = extras)
    }

    private fun Project.allDrums() = listOf(drums) + scenes.map { it.drums }
    private fun Project.plays(lane: Int) = allDrums().any { it.lanes[lane].hits.isNotEmpty() }

    @Test
    fun theBodyKeepsTheSongsShape() {
        // The body adds layers, never bars or sections: the same length, the same scenes (Crash and Fill included), and
        // every beat of silence before a Drop stays silent (gr-hiphop: reggaeton « Dark » with the bass alone went up to
        // 230 s, its counter-melody playing 2 rounds of chord stabs; drill's Couplet 3 lost its silent beat to the texture).
        val bad = mutableListOf<String>()
        // The scenes that lead into a Drop: their last beat is the silence before it.
        fun beforeDrops(p: Project): Set<Int> = p.song.zipWithNext().filter { (a, b) ->
            p.allScenes[b.scene].label.let { it == SongShape.FAKE_DROP || Regex("""^(Drop|Refrain)( \d+)?$""").matches(it) } &&
                p.allScenes[a.scene].label.let { it.startsWith("Montée") || it.startsWith(SongShape.PRE_CHORUS) || it.startsWith("Couplet ") || it == SongShape.FAKE_DROP }
        }.map { it.first.scene }.toSet()
        // The first track keeps its notes in the scene's own field.
        val notesOf = { sc: Scene, id: Int -> (if (id == 0) sc.synthNotes else sc.trackNotes[id])?.notes.orEmpty() }
        val silent = { p: Project -> p.allScenes.map { sc ->
            val steps = sc.stepsFor(16)
            sc.drums.lanes.all { l -> l.hits.keys.none { it >= steps - 4 } } &&
                sc.trackNotes.values.all { c -> c.notes.none { it.end > (steps - 4) * NoteClip.TICKS_PER_STEP } }
        } }
        for (plain in StarterWizard.STYLES.map { PlainStyles.plain(it) }) {
            val sounds = StarterWizard.Part.entries.associateWith { StarterWizard.soundsFor(it, plain).first() }
            val all = StarterWizard.withBody(plain.copy(body = true)).lines.associate { it.role to PadSample("${it.role.id}.wav", it.role.id) }
            for (mood in StarterWizard.Mood.entries) for (mask in 1 until 8) for (acid in listOf(true, false)) {
                if (!acid && plain.melody.acid == null) continue
                val parts = sounds.filterKeys { StarterWizard.Part.entries.indexOf(it).let { i -> mask and (1 shl i) != 0 } }
                val without = StarterWizard.build(plain, all.filterKeys { r -> plain.lines.any { it.role == r } }, mood, parts, acid = acid)
                val with = StarterWizard.build(plain.copy(body = true), all, mood, parts, acid = acid)
                val what = "${plain.id} $mood ${parts.keys} acid=$acid"
                if (without.songBars != with.songBars) bad += "$what bars ${without.songBars} -> ${with.songBars}"
                if (without.allScenes.map { it.label } != with.allScenes.map { it.label }) bad += "$what scenes ${without.allScenes.map { it.label }} -> ${with.allScenes.map { it.label }}"
                // The chords' doubling follows the chords: none in a scene where they are out (a Post-refrain without its chords).
                val chords = with.instrumentTracks.filter { it.name in StarterWizard.CHORD_TRACK_NAMES }.map { it.id }
                val double = with.instrumentTracks.firstOrNull { it.name == StarterWizard.DOUBLE_TRACK }?.id
                if (double != null) with.allScenes.forEach { sc ->
                    if (chords.all { notesOf(sc, it).isEmpty() } && notesOf(sc, double).isNotEmpty()) bad += "$what ${sc.label} doubles chords it does not play"
                }
                if (without.allScenes.map { it.label } == with.allScenes.map { it.label }) silent(without).zip(silent(with)).withIndex().filter { (i, s) -> i in beforeDrops(with) && s.first && !s.second }
                    .forEach { (i, _) -> bad += "$what ${with.allScenes[i].label} lost its beat of silence" }
            }
        }
        assertTrue(bad.sortedBy { "lost" in it }.take(20).joinToString("\n") + "\n(${bad.size})", bad.isEmpty())
    }

    @Test
    fun theBodyShakerIsHeard() {
        val p = build(trap().copy(body = true))
        assertTrue("the shaker plays (pad 15)", p.plays(Role.Shaker.lane))
    }

    @Test
    fun theShapeKnowsTheNewLines() {
        for (role in listOf(Role.Shaker, Role.Perc2, Role.Conga, Role.Rim, Role.Snap, Role.Ride))
            assertTrue("$role enters", role in SongShape.ENTRY)
        for (role in listOf(Role.Shaker, Role.Perc2, Role.Conga, Role.Rim)) assertTrue("$role drops out", role in SongShape.MUTES)
    }

    @Test
    fun layersPlayWithTheirLine() {
        val trap = trap()
        val kick = trap.lines.first { it.role == Role.Kick }
        val style = trap.copy(lines = trap.lines.map { if (it === kick) it.copy(layers = listOf("kit:0")) else it })
        val (role, spec, lane) = StarterWizard.layerLanes(style).single()
        assertEquals(Role.Kick, role)
        assertEquals("kit:0", spec)
        assertTrue("a free pad", StarterWizard.withBody(style).lines.none { it.role.lane == lane })
        val sample = PadSample("layer.wav", "Kick +")
        val p = build(style, StarterWizard.Extras(layers = mapOf(lane to sample)))
        for (d in p.allDrums()) assertEquals("same hits as the kick", d.lanes[Role.Kick.lane].hits, d.lanes[lane].hits)
        assertTrue(p.allDrums().any { it.lanes[lane].sample == sample && it.lanes[lane].hits.isNotEmpty() })
        val under = p.mixer.channels[Mixer.padChannel(lane)].volume
        assertTrue("under the kick", under < p.mixer.channels[Mixer.padChannel(Role.Kick.lane)].volume)
    }

    @Test
    fun theLoopPlaysFromTheGroove() {
        val style = trap().copy(loop = StarterWizard.LoopSpec("p", "l.wav", bars = 2))
        val p = build(style, StarterWizard.Extras(loop = StarterWizard.LoopSound("loop.wav", "Loop", 3.0, 90.0)))
        val t = p.audioTracks.single { it.name == StarterWizard.LOOP_TRACK }
        val clip = assertNotNull_(t.clip, "a clip")
        assertEquals("loop.wav", clip.file)
        assertTrue("follows the tempo", clip.fit)
        assertEquals(2 * p.stepsPerBar, clip.loopSteps)
        val key = SongPart.audio(t.id)
        assertTrue("silent in the Intro", key in p.song.first().muted)
        assertTrue("heard afterwards", p.song.any { key !in it.muted })
    }

    @Test
    fun theDefaultLoopLevelIsFrozen() {
        // Lot L16 (LOT-SON-NIVEAUX-1): a loop without its own level sits at LOOP_DB (-6 dB), fader 0.8 * 10^(-6/40).
        assertEquals(-6f, StarterWizard.LOOP_DB, 0f)
        val p = build(trap().copy(loop = StarterWizard.LoopSpec("p", "l.wav", bars = 2)),
            StarterWizard.Extras(loop = StarterWizard.LoopSound("loop.wav", "Loop", 3.0, 90.0)))
        val t = p.audioTracks.single { it.name == StarterWizard.LOOP_TRACK }
        assertEquals(0.5663f, p.mixer.channels[AudioTrack.mixerChannel(t.id)].volume, 1e-4f)
    }

    @Test
    fun aLoopLevelOutOfBoundsCannotEnter() {
        // Lot L16 (LOT-SON-NIVEAUX-2): the recipe script takes -24..0 dB; the model refuses the rest too.
        for (db in listOf(0.5f, 6f, -24.5f, -60f, Float.NaN)) {
            val refused = runCatching { StarterWizard.LoopSpec("p", "l.wav", db = db) }.isFailure
            assertTrue("db $db refused", refused)
        }
        for (db in listOf(0f, -6f, -24f)) StarterWizard.LoopSpec("p", "l.wav", db = db)
        StarterWizard.LoopSpec("p", "l.wav")
    }

    @Test
    fun theJungleBreakSitsUnderItsKick() {
        // Lot SON-NIVEAUX: jungle's break loop at LOOP_DB covered its studio kick (punch 2.96 dB): it sits lower, the
        // other styles' loops keep LOOP_DB.
        val jungle = StarterWizard.style("jungle")!!
        val db = assertNotNull_(jungle.loop?.db, "jungle's loop has its own level")
        assertTrue("under LOOP_DB", db <= StarterWizard.LOOP_DB - 4f)
        for (s in STYLE_RECIPES) if (s.id !in setOf("jungle", "liquid_dnb", "dnb")) assertNull(s.id, s.loop?.db)
        // L05, LOT-SON-NIVEAUX-3: the real jungle song (its own lines, body, loop and mix), not a copy of trap.
        val loop = jungle.loop!!
        val p = build(jungle, StarterWizard.Extras(loop = StarterWizard.LoopSound(loop.sound, "Loop", 3.0, jungle.bpm)))
        assertEquals("a jungle song", "jungle", p.style)
        val t = p.audioTracks.single { it.name == StarterWizard.LOOP_TRACK }
        assertEquals(WizardMix.fader(db), p.mixer.channels[AudioTrack.mixerChannel(t.id)].volume, 1e-6f)
    }

    @Test
    fun theDnbKickIsNotSmearedByItsBreak() {
        // Lot SON-DNB (D1-D3): the break loop at LOOP_DB smeared jump up, liquid and neurofunk's kick into mush.
        for (id in listOf("jump_up", "neurofunk")) assertNull(id, StarterWizard.style(id)!!.loop)
        val liquid = assertNotNull_(StarterWizard.style("liquid_dnb")!!.loop?.db, "liquid's break has its own level")
        assertTrue("far under its kick: $liquid", liquid <= -18f)
    }

    @Test
    fun theDubstepOpensOnAPad() {
        // Lot SON-DNB (D6): a pad sets the mood from the first bar.
        val dubstep = StarterWizard.style("dubstep")!!
        // The chords stay out of the intro: the texture is the pad there, so it must be a bright one
        // (« Nappe chaude » measured 20 dB under the intro; « Souffle » sits level with its mids).
        assertEquals("Souffle", dubstep.melody.texture)
        val p = build(dubstep)
        val texture = assertNotNull_(p.tracks.firstOrNull { it.name == StarterWizard.TEXTURE_TRACK }, "a texture track")
        assertTrue("heard in the first scene", p.scenes.first().trackNotes[texture.id]?.notes?.isNotEmpty() == true)
    }

    @Test
    fun theRetroTechnoKickIsTheDriven909() {
        // Lot SON-DNB (D5): the clean 909 kick vanished on a phone; the driven 909 (acid techno's) keeps its
        // full-band punch and gains presence in the phone band. A layer under it smeared the hit (double onsets).
        val retro = StarterWizard.style("retro_techno")!!
        assertEquals("acid_techno", retro.kit[Role.Kick])
        assertTrue(retro.lines.single { it.role == Role.Kick }.layers.isEmpty())
    }

    @Test
    fun theVocalChopIsPlayed() {
        val chop = StarterWizard.PartSound("Chop", sampled = SampledPatch(file = "chop.wav", name = "Chop", root = 62f))
        val style = trap().copy(vocal = StarterWizard.Vocal.Stab)
        val p = build(style, StarterWizard.Extras(vocal = chop))
        val t = p.tracks.single { it.name == StarterWizard.VOCAL_TRACK }
        assertEquals("the sampler", 2, t.engine)
        assertEquals("chop.wav", t.sampled.file)
    }

    @Test
    fun theTransitionHitRidesTheCrash() {
        val style = trap().copy(body = true)
        val lane = assertNotNull_(StarterWizard.transitionLane(style), "a pad for the hit")
        val hit = PadSample("impact.wav", "Impact")
        val p = build(style, StarterWizard.Extras(transition = hit))
        assertTrue("the hit plays", p.allDrums().any { it.lanes[lane].sample == hit && it.lanes[lane].hits.isNotEmpty() })
    }

    @Test
    fun theChordsPumpIsKept() {
        val p = build(trap().copy(mix = StarterWizard.StyleMix(pump = setOf("chords"))))
        assertTrue("a pump on the chords", p.instrumentTracks.any { t ->
            p.mixer.channels[InstrumentTrack.mixerChannel(t.id)].inserts.any { it.type == EffectType.PUMP.ordinal }
        })
    }

    @Test
    fun theDrummersTomsLeaveTheSnap() {
        val p = build(trap().copy(body = true))
        val snapHits = trap().lines.any { it.role == Role.Snap }
        if (!snapHits) assertTrue("no tom on the Snap's pad", p.allDrums().all { it.lanes[Role.Snap.lane].hits.isEmpty() })
    }

    private fun <T> assertNotNull_(v: T?, why: String): T { assertNotNull(why, v); return v!! }
}
