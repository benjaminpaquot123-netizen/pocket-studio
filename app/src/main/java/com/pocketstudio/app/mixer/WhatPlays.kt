@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.mixer

import com.pocketstudio.model.partSteps
import com.pocketstudio.model.partView
import com.pocketstudio.model.remixCellOf
import com.pocketstudio.model.remixSpans
import com.pocketstudio.model.i18n.inSentence
import com.pocketstudio.ui.ScaledAlertDialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Acting
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Buses
import com.pocketstudio.model.CurveShape
import com.pocketstudio.model.Macros
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.audioSpans
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.model.shapeIn
import com.pocketstudio.model.whatActs
import com.pocketstudio.ui.Neon
import kotlin.math.abs
import kotlin.math.roundToInt

/** Where a row of « Ce qui joue » is edited. */
sealed class Where {
    /** A track's effects box (its effects, quick controls and sends). */
    data class Effects(val ch: Int) : Where()

    /** Automation lane [lane] (Mixeur › Automation). */
    data class Lane(val lane: Int) : Where()

    /** The master (Mixeur › Sortie générale). */
    data object Master : Where()

    /** S-16-3: the master's volume itself (in a remix, « Sortie générale » shows its effects first). */
    data object MasterVolume : Where()

    /** The shared reverb and echo (Mixeur). */
    data object Buses : Where()

    /** Every export choice (Mixeur › Exporter), from « Prêt à partager ? » › « Autres exports ». */
    data object Export : Where()
}

/** One thing acting on the sound, said in plain words, and where it is edited. */
data class ActRow(
    val title: String, val detail: String, val where: Where, val moves: Boolean, val tag: String, val short: String = title,
    /** DIALOG-111: a curve drawn for other parts only, listed so it is not looked for in vain, said not to play here. */
    val elsewhere: Boolean = false,
)

/** A track (or the master, or the shared buses) and what acts on it. */
data class ActGroup(
    val ch: Int, val name: String, val color: Color?, val rows: List<ActRow>,
    /** DIALOG-111: the track is muted (or another one is soloed): nothing of it is heard. */
    val muted: Boolean = false,
)

/** A percentage of 0..1. */
private fun pct(v: Float) = (v * 100).roundToInt()

/** What a curve does, in a sentence. */
fun shapeText(s: CurveShape): String {
    val what = when (s.kind) {
        CurveShape.Kind.EMPTY -> return tr("Courbe vide : rien ne bouge encore.")
        CurveShape.Kind.STEADY -> tr("Reste à %d %%.", pct(s.first))
        CurveShape.Kind.RISES -> tr("Monte de %1\$d %% à %2\$d %%.", pct(s.first), pct(s.last))
        CurveShape.Kind.FALLS -> tr("Descend de %1\$d %% à %2\$d %%.", pct(s.first), pct(s.last))
        CurveShape.Kind.UP_DOWN -> tr("Monte jusqu'à %d %% puis redescend.", pct(s.max))
        CurveShape.Kind.DOWN_UP -> tr("Descend jusqu'à %d %% puis remonte.", pct(s.min))
        CurveShape.Kind.MOVES -> tr("Bouge entre %1\$d %% et %2\$d %%.", pct(s.min), pct(s.max))
    }
    return if (s.bars > 0) what + " " + trCount(s.bars, "Sur 1 mesure.", "Sur %d mesures.") else what
}

/** How a lane plays: each loop, each scene its own, or over the whole song (and who wrote it). */
fun laneModeText(lane: AutomationLane): String {
    val mode = when (lane.mode) {
        AutomationLane.LOOP -> tr("À chaque tour de boucle.")
        AutomationLane.PER_SCENE -> tr("Une courbe par partie.")
        else -> tr("Sur tout le morceau.")
    }
    val extra = listOfNotNull(
        // Lot REP-T17-MIX, T17-135: a curve of a point per beat heard only in the whole song is the assistant's, not Live's.
        tr("Écrite depuis la page Live.").takeIf { lane.target.kind == AutoTarget.LIVE || (lane.songPerBeat && !lane.songOnly) },
        tr("Entendue seulement quand tout le morceau joue.").takeIf { lane.songOnly },
    )
    return (listOf(mode) + extra).joinToString(" ")
}

/**
 * Strip [ch] is not heard: muted, or another one soloed. The engine's rule (Mixer.cpp updateTargets): a pad is heard through
 * the drums' strip, a soloed pad keeps the drums' strip on; the master and the buses are never « muted » here.
 */
private fun silentStrip(channels: List<com.pocketstudio.model.Channel>, ch: Int): Boolean {
    val anyPadSolo = channels.indices.any { Mixer.isPad(it) && channels[it].solo }
    val anySolo = anyPadSolo || channels.indices.any { !Mixer.isPad(it) && it != Mixer.MASTER && channels[it].solo }
    val drums = channels.getOrNull(0)
    if (ch == Mixer.MASTER || ch < 0) return false
    val s = channels.getOrNull(ch) ?: return false
    if (s.mute) return true
    return when {
        Mixer.isPad(ch) -> drums?.mute == true ||
            !(if (anyPadSolo) s.solo || drums?.solo == true else !anySolo || drums?.solo == true)
        ch == 0 -> anySolo && !s.solo && !anyPadSolo
        else -> anySolo && !s.solo
    }
}

/**
 * F38-B, DIALOG-140: who plays where, each part of the song in order with the tracks heard in it: lit there, and with
 * notes or a sound in that part (lot REP-MIX, T12-74: an empty track was said to play); the remix by its song's name.
 */
fun whoPlaysWhere(p: Project): List<Pair<String, List<String>>> {
    val all = p.allScenes
    val acid = all.any { s -> s.acid.steps.take(s.acid.length.coerceAtLeast(0)).any { it.gate } }
    val tracks = listOfNotNull(
        com.pocketstudio.model.SongPart.DRUMS to tr("Batterie"),
        (com.pocketstudio.model.SongPart.ACID to com.pocketstudio.model.DefaultNames.shown(com.pocketstudio.model.DefaultNames.ACID)).takeIf { acid },
    ) + p.instrumentTracks.map { com.pocketstudio.model.SongPart.inst(it.id) to com.pocketstudio.model.DefaultNames.shown(it.name) } +
        p.audioTracks.map { com.pocketstudio.model.SongPart.audio(it.id) to com.pocketstudio.model.DefaultNames.shown(it.name) } +
        listOfNotNull((com.pocketstudio.model.SongPart.REMIX to listOf(tr("Remix"), p.remix.name).filter { it.isNotBlank() }.joinToString(" · ")).takeIf { p.remix.setId != null })
    // S-mix-2: a track muted in the Mix, or left out by another one's solo, is not heard: not said to play.
    val heard = tracks.filter { (key, _) -> com.pocketstudio.model.channelOfKey(key)?.let { silentStrip(p.mixer.channels, it) } != true }
    val remix = p.remixSpans()
    val spans = p.audioTracks.associate { it.id to p.audioSpans(it.id) }
    return p.song.mapIndexed { i, part ->
        val filled = filledKeys(p, part, spans.filterValues { it.getOrNull(i).orEmpty().isNotEmpty() }.keys) +
            listOfNotNull(com.pocketstudio.model.SongPart.REMIX.takeIf { remixPlays(p, part, remix.getOrNull(i).orEmpty()) })
        val label = all.getOrNull(part.scene)?.label?.takeIf { it.isNotBlank() }?.let { " · " + com.pocketstudio.model.Scene.shownLabel(it) }.orEmpty()
        "${i + 1}. " + com.pocketstudio.model.Scene.NAMES.getOrElse(part.scene) { "?" } + label to heard.filter { part.plays(it.first) && it.first in filled }.map { it.second }
    }
}

/** The remix is heard in [part]: its brick's passage, else its song where it falls ([spans]). */
private fun remixPlays(p: Project, part: com.pocketstudio.model.SongPart, spans: List<ClosedFloatingPointRange<Float>>): Boolean {
    if (p.remix.setId == null) return false
    return if (p.remixCellOf(part.sceneFor(com.pocketstudio.model.SongPart.REMIX)) >= 0) true else spans.isNotEmpty()
}

/**
 * The keys of the tracks with something to play in [part]: a hit, a note, a sound. [sounding]: the audio
 * tracks whose clip is heard in that part. A frozen track plays through its audio track, a sound as long
 * as the song, silences included: it counts where its notes are. Lot REP-T17-MIX: only what the loop reaches within the
 * part counts, from the bar the track starts at (a note put after the loop's end is never heard).
 */
private fun filledKeys(p: Project, part: com.pocketstudio.model.SongPart, sounding: Set<Int>): Set<String> {
    val v = p.partView(part)
    val keys = HashSet<String>()
    val length = p.partSteps(part)
    fun reached(step: Int, loop: Int, key: String) =
        step < loop && Math.floorMod(step - part.fromBars(key) * p.stepsPerBar, loop) < length
    if (v.drums.lanes.any { lane -> lane.hits.keys.any { reached(it, v.drums.steps, com.pocketstudio.model.SongPart.DRUMS) } }) keys += com.pocketstudio.model.SongPart.DRUMS
    if (v.acid.steps.withIndex().any { (i, s) -> s.gate && reached(i, v.acid.length, com.pocketstudio.model.SongPart.ACID) }) keys += com.pocketstudio.model.SongPart.ACID
    val frozen = com.pocketstudio.model.Freeze.frozenIds(p)
    val withNotes = p.instrumentTracks.map { it.id }.filter { id ->
        val notes = if (id == 0) v.synthNotes else v.tracks.firstOrNull { it.id == id }?.notes
        notes != null && notes.notes.any { reached(it.start / com.pocketstudio.model.NoteClip.TICKS_PER_STEP, notes.steps, com.pocketstudio.model.SongPart.inst(id)) }
    }
    withNotes.forEach { if (it !in frozen) keys += com.pocketstudio.model.SongPart.inst(it) }
    p.audioTracks.forEach { t ->
        val from = t.frozenFrom?.takeIf { it in frozen }
        val heard = from == null || (from in withNotes && part.plays(com.pocketstudio.model.SongPart.inst(from)))
        if (t.id in sounding && heard) keys += com.pocketstudio.model.SongPart.audio(t.id)
    }
    return keys
}

/**
 * Everything acting on the sound of [p] in scene [scene] (null: the whole song), by track, in plain
 * words: names from [strips] (the drum pads' own strips by their number); [onlyCh]: one track's.
 */
fun whatPlaysGroups(p: Project, scene: Int?, strips: List<StripInfo>, onlyCh: Int? = null): List<ActGroup> {
    val acts = p.whatActs(scene).filter { onlyCh == null || it.ch == onlyCh }
    val channels = p.mixer.channels
    val master = p.mixer.master
    fun nameOf(ch: Int): String? = when {
        ch == Mixer.MASTER -> tr("Sortie générale")
        ch == Acting.BUSES -> tr("Réverbe et écho communs")
        // Tour 6, seat Fa-1 (« Pad 5 » for « Claquement de mains »): a pad as the pad shows it.
        Mixer.isPad(ch) -> (ch - Mixer.FIRST_PAD).let { lane -> com.pocketstudio.model.DefaultNames.shownPad(lane, p.drums.lanes.getOrNull(lane)?.sample?.name, p.padVoices[lane]?.kind) }
        else -> strips.firstOrNull { it.ch == ch }?.name?.let { com.pocketstudio.model.DefaultNames.shown(it) }
    }
    val order = strips.map { it.ch } + (Mixer.FIRST_PAD until Mixer.FIRST_PAD + Mixer.PADS) + Mixer.MASTER + Acting.BUSES
    // Lot MIXEUR-1, DIALOG-111: in a scene, the curves drawn only for other parts are listed too, said not to play here.
    val elsewhere: Map<Int, List<ActRow>> = if (scene == null) emptyMap() else p.automation.mapIndexedNotNull { i, lane ->
        val ch = com.pocketstudio.model.laneChannel(lane.target)
        if (onlyCh != null && ch != onlyCh) return@mapIndexedNotNull null
        if (lane.shapeIn(p, scene) != null) return@mapIndexedNotNull null
        val where = p.allScenes.indices.filter { it != scene && lane.shapeIn(p, it) != null }
        if (where.isEmpty()) return@mapIndexedNotNull null
        ch to ActRow(
            tr("Bouge : %s", targetShortName(lane.target, channels, master, strips)),
            tr("Joue seulement dans : %s.", where.joinToString(", ") { Scene.NAMES.getOrElse(it) { "?" } }),
            Where.Lane(i), false, "act_lane_$i", elsewhere = true,
        )
    }.groupBy({ it.first }, { it.second })
    fun silent(ch: Int): Boolean = silentStrip(channels, ch)
    val byCh = acts.groupBy { it.ch }
    return (byCh.keys + elsewhere.keys).distinct().mapNotNull { ch ->
        val list = byCh[ch].orEmpty()
        val name = nameOf(ch) ?: return@mapNotNull null
        val rows = list.map { describe(it, channels, master, strips) }
        // What moves first, one row each; the effects and sends (edited in one place) in one row.
        val still = rows.filter { !it.moves }
        val merged = if (still.size > 1) listOf(
            ActRow(
                if (ch == Mixer.MASTER) tr("Effets de la sortie") else tr("Effets et envois"),
                still.joinToString(" · ") { it.short } + (still.firstOrNull { it.detail.contains("⏻") }?.let { " — " + tr("certains sont coupés (⏻).") }.orEmpty()),
                still.first().where, false, "act_fx_${ch}", 
            ),
        ) else still
        ActGroup(ch, name, strips.firstOrNull { it.ch == ch }?.color, rows.filter { it.moves } + merged + elsewhere[ch].orEmpty(), muted = silent(ch))
    }.sortedBy { order.indexOf(it.ch).let { i -> if (i < 0) order.size else i } }
}

private fun describe(a: Acting, channels: List<com.pocketstudio.model.Channel>, master: List<com.pocketstudio.model.Insert>, strips: List<StripInfo>): ActRow = when (a) {
    is Acting.Effect -> {
        val e = a.insert.effect
        val notes = listOfNotNull(
            e.blurb.takeIf { it.isNotBlank() }?.let { tr(it) } ?: tr("Un effet sur le son, dans l'ordre de la chaîne."),
            tr("Coupé (⏻) : ses réglages sont gardés.").takeIf { a.insert.bypass },
            a.insert.scenes?.let { s -> tr("Joue seulement dans : %s.", s.sorted().joinToString(", ") { Scene.NAMES.getOrElse(it) { "?" } }) },
        )
        ActRow(tr(e.label), notes.joinToString(" "), if (a.ch == Mixer.MASTER) Where.Master else Where.Effects(a.ch), false, "act_fx_${a.ch}_${a.slot}",
            short = tr(e.label) + (if (a.insert.bypass) " (⏻)" else ""))
    }
    is Acting.Send -> ActRow(
        if (a.bus == 0) tr("Envoi vers la réverbe") else tr("Envoi vers l'écho"),
        if (a.bus == 0) tr("%d %% du son part dans la réverbe commune : de l'espace.", pct(a.level))
        else tr("%d %% du son part dans l'écho commun : des répétitions en rythme.", pct(a.level)),
        Where.Effects(a.ch), false, "act_send_${a.ch}_${a.bus}",
        short = (if (a.bus == 0) tr("réverbe %d %%") else tr("écho %d %%")).format(pct(a.level)),
    )
    is Acting.Macro -> {
        val (low, high) = Macros.ENDS[a.macro]
        val centred = Macros.DEFAULTS[a.macro] > 0f
        val amount = if (centred) pct(abs(a.value - 0.5f) * 2f) else pct(a.value)
        val side = if (centred && a.value < 0.5f) low else high
        ActRow(tr(Macros.NAMES[a.macro]), tr("Réglage rapide : %1\$s à %2\$d %%.", tr(side).inSentence(), amount), Where.Effects(a.ch), false, "act_macro_${a.ch}_${a.macro}", short = tr(Macros.NAMES[a.macro]).inSentence() + " " + amount + " %")
    }
    is Acting.Layered -> {
        val l = a.layer
        val notes = listOfNotNull(
            tr("Joue les notes de la piste avec un autre son : %s.", l.sound.label),
            trCount(
                kotlin.math.abs(l.transpose), "Transposée de %s demi-ton.", "Transposée de %s demi-tons.", com.pocketstudio.model.Layers.signedSemitones(l.transpose),
            ).takeIf { l.transpose != 0 },
            tr("Ses effets : %s.", l.inserts.joinToString(", ") { ins -> val e = ins.effect; tr(e.label) }).takeIf { l.inserts.isNotEmpty() },
            tr("Coupée pour l'instant.").takeIf { l.mute },
        )
        ActRow(tr("Couche : %s", l.title), notes.joinToString(" "), Where.Effects(a.ch), false, "act_layer_${a.track}_${a.index}", short = l.title)
    }
    is Acting.MasterTrim -> ActRow(
        tr("Volume général"),
        tr("%s dB sur la sortie générale.", com.pocketstudio.model.i18n.ltrNumber(String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%+.1f", a.db))),
        Where.MasterVolume, false, "act_trim",
        short = tr("volume %s dB", com.pocketstudio.model.i18n.ltrNumber(String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%+.1f", a.db))),
    )
    is Acting.Moves -> ActRow(
        tr("Bouge : %s", targetShortName(a.automation.target, channels, master, strips)),
        listOf(targetHint(a.automation.target, channels, master), laneModeText(a.automation), shapeText(a.shape)).filter { it.isNotBlank() }.joinToString(" "),
        Where.Lane(a.lane), true, "act_lane_${a.lane}",
    )
}

/** A track has automation: how many lanes move it (the strip's badge). */
fun movesOn(p: Project, ch: Int): Int = p.automation.count { it.target.ch == ch && it.target.kind != AutoTarget.BUS_PARAM && it.target.kind != AutoTarget.LIVE }

/**
 * « Ce qui joue »: everything acting on the sound of a scene or of the whole song, by track, each
 * row with what it does and a button that opens where it is edited. [scene]: null for the whole
 * song; [scenes]: the scenes to choose from (index to title); [onlyCh]: one track's, with a way back to all.
 */
@Composable
fun WhatPlaysDialog(
    p: Project, strips: List<StripInfo>, scene: Int?, onlyCh: Int?, scenes: List<Pair<Int, String>>,
    setScene: (Int?) -> Unit, showAll: () -> Unit, go: (Where) -> Unit, dismiss: () -> Unit,
    /** Where « Modifier » is offered (the Mode simple: a track's effects and the master's level only). */
    canGo: (Where) -> Boolean = { true },
) {
    val groups = androidx.compose.runtime.remember(p, strips, scene, onlyCh) { whatPlaysGroups(p, scene, strips, onlyCh) }
    val who = androidx.compose.runtime.remember(p, onlyCh) { if (onlyCh == null) whoPlaysWhere(p) else emptyList() }
    val trackName = onlyCh?.let { ch -> strips.firstOrNull { it.ch == ch }?.name?.let { com.pocketstudio.model.DefaultNames.shown(it) } }
    ScaledAlertDialog(
        onDismissRequest = dismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 10.dp).testTag("what_plays"),
        title = { Text(if (trackName != null) tr("Ce qui bouge sur %s", trackName) else tr("Ce qui joue")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) { WhatPlaysContent(groups, scene, onlyCh, scenes, setScene, showAll, go, canGo, who) }
        },
        confirmButton = { TextButton(onClick = dismiss, modifier = Modifier.testTag("what_plays_close")) { Text(tr("Fermer")) } },
    )
}

/** Where a screen that cannot open the master's volume itself goes (the Mode simple): the master. */
private fun Where.reachedBy(canGo: (Where) -> Boolean): Where = if (this == Where.MasterVolume && !canGo(this)) Where.Master else this

@Composable
private fun GroupBlock(g: ActGroup, go: (Where) -> Unit, canGo: (Where) -> Boolean = { true }) {
    Column(Modifier.fillMaxWidth().testTag("what_plays_group_${g.ch}"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 4.dp, height = 20.dp).background(g.color ?: Neon.Cyan, RoundedCornerShape(2.dp)))
            Text(g.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 8.dp).weight(1f))
            val moving = g.rows.count { it.moves }
            if (moving > 0) Text(trCount(moving, "1 courbe", "%d courbes"), style = MaterialTheme.typography.labelMedium, color = Neon.Amber)
            // DIALOG-111: a muted track's effects and curves are not heard; said on its header.
            if (g.muted) Text(
                tr("Muet"), style = MaterialTheme.typography.labelMedium, color = Neon.RedText,
                modifier = Modifier.padding(start = 8.dp).testTag("what_plays_muted_${g.ch}"),
            )
        }
        g.rows.forEach { r ->
            Row(
                Modifier.fillMaxWidth().background(Neon.SurfaceHigh.copy(alpha = 0.6f), RoundedCornerShape(10.dp)).padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 4.dp).testTag(r.tag),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    if (r.moves || r.elsewhere) Icons.AutoMirrored.Filled.ShowChart else if (r.where is Where.Effects) Icons.Filled.AutoAwesome else Icons.Filled.Tune,
                    contentDescription = null, tint = if (r.moves) Neon.Amber else if (r.elsewhere) Neon.TextSecondary else Neon.Cyan, modifier = Modifier.size(20.dp),
                )
                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text(r.title, style = MaterialTheme.typography.bodyLarge)
                    if (r.detail.isNotBlank()) Text(r.detail, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
                val to = r.where.reachedBy(canGo)
                if (!canGo(to)) {
                    // Nothing to open from here (the Mode simple has no Mix): said, not offered.
                } else if (r.moves) {
                    FilledTonalButton(
                        onClick = { go(to) }, modifier = Modifier.heightIn(min = 48.dp).testTag("${r.tag}_go"),
                        colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(containerColor = Neon.Cyan, contentColor = Neon.OnAccent),
                    ) { Text(tr("Modifier")) }
                } else {
                    androidx.compose.material3.OutlinedButton(onClick = { go(to) }, modifier = Modifier.heightIn(min = 48.dp).testTag("${r.tag}_go")) { Text(tr("Modifier")) }
                }
            }
        }
    }
}

/** The list of « Ce qui joue »: the scope chosen (the song or a scene), then each track and its rows. */
@Composable
fun WhatPlaysContent(
    groups: List<ActGroup>, scene: Int?, onlyCh: Int?, scenes: List<Pair<Int, String>>,
    setScene: (Int?) -> Unit, showAll: () -> Unit, go: (Where) -> Unit,
    canGo: (Where) -> Boolean = { true },
    who: List<Pair<String, List<String>>> = emptyList(),
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // V2-256: « Modifier » is promised only where every row has it (the Mode simple keeps some rows to read).
        val rows = groups.flatMap { it.rows }
        Text(
            if (rows.isNotEmpty() && rows.all { canGo(it.where.reachedBy(canGo)) }) tr("Tout ce qui agit sur le son : effets, envois, courbes qui bougent. « Modifier » t'emmène là où ça se règle.")
            else tr("Tout ce qui agit sur le son : effets, envois, courbes qui bougent."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        if (who.isNotEmpty()) {
            Text(tr("Qui joue où"), style = MaterialTheme.typography.titleSmall)
            who.forEachIndexed { i, (part, names) ->
                Text(
                    part + " : " + names.joinToString(", ").ifEmpty { tr("aucune de tes pistes n'y joue") },
                    style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("what_plays_who_$i"),
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            FilterChip(selected = scene == null, onClick = { setScene(null) }, label = { Text(tr("Tout le morceau")) }, modifier = Modifier.testTag("what_plays_song"))
            scenes.forEach { (i, title) ->
                FilterChip(selected = scene == i, onClick = { setScene(i) }, label = { Text(title, maxLines = 1) }, modifier = Modifier.testTag("what_plays_scene_$i"))
            }
        }
        if (onlyCh != null) {
            TextButton(onClick = showAll, modifier = Modifier.heightIn(min = 48.dp).testTag("what_plays_all")) { Text(tr("Voir toutes les pistes")) }
        }
        if (groups.isEmpty()) {
            Text(tr("Rien n'agit sur le son ici : pas d'effet, pas d'envoi, rien qui bouge."), style = MaterialTheme.typography.bodyMedium)
        }
        groups.forEach { g -> GroupBlock(g, go, canGo) }
    }
}
