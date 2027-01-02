package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideLevels
import com.pocketstudio.model.guide.GuideTrack
import com.pocketstudio.model.guide.MixTips
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot P-40, the model's side: each defect's own sentence, with its witnesses `control…`. */
class P40ModelTest {
    // --- S-n2-1: the drums' loop a part really plays ---

    private val rise = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0)).withStepLine(0, 0f, 31, 1f)

    /** Two scenes, drums of [a] and [b] steps, and [song]. */
    private fun song(a: Int, b: Int, vararg song: SongPart): Project {
        val drums = DrumPattern(steps = a).toggle(0, 0)
        return Project(drums = drums, scenes = listOf(Scene("A", drums = drums), Scene("B", drums = DrumPattern(steps = b).toggle(0, 0))), song = song.toList(), automation = listOf(rise))
    }

    private fun lastHeard(p: Project, lane: AutomationLane = rise) = lane.shapeIn(p, null)!!.last

    @Test
    fun aPartOnTheDrumsOfAShorterOneIsDescribedByTheirLoop() =
        assertEquals(0.48f, lastHeard(song(32, 16, SongPart(0, 1, play = mapOf(SongPart.DRUMS to 1)))), 0.03f)

    @Test
    fun aPartOnTheDrumsOfALongerOneIsDescribedByTheirLoop() =
        assertEquals(1f, lastHeard(song(16, 32, SongPart(0, 2, play = mapOf(SongPart.DRUMS to 1)))), 0.03f)

    @Test
    fun aPartShorterThanItsLoopIsDescribedAsFarAsItPlays() {
        assertEquals(0.48f, lastHeard(song(32, 16, SongPart(0, 1, bars = 1))), 0.03f)
        assertEquals("a loop of the curve's own", 0.48f, lastHeard(song(16, 16, SongPart(0, 1, bars = 1)), rise.copy(loopSteps = 32)), 0.03f)
    }

    /** Its second bar alone: the loop carries on where the track was. */
    @Test
    fun controlAPartThatCarriesOnHearsTheEndOfTheLoop() =
        assertEquals(1f, lastHeard(song(32, 16, SongPart(0, 1, from = mapOf(SongPart.DRUMS to 1), bars = 1))), 0.03f)

    @Test
    fun aCurveOfOnePartFollowsTheDrumsItPlays() {
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.PER_SCENE, sceneValues = mapOf(0 to List(128) { if (it < 32) it / 31f else null }))
        assertEquals(0.48f, lastHeard(song(32, 16, SongPart(0, 1, play = mapOf(SongPart.DRUMS to 1))), lane), 0.03f)
        assertEquals("control: its own drums", 1f, lastHeard(song(32, 16, SongPart(0, 1)), lane), 0.03f)
    }

    // --- S-60-3: what sits on « Kick 2 » ---

    private fun saidBass(name: String, style: String? = null): Boolean {
        val base = Project(style = style)
        val drums = DrumPattern().toggle(0, 0).toggle(0, 8).toggle(1, 4).toggle(1, 12)
            .let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 1) l.copy(sample = PadSample("a.wav", name)) else l }) }
        val ch = Mixer.padChannel(1)
        val channels = base.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = GuideLevels.faderOf(3f)) else c }
        return MixTips.of(base.copy(drums = drums, mixer = base.mixer.copy(channels = channels))).any { "La basse et le kick" in "$it" }
    }

    @Test
    fun aKickNamed808IsNotTheBass() {
        for (name in listOf("Kick 808", "808 Kick", "kick808", "Grosse caisse 808", "BD 808")) assertFalse(name, saidBass(name))
    }

    @Test
    fun aDrumOnThatPadIsNeverTheBass() {
        for (style in listOf("trap", "drill", "phonk", "jersey_club", "reggaeton")) for (name in listOf("Clap 3", "Grosse caisse", "BD 01", "BD01", "Snare 2", "Charley ouvert", "Hat", "Tom", "Perc 4")) {
            assertFalse("$name in $style", saidBass(name, style))
        }
    }

    @Test
    fun controlAn808OrABassOnThatPadIsTheBass() {
        for (name in listOf("Longue 808", "808", "Sub bass", "Basse ronde")) assertTrue(name, saidBass(name))
        assertTrue(saidBass("Deep one", "trap"))
    }

    // --- S-73-3: « Copier cette chaîne sur… » then « Ramener » ---

    private val ch = InstrumentTrack.mixerChannel(1)

    private fun echo(value: Float) = Insert(EffectType.ECHO.ordinal, EffectType.ECHO.defaults.map { value })
    private fun Project.withFirst(strip: Int, insert: Insert) = copy(mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == strip) c.copy(inserts = List(Mixer.INSERTS) { s -> if (s == 0) insert else Insert() }) else c }))
    private fun knob(cc: Int, param: Int = 1) = MidiMapping(cc, AutoTarget(AutoTarget.INSERT_PARAM, ch, 0, param))

    /** Two tracks with an echo each, set differently. */
    private fun echoes(knobs: List<MidiMapping> = emptyList()): Project {
        val clip = NoteClip(notes = listOf(Note(0, 4, 72), Note(8, 4, 76)))
        val two = Project(name = "K", style = "house", synthNotes = clip, song = listOf(SongPart(0, 4))).addTrack("Lead")!!
        return GuideActions.withBaseline(two.copy(tracks = two.tracks.map { it.copy(notes = clip) }, midiMap = knobs).withFirst(InstrumentTrack.mixerChannel(0), echo(0.2f)).withFirst(ch, echo(0.7f)).sanitized())
    }

    private fun copied(p: Project) = GuideActions.tryCopyChain(p, GuideTrack.inst(0), GuideTrack.inst(1), 1L).project

    @Test
    fun aKnobLearnedOnACopiedEffectDoesNotMoveTheOneThatComesBack() {
        val p = echoes()
        val learned = copied(p).let { it.copy(midiMap = it.midiMap + knob(20)) }
        val back = GuideActions.revert(learned, learned.guide.history.last().id, 2L)
        assertEquals("control: back", p.mixer.channels[ch], back.mixer.channels[ch])
        assertEquals(emptyList<MidiMapping>(), back.midiMap)
    }

    @Test
    fun aKnobDoesNotMoveTheEffectCopiedOverItsOwn() = assertEquals(emptyList<MidiMapping>(), copied(echoes(listOf(knob(20)))).midiMap)

    @Test
    fun controlAKnobStaysOnAnEffectTheCopyDidNotChange() {
        val same = echoes(listOf(knob(20))).withFirst(InstrumentTrack.mixerChannel(0), echo(0.7f)).let { p ->
            p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == InstrumentTrack.mixerChannel(0)) c.copy(sends = c.sends.map { 0.4f }) else c }))
        }
        val there = copied(same)
        assertEquals(listOf(knob(20)), there.midiMap)
        assertEquals(listOf(knob(20)), GuideActions.revert(there, there.guide.history.last().id, 2L).midiMap)
    }

    // --- S-15-1: the hit forgotten ---

    private fun touchesWithout(c: PadChallenge.Challenge, skipped: Int, shake: () -> Long = { 0L }) =
        c.hits.withIndex().filter { it.index != skipped }.map { (_, h) -> PadChallenge.Tap(h.pad, Math.round(h.beat * c.beatMs) + shake()) }

    /**
     * Any hit of any level, at any tempo, played by a hand that shakes (up to 25 ms) and rushes or drags (4 %). A touch too
     * far from its place may be shown as well; the hit forgotten always is. « Boum boum » without its first hit apart (below).
     */
    @Test
    fun theHitForgottenIsTheOneShownWhateverTheHand() {
        val wrong = ArrayList<String>()
        var tries = 0
        for (level in 1..PadChallenge.LEVELS.size) for (bpm in listOf(80.0, 100.0, 120.0)) for (skipped in PadChallenge.LEVELS[level - 1].notes.indices) {
            if (level == 1 && skipped == 0) continue
            for (drift in listOf(0.96, 1.0, 1.04)) for (seed in 0 until 40) {
                val rnd = kotlin.random.Random(seed)
                val c = PadChallenge.make(level, listOf(8, 9, 10), bpm)!!
                val taps = c.hits.withIndex().filter { it.index != skipped }
                    .map { (_, h) -> PadChallenge.Tap(h.pad, Math.round(h.beat * c.beatMs * drift) + rnd.nextLong(-25, 26)) }
                val matched = PadChallenge.score(c, taps).matched
                tries++
                if (matched[skipped]) wrong += "level $level at $bpm, drift $drift, hit $skipped: ${matched.indices.filter { !matched[it] }}"
            }
        }
        assertTrue("${wrong.size} of $tries: ${wrong.groupingBy { it }.eachCount()}", wrong.isEmpty())
    }

    /** Why the first and the last hit of « Boum boum » cannot be told apart: only the gaps count, and they are the same. */
    @Test
    fun controlBoumBoumWithoutItsFirstHitIsPlayedLikeWithoutItsLast() {
        val c = PadChallenge.make(1, listOf(8, 9, 10), 120.0)!!
        fun played(skipped: Int) = touchesWithout(c, skipped).let { t -> t.map { it.pad to it.ms - t.first().ms } }
        assertEquals(played(0), played(3))
    }
}
