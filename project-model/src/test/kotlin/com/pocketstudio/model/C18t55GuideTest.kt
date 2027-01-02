package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.guide.GuideLibrary
import com.pocketstudio.model.guide.GuideSignatures
import com.pocketstudio.model.guide.GuideTrack
import com.pocketstudio.model.guide.guideTracks
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-55: the Guide's measures stay with the song (AIL-11), learned MIDI knobs with their setting (C18T-73), one set of digits (C18-langues-29). */
class C18t55GuideTest {
    private val phone: Locale = Locale.getDefault()

    @After
    fun back() {
        Locale.setDefault(phone)
        I18n.lang = Lang.FR
    }

    // --- AIL-11: showing or looping another part keeps the measures, another beat asks for new ones ---

    private fun guided(stepsB: Int = 16): Project {
        val a = DrumPattern().toggle(0, 0)
        return Project(name = "Guide", scenes = listOf(Scene("A", a), Scene("B", a.copy(steps = stepsB))), scene = 0, drums = a).sanitized()
    }

    private fun sameAfterShowingB(p: Project) = assertEquals(GuideSignatures.sound(p), GuideSignatures.sound(p.switchScene(1)))

    @Test
    fun showingALongerPartKeepsTheMeasures() = sameAfterShowingB(guided(stepsB = 32))

    @Test
    fun controlShowingAPartOfTheSameLengthKeepsTheMeasures() = sameAfterShowingB(guided())

    @Test
    fun loopingThePartKeepsTheMeasures() =
        guided().let { assertEquals(GuideSignatures.sound(it), GuideSignatures.sound(it.copy(loopPart = !it.loopPart))) }

    private fun onePart() = Project(name = "G", drums = DrumPattern().toggle(0, 0), song = listOf(SongPart(0, 2))).sanitized()

    private fun heardAgain(p: Project) =
        assertNotEquals(GuideSignatures.sound(p), GuideSignatures.sound(p.copy(drums = p.drums.toggle(2, 4).toggle(2, 12)).sanitized()))

    @Test
    fun anotherBeatInASongOfOnePartIsListenedToAgain() = heardAgain(onePart())

    @Test
    fun controlAnotherBeatInASongOfTwoPartsIsListenedToAgain() =
        heardAgain(onePart().let { it.copy(scenes = listOf(Scene("A", it.drums), Scene("B", it.drums)), scene = 0) }.sanitized())

    /** The other part's copy of what every part shares (a pad's sound and place, a track without notes there) is not another song. */
    @Test
    fun showingAPartWithSharedSoundsKeepsTheMeasures() {
        val a = guided(32).addTrack()!!
        val p = a.copy(drums = a.drums.withPadPan(0, 0.5f), synthNotes = NoteClip(steps = 32)).sanitized()
        sameAfterShowingB(p)
        assertEquals("a slot only looked at", GuideSignatures.sound(p), GuideSignatures.sound(p.switchScene(4)))
        assertNotEquals("control: a pad moved", GuideSignatures.sound(p), GuideSignatures.sound(p.copy(drums = p.drums.withPadPan(0, -0.5f)).sanitized()))
    }

    // --- C18T-73's rest: a learned MIDI knob moves the setting it was learned on, or nothing ---

    private val ch = InstrumentTrack.mixerChannel(1)

    private fun knob(cc: Int, slot: Int, param: Int = 1, strip: Int = ch) = MidiMapping(cc, AutoTarget(AutoTarget.INSERT_PARAM, strip, slot, param))

    private fun Project.withChain(strip: Int, vararg types: EffectType): Project {
        val inserts = List(Mixer.INSERTS) { i -> types.getOrNull(i)?.takeIf { it != EffectType.NONE }?.let { Insert(it.ordinal, it.defaults) } ?: Insert() }
        return copy(mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == strip) c.copy(inserts = inserts) else c }))
    }

    /** Two tracks that play; the second has a chain and a knob learned on each of its first effects. */
    private fun played(vararg types: EffectType, knobs: List<MidiMapping>): Project {
        val clip = NoteClip(notes = listOf(Note(0, 4, 72), Note(8, 4, 76)))
        val two = Project(name = "K", style = "house", synthNotes = clip, song = listOf(SongPart(0, 4))).addTrack("Lead")!!
        return GuideActions.withBaseline(two.copy(tracks = two.tracks.map { it.copy(notes = clip) }, midiMap = knobs).withChain(ch, *types).sanitized())
    }

    private fun Project.effectOf(cc: Int): EffectType? =
        midiMap.firstOrNull { it.controller == cc }?.target?.let { mixer.insertAt(it.ch, it.slot)?.effect }

    /** The card whose option cuts the lows of every track (house: « fx.lowcut »). */
    private fun lowCut(p: Project): Project {
        val cut = GuideActions.apply(p, "fx.lowcut", "all", 1L)
        assertEquals("control: a low cut first in the chain", EffectType.PARAM_EQ, cut.mixer.channels[ch].inserts[0].effect)
        return cut
    }

    @Test
    fun aLowCutKeepsTheLearnedKnobsOnTheirEffects() {
        val p = played(EffectType.SATURATION, EffectType.COMPRESSOR, knobs = listOf(knob(20, 0), knob(21, 1)))
        val cut = lowCut(p)
        assertEquals(EffectType.SATURATION, cut.effectOf(20))
        assertEquals(EffectType.COMPRESSOR, cut.effectOf(21))
        val back = GuideActions.revert(cut, cut.guide.history.last().id, 2L)
        assertEquals("control: the chain is back", p.mixer.channels[ch], back.mixer.channels[ch])
        assertEquals(p.midiMap, back.midiMap)
    }

    /** Two effects of the same kind: the kind alone does not say which one the knob was learned on. */
    @Test
    fun twoEffectsOfOneKindKeepTheirOwnKnobs() {
        val p = played(EffectType.SATURATION, EffectType.SATURATION, knobs = listOf(knob(20, 0), knob(21, 1))).let { q ->
            q.copy(mixer = q.mixer.copy(channels = q.mixer.channels.mapIndexed { i, c ->
                if (i == ch) c.copy(inserts = c.inserts.mapIndexed { s, x -> if (s == 1) x.copy(params = x.params.map { 0.9f }) else x }) else c
            })).sanitized()
        }
        val cut = lowCut(p)
        assertEquals(listOf(1, 2), cut.midiMap.map { it.target.slot })
        assertEquals(p.midiMap, GuideActions.revert(cut, cut.guide.history.last().id, 2L).midiMap)
    }

    /** A knob learned on the cut itself goes with it. */
    @Test
    fun aKnobLearnedOnTheCutGoesWithIt() {
        val cut = lowCut(played(EffectType.SATURATION, knobs = listOf(knob(20, 0)))).let { it.copy(midiMap = it.midiMap + knob(22, 0, 3)) }
        assertEquals(listOf(knob(20, 0)), GuideActions.revert(cut, cut.guide.history.last().id, 2L).midiMap)
    }

    @Test
    fun bringingAChainBackLeavesNoKnobOfTheCopiedEffect() {
        val first = InstrumentTrack.mixerChannel(0)
        val other = knob(9, 0, strip = first)
        val p = played(EffectType.SATURATION, EffectType.COMPRESSOR, knobs = listOf(other)).withChain(first, EffectType.ECHO, EffectType.COMPRESSOR).sanitized()
        val copied = GuideActions.tryCopyChain(p, GuideTrack.inst(0), GuideTrack.inst(1), 1L).project
        assertEquals("control: copied", EffectType.ECHO, copied.mixer.channels[ch].inserts[0].effect)
        val learned = copied.copy(midiMap = copied.midiMap + knob(20, 0) + knob(21, 1))
        val back = GuideActions.revert(learned, learned.guide.history.last().id, 2L)
        assertEquals("control: back", p.mixer.channels[ch], back.mixer.channels[ch])
        assertEquals("the echo's knob gone, the compressor's and the other track's kept", listOf(other, knob(21, 1)), back.midiMap)
    }

    /** Every option of every card on a whole song without effects: an effect put in a slot that was free is never moved by a knob left there. */
    @Test
    fun anEffectPutInAFreeSlotTakesNoOldKnob() {
        val style = StarterWizard.style("uk_garage")!!
        val demo = StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
        val song = GuideActions.withBaseline(demo.copy(mixer = demo.mixer.copy(channels = demo.mixer.channels.map { c -> c.copy(inserts = c.inserts.map { Insert() }) })))
        val options = GuideLibrary.forProject(song).cards.flatMap { card -> (card.proposals + card.elsewhere).map { card.id to it.id } }
        val filled = mutableSetOf<String>()
        val wrong = mutableSetOf<String>()
        for (strip in song.guideTracks().map { it.channel }.distinct().filter { it != Mixer.MASTER }) {
            val chain = song.mixer.channels[strip].inserts
            val p = song.copy(midiMap = chain.indices.filter { chain[it].effect == EffectType.NONE }.map { knob(20 + it, it, strip = strip) })
            for ((card, option) in options) {
                val after = GuideActions.apply(p, card, option, 1L)
                for (slot in p.midiMap.map { it.target.slot }.filter { after.mixer.channels[strip].inserts[it].effect != EffectType.NONE }) {
                    filled += "$card/$option"
                    if (after.midiMap.any { it.target.slot == slot }) wrong += "$card/$option"
                }
            }
        }
        assertTrue("control: several options fill a slot: $filled", filled.size > 1)
        assertEquals(emptySet<String>(), wrong)
    }

    // --- C18-langues-29 ---

    /** The app speaks French, the phone Egyptian Arabic: one set of digits in one line. */
    @Test
    fun theGuideHeaderKeepsOneSetOfDigitsOnAnArabicPhone() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
        val shown = Lang.entries.associateWith { l -> I18n.lang = l; GuideAnalyzer.analyze(Project()).header }
        val mixed = shown.filterValues { t -> t.any { it in '\u0660'..'\u0669' } }
        assertTrue("Arabic-Indic digits beside Latin ones: ${mixed.values.take(2)}", mixed.isEmpty())
    }
}
