package com.pocketstudio.app.mixer

import com.pocketstudio.model.movedMacros
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.help.Glossary
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectGroup
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Macros
import com.pocketstudio.model.Scene
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.freeInsertSlot
import com.pocketstudio.model.matchingFx
import com.pocketstudio.ui.fadingHorizontalScroll
import kotlin.math.roundToInt
import com.pocketstudio.model.longFxLimitNotice
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel
import com.pocketstudio.ui.pillColors

/**
 * The effects box of one strip, the same wherever a sound is chosen (synth tracks, acid, drum
 * kit and pads, audio tracks, remix and live pads, mixer): the effects in place (tap one to shape
 * it, switch it off, move it, remove it), « + Ajouter un effet » with every effect by family, the
 * ready-made treatments (the ones that suit the sound first), then, unless [compact], the pad XY,
 * the macros and the sends. [more]: in a compact box, opens the whole box.
 */
@Composable
fun EffectsBox(ch: Int, channel: Channel, actions: MixerActions, compact: Boolean = false, more: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().testTag("effects_box_$ch"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // P-02 (V2-313): a sheet that says it over what scrolls is not said twice.
        if (!LocalRecordingSaid.current) RecordingLight(Modifier.testTag("fx_recording_$ch"))
        // DIALOG-08: the tutorial's send step stays in sight over its panel, and says when it is done.
        if (!compact) com.pocketstudio.app.tuto.TutoSendCard(ch)
        InsertChain(ch, channel.inserts, actions, alsoSet = channel.alsoSet(), moved = channel.movedMacros())
        AlsoSet(ch, channel, actions)
        QuickFxPanel(ch, channel, actions.quick, kind = actions.kindOf(ch), compact = compact)
        if (!compact) {
            Text(tr("Réverbe et écho communs"), style = MaterialTheme.typography.labelLarge, color = Neon.Cyan)
            SendSliders(ch, playedSends(ch, channel.sends), actions)
        } else if (more != null) {
            OutlinedButton(onClick = more, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("fx_more_$ch")) {
                Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(tr("  Pad XY, macros, réverbe et écho communs"), maxLines = 2, overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}

/** True where the sheet around the effects already shows [RecordingLight] in its head. */
internal val LocalRecordingSaid = androidx.compose.runtime.compositionLocalOf { false }

/** P-02 (V2-313): the sheet covers the mixer's own recording light, and a knob turned there is written too. */
@Composable
internal fun RecordingLight(modifier: Modifier = Modifier) {
    if (PlayedCurves.ui?.recording == true) {
        Text(tr("● Enregistrement"), modifier, style = MaterialTheme.typography.labelLarge, color = Neon.RedText)
    }
}

/**
 * Tour 11, T5-Fb-13 (RECETTE tel-14: the curve's dial moved, « Envoi réverbe » stayed at 0 %): the curves the mixer
 * shows and where the music is, set by the mixer while it is on screen, so the effects opened over it
 * (« Voir le réglage ») show a moved setting where its curve has it now.
 */
internal object PlayedCurves {
    var ui by mutableStateOf<AutomationUi?>(null)
}

/** [base] (a strip's sends as set) where the curves move them now; stopped, or no curve: as set. Reads the playhead. */
@Composable
internal fun playedSends(ch: Int, base: List<Float>): List<Float> {
    val ui = PlayedCurves.ui ?: return base
    val lanes = ui.lanes.filter { it.target.kind == com.pocketstudio.model.AutoTarget.SEND && it.target.ch == ch }
    if (lanes.isEmpty()) return base
    return base.mapIndexed { bus, level -> lanes.firstOrNull { it.target.slot == bus }?.let { playedValue(it, ui) } ?: level }
}

/** An effect's knob [k] in [slot] of strip [ch] where its curve has it now; stopped, or no curve: [base]. Reads the playhead. */
@Composable
internal fun playedInsertParam(ch: Int, slot: Int, k: Int, base: Float): Float {
    val ui = PlayedCurves.ui ?: return base
    val lane = ui.lanes.firstOrNull { val t = it.target; t.kind == com.pocketstudio.model.AutoTarget.INSERT_PARAM && t.ch == ch && t.slot == slot && t.param == k }
        ?: return base
    return playedValue(lane, ui) ?: base
}

/** Where [lane] has its setting now (as the curve's dial counts the playhead), null when nothing plays or no point. */
internal fun playedValue(lane: com.pocketstudio.model.AutomationLane, ui: AutomationUi): Float? {
    val song = lane.mode == com.pocketstudio.model.AutomationLane.SONG
    val own = !song && lane.loopSteps > 0
    val count = if (song) maxOf(ui.songBars, 8) * lane.pointsPerBar(ui.stepsPerBar / 4)
        else (if (own) lane.loopSteps else ui.steps).coerceIn(1, com.pocketstudio.model.AutomationLane.STEPS)
    val pos = when {
        own -> ui.playPartStep?.invoke()?.let { if (it < 0) -1f else Math.floorMod(it, count).toFloat() } ?: -1f
        song -> {
            val unit = if (lane.songPerBeat) 4 else ui.stepsPerBar.coerceAtLeast(1)
            ui.playSongStep?.invoke()?.let { if (it < 0) -1f else it.toFloat() / unit }
                ?: if (ui.songBar < 0) -1f else ui.songBar * ui.stepsPerBar.toFloat() / unit
        }
        else -> (ui.playStep?.invoke() ?: ui.currentStep).toFloat()
    }
    if (pos < 0f) return null
    val values = if (song) lane.songValues else lane.valuesFor(ui.scene)
    return laneValueAt(song, values, if (song) lane.songCurve(count) else emptyList(), count, pos)
}

/**
 * The strip whose effects a screen shows under its sound, and what the box does. [more]: the whole box.
 * [trackName]: the track's own name, said by the suggested ambiences (« Pour : Rhodes », F136).
 */
class EffectsUi(val ch: Int, val channel: Channel, val actions: MixerActions, val trackName: String? = null, val more: (() -> Unit)? = null)

/** The effects box in a card of its own, right under a sound (Synthé, Acide). */
@Composable
fun EffectsCard(ui: EffectsUi) {
    NeonCard(modifier = Modifier.testTag("effects_card")) {
        SectionLabel(tr("Effets"), help = Glossary.FX_PRESET, foldKey = "Effets du son")
        androidx.compose.runtime.CompositionLocalProvider(LocalFxTrackName provides (ui.trackName ?: LocalFxTrackName.current)) {
            EffectsBox(ui.ch, ui.channel, ui.actions, compact = true, more = ui.more)
        }
    }
}

/**
 * The warning's state after a new reading of the audio thread's [load] (1 = no time to spare):
 * on from 80 %, off again under 60 %, so it does not blink around one value.
 */
fun cpuBusyNext(busy: Boolean, load: Float): Boolean = if (busy) load > 0.6f else load >= 0.8f

/**
 * The warning over time (REV-104): a load is only believed while the audio thread still runs, i.e. while its
 * callbacks count moves. A stopped stream keeps its last smoothed load; the warning then goes out.
 */
class CpuBusyWatch {
    private var busy = false
    private var lastCallbacks = -1L

    fun next(load: Float, callbacks: Long): Boolean {
        val running = lastCallbacks < 0 || callbacks != lastCallbacks
        lastCallbacks = callbacks
        busy = cpuBusyNext(busy, if (running) load else 0f)
        return busy
    }
}

/**
 * Each family's colour in the list. Tour 10, mo3 / T2: one accent for all of them (DESIGN principle 15: orange is
 * « choisi »), no yellow, violet or blue next to it; the family's name says which it is.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
private fun groupColour(group: EffectGroup): Color = Neon.Cyan

/** Two effects of a chain swapped from outside it (« Mettre la chaîne pro »): the open chain follows, its knobs stay the same effect's. */
class SlotSwaps {
    internal var follow: (from: Int, to: Int) -> Unit = { _, _ -> }
}

/**
 * The effects of a strip in the order the sound goes through them. Each one: tap to shape it,
 * switch it off and on (kept with its settings), move it up or down, remove it. Below,
 * « + Ajouter un effet » opens every effect by family; the list stays open to add several in a row.
 */
@Composable
fun InsertChain(ch: Int, inserts: List<Insert>, actions: MixerActions, alsoSet: Boolean = false, swaps: SlotSwaps? = null, moved: Int = 0) {
    // Chantier 8: « Voir le réglage » on an effect's knob opens that effect.
    val spot = LocalControlSpot.current?.takeIf { it.kind == com.pocketstudio.model.AutoTarget.INSERT_PARAM && it.ch == ch }?.slot ?: -1
    var open by rememberSaveable(ch) { mutableIntStateOf(spot) }
    var picking by rememberSaveable(ch) { mutableStateOf(false) }
    // Tour 9 L2 (F029): the effect just added from the list, brought into view (it lands above the list, often off screen).
    var added by remember(ch) { mutableIntStateOf(-1) }
    val used = inserts.indices.filter { inserts[it].effect != EffectType.NONE }
    // C18-morceau-23: the open effect stays the open one when it, or the one beside it, moves (its slot changes, not the effect).
    val follow = { from: Int, to: Int -> open = when (open) { from -> to; to -> from; else -> open } }
    val moving = actions.copy(moveInsert = { c, from, to ->
        actions.moveInsert(c, from, to)
        follow(from, to)
    })
    if (swaps != null) androidx.compose.runtime.DisposableEffect(swaps, ch) {
        swaps.follow = follow
        onDispose { swaps.follow = { _, _ -> } }
    }
    val busy by actions.cpuBusy.collectAsState()
    val labels by actions.scenes.collectAsState()
    // C8: only the parts the song plays are offered (a part taken out of the song is not).
    val scenes = playsInShown(labels)
    // The strip's level, read only where the lights are drawn (it redraws them, 20 times a second).
    val meters = actions.meters.collectAsState()
    val level = remember(ch, meters) { { meterLevel(meters.value.getOrElse(ch) { 0f }) } }
    actions.watchMeters?.let { watch ->
        val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
        androidx.compose.runtime.LaunchedEffect(watch, owner) {
            owner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) { watch() }
        }
    }
    Column(Modifier.fillMaxWidth().testTag("fx_chain_$ch"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // P-02 (V2-216, V2-248): an ambience's quick controls ([moved]) count here as on the strip's badge, in its words.
        Text(if (moved > 0) tr("Effets · %d", used.size + moved) else tr("Effets en place : %1\$d sur %2\$d", used.size, inserts.size), style = MaterialTheme.typography.labelLarge, color = Neon.Cyan)
        if (busy) {
            Text(
                tr("Le téléphone est à bout de souffle : trop d'effets lourds en même temps, le son peut craquer. Coupe ou retire quelques effets, ici ou sur d'autres sons."),
                style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("fx_cpu_busy"),
            )
        }
        // With an ambience that sets no effect in place, what it does set is listed just below.
        if (used.isEmpty() && !alsoSet) {
            Text(tr("Aucun pour l'instant : ajoute un effet, ou touche une ambiance toute prête."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
        used.forEachIndexed { pos, i ->
            val ins = inserts[i]
            val bring = remember(i) { androidx.compose.foundation.relocation.BringIntoViewRequester() }
            if (i == added) androidx.compose.runtime.LaunchedEffect(i) {
                // Once the new row is laid out.
                androidx.compose.runtime.withFrameNanos { }
                runCatching { bring.bringIntoView() }
                added = -1
            }
            androidx.compose.foundation.layout.Box(Modifier.bringIntoViewRequester(bring)) {
                InsertRow(
                    ch, i, pos, ins, open == i,
                    before = used.getOrNull(pos - 1), after = used.getOrNull(pos + 1),
                    toggle = { open = if (open == i) -1 else i }, actions = moving,
                    removed = { if (open == i) open = -1 }, level = level,
                )
            }
            // « Joue dans »: worth it with several scenes (song sections), to say it plays nowhere, or (LOT-COMPO-SORTIE-5)
            // when the effect is kept to some parts already, so a one-part song still shows it and « Tout » undoes it.
            val nowhere = ins.scenes?.let { s -> s.isEmpty() || (labels.isNotEmpty() && s.none { it in scenes }) } == true
            if (scenes.size > 1 || nowhere || ins.scenes != null) PlaysIn(ch, i, ins, labels, scenes, nowhere, actions)
            if (open == i) InsertEditor(ch, i, ins, actions)
        }
        if (scenes.size > 1 && used.isNotEmpty()) {
            Text(tr("Un effet peut ne jouer que dans certaines parties : touche ses lettres."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("fx_scenes_help_$ch"))
        }
        OutlinedButton(
            onClick = { picking = !picking },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("fx_add_$ch"),
        ) {
            Icon(if (picking) Icons.Filled.Close else Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(if (picking) tr("  Fermer la liste des effets") else tr("  Ajouter un effet"))
        }
        if (picking) EffectPicker(ch, inserts, actions) { slot -> open = slot; added = slot }
    }
}

@Composable
private fun InsertRow(
    ch: Int, slot: Int, pos: Int, ins: Insert, selected: Boolean, before: Int?, after: Int?,
    toggle: () -> Unit, actions: MixerActions, removed: () -> Unit, level: () -> Float,
) {
    SideEffect { insertRowCompositions++ }
    val type = ins.effect
    // A narrow screen (a small phone, a big interface size): the four buttons go under the chip,
    // which keeps the effect's name readable (« 1. V… » otherwise).
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
    val name = "${pos + 1}. ${tr(type.label)}" + if (ins.bypass) " · " + tr("coupé") else ""
    // Tour 10, T14 (« Le nom d'un effet tient sur une ligne »): the buttons go under the chip as soon as its name, on one
    // line at its full size, would not fit beside them (a long name, a big font), not only on a narrow screen.
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelLarge
    val nameWidth = with(androidx.compose.ui.platform.LocalDensity.current) {
        measurer.measure(name, labelStyle, maxLines = 1, softWrap = false).size.width.toDp()
    }
    val stacked = maxWidth < INSERT_ROW_ONE_LINE || nameWidth + CHIP_CHROME + INSERT_BUTTONS > maxWidth
    val chip = @Composable { m: Modifier ->
        FilterChip(
            selected = selected, onClick = toggle,
            label = {
                // A long name (« Compresseur ») shrinks a little rather than ending in « Compres… »; on one line.
                com.pocketstudio.ui.WholeWordsText(
                    name,
                    maxLines = 1, minScale = 0.8f,
                    style = androidx.compose.ui.text.TextStyle(textDecoration = if (ins.bypass) TextDecoration.LineThrough else null),
                    color = if (ins.bypass) Neon.TextSecondary else Color.Unspecified,
                )
            },
            // Its light and mini view: what it does, lit by the sound going through it.
            // (On the chip filled with its colour when open: drawn in the dark ink of its label.)
            leadingIcon = { FxActivity(ins, if (selected) Neon.OnAccent else groupColour(type.group), level, "fx_activity_${ch}_$slot") },
            colors = pillColors(groupColour(type.group)),
            modifier = m.testTag("fx_chip_${ch}_$slot"),
        )
    }
    val buttons = @Composable {
        IconButton(onClick = { actions.setInsertBypass(ch, slot, !ins.bypass) }, modifier = Modifier.testTag("fx_bypass_${ch}_$slot")) {
            Icon(
                Icons.Filled.PowerSettingsNew,
                contentDescription = if (ins.bypass) tr("Rallumer l'effet") else tr("Couper l'effet"),
                tint = if (ins.bypass) Neon.TextSecondary else Neon.Cyan,
            )
        }
        IconButton(onClick = { before?.let { actions.moveInsert(ch, slot, it) } }, enabled = before != null, modifier = Modifier.testTag("fx_up_${ch}_$slot")) {
            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = tr("Monter l'effet"))
        }
        IconButton(onClick = { after?.let { actions.moveInsert(ch, slot, it) } }, enabled = after != null, modifier = Modifier.testTag("fx_down_${ch}_$slot")) {
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = tr("Descendre l'effet"))
        }
        IconButton(onClick = { removed(); actions.setInsertType(ch, slot, EffectType.NONE) }, modifier = Modifier.testTag("fx_remove_${ch}_$slot")) {
            Icon(Icons.Filled.Close, contentDescription = tr("Retirer l'effet"), tint = Neon.TextSecondary)
        }
    }
    if (stacked) {
        Column(Modifier.fillMaxWidth()) {
            chip(Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) { buttons() }
        }
    } else {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            chip(Modifier.weight(1f))
            buttons()
        }
    }
    }
}

/** From this width an effect's chip and its four buttons share one line. */
private val INSERT_ROW_ONE_LINE = 340.dp

/** In « Joue dans »'s labels, a scene the song never plays (it is not offered). */
internal const val OUT_OF_SONG = "\u0000"

/**
 * « Joue dans »'s labels, by scene index: each one's section name ("" for its letter alone), or
 * [OUT_OF_SONG] for a scene the song does not play (a project with no song yet offers them all).
 */
internal fun playsInLabels(p: com.pocketstudio.model.Project): List<String> {
    val played = p.song.map { it.scene }.toSet()
    return p.allScenes.mapIndexed { i, s -> if (played.isEmpty() || i in played) s.label else OUT_OF_SONG }
}

/** The scenes « Joue dans » offers, by index. */
internal fun playsInShown(labels: List<String>): List<Int> = labels.indices.filter { labels[it] != OUT_OF_SONG }

/**
 * [Insert.scenesToggled] over the offered scenes only: all of them picked is « Tout ». LOT-COMPO-SORTIE-5: the parts out
 * of the song ([OUT_OF_SONG], not offered) keep the effect, so a part played alone live sounds as it did. P-02 (V2-255):
 * the last part put out leaves it nowhere, as the light says (it lit « Tout » again); the box then says so.
 */
private fun Insert.scenesToggledAmong(scene: Int, shown: List<Int>, labels: List<String>): Set<Int>? {
    val now = scenes?.filter { it in shown }?.toSet()
    val next = when {
        now == null || now.isEmpty() -> setOf(scene)
        scene in now -> now - scene
        else -> now + scene
    }
    if (next.isNotEmpty() && shown.all { it in next }) return null
    return (next + labels.indices.filter { labels[it] == OUT_OF_SONG }).sorted().toSet()
}

/** Around a chip's name: its padding, its light and the gap to it. */
private val CHIP_CHROME = 64.dp

/** The four buttons beside a chip (bypass, up, down, remove). */
private val INSERT_BUTTONS = 192.dp

/**
 * « Joue dans » under an effect: « Tout » (every scene), or the scenes (song sections) it plays
 * in, by letter and name. Elsewhere the sound goes through it untouched, switching right on the
 * scene change, in the song and in the export alike.
 */
@Composable
private fun PlaysIn(ch: Int, slot: Int, ins: Insert, labels: List<String>, shown: List<Int>, nowhere: Boolean, actions: MixerActions) {
    val colours = pillColors()
    // No scene left (its only scene was replaced by another one, or left the song): it is silent, and says so.
    if (nowhere) {
        Text(
            tr("Ne joue dans aucune partie : touche une lettre ou « Tout »."),
            style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.testTag("fx_scenes_none_${ch}_$slot"),
        )
    }
    Row(
        Modifier.fillMaxWidth().fadingHorizontalScroll().testTag("fx_scenes_${ch}_$slot"),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(tr("Joue dans :"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, maxLines = 1, softWrap = false)
        FilterChip(
            selected = ins.scenes == null, onClick = { actions.setInsertScenes(ch, slot, null) },
            label = { Text(tr("Tout"), maxLines = 1, softWrap = false) }, colors = colours,
            modifier = Modifier.testTag("fx_scene_${ch}_${slot}_all"),
        )
        shown.forEach { i ->
            val label = labels[i]
            val letter = Scene.NAMES.getOrElse(i) { "?" }
            FilterChip(
                selected = ins.scenes?.contains(i) == true,
                onClick = { actions.setInsertScenes(ch, slot, ins.scenesToggledAmong(i, shown, labels)) },
                label = { Text(if (label.isBlank()) letter else "$letter · ${Scene.shownLabel(label)}", maxLines = 1, softWrap = false) },
                colors = colours, modifier = Modifier.testTag("fx_scene_${ch}_${slot}_$i"),
            )
        }
    }
}

/** The shared reverb and echo sends and the quick controls this strip has away from rest (see [AlsoSet]). */
private fun Channel.alsoSetKeys(): List<String> =
    sends.indices.filter { sends[it] > 0.005f }.map { "send$it" } +
        macros.indices.filter { kotlin.math.abs(macros[it] - Macros.DEFAULTS[it]) > 0.005f }.map { "macro$it" }

/** Something besides the effects in place changes the sound (a ready-made ambience may set only that). */
internal fun Channel.alsoSet(): Boolean = alsoSetKeys().isNotEmpty()

/**
 * What changes the sound besides the effects in place: the shared reverb and echo sends and the
 * quick controls away from rest, each with its slider, under the ambience that set them. A
 * ready-made ambience like « Petite pièce » sets no effect in place, only these: the box shows
 * them, as the strip's « Effets : » line names it. A line stays until another ambience is chosen
 * (a slider taken down to 0 does not vanish under the finger).
 */
@Composable
private fun AlsoSet(ch: Int, channel: Channel, actions: MixerActions) {
    val vibe = channel.matchingFx()?.takeIf { it.id != FxPresets.NONE.id }
    // Testers (lot « tuto 4 »): a send or a knob moved in this box made its line appear here, above, and the
    // whole box slid down under the finger. The lines are those set when the box opened, or by the ambience
    // chosen since (only what it sets); a slider moved by hand is already in sight below.
    val now = channel.alsoSetKeys().toSet()
    var kept by remember(ch) { mutableStateOf(now) }
    var vibeSeen by remember(ch) { mutableStateOf(vibe?.id) }
    androidx.compose.runtime.SideEffect {
        if (vibe != null && vibe.id != vibeSeen) kept = now
        vibeSeen = vibe?.id
    }
    val keys = kept
    if (keys.isEmpty()) return
    Column(Modifier.fillMaxWidth().testTag("fx_also_$ch"), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            vibe?.let { tr("« %s » règle aussi :", tr(it.name)) } ?: tr("Réglé aussi sur ce son :"),
            style = MaterialTheme.typography.labelLarge, color = Neon.Cyan,
        )
        channel.sends.indices.filter { "send$it" in keys }.forEach { bus ->
            val v = channel.sends[bus]
            LabeledSlider(if (bus == 0) tr("Réverbe commune") else tr("Écho commun"), com.pocketstudio.model.i18n.percent((v * 100).roundToInt()), v, "fx_also_send_${ch}_$bus") {
                actions.setSend(ch, bus, it)
            }
        }
        channel.macros.indices.filter { "macro$it" in keys }.forEach { m ->
            val v = channel.macros[m]
            LabeledSlider(tr(Macros.NAMES[m]), macroText(m, v), v, "fx_also_macro_${ch}_$m") { actions.quick.setMacro(ch, m, it) }
        }
    }
}

/** One effect's knobs, under its row. */
@Composable
private fun InsertEditor(ch: Int, slot: Int, ins: Insert, actions: MixerActions) {
    Column(Modifier.fillMaxWidth().testTag("fx_editor_${ch}_$slot")) {
        if (ins.effect.blurb.isNotEmpty()) {
            Text(tr(ins.effect.blurb), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
        if (ins.effect == EffectType.EQ || ins.effect == EffectType.PARAM_EQ) EqCurve(ins)
        if (ins.effect == EffectType.COMPRESSOR && !ins.bypass) ReductionMeter(ch, slot, actions)
        val simple = com.pocketstudio.app.settings.observedSettings().simpleMode
        ins.effect.params.forEachIndexed { k, param ->
            val slider = @Composable {
                // Lot C06, CMA-54: playing, a knob a curve moves sits where the curve has it now (as the sends do).
                val v = playedInsertParam(ch, slot, k, ins.params[k])
                LabeledSlider(tr(param.label), tr(param.format(v)).let { if (simple) com.pocketstudio.model.withoutDecibels(it) else it }, v, "fxp_${ch}_${slot}_$k") {
                    actions.setInsertParam(ch, slot, k, it)
                }
            }
            // Chantier 8: the knob a curve moves, reached by « Voir le réglage ».
            if (isSpot(com.pocketstudio.model.AutoTarget.INSERT_PARAM, ch, slot, k)) SpotFrame("spot_fxp_${ch}_${slot}_$k") { slider() } else slider()
        }
    }
}

/** Every effect, by family. Each touch adds one after the others; the list stays open. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EffectPicker(ch: Int, inserts: List<Insert>, actions: MixerActions, added: (Int) -> Unit) {
    var notice by remember(ch) { mutableStateOf<String?>(null) }
    val full = freeInsertSlot(inserts) == null
    // V2-074: with the last place taken, the effect goes to the first one left free (freeInsertSlot), not after the others.
    val lastTaken = inserts.lastOrNull()?.effect.let { it != null && it != EffectType.NONE }
    Column(Modifier.fillMaxWidth().testTag("fx_picker_$ch"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            if (full) tr("%d effets au maximum sur ce son : retires-en un pour en ajouter un autre.", inserts.size)
            else if (lastTaken) tr("La dernière place est prise : l'effet ajouté va à la première place libre.")
            else tr("Touche les effets voulus, ils s'ajoutent à la suite, dans l'ordre."),
            style = MaterialTheme.typography.bodySmall, color = if (full) Neon.Amber else Neon.TextSecondary,
        )
        EffectGroup.entries.forEach { group ->
            val colour = groupColour(group)
            Text(tr(group.label), style = MaterialTheme.typography.labelLarge, color = colour)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                EffectType.entries.filter { it.group == group && it != EffectType.NONE }.forEach { type ->
                    FilterChip(
                        selected = false, enabled = !full,
                        onClick = {
                            val slot = freeInsertSlot(inserts)
                            val limit = EffectType.longLimit(type)
                            notice = when {
                                slot == null -> null
                                type.long && actions.longFxCount(type) >= limit -> longFxLimitNotice(type)
                                else -> {
                                    actions.setInsertType(ch, slot, type)
                                    added(slot)
                                    null
                                }
                            }
                        },
                        label = { Text(tr(type.label), maxLines = 1, softWrap = false) },
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = pillColors(colour),
                        modifier = Modifier.testTag("fx_pick_${ch}_${type.name}"),
                    )
                }
            }
        }
        notice?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.Amber) }
    }
}

/**
 * How much the compressor in [slot] of strip [ch] turns the sound down right now (its gain
 * reduction, from the engine's meters), as a bar growing to the left from 0 dB and its value.
 */
@Composable
private fun ReductionMeter(ch: Int, slot: Int, actions: MixerActions) {
    val reductions = actions.reductions.collectAsState()
    val index = ch * com.pocketstudio.model.Mixer.INSERTS + slot
    // Read only when drawn: the bar and its number redraw, not the whole box (20 times a second).
    val db = { reductions.value.getOrElse(index) { 0f }.coerceIn(-REDUCTION_RANGE_DB, 0f) }
    val bar = Neon.Amber
    val track = Neon.SurfaceHigh
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("fx_gr_${ch}_$slot"), verticalAlignment = Alignment.CenterVertically) {
        Text(tr("Réduction"), style = MaterialTheme.typography.bodyMedium)
        androidx.compose.foundation.Canvas(Modifier.weight(1f).padding(horizontal = 10.dp).height(8.dp)) {
            drawRect(track)
            val w = size.width * -db() / REDUCTION_RANGE_DB
            drawRect(bar, topLeft = androidx.compose.ui.geometry.Offset(size.width - w, 0f), size = androidx.compose.ui.geometry.Size(w, size.height))
        }
        ReductionValue(db)
    }
}

@Composable
private fun ReductionValue(db: () -> Float) {
    val v = db()
    val simple = com.pocketstudio.app.settings.observedSettings().simpleMode
    val text = if (v > -0.05f) "0 dB" else com.pocketstudio.model.i18n.ltrNumber(String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "−%.1f dB", -v))
    Text(if (simple) com.pocketstudio.model.withoutDecibels(text) else text,
        style = com.pocketstudio.ui.MonoStyle, color = Neon.Cyan)
}

/** The reduction meter's span: a bar full at -24 dB. */
private const val REDUCTION_RANGE_DB = 24f

/** A meter's peak (linear) as a light's brightness: -48 dB dark, 0 dB full. */
internal fun meterLevel(peak: Float): Float =
    if (peak <= 0f || !peak.isFinite()) 0f else ((20f * kotlin.math.log10(peak) + 48f) / 48f).coerceIn(0f, 1f)

/** Tests: how many times an effect's row was composed (the meters must only redraw it). */
@androidx.annotation.VisibleForTesting
internal var insertRowCompositions = 0
