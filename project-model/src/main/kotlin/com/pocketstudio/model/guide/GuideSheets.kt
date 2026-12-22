package com.pocketstudio.model.guide

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Buses
import com.pocketstudio.model.CurveShape
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Project
import com.pocketstudio.model.matchingFx
import com.pocketstudio.model.shapeIn
import com.pocketstudio.model.track

/**
 * A track's sheet (docs/PLAN-GUIDE.md §3.3), in its five columns: [sound] (« Son »), [plays] and
 * [parts] (« Quand »), [chain] and [sends] (« Quel effet et combien »), [often] (« Combien de
 * fois »), [elsewhere] (« Ailleurs ? »); then its [history] and the [facts] about it. Texts are
 * French keys ([guideText] shows them) unless said otherwise.
 */
data class GuideSheet(
    val track: GuideTrack,
    val sound: SheetSound,
    val plays: List<SheetSection>,
    /** One box per song part: it plays there. */
    val parts: List<Boolean>,
    /** What the style advises for it (its stage 1 card's why), when the parcours has one. */
    val advice: String?,
    val chain: List<SheetEffect>,
    /** Its sends to the shared reverb and echo, 0..1. */
    val sends: List<Float>,
    val often: SheetOften,
    val elsewhere: List<GuideProposal>,
    val history: List<GuideChange>,
    val facts: List<GuideFact>,
    /** The cards about it, in order. */
    val cards: List<String>,
    /** G3: [history] as lines, one per group (an option, a gesture), newest first. */
    val lines: List<GuideHistoryLine> = emptyList(),
    /** Its channel's macros (`Macros.NAMES`), 0..1: a ready-made chain may turn these only, and add no effect (TUTOA-48). */
    val macros: List<Float> = emptyList(),
)

/** « Son »: what plays ([label], already in the interface's language), its layers' names (an instrument track's: [com.pocketstudio.model.Layers.shownTitle]). */
data class SheetSound(val label: String, val layers: List<String> = emptyList())

/** « Quand »: a section of the song and the bars the track plays in it. */
data class SheetSection(val label: String, val kind: GuideSection.Kind, val start: Int, val bars: Int, val playedBars: Int)

/**
 * An effect of the chain: its [type], [why] (a French key), its first setting ([valueLabel], French,
 * and [value], shown), whether it is bypassed and whether it plays in every section.
 */
data class SheetEffect(
    val slot: Int,
    val type: EffectType,
    val why: String,
    val valueLabel: String,
    val value: String,
    val bypassed: Boolean,
    val everywhere: Boolean,
)

/**
 * « Combien de fois »: the ready-made effect the chain is ([preset], a French name, or null), whether
 * it plays once for the whole song, and the curves that move the track, section by section.
 */
data class SheetOften(val preset: String?, val onceForSong: Boolean, val lanes: List<SheetLane>)

/** A curve on the track: what it moves ([what], French: « Volume », the effect's name…), its shape, and the sections where it moves. */
data class SheetLane(val what: String, val shape: CurveShape.Kind, val sections: List<String>)

object GuideSheets {
    /**
     * Why [ins] is on a track of [role]: the style's words ([GuideParcours.why]), unless they could name a setting
     * the effect does not have. Audit ultra round 2, n° 25 (seat B c): « Un passe-haut vers 80 Hz » was said over a
     * low-pass at 364 Hz: a filter is said as it is set (its kind and its cutoff); an EQ whose style words give
     * figures, by its own band.
     */
    fun effectWhy(parcours: GuideParcours, role: String, ins: com.pocketstudio.model.Insert): String {
        val why = parcours.why(role, ins.effect)
        val type = ins.effect
        fun p(i: Int) = ins.params.getOrElse(i) { type.defaults.getOrElse(i) { 0f } }
        return when (type) {
            EffectType.FILTER -> {
                val hz = type.params[0].format(p(0))
                when ((p(2) * 3).toInt().coerceIn(0, 2)) {
                    0 -> com.pocketstudio.model.i18n.tr("Un passe-bas à %s : il garde le grave et adoucit l'aigu.", hz)
                    1 -> com.pocketstudio.model.i18n.tr("Un passe-bande autour de %s : il ne garde que cette zone du son.", hz)
                    else -> com.pocketstudio.model.i18n.tr("Un passe-haut à %s : il enlève le grave en dessous.", hz)
                }
            }
            EffectType.PARAM_EQ -> if (why.any(Char::isDigit)) {
                com.pocketstudio.model.i18n.tr("Un égaliseur : %1\$s vers %2\$s.", type.params[1].format(p(1)), type.params[0].format(p(0)))
            } else why
            else -> why
        }
    }

    fun of(p: Project, facts: GuideFacts, parcours: GuideParcours, simple: Boolean): List<GuideSheet> {
        val song = facts.song
        return song.tracks.filter { song.plays(it.key) || it.key.startsWith("inst:") }.map { t -> sheet(p, facts, parcours, t, simple) }
    }

    private fun sheet(p: Project, facts: GuideFacts, parcours: GuideParcours, t: GuideTrack, simple: Boolean): GuideSheet {
        val song = facts.song
        val strip = p.mixer.channels.getOrNull(t.channel)
        val inserts = strip?.inserts.orEmpty()
        val chain = inserts.mapIndexedNotNull { slot, ins ->
            if (ins.effect == EffectType.NONE) return@mapIndexedNotNull null
            val param = ins.effect.params.firstOrNull()
            SheetEffect(
                slot, ins.effect, effectWhy(parcours, t.role, ins), param?.label.orEmpty(), param?.format?.invoke(ins.params.getOrElse(0) { 0f }).orEmpty(),
                ins.bypass, ins.scenes == null,
            )
        }
        val sections = song.sections.map { s -> SheetSection(s.label, s.kind, s.start, s.bars, (s.start until s.end).count { song.sounds(t.key, it) }) }
        val parts = p.song.indices.map { i -> (0 until song.partBars[i]).any { song.sounds(t.key, song.partStarts[i] + it) } }
        val lanes = p.automation.filter { it.target.ch == t.channel && it.target.kind != AutoTarget.BUS_PARAM && it.target.kind != AutoTarget.LIVE }.mapNotNull { lane ->
            val shape = lane.shapeIn(p, null) ?: return@mapNotNull null
            if (shape.kind == CurveShape.Kind.EMPTY) return@mapNotNull null
            val moving = song.sections.filter { s -> (lane.shapeIn(p, s.scene)?.kind ?: CurveShape.Kind.STEADY) != CurveShape.Kind.STEADY }.map { it.label }.distinct()
            SheetLane(laneWhat(p, lane.target), shape.kind, moving)
        }
        val cards = parcours.cardsFor(simple).filter { it.target == t.role }
        val advice = cards.firstOrNull { it.stage == 1 }?.why
        val elsewhere = cards.flatMap { it.elsewhere }.distinctBy { it.id }
        val layers = t.key.removePrefix("inst:").toIntOrNull()?.takeIf { t.key.startsWith("inst:") }?.let { p.track(it).layers.map(com.pocketstudio.model.Layers::shownTitle) }.orEmpty()
        val history = p.guide.historyOf(t.key)
        return GuideSheet(
            t, SheetSound(soundOf(p, t), layers), sections, parts, advice, chain, strip?.sends.orEmpty(),
            SheetOften(strip?.matchingFx()?.takeIf { it.id != "none" }?.name, inserts.all { it.effect == EffectType.NONE || it.scenes == null }, lanes),
            elsewhere, history, facts.list.filter { t.key in it.tracks }, cards.map { it.id },
            GuideHistory.lines(history) { id -> parcours.card(id)?.titleFor(simple) },
            strip?.macros.orEmpty(),
        )
    }

    private fun soundOf(p: Project, t: GuideTrack): String = when {
        // A library sound by its name (« Basse ronde »), else what kind of sound it is.
        t.key.startsWith("inst:") -> tabSoundName(p.track(t.key.removePrefix("inst:").toInt()))
        t.key.startsWith("pad:") -> t.key.removePrefix("pad:").toInt().let { lane ->
            p.drums.lanes.getOrNull(lane)?.sample?.name?.let(com.pocketstudio.model.DefaultNames::shownSample) ?: com.pocketstudio.model.DefaultNames.shown(t.name)
        }
        t.key == GuideTrack.ACID -> com.pocketstudio.model.DefaultNames.ACID
        else -> com.pocketstudio.model.DefaultNames.shown(t.name)
    }

    /** Instrument track [t]'s sound by its library name (« Basse growl »), else what kind of sound it is; in the interface's language. */
    fun soundName(t: com.pocketstudio.model.InstrumentTrack): String {
        val name = when {
            t.instrument != null -> null
            t.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_SYNTH -> com.pocketstudio.model.SoundLibrary.synthNameOf(t.synth)
            t.engine == com.pocketstudio.model.InstrumentTrack.ENGINE_PLAITS ->
                com.pocketstudio.model.SoundLibrary.PLAITS.firstOrNull { it.sound == t.plaits.copy(level = it.sound.level, gain = it.sound.gain) }?.name
            else -> null
        }
        return name?.let { libraryName -> com.pocketstudio.model.i18n.tr(libraryName) } ?: t.soundLabel
    }

    /**
     * Instrument track [t]'s sound as its tab names it: [soundName], or, once a few knobs of a library sound were turned,
     * that library sound's name (never « Synthé » or « Plaits » for a sound the user chose). Same rule as the app's
     * track tab (`trackSoundName`, TrackBar.kt), which a test keeps aligned (Tour9TextesGuideSoundNameTest).
     */
    fun tabSoundName(t: com.pocketstudio.model.InstrumentTrack): String {
        val exact = soundName(t)
        if (exact != t.soundLabel || t.instrument != null) return exact
        fun moved(a: List<Float>, b: List<Float>) = a.zip(b).count { (x, y) -> kotlin.math.abs(x - y) > 1e-4f }
        val near = when (t.engine) {
            com.pocketstudio.model.InstrumentTrack.ENGINE_SYNTH -> {
                fun com.pocketstudio.model.SynthPatch.knobs() = sanitized().with(com.pocketstudio.model.SynthPatch.GAIN, 0.5f).values
                val mine = t.synth.knobs()
                // Never a fresh synth's: it is no library sound, however near one.
                if (moved(mine, com.pocketstudio.model.SynthPatch().knobs()) == 0) emptyList()
                else com.pocketstudio.model.SoundLibrary.SYNTH.map { it.name to moved(mine, it.sound.knobs()) }
            }
            com.pocketstudio.model.InstrumentTrack.ENGINE_PLAITS -> {
                // Another Plaits model is another sound; level and gain are no knob of the sound.
                fun com.pocketstudio.model.PlaitsPatch.knobs() = listOf(harmonics, timbre, morph, decay, colour, release)
                val mine = t.plaits
                if (mine == com.pocketstudio.model.PlaitsPatch()) emptyList()
                else com.pocketstudio.model.SoundLibrary.PLAITS.filter { it.sound.model == mine.model }.map { it.name to moved(mine.knobs(), it.sound.knobs()) }
            }
            else -> emptyList()
        }.filter { it.second <= TURNED_KNOBS }.minByOrNull { it.second }?.first
        return near?.let { libraryName -> com.pocketstudio.model.i18n.tr(libraryName) } ?: exact
    }

    /** How many of a library sound's settings may be turned while it keeps its name ([tabSoundName]). */
    private const val TURNED_KNOBS = 3

    /** What a lane moves, as a French key. */
    private fun laneWhat(p: Project, t: AutoTarget): String = when (t.kind) {
        AutoTarget.VOLUME -> "Volume"
        AutoTarget.PAN -> "Pan"
        AutoTarget.SEND -> Buses.NAMES.getOrElse(t.slot) { "Réverbe" }
        AutoTarget.INSERT_PARAM -> p.mixer.channels.getOrNull(t.ch)?.inserts?.getOrNull(t.slot)?.effect?.label ?: "Effet"
        else -> "Son"
    }
}
