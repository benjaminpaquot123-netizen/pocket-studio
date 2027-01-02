package com.pocketstudio.app.synth

import com.pocketstudio.ui.ScaledAlertDialog
import com.pocketstudio.ui.ScaledDropdownMenu

import com.pocketstudio.model.i18n.tr

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.composed
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.EDITED
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.TrackColors
import com.pocketstudio.ui.trackColor
import kotlinx.coroutines.launch

/**
 * Tour 9 (F116, seats t9-27, t9-58, t9-69): the sound's name a track shows. A library sound with a knob or two turned
 * (the tutorial's step) matched no library sound: the tab fell to the engine's name (« Melodi Synth », « Mélodie
 * Plaits »). The library sound it still is but for at most [TURNED_KNOBS] settings names it; a fresh track's is as before.
 */
internal fun trackSoundName(t: com.pocketstudio.model.InstrumentTrack): String {
    val exact = com.pocketstudio.model.guide.GuideSheets.soundName(t)
    if (exact != t.soundLabel || t.instrument != null) return exact
    val near = nearLibrarySound(t)?.takeIf { it.second <= TURNED_KNOBS }?.first
    return near?.let { tr(it) } ?: exact
}

/** How many settings differ between two sounds. */
internal fun turnedKnobs(a: List<Float>, b: List<Float>): Int = a.zip(b).count { (x, y) -> kotlin.math.abs(x - y) > 1e-4f }

/** The library sound nearest track [t]'s synth or Plaits sound, and how many settings are turned since (null: a fresh sound, another engine). */
internal fun nearLibrarySound(t: InstrumentTrack): Pair<String, Int>? {
    val moved = ::turnedKnobs
    return when (t.engine) {
        com.pocketstudio.model.InstrumentTrack.ENGINE_SYNTH -> {
            fun com.pocketstudio.model.SynthPatch.knobs() = sanitized().with(com.pocketstudio.model.SynthPatch.GAIN, 0.5f).values
            val mine = t.synth.knobs()
            // Never a fresh synth's (DEFAULTS): it is no library sound, however near one.
            if (moved(mine, com.pocketstudio.model.SynthPatch().knobs()) == 0) emptyList()
            else com.pocketstudio.model.SoundLibrary.SYNTH.map { it.name to moved(mine, it.sound.knobs()) }
        }
        com.pocketstudio.model.InstrumentTrack.ENGINE_PLAITS -> {
            // A Plaits sound's model is what it is: another model is another sound. Its level and gain are no knob of the sound.
            fun com.pocketstudio.model.PlaitsPatch.knobs() = listOf(harmonics, timbre, morph, decay, colour, release)
            val mine = t.plaits
            if (mine == com.pocketstudio.model.PlaitsPatch()) emptyList()
            else com.pocketstudio.model.SoundLibrary.PLAITS.filter { it.sound.model == mine.model }.map { it.name to moved(mine.knobs(), it.sound.knobs()) }
        }
        else -> emptyList()
    }.minByOrNull { it.second }
}

/** How many of a library sound's settings may be turned while the track still shows its name ([trackSoundName]); a kept sound's too (V2-345). */
internal const val TURNED_KNOBS = 3


/** The instrument tracks for the synth screen's track bar. */
class TracksUi(
    val tracks: List<InstrumentTrack>,
    val selected: Int,
    val select: (Int) -> Unit = {},
    val add: () -> Unit = {},
    /** A track of a kind (null: the plain one of [add]), with its notes written when true; null: "+ Piste" adds the plain one at once. */
    val addKind: ((com.pocketstudio.model.TrackKind, Boolean) -> Unit)? = null,
    val rename: (Int, String) -> Unit = { _, _ -> },
    val setColor: (Int, Int) -> Unit = { _, _ -> },
    val duplicate: (Int) -> Unit = {},
    val remove: (Int) -> Unit = {},
    /** Opens the quick effects of a track (null: no button). */
    val effects: ((Int) -> Unit)? = null,
    /** Empties a track's notes in the scene shown (null: not offered). */
    val clear: ((Int) -> Unit)? = null,
    /** The scene shown, as its chip names it (« B », « Refrain »). */
    val scene: String = "",
    /** « Changer le son » of track (id): its sounds in a sheet (null: not offered). */
    val changeSound: ((Int) -> Unit)? = null,
    /**
     * Audit ultra round 2, n° 25 (seat B c): « Réglages du son » of track (id): its filter, envelopes… brought into
     * view and ringed on the synth screen (null: not offered; the Mode simple changes a sound, it does not set one).
     */
    val soundSettings: ((Int) -> Unit)? = null,
    /** G3: « Fiche de la piste » of track (id): its five columns, its layers, its history (null: not offered). */
    val sheet: ((Int) -> Unit)? = null,
    /** Phase 37: « Geler la piste » / « Dégeler » (null: not offered), the frozen tracks and the one being frozen. */
    val freeze: ((Int) -> Unit)? = null,
    val unfreeze: ((Int) -> Unit)? = null,
    val frozen: Set<Int> = emptySet(),
    val freezing: Int? = null,
    /** Phase 37: frozen tracks whose song changed since (« regèle-la »). */
    val stale: Set<Int> = emptySet(),
    /** Phase 36: false when the Sons space shows the tracks above every editor (the synth screen then shows none of its own). */
    val showBar: Boolean = true,
    /** Phase 36, Mode simple: « + Piste » offers the everyday kinds only, in everyday words. */
    val simple: Boolean = false,
    /** Phase 36: « + Piste » › « Voix (micro) », an audio track to sing on (null: not offered). */
    val addVoice: (() -> Unit)? = null,
    /** « + Piste » › « Acid 303 »: opens the 303's editor (Benjamin, 2026-10-29; null: not offered). */
    val addAcid: (() -> Unit)? = null,
    /** DIALOG-82: the name a track's sound was kept under (« Garder ce son »), shown on its chip instead of the library's. */
    val keptNames: Map<Int, String> = emptyMap(),
) {
    /** Whether track [id] plays notes in the scene shown. */
    fun hasNotes(id: Int) = tracks.firstOrNull { it.id == id }?.notes?.notes?.isNotEmpty() == true
}

/**
 * One coloured tab per instrument track (name and sound), "+" to add one. The screen below shows
 * the selected track; its menu renames, recolours, duplicates or deletes it.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrackBar(
    ui: TracksUi, modifier: Modifier = Modifier,
    /** Phase 36, the Sons space: the drums and the acid before the tracks, the audio tracks after them. */
    leading: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
    trailing: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
) {
    var menuFor by remember { mutableStateOf<InstrumentTrack?>(null) }
    // The dialogs stay open when the screen turns: kept by track id, then looked up.
    var renamingId by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<Int?>(null) }
    // V2-360: a name typed then left with Retour (or a touch beside) is there again; « Annuler » and « OK » leave none.
    // [draftOf]: the track and the name it had, so that a draft never shows on another track, nor over a name given since.
    var draft by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var draftOf by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    var colouringId by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<Int?>(null) }
    val renaming = renamingId?.let { id -> ui.tracks.firstOrNull { it.id == id } }
    val colouring = colouringId?.let { id -> ui.tracks.firstOrNull { it.id == id } }
    var choosing by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val scroll = androidx.compose.foundation.rememberScrollState()
    val reveal = remember { RowReveal() }
    // The edge arrows change the viewport's width: re-run then only while the row still sits where the last reveal left
    // it. Once the hand has scrolled, the arrow showing up no longer pulls the row back to the lit chip (Tour 8, captures8).
    val revealed = remember { intArrayOf(-1) }
    LaunchedEffect(reveal.target, scroll.viewportSize) {
        val t = reveal.target ?: return@LaunchedEffect
        val seen = scroll.viewportSize
        if (seen <= 0) return@LaunchedEffect
        if (revealed[0] >= 0 && t == reveal.lastShown && scroll.value != revealed[0]) return@LaunchedEffect
        // V2-310: too wide for the row with its « Son » button, the chip comes first and whole, « Son » as far as it goes.
        val chip = reveal.chip?.takeIf { t.last - t.first > seen && it.first >= t.first && it.last <= t.last }
        if (chip != null) scroll.animateScrollTo(if (chip.first == t.first) chip.first else (chip.last - seen).coerceIn(t.first, chip.first))
        else if (t.first < scroll.value) scroll.animateScrollTo(t.first)
        else if (t.last > scroll.value + seen) scroll.animateScrollTo(t.last - seen)
        reveal.lastShown = t
        revealed[0] = scroll.value
    }
    // Rule 16: the row's buttons grow with the font as the chips do (44 dp × the font scale at most, never less than 44).
    val chipMax = 44.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
    androidx.compose.runtime.CompositionLocalProvider(LocalRowReveal provides reveal) {
    // Lot 6, R19 (seats D b, F b, B b): the fade alone read as a chip cut at the edge. While the row goes on off screen,
    // an arrow says so on that side; touched, it shows the next chips (C18T-04, V1-171). Tour 8, captures8: laid over the row, it covered the last chip's
    // text (« + Pist→ » at 130 %, « + トラ→ »): it now has its own place beside the row, which scrolls between the two.
    // The arrows say « more » on their side: the row has no fade any more (it ate the last chip, « Remix » down to « Re »).
    val turning = androidx.compose.runtime.rememberCoroutineScope()
    // Most of a page at a time: the chip cut at the edge comes back whole.
    val turn: (Int) -> Unit = { way -> turning.launch { scroll.animateScrollBy(way * scroll.viewportSize * 0.8f) } }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
    if (scroll.canScrollBackward) RowMoreSign(forward = false, { turn(-1) }, Modifier.testTag("track_bar_less"), "track_bar_less_icon")
    Row(
        Modifier.weight(1f, fill = false).horizontalScroll(scroll).testTag("track_bar"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        ui.tracks.forEach { t ->
            val selected = t.id == ui.selected
            val color = trackColor(t.color)
            // V2-345: a kept sound with settings turned since: the tab has room for a sign, its menu and TalkBack say it in words.
            val edited = ui.keptNames[t.id]?.takeIf { it.startsWith(EDITED) && t.id != ui.freezing && t.id !in ui.frozen }?.let { tr("%s · modifié", it.removePrefix(EDITED)) }
            Box(Modifier.shownWhen(selected)) {
                // Hands-on audit G7: the shared chip, as tall as its two lines need at any font (it was 44 dp fixed).
                com.pocketstudio.ui.TrackChip(
                    com.pocketstudio.model.DefaultNames.shown(t.name),
                    when {
                        ui.freezing == t.id -> tr("Gel en cours…")
                        t.id in ui.frozen -> "❄ " + tr("Gelée")
                        // A name typed for a kept sound shows whole (« Ma grosse basse » under « Basse »), unless it is the track's.
                        else -> ui.keptNames[t.id]?.let { kept -> if (kept.equals(com.pocketstudio.model.DefaultNames.shown(t.name), ignoreCase = true)) "" else kept }
                            ?: com.pocketstudio.model.DefaultNames.soundBeside(com.pocketstudio.model.DefaultNames.shown(t.name), trackSoundName(t))
                    },
                    color, selected,
                    touch = Modifier.combinedClickable(onClick = { if (selected) menuFor = t else ui.select(t.id) }, onLongClick = { menuFor = t }),
                    modifier = Modifier.testTag("track_${t.id}").then(if (edited == null) Modifier else Modifier.semantics { stateDescription = edited }),
                    subColor = if (t.id in ui.frozen) Neon.Cyan else Neon.TextSecondary,
                    subModifier = if (t.id in ui.frozen) Modifier.testTag("track_frozen_${t.id}") else Modifier,
                    endPadding = 4.dp,
                    trailing = if (selected) {
                        { Icon(Icons.Filled.MoreVert, contentDescription = tr("Options de %s", com.pocketstudio.model.DefaultNames.shown(t.name)), Modifier.size(18.dp), tint = Neon.TextSecondary) }
                    } else null,
                )
                ScaledDropdownMenu(expanded = menuFor?.id == t.id, onDismissRequest = { menuFor = null }) {
                    edited?.let { MenuLine(it, "track_menu_edited") }
                    ui.sheet?.let { open ->
                        DropdownMenuItem(text = { Text(tr("Fiche de la piste (couches, historique)")) }, onClick = { menuFor = null; open(t.id) }, modifier = Modifier.testTag("track_menu_sheet"))
                    }
                    // V2-365: the Mode simple has no sheet: where the layers are is said, in place of the line that opens it.
                    if (ui.simple && ui.sheet == null) MenuLine(tr("Les couches d'une piste sont en Mode Pro, dans « Fiche de la piste »."), "track_menu_layers")
                    ui.changeSound?.let { change ->
                        DropdownMenuItem(text = { Text(tr("Changer le son")) }, onClick = { menuFor = null; change(t.id) }, modifier = Modifier.testTag("track_menu_sound"))
                    }
                    ui.soundSettings?.takeIf { hasOwnSettings(t) }?.let { settings ->
                        DropdownMenuItem(text = { Text(tr("Régler le son (filtre, enveloppe…)")) }, onClick = { menuFor = null; settings(t.id) }, modifier = Modifier.testTag("track_menu_settings"))
                    }
                    DropdownMenuItem(text = { Text(tr("Renommer")) }, onClick = { menuFor = null; renamingId = t.id })
                    DropdownMenuItem(text = { Text(tr("Couleur")) }, onClick = { menuFor = null; colouringId = t.id })
                    DropdownMenuItem(
                        text = { Text(tr("Dupliquer")) }, enabled = ui.tracks.size < InstrumentTrack.MAX,
                        onClick = { menuFor = null; ui.duplicate(t.id) }, modifier = Modifier.testTag("track_duplicate"),
                    )
                    ui.clear?.let { clear ->
                        DropdownMenuItem(
                            text = { Text(tr("Vider dans la partie %s", ui.scene)) }, enabled = ui.hasNotes(t.id),
                            onClick = { menuFor = null; clear(t.id) }, modifier = Modifier.testTag("track_clear"),
                        )
                    }
                    // Phase 37: the track rendered to audio (CPU saved), or back to its notes.
                    if (t.id in ui.frozen) {
                        ui.unfreeze?.let { unfreeze ->
                            DropdownMenuItem(
                                text = { Text(if (t.id in ui.stale) tr("Dégeler (le morceau a changé depuis le gel)") else tr("Dégeler")) },
                                onClick = { menuFor = null; unfreeze(t.id) }, modifier = Modifier.testTag("track_unfreeze"),
                            )
                        }
                    } else {
                        ui.freeze?.let { freeze ->
                            DropdownMenuItem(
                                text = { Text(tr("Geler la piste (rendu audio, moins de calcul)")) }, enabled = ui.freezing == null,
                                onClick = { menuFor = null; freeze(t.id) }, modifier = Modifier.testTag("track_freeze"),
                            )
                        }
                    }
                    // Owner (2026-11-04): the first track too (emptied and hidden, [RhythmViewModel.removeFirstTrack]).
                    DropdownMenuItem(text = { Text(tr("Supprimer (Annuler possible)")) }, onClick = { menuFor = null; ui.remove(t.id) },
                        modifier = Modifier.testTag("track_delete"))
                }
            }
            // The chosen track's sound, one touch away (« Changer le son »).
            // Lot 6, N18 (seat C b, screen 10): a word beside the ♪ (« Son »): the note alone did not say what it does.
            if (selected) ui.changeSound?.let { change ->
                val said = tr("Changer le son de %s", com.pocketstudio.model.DefaultNames.shown(t.name))
                // FIX-T14C: in the Mode simple, stretching the reveal to « Son » scrolled the row and pushed its first
                // chip (Acid 303) out of sight; there the reveal reaches « Son » only while the tutorial runs.
                TextButton(
                    onClick = { change(t.id) },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                    modifier = (if (!ui.simple || com.pocketstudio.app.tuto.TutoHints.active) Modifier.revealEnd() else Modifier).heightIn(min = 48.dp).semantics { contentDescription = said }.testTag("track_sound_${t.id}"),
                ) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                    Text(tr("Son"), color = color, maxLines = 1, modifier = Modifier.padding(start = 4.dp))
                }
            }
        }
        trailing()
        if (ui.tracks.any { it.id == ui.selected }) ui.effects?.let { open ->
            OutlinedButton(onClick = { open(ui.selected) }, modifier = Modifier.heightIn(min = 44.dp, max = chipMax).testTag("track_effects")) { Text(tr("Effets")) }
        }
        if (ui.tracks.size < InstrumentTrack.MAX) {
            OutlinedButton(onClick = { if (ui.addKind != null) choosing = true else ui.add() }, modifier = Modifier.heightIn(min = 44.dp, max = chipMax).testTag("track_add")) {
                Icon(Icons.Filled.Add, contentDescription = null, Modifier.size(18.dp))
                // T14-N30: one line, never cut (« + Pista » at 130 %).
                Text(tr(" Piste"), maxLines = 1, modifier = Modifier.testTag("track_add_text"))
            }
        }
    }
    if (scroll.canScrollForward) RowMoreSign(forward = true, { turn(1) }, Modifier.testTag("track_bar_more"), "track_bar_more_icon")
    }
    }
    if (choosing) {
        TrackAddDialog(onDismiss = { choosing = false }, voice = ui.addVoice?.let { v -> { choosing = false; v() } }, simple = ui.simple, acid = ui.addAcid?.let { a -> { choosing = false; a() } }) { kind, write ->
            choosing = false
            if (kind == null) ui.add() else ui.addKind?.invoke(kind, write)
        }
    }
    renaming?.let { t ->
        val was = "${t.id} ${t.name}"
        val name = if (draftOf == was) draft else com.pocketstudio.model.DefaultNames.shown(t.name)
        val leave = { draftOf = null; renamingId = null }
        ScaledAlertDialog(
            onDismissRequest = { renamingId = null },
            title = { Text(tr("Renommer la piste")) },
            text = {
                // n° 26 (seat E b): the name selected, so what is typed replaces it; its limit said before it cuts.
                com.pocketstudio.app.ui.NameField(name, { draft = it; draftOf = was }, InstrumentTrack.MAX_NAME, tr("Nom"), modifier = Modifier.testTag("track_name_field"), autoFocus = true)
            },
            confirmButton = { TextButton(onClick = { ui.rename(t.id, name); leave() }, enabled = name.isNotBlank()) { Text(tr("OK")) } },
            dismissButton = { TextButton(onClick = leave) { Text(tr("Annuler")) } },
        )
    }
    colouring?.let { t ->
        ScaledAlertDialog(
            onDismissRequest = { colouringId = null },
            title = { Text(tr("Couleur de « %s »", com.pocketstudio.model.DefaultNames.shown(t.name))) },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrackColors.forEachIndexed { i, c ->
                        Box(
                            Modifier.size(30.dp).clip(CircleShape).background(c)
                                .border(BorderStroke(if (i == t.color) 3.dp else 0.dp, Neon.TextPrimary), CircleShape)
                                // C18T-N5 (as C18-morceau-35): the colour and the choice, for TalkBack.
                                .clickable(role = Role.RadioButton) { ui.setColor(t.id, i); colouringId = null }
                                .semantics { contentDescription = colorName(i); selected = i == t.color }
                                .testTag("track_color_$i"),
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { colouringId = null }) { Text(tr("Fermer")) } },
        )
    }
}

/** The name of [TrackColors]' [i]th colour: the words of the « Pistes » screen (AudioTracksScreen.colorName, private there). */
private fun colorName(i: Int): String = when (i) {
    0 -> tr("Bleu ciel")
    1 -> tr("Orange")
    2 -> tr("Vert")
    3 -> tr("Violet")
    4 -> tr("Jaune")
    5 -> tr("Turquoise")
    6 -> tr("Rose")
    else -> tr("Lavande")
}

/**
 * Lot 6, R19: the sign that the row goes on past this edge (an arrow, mirrored in a right-to-left language).
 * C18T-04 (V1-171): touched, it moves the row on. It is 24 dp wide (the least a target may be: LayoutScan), as high as
 * the chips, and never over them.
 * Arrows, not chevrons: the bench describes ← and → (its IconShapes had no left chevron: self-test red).
 */
@Composable
private fun RowMoreSign(forward: Boolean, onClick: () -> Unit, modifier: Modifier, iconTag: String) {
    // Beside the row, it takes width from it, and the chip at the edge goes out of sight (the 303 in the Mode simple,
    // « Remix » in Pro, at 360 dp). So it holds only 16 dp, its icon's width, in the row, and reaches over the 8 dp
    // margin the row always has around it (every screen with a TrackBar).
    // Tour 8, captures8: the arrow starts at the row's edge, never back over it (it bit into the « + Spoor » chip's
    // text at 130 %).
    val slot = 24.dp
    val held = 16.dp
    Box(
        modifier.layout { measurable, constraints ->
            val drawn = measurable.measure(constraints.copy(minWidth = 0, maxWidth = slot.roundToPx()))
            layout(held.roundToPx(), drawn.height) { drawn.placeRelative(if (forward) 0 else held.roundToPx() - drawn.width, 0) }
        }.width(slot).height(44.dp)
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .semantics { contentDescription = tr("Voir les autres pistes") },
        contentAlignment = if (forward) Alignment.CenterStart else Alignment.CenterEnd,
    ) {
        Icon(
            if (forward) Icons.AutoMirrored.Filled.ArrowForward else Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null, tint = Neon.TextPrimary, modifier = Modifier.size(16.dp).testTag(iconTag),
        )
    }
}

/** APK 228: where the lit chip of a [TrackBar] sits in its row, to scroll it into view. */
internal class RowReveal {
    private var shown by mutableStateOf<IntRange?>(null)
    var target: IntRange?
        get() = shown
        set(v) { shown = v; RowRevealProbe.writes++ }
    /** Where the lit chip was last placed (not observed): what its « Son » button's reveal stretches. */
    var chip: IntRange? = null
    /** The target the row was last brought to (not observed). */
    var lastShown: IntRange? = null
}

/** Test probe: how many times a row's reveal target was written (a placement loop writes it without end). */
internal object RowRevealProbe { var writes = 0 }

internal val LocalRowReveal = androidx.compose.runtime.staticCompositionLocalOf<RowReveal?> { null }

/**
 * APK 228: the chip of the track opened (or of the editor shown) is scrolled into the row's view when
 * it is lit from elsewhere (a track sheet, « + Piste », Remix): past the screen's edge it was lit unseen.
 * On a direct child of the [TrackBar]'s row; only that row scrolls (never the page around it).
 */
internal fun Modifier.shownWhen(selected: Boolean): Modifier = if (!selected) this else composed {
    val reveal = LocalRowReveal.current
    if (reveal == null) this else onPlaced { c ->
        val x = c.positionInParent().x.toInt()
        val chip = x..(x + c.size.width)
        reveal.chip = chip
        // Already holding the chip and stretched from one of its edges over its « Son » button ([revealEnd], on
        // either side: right of it, or left of it in a right-to-left row): no write, no needless recomposition.
        val t = reveal.target
        val holds = t != null && t.first <= chip.first && t.last >= chip.last && (t.first == chip.first || t.last == chip.last)
        if (!holds) reveal.target = chip
    }
}

/**
 * T14-TUTO-3, N29: the lit chip's « ♪ Son » button follows it; the reveal reaches its end too, so the tutorial's
 * « Son » is never left cut at the row's edge (« Sou→ » on a tablet). Placed after the chip, it stretches its target.
 */
internal fun Modifier.revealEnd(): Modifier = composed {
    val reveal = LocalRowReveal.current
    if (reveal == null) this else onPlaced { c ->
        val x = c.positionInParent().x.toInt()
        // FIX-T14C: the union of the chip and its « Son » button. In a right-to-left row the button sits left of the
        // chip: its own range alone lost the chip, which wrote it back, and so on at each placement (a frozen screen).
        val chip = reveal.chip ?: reveal.target ?: (x..x)
        val whole = minOf(chip.first, x)..maxOf(chip.last, x + c.size.width)
        if (reveal.target != whole) reveal.target = whole
    }
}

/** C18-rythme-339: a filter or an envelope to set: the synth, Plaits and a sound file have theirs; an instrument and the 808 none. */
private fun hasOwnSettings(t: InstrumentTrack): Boolean = t.instrument == null &&
    (t.engine <= InstrumentTrack.ENGINE_SAMPLED || (t.engine == InstrumentTrack.ENGINE_MULTI && t.multi.pack == null))

/** A line of a track's menu that is read, not touched. */
@Composable
private fun MenuLine(text: String, tag: String) = Text(
    text, color = Neon.TextSecondary, style = MaterialTheme.typography.bodySmall,
    modifier = Modifier.widthIn(max = 240.dp).padding(horizontal = 12.dp, vertical = 8.dp).testTag(tag),
)
