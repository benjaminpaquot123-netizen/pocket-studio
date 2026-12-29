package com.pocketstudio.model.guide

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LoudnessTarget
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.variationOfPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-07: the Guide's cards and tips (V2-281, V2-386, V2-387, V2-390, V2-419, V1-184). */
class P07GuideCardsTest {
    private fun build(id: String): Project {
        val style = StarterWizard.style(id)!!
        return GuideActions.withBaseline(StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }))
    }

    private val jump: Project by lazy { build("jump_up") }

    private fun measured(p: Project, tracks: Map<String, Float> = emptyMap(), mono: Float? = null, phone: Float? = null, peak: Float? = null, sections: Map<String, Float> = emptyMap()): Project =
        p.copy(guide = p.guide.copy(measures = GuideMeasures(at = 1L, tracks = tracks, truePeakDb = peak, sections = sections, monoLossDb = mono, phoneDb = phone, signature = GuideSignatures.sound(p))))

    /** Jump Up with its pad [over] dB above its place. */
    private fun padOver(over: Float): Project {
        val kick = jump.guideTracks().first { it.role == GuideRoles.KICK }.key
        val pad = GuideTrack.inst(jump.instrumentTracks.first { it.name == "Nappe" }.id)
        val p = measured(jump, mapOf(kick to -10f, pad to -19f + over))
        assertEquals("the pad's distance", over, GuideFacts.of(p).list.first { it.id == "mix.levels" }.values.single(), 0.01f)
        return p
    }

    // --- V2-386 ---

    /** « Placer chaque piste pour moi » moves 6 dB at most: with a track still away, the step is not said done. */
    @Test
    fun theVolumesStepIsNotDoneWhileATrackIsStillAway() {
        val once = GuideActions.apply(padOver(10f), "mix.balance", "balance", 1000L)
        val r = GuideAnalyzer.analyze(once)
        assertNotNull("4 dB left: said", r.fact("mix.levels"))
        assertFalse("not said done over « Pas à leur place »", r.status("mix.balance")!!.status.done)
        // The same choice once more ends it.
        val twice = GuideAnalyzer.analyze(GuideActions.apply(once, "mix.balance", "balance", 2000L))
        assertNull(twice.fact("mix.levels"))
        assertTrue(twice.status("mix.balance")!!.status.done)
    }

    /** « Ça sonne déjà juste »: decided by ear, nothing under it says the contrary. */
    @Test
    fun keepingTheVolumesLeavesNoTrackOutOfPlaceUnderTheStep() {
        val p = padOver(10f)
        assertNotNull("said while it is to do", GuideAnalyzer.analyze(p).fact("mix.levels"))
        val r = GuideAnalyzer.analyze(GuideActions.apply(p, "mix.balance", "keep", 1000L))
        assertTrue(r.status("mix.balance")!!.status.done)
        assertNull("${r.fact("mix.levels")?.text}", r.fact("mix.levels"))
        val flat = jump.copy(mixer = jump.mixer.copy(channels = jump.mixer.channels.map { it.copy(volume = Mixer.DEFAULT_VOLUME) }))
        assertNotNull(GuideAnalyzer.analyze(flat).fact("mix.faders_flat"))
        assertNull(GuideAnalyzer.analyze(GuideActions.apply(flat, "mix.balance", "keep", 1000L)).fact("mix.faders_flat"))
    }

    /** Read again: the step still open after « Placer », « Ça sonne déjà juste » ends it (its touch did nothing). */
    @Test
    fun keepingTheVolumesEndsTheStepStillOpenAfterPlacing() {
        val once = GuideActions.apply(padOver(10f), "mix.balance", "balance", 1000L)
        assertFalse(GuideAnalyzer.analyze(once).status("mix.balance")!!.status.done)
        fun keep(p: Project, at: Long) = GuideActions.apply(GuideAnalyzer.asShown(p, GuideActions.cardOf(p, "mix.balance")!!), "mix.balance", "keep", at)
        val kept = keep(once, 2000L)
        val r = GuideAnalyzer.analyze(kept)
        assertTrue(r.status("mix.balance")!!.status.done)
        assertNull(r.fact("mix.levels"))
        assertEquals("the faders stay", once.mixer, kept.mixer)
        assertTrue("a second touch is no new change", keep(kept, 3000L) === kept)
    }

    /** A fader at its end cannot come closer: the step is not held open for ever. */
    @Test
    fun aTrackTheFaderCannotBringBackDoesNotHoldTheStep() {
        val ch = InstrumentTrack.mixerChannel(jump.instrumentTracks.first { it.name == "Nappe" }.id)
        val top = jump.copy(mixer = jump.mixer.copy(channels = jump.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = 1f) else c }))
        val kick = top.guideTracks().first { it.role == GuideRoles.KICK }.key
        val p = measured(top, mapOf(kick to -10f, GuideTrack.CH_KEY(top, ch) to -40f))
        val done = p.copy(guide = p.guide.withStatus("mix.balance", GuideStatus.DONE, 1000L, "balance"))
        val r = GuideAnalyzer.analyze(done)
        assertTrue(r.status("mix.balance")!!.status.done)
        assertNull(r.fact("mix.levels"))
    }

    private fun GuideTrack.Companion.CH_KEY(p: Project, ch: Int) = p.guideTracks().first { it.channel == ch }.key

    // --- V2-281 ---

    @Test
    fun placingComesBeforeKeepingThePlaces() {
        for (g in listOf(GuideLibrary.forProject(Project())) + StarterWizard.STYLES.map { GuideLibrary.forProject(build(it.id)) }) {
            val card = g.cards.firstOrNull { it.id == "mix.pans" } ?: continue
            assertEquals(g.style, listOf("place", "keep"), card.proposals.map { it.id })
        }
    }

    // --- V2-387 ---

    private val technical = Regex("""(?i)(?<!\p{L})(dB|dBTP|LUFS|mono|stéréo|masters?|faders?|balance|crêtes?|coupe-bas)(?!\p{L})""")

    @Test
    fun aSimpleCardsFactsHaveNoTechnicalWord() {
        val kick = jump.guideTracks().first { it.role == GuideRoles.KICK }.key
        val pad = GuideTrack.inst(jump.instrumentTracks.first { it.name == "Nappe" }.id)
        val lead = GuideTrack.inst(jump.instrumentTracks.first { it.name == "Lead" }.id)
        val peak = GuideSection.Kind.PEAK.name
        val brk = GuideSection.Kind.BREAK.name
        val flat = jump.copy(mixer = jump.mixer.copy(channels = jump.mixer.channels.map { it.copy(volume = Mixer.DEFAULT_VOLUME, pan = 0f, inserts = emptyList()) }))
        val songs = listOf(
            flat, flat.copy(mixer = flat.mixer.copy(target = LoudnessTarget.OFF, masterDb = 1f)),
            measured(jump, mapOf(kick to -10f, pad to -9f, lead to -40f), mono = 4f, phone = -40f, peak = 1f, sections = mapOf(peak to -9f, brk to -10f)),
            measured(jump, emptyMap(), mono = 0.5f, phone = -2f, sections = mapOf(peak to -9f, brk to -20f)),
        ) + StarterWizard.STYLES.map { build(it.id) }
        val seen = HashSet<String>()
        for (p in songs) for (f in GuideAnalyzer.analyze(p, simple = true).facts) {
            seen += f.id
            assertNull("${f.id}: ${f.text}", technical.find(f.text))
        }
        val about = setOf("mix.faders_flat", "mix.no_pans", "mix.levels", "loudness.peak", "loudness.contrast", "master.headroom", "mono.loss", "phone.low", "track.no_lowcut")
        assertEquals("every fact about the mix was shown", about, about intersect seen)
        // The Mode pro keeps the numbers.
        assertTrue(GuideAnalyzer.analyze(songs[2]).fact("mix.levels")!!.text.contains("dB"))
        val alert = GuideLibrary.alert("loudness.peak")!!
        for (t in listOf(alert.titleFor(true), alert.whyFor(true)) + alert.proposals.flatMap { listOf(it.labelFor(true), it.whyFor(true)) }) assertNull(t, technical.find(t))
    }

    /** Read again: a Drop no louder than the Break is not said « à peine plus fort ». */
    @Test
    fun aDropNoLouderThanTheCalmPartIsSaidSo() {
        val peak = GuideSection.Kind.PEAK.name
        val brk = GuideSection.Kind.BREAK.name
        fun said(peakLufs: Float) = GuideAnalyzer.analyze(measured(jump, sections = mapOf(peak to peakLufs, brk to -10f)), simple = true).fact("loudness.contrast")!!.text
        for (l in listOf(-10f, -12f)) assertTrue(said(l), said(l).endsWith(" : pas plus fort que la partie calme."))
        assertTrue(said(-8f), said(-8f).endsWith(" : à peine plus fort que la partie calme."))
    }

    // --- V2-390 ---

    @Test
    fun myOwnTouchSaysWhatToDoAndWhatAFillIs() {
        for (g in listOf(GuideLibrary.forProject(Project()), GuideLibrary.forProject(jump))) {
            val card = g.cards.first { it.id == "arr.yours" }
            val why = card.whyFor(true)
            assertTrue("what to do: $why", why.startsWith("Choisis"))
            assertTrue("what a fill is: $why", Regex("""[Uu]n fill, c'est .*batterie""").containsMatchIn(why))
            val fill = card.proposals.first { it.id == "fill" }
            assertTrue("how: ${fill.whyFor(true)}", fill.whyFor(true).startsWith("Tape"))
        }
    }

    // --- V2-419 ---

    private fun at(p: Project, ch: Int, volume: Float) =
        p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = volume) else c }))

    @Test
    fun aTrackLoweredToMinusFiftyIsSaidNearlySilent() {
        val pad = jump.guideTracks().first { it.name == "Nappe" }
        val low = at(jump, pad.channel, GuideLevels.faderOf(-50f))
        val tip = MixTips.of(low).first()
        assertEquals(pad.channel, tip.ch)
        assertEquals("On n'entend presque plus « Nappe ».", tip.text)
        assertEquals("Lui rendre son volume", tip.fix)
        assertEquals(jump.mixer.channels[pad.channel].volume, MixTips.apply(low, tip).mixer.channels[pad.channel].volume, 0.001f)
    }

    /** Read again: the same words once the Guide has measured the song. */
    @Test
    fun aTrackLoweredToMinusFiftyIsSaidNearlySilentOnceMeasuredToo() {
        val pad = jump.guideTracks().first { it.name == "Nappe" }
        val kick = jump.guideTracks().first { it.role == GuideRoles.KICK }.key
        val low = measured(at(jump, pad.channel, GuideLevels.faderOf(-50f)), mapOf(kick to -10f, pad.key to -60f))
        assertNotNull("measured, and away", GuideFacts.of(low).list.firstOrNull { it.id == "mix.levels" })
        assertEquals(listOf("On n'entend presque plus « Nappe »."), MixTips.of(low).map { it.text })
        // The kick, which the other tracks are measured against: its own tip first, not theirs.
        val kickTrack = jump.guideTracks().first { it.key == kick }
        val lowKick = measured(at(jump, kickTrack.channel, GuideLevels.faderOf(-50f)), mapOf(kick to -60f, pad.key to -19f))
        assertEquals("low:$kick", MixTips.of(lowKick).first().id)
    }

    @Test
    fun aTrackPutToZeroOrMutedOnPurposeIsNoTip() {
        val pad = jump.guideTracks().first { it.name == "Nappe" }
        assertEquals("a song just made", emptyList<MixTip>(), MixTips.of(jump))
        assertEquals("at zero", emptyList<MixTip>(), MixTips.of(at(jump, pad.channel, 0f)))
        assertEquals("a little lower", emptyList<MixTip>(), MixTips.of(at(jump, pad.channel, GuideLevels.faderOf(-12f))))
        val low = at(jump, pad.channel, GuideLevels.faderOf(-50f))
        val muted = low.copy(mixer = low.mixer.copy(channels = low.mixer.channels.mapIndexed { i, c -> if (i == pad.channel) c.copy(mute = true) else c }))
        assertEquals("muted", emptyList<MixTip>(), MixTips.of(muted))
    }

    // --- V1-184 (already done: the proof) ---

    @Test
    fun theFirstPartIsIntroAndTheOtherComesAfterAsIntro2() {
        val p = Project(drums = DrumPattern().toggle(0, 0)).sanitized().renameScene(0, "Intro").copySceneTo(1).renameScene(1, "Drop")
            .copy(song = listOf(SongPart(0, 4), SongPart(1, 4), SongPart(0, 2))).sanitized()
        val v = p.variationOfPart(0).sanitized()
        assertEquals(listOf("Intro", "Drop", "Intro 2"), v.song.map { v.sceneLabel(it.scene) })
    }
}
