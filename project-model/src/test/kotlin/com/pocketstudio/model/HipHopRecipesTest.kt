package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private typealias HR = StarterWizard.Role
private typealias HP = StarterWizard.Part

/** The rap and urban styles (scripts/packs/recipes/hiphop.json) do what their cards promise. */
class HipHopRecipesTest {
    private val ids = listOf("boom_bap", "trap", "drill", "lofi", "phonk", "grime", "jersey_club", "reggaeton", "afrobeats")
    private fun style(id: String) = StarterWizard.style(id)!!
    private fun tracks(id: String, mood: StarterWizard.Mood = style(id).melody.mood): Project {
        val s = style(id)
        val parts = StarterWizard.defaultParts(s).associateWith { StarterWizard.soundsFor(it, s).first() }
        return StarterWizard.build(s, s.lines.associate { it.role to null }, mood, parts).switchScene(2)
    }

    @Test
    fun the808sSlide() {
        // Trap, drill, phonk, reggaeton: the bass glides and its line says where (its notes overlap there).
        for (id in listOf("trap", "drill", "phonk", "reggaeton")) {
            val s = style(id)
            assertTrue(id, s.melody.bassGlide && '/' in s.melody.bassPattern)
            val p = tracks(id)
            if (id in StudioDrums.BASS_808) {
                // S3: the 808 voice on its pad plays the line, on the chords' notes, sliding 60 to 200 ms where it slides.
                assertEquals(id, PadVoice.BASS_808, p.padVoices.getValue(StudioDrums.LANE_808).kind)
                assertTrue(id, p.instrumentTracks.none { it.name == "Basse" })
                val hits = p.drums.lanes[StudioDrums.LANE_808].hits.values
                assertTrue(id, hits.any { it.glide in 60..200 } && hits.map { it.pitch }.distinct().size >= 2)
                continue
            }
            val bass = p.instrumentTracks.first { it.name == "Basse" }
            assertTrue(id, StarterWizard.isLine(bass.notes.notes))
            assertFalse(id, SampledPatch.isMonophonic(bass.notes.notes))
            assertEquals(id, StarterWizard.BASS_GLIDE, bass.synth.get(SynthPatch.GLIDE))
        }
    }

    @Test
    fun eachStyleHasItsSignatureAndSaysWhatItsPartsDo() {
        for (id in ids) {
            val s = style(id)
            val sig = s.melody.signature
            assertTrue(id, sig != null && sig in s.melody.parts)
            for (p in s.melody.parts) assertTrue("$id $p", !s.melody.tips[p].isNullOrBlank())
            // The signature plays in every section of the song.
            val plan = StarterWizard.planFor(s, s.lines.map { it.role }.toSet(), s.melody.parts, acid = false)
            assertEquals(id, (0 until plan.count).toSet(), plan.parts[sig])
        }
        // Only what the genre wants: no chords in jersey club; the hits' hooks on by default everywhere (the phonk's pad waits for the Refrain).
        assertFalse(HP.Pad in style("jersey_club").melody.parts)
        for (id in ids) assertTrue(id, HP.Lead in style(id).melody.parts)
    }

    @Test
    fun theSignatureSoundsAreTheRightOnes() {
        // Phonk: the robot voice (Plaits) plays the melody (M2 choice A, 2026-12-03), distorted 808 under it.
        val phonk = StarterWizard.soundsFor(HP.Lead, style("phonk")).first()
        assertEquals("Voix robot", phonk.name.removeSuffix(" (Plaits)"))
        assertNull(phonk.kitVoice)
        assertTrue(style("phonk").effects.any { it.target == "bass" && it.preset == "distortion" })
        // Lo-fi: the crackle of an old record on the Rhodes; boom bap: the warm vinyl.
        assertTrue(style("lofi").effects.any { it.target == "pad" && it.insert == EffectType.VINYL.name })
        assertTrue(style("boom_bap").effects.any { it.target == "pad" && it.preset == "warm_vinyl" })
        // Reggaeton: the lead is no longer the stabs' own sound.
        assertNotEquals(style("reggaeton").melody.pad, style("reggaeton").melody.lead)
        // Afrobeats: a shaker, a rim and congas (built-in voices without the pack), a happy song first.
        val afro = style("afrobeats")
        assertEquals(13, afro.lines.first { it.role == HR.Hat }.voice)
        assertEquals(10, afro.lines.first { it.role == HR.Snare }.voice)
        assertEquals(14, afro.lines.first { it.role == HR.Perc }.voice)
        assertTrue(afro.lines.first { it.role == HR.Snare }.pattern.none { it == 'X' })
        assertEquals(StarterWizard.Mood.Happy, afro.melody.mood)
        // Lo-fi's shaker is one; drill's and grime's clicks are rims.
        assertEquals(13, style("lofi").lines.first { it.role == HR.Perc }.voice)
        assertEquals(10, style("drill").lines.first { it.role == HR.Perc }.voice)
    }

    @Test
    fun theHatRollsAreRolls() {
        for (id in listOf("trap", "drill", "phonk")) {
            val hats = style(id).lines.first { it.role == HR.Hat }
            assertTrue(id, StarterWizard.hits(hats.pattern).values.any { it.repeats > 1 })
        }
    }

    @Test
    fun drillIsInHarmonicMinorWithAMajorFifthChord() {
        val drill = style("drill")
        val (scale, degrees) = drill.melody.progressions.getValue(StarterWizard.Mood.Dark)
        assertEquals(Scale.HarmonicMinor, scale)
        val h = Harmony(drill.melody.root, scale)
        val v = h.voiced(degrees.last(), 48, Voicing.Triad)
        assertEquals(4, v[1] - v[0])
    }

    @Test
    fun noNinthChordRubsAMinorNinth() {
        // A 9th voicing on a iii gives a minor ninth (La-Do-Mi-Sol-Si♭): jazz pianists avoid it.
        for (id in ids) {
            val s = style(id)
            if (s.melody.voicing != Voicing.Ninth) continue
            for ((mood, prog) in s.melody.progressions) {
                val h = Harmony(s.melody.root, prog.first)
                for (d in prog.second) {
                    val chord = h.voiced(d, 48, Voicing.Ninth)
                    assertNotEquals("$id $mood degree $d", 13, chord.last() - chord.first())
                }
            }
        }
    }

    @Test
    fun hipHopComesInBenjaminsOrder() {
        assertEquals(listOf("trap", "drill", "phonk", "boom_bap", "grime", "jersey_club", "lofi"), StarterWizard.stylesOf("Hip-hop").map { it.id })
    }

    /** The tracks and drum lines that sound together in the busiest scene of [id]'s one-touch song whose label starts with [label]. */
    private fun busiest(id: String, label: String): Int {
        val s = style(id)
        val p = StarterWizard.build(s, s.lines.filter { !it.off }.associate { it.role to null }, s.melody.mood,
            StarterWizard.defaultParts(s).associateWith { StarterWizard.soundsFor(it, s).first() })
        return p.allScenes.filter { it.label.startsWith(label) }.maxOf { sc ->
            sc.drums.lanes.count { lane -> lane.hits.keys.any { it < sc.drums.steps } } +
                sc.trackNotes.values.count { it.notes.isNotEmpty() } + (if (sc.synthNotes.notes.isNotEmpty()) 1 else 0) +
                (if (sc.acid.length > 0 && sc.acid.steps.take(sc.acid.length).any { it.gate }) 1 else 0)
        }
    }

    @Test
    fun theJungleDropBreathes() {
        // Benjamin (2026-12-02): « trop d'instru, pas très beau ». Before: 13 at once in the first Drop (lot SON-STYLES-3).
        val drop = busiest("jungle", "Drop")
        assertTrue("jungle Drop plays $drop at once", drop <= 10)
        // The parts come in one after another: the Groove plays less than the Drop (the bass waits for it).
        val groove = busiest("jungle", "Groove")
        assertTrue("jungle Groove $groove vs Drop $drop", groove < drop)
    }

    @Test
    fun theAfrobeatsKickHitsOverItsMix() {
        // Benjamin (2026-12-02): « le kick ne tape pas assez fort du tout ». With the packs its own pack kick rose 2.36 dB
        // over the live mix; the warm boom bap kick of the library, its own kick and the two kit voices layered under it, rises 5.45 (SON-STYLES-3).
        assertEquals("sel_boom_bap:kick", style("afrobeats").kitSounds[StarterWizard.Role.Kick])
    }

    private val langs = listOf("ar", "de", "en", "es", "hi", "id", "it", "ja", "ko", "nl", "pl", "pt-BR", "tr", "zh-CN")
    private fun resource(path: String): String = javaClass.classLoader.getResource(path)!!.readText()

    @Test
    fun thePhonkPadAndTheGrimeLeadSayWhatTheyPlay() {
        // The phonk has no cowbell under its pad any more, and the grime lead has one English wording (SON-STYLES-3).
        assertFalse(style("phonk").melody.tips.getValue(StarterWizard.Part.Pad).contains("cloche"))
        for (l in langs) {
            val model = resource("i18n/$l/model.json")
            assertFalse("$l: sous la cloche", model.contains("sous la cloche"))
            assertFalse("$l: icy and square", model.contains("icy and square"))
        }
        assertTrue(resource("i18n/en/model.json").contains("icy and tight"))
    }

    @Test
    fun theGrimeRoomCardTalksAboutTheGrime() {
        // « Petite pièce » on the grime lead: its own words, not the preset's « comme dans une chambre » (SON-STYLES-3).
        val why = Regex("\"id\": \"fx.lead\".*?\"why\": \"([^\"]+)\"", RegexOption.DOT_MATCHES_ALL).find(resource("guides/grime.json"))!!.groupValues[1]
        assertTrue(why, why.contains("Supersaw") && why.contains("MC"))
        for (l in langs) assertTrue("$l: $why", resource("i18n/$l/guide.json").contains("\"" + why.replace("\"", "\\\"") + "\""))
    }
}
