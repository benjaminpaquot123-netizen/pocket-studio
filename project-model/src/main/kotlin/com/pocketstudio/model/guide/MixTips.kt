package com.pocketstudio.model.guide

import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import kotlin.math.abs

/**
 * One tip of the Mode simple's « Mix » tab: what is wrong ([text]) and the button that fixes it
 * ([fix]). [ch] and [db]: the strip moved and by how much (dB); the master by [db] for "clip".
 */
data class MixTip(val id: String, val text: String, val fix: String, val ch: Int = -1, val db: Float = 0f)

/**
 * The Mode simple's mix tips, the most urgent first (only the first one shows): the output
 * clipping, a solo left on, a track measured out of its place by the Guide (the bass against the
 * kick first), then, unmeasured, a bass pushed over the assistant's level, a fader pushed near the top
 * or a track that plays lowered until it is nearly silent (V2-419; at zero, it is meant).
 */
object MixTips {
    /** A fader this high (dB) is « presque à fond » (the top is about +3.9 dB). */
    const val HOT_DB = 3f

    /** The bass this much over the assistant's level (dB) gets in the kick's way. */
    const val BASS_OVER_DB = 2f

    /** A track this low (dB) is hardly heard any more. */
    const val LOW_DB = -30f

    /** What the « Ça sature » tip takes off the master (dB). */
    const val CLIP_STEP_DB = 3f

    fun of(p: Project, clipping: Boolean = false): List<MixTip> {
        val tips = ArrayList<MixTip>()
        if (clipping && p.mixer.masterDb > Mixer.MASTER_MIN_DB) {
            tips += MixTip("clip", tr("Ça sature : le son grésille."), tr("Baisser la sortie un peu"), Mixer.MASTER, -CLIP_STEP_DB)
        }
        val facts = GuideFacts.of(p)
        val solos = facts.tracks.filter { it.channel != Mixer.MASTER && p.mixer.channels.getOrNull(it.channel)?.solo == true }
        if (solos.isNotEmpty()) tips += MixTip("solo", tr("Un solo est resté allumé : on n'entend plus que %s.", names(p, solos)), tr("Tout réentendre"))
        // The acid line is the bass of an acid song.
        val bassRoles = setOf(GuideRoles.BASS, GuideRoles.SUB, GuideRoles.BASS2, GuideRoles.ACID)
        val kickPlays = facts.playing(GuideRoles.KICK).any { audible(p, it) }
        // Measured by the Guide: the track furthest from its place, the bass first when it covers the kick.
        facts.fresh?.let { m ->
            val off = GuideLevels.offsets(facts, m).filter { (key, by) -> abs(by) > GuideLevels.TOLERANCE_DB && facts.trackOf(key)?.let { audible(p, it) } != false }
            off.entries.sortedWith(compareByDescending<Map.Entry<String, Float>> { e -> facts.trackOf(e.key)?.role in bassRoles && e.value > 0f }.thenByDescending { abs(it.value) })
                .firstOrNull()?.let { (key, offset) ->
                    val t = facts.trackOf(key) ?: return@let
                    if (lowered(p, facts, t)) return@let tips.plusAssign(lowTip(p, t))
                    val db = -offset.coerceIn(-GuideLevels.MAX_MOVE_DB, GuideLevels.MAX_MOVE_DB)
                    tips += tip(p, "level:$key", t, db, kickPlays && t.role in bassRoles)
                }
        }
        // Not measured: what the faders say.
        val heard = facts.tracks.filter { it.channel != Mixer.MASTER && it.channel in 0 until Mixer.CHANNELS && !it.key.startsWith("bus:") && audible(p, it) }
            .distinctBy { it.channel }
        if (kickPlays) {
            heard.filter { it.role in bassRoles }.firstOrNull { t -> overStart(p, t.channel) >= BASS_OVER_DB }?.let { t ->
                tips += tip(p, "bass:${t.key}", t, -BASS_OVER_DB, bass = true)
            }
        }
        // Testers (lot « tuto 5 »): only a track that plays (« Rim couvre les autres » for a pad never touched).
        heard.firstOrNull { t -> facts.song.plays(t.key) && db(p.mixer.channels[t.channel].volume) >= HOT_DB && overStart(p, t.channel) > 0.5f }?.let { t -> tips += tip(p, "hot:${t.key}", t, -HOT_DB, bass = false) }
        // V2-419: lowered by far (put to zero or muted: on purpose, no tip). The button gives its starting level back.
        heard.firstOrNull { t -> lowered(p, facts, t) }?.let { t -> tips += lowTip(p, t) }
        return tips.distinctBy { it.ch.takeIf { ch -> ch >= 0 } ?: it.id }
    }

    /** [p] with [tip]'s fix (one undo step for whoever applies it). */
    fun apply(p: Project, tip: MixTip): Project = when {
        tip.id == "clip" -> p.copy(mixer = p.mixer.copy(masterDb = (p.mixer.masterDb + tip.db).coerceIn(Mixer.MASTER_MIN_DB, Mixer.MASTER_MAX_DB)))
        tip.id == "solo" -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.map { if (it.solo) it.copy(solo = false) else it }))
        tip.ch in p.mixer.channels.indices -> {
            val channels = p.mixer.channels.toMutableList()
            val c = channels[tip.ch]
            channels[tip.ch] = c.copy(volume = GuideLevels.faderOf(db(c.volume) + tip.db))
            p.copy(mixer = p.mixer.copy(channels = channels))
        }
        else -> p
    }

    // Tour 6, Japanese seat: a pad named as the pad reads (« リム », not the French « Rim »).
    private fun tip(p: Project, id: String, t: GuideTrack, db: Float, bass: Boolean): MixTip {
        val name = p.shownName(t)
        return when {
            bass && db < 0f -> MixTip(id, tr("La basse et le kick se gênent."), tr("Baisser la basse un peu"), t.channel, db)
            db < 0f -> MixTip(id, tr("« %s » couvre les autres.", name), tr("Le baisser un peu"), t.channel, db)
            else -> MixTip(id, tr("« %s » se perd dans le mix.", name), tr("Le monter un peu"), t.channel, db)
        }
    }

    /** [t] is not muted, nor (a pad) the drums it goes through: a silent track covers nothing (C18-rythme-430). */
    private fun audible(p: Project, t: GuideTrack): Boolean =
        p.mixer.channels.getOrNull(t.channel)?.mute != true && !(t.key.startsWith("pad:") && p.mixer.channels.getOrNull(0)?.mute == true)

    /** V2-419: [t] plays, its fader so low that it is hardly heard, far under its starting level. */
    private fun lowered(p: Project, facts: GuideFacts, t: GuideTrack): Boolean =
        t.channel in 0 until Mixer.CHANNELS && facts.song.plays(t.key) && p.mixer.channels[t.channel].volume.let { v -> v > 0f && db(v) <= LOW_DB } &&
            overStart(p, t.channel) <= LOW_DB / 2

    private fun lowTip(p: Project, t: GuideTrack): MixTip =
        MixTip("low:${t.key}", tr("On n'entend presque plus « %s ».", p.shownName(t)), tr("Lui rendre son volume"), t.channel, -overStart(p, t.channel))

    private fun overStart(p: Project, ch: Int): Float = db(p.mixer.channels[ch].volume) - db(p.mixer.startVolume(ch))

    private fun db(v: Float): Float = GuideLevels.faderDb(v)

    private fun names(p: Project, ts: List<GuideTrack>): String = ts.joinToString(", ") { p.shownName(it) }
}
