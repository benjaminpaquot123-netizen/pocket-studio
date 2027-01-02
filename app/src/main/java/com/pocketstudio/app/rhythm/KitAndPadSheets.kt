@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.rhythm

import com.pocketstudio.ui.ScaledBottomSheet

import com.pocketstudio.app.learn.spot
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.percent
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ProSlider
import com.pocketstudio.ui.pillColors
import kotlin.math.roundToInt

/** A kit « Kit ▾ » offers: [id] "builtin:3", "gm:<program>" or "pack:<id>"; [group] one of [BUILT_IN], [GM], [PACK]. */
data class KitChoice(val id: String, val name: String, val group: Int) {
    companion object {
        const val BUILT_IN = 0
        const val GM = 1
        const val PACK = 2
        /** Not a kit: why the bank's kits are not listed ([name]), said in the sheet. */
        const val NOTE = 3
        /** Sent once by the sheet as it opens, in place of a kit: the bank on the phone is to be read for its kits. */
        const val LOOK = "look:bank"
    }
}

/**
 * The kit on the pads now, as « Kit ▾ » says it: the kit built in (Studio or Classique) when no
 * pad has a sound of its own, the kit's name when all the pads' sounds come from one kit
 * (« Standard · Caisse »), else « Perso ».
 */
fun kitName(p: Project): String {
    // Cuts of a separated song (« Voix 2 ») sit on free pads: they never rename the kit (R2).
    val samples = p.drums.lanes.mapNotNull { it.sample?.name }.filterNot(com.pocketstudio.model.RemixVoice::isCut)
    if (samples.isEmpty()) return when {
        // Tutorial lot 3: the drum & bass kit built in (its short kick on the kick's pad).
        com.pocketstudio.model.StudioDrums.isDnbKick(p.padVoices[0]) -> tr("Drum & bass")
        // Lot 2: the kit with the 808 on its pad (« Trap (808) », « Drill (808) », the assistant's trap).
        // C18T-65, C18-rythme-100: only over the studio kit; « Classique » chosen after « Trap (808) » is not it.
        p.kitVersion >= Project.KIT_V2 && p.padVoices.values.any { it.kind == com.pocketstudio.model.PadVoice.BASS_808 } -> tr("Studio + 808")
        p.kitVersion >= Project.KIT_V2 -> tr("Studio")
        else -> tr("Classique")
    }
    // Tour 9, F061 (t9-35): the tutorial's kit keeps a studio voice's name on its pad (« Rumble », « 808 »): the kit
    // is still the pack's, not « Perso ».
    val named = samples.filterNot { it in com.pocketstudio.model.PadVoice.NAMES }.ifEmpty { samples }
    val kits = named.map { it.substringBefore(" · ", "") }.toSet()
    // C18T-65, C18-rythme-425: a kit cut from a song names its pads after their kind (« Kick · Ma chanson »): that kind is
    // not the kit's name, nor are two kinds the packs of a style.
    if (SONG_KINDS.containsAll(kits) && named.none { it.substringAfter(" · ") in DefaultNames.KIT_PADS }) return tr("Perso")
    val own = p.style?.let(com.pocketstudio.model.StarterWizard::style)
    // Tour 14, N12: a style whose own kit mixes packs (boom bap: its kick and snare, another pack's hats) is still the
    // style's kit, not « Perso », as long as every pad comes from a pack and no more packs than the style uses.
    val ownPacks = own?.kit?.values?.toSet()?.size ?: 0
    if (own != null && kits.size in 2..ownPacks && kits.none { it.isBlank() }) return tr(own.name)
    val kit = kits.singleOrNull()?.takeIf { it.isNotBlank() } ?: return tr("Perso")
    // Tour 14, N14: a style borrowing another style's pack (afrobeats' kick is boom bap's) names the kit after its own
    // style, not the lender's.
    if (own != null && kit != own.name && com.pocketstudio.model.StarterWizard.STYLES.any { it.name == kit }) return tr(own.name)
    // C18T-N9: as the pads keep it (DefaultNames.kitPad); only an older song's name, cut net, is ended here.
    val shown = DefaultNames.shownSample(named.first()).substringBefore(" · ").ifBlank { kit }
    return if (shown == kit) wholeWords(kit) else shown
}

/** The kinds of hits a kit made from a song is cut into: the head of its pads' names. */
private val SONG_KINDS = setOf("Kick", "Caisse", "Charley")

/** A kit's name on its pads kept this many letters, cut net, in the projects saved before DefaultNames.kitPad ended it with « … ». */
private const val KIT_NAME_KEPT = 18

/** S-n9-2: the names of the kits on this phone (AppRoot keeps it): such a name of [KIT_NAME_KEPT] letters is whole, not cut net. */
internal var kitsOnPhone: Set<String> by mutableStateOf(emptySet())

/** C18T-65, C18-rythme-253: a kit's name cut at [KIT_NAME_KEPT] letters ends after a whole word, with « … » (one that ends so already is left as it is). C18T-N9: a name of the app's own of that length is whole (« Sélection Boom bap »). */
private fun wholeWords(kit: String): String {
    if (kit.endsWith('…') || kit.length != KIT_NAME_KEPT || com.pocketstudio.model.StarterWizard.STYLES.any { it.name == kit }) return kit
    // S-n9-2: nor is that of a kit on this phone.
    if (kit in kitsOnPhone) return kit
    if (kit in com.pocketstudio.model.i18n.I18n.table(com.pocketstudio.model.i18n.Lang.EN)) return kit
    return kit.substringBeforeLast(' ', kit).trimEnd() + "…"
}

/**
 * C18T-65, C18-rythme-254: the « Kit ▾ » choice an 808 on the pads came from (« Trap (808) », « Drill (808) »), whatever key
 * it is tuned to; the chip calls both « Studio + 808 ». Null: the kit is known by its name ([kitName]).
 */
fun chosenKitId(p: Project): String? {
    val studio = com.pocketstudio.model.StudioDrums
    if (p.kitVersion < Project.KIT_V2 || p.drums.lanes.any { l -> l.sample?.let { !com.pocketstudio.model.RemixVoice.isCut(it.name) } == true }) return null
    fun untuned(voices: Map<Int, com.pocketstudio.model.PadVoice>) = voices.mapValues { (_, v) -> v.kind to v.params - com.pocketstudio.model.PadVoice.TUNE }
    val voices = untuned(p.padVoices)
    return studio.KITS_808.firstOrNull { id -> studio.with808Kit(p, id)?.let { untuned(it.padVoices) } == voices }?.let { "kit808:$it" }
}

/** « Kit : Studio ▾ » at the head of the drums: a touch lists the kits. */
@Composable
internal fun KitChip(name: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AssistChip(
        onClick = onClick,
        label = { Text(tr("Kit : %s", name), maxLines = 2, overflow = TextOverflow.Ellipsis) },
        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp)) },
        colors = AssistChipDefaults.assistChipColors(labelColor = Neon.TextPrimary, trailingIconContentColor = Neon.Cyan),
        border = BorderStroke(1.dp, Neon.Cyan.copy(alpha = 0.6f)),
        modifier = modifier.heightIn(min = 48.dp).spot("kit_chip", tr("Changer le kit")).testTag("kit_chip"),
    )
}

/** The kits in a sheet: a touch puts one on the 16 pads (one undo step) and closes it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KitSheet(current: String, kits: List<KitChoice>, choose: (String) -> Unit, close: () -> Unit, chosenId: String? = null) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ScaledBottomSheet(onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("kit_sheet")) {
        LaunchedEffect(Unit) { if (kits.none { it.group == KitChoice.GM || it.group == KitChoice.NOTE }) choose(KitChoice.LOOK) }
        KitSheetContent(current, kits, { close(); choose(it) }, close, chosenId)
    }
}

/**
 * Tour 9, F120: the sheet's « Fermer », framed and 12 dp away from the text beside it (a bare text button read as
 * the end of the hint), at least 48 dp tall.
 */
/** Under this width (dp, at the interface size: 360 dp at 200 %) the sheets' top stacks. */
private const val NARROW_SHEET_DP = 260

@Composable
private fun narrowSheet(): Boolean = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < NARROW_SHEET_DP

@Composable
private fun SheetClose(close: () -> Unit, tag: String) {
    Spacer(Modifier.width(12.dp))
    OutlinedButton(
        onClick = close,
        border = BorderStroke(1.dp, Neon.TextSecondary.copy(alpha = 0.7f)),
        modifier = Modifier.heightIn(min = 48.dp).testTag(tag),
    ) { Text(tr("Fermer"), color = Neon.TextPrimary) }
}

/** The kits to choose from; the one on the pads is marked: [chosenId] ([chosenKitId]), else the one named [current]. */
@Composable
fun KitSheetContent(current: String, kits: List<KitChoice>, choose: (String) -> Unit, close: () -> Unit, chosenId: String? = null) {
    // A pack's name longer than the pads keep ends with « … » on the chip ([kitName]): its tile is marked all the same.
    val marked = chosenId ?: (
        kits.firstOrNull { it.name == current }
            // Its name as the pads keep it, or as a project saved before keeps it; two packs that read the same: neither is marked.
            ?: kits.singleOrNull { DefaultNames.kitPad(it.name, 0).substringBefore(" · ") == current || wholeWords(it.name.take(KIT_NAME_KEPT)) == current ||
                // In another language the chip shows the pads' name translated.
                DefaultNames.shownSample(DefaultNames.kitPad(it.name, 0)).substringBefore(" · ") == current }
            // REP-GEL: a kit put when its name had less room keeps it cut on its pads; two that begin alike: neither.
            ?: kits.singleOrNull { current.endsWith("…") && it.name.startsWith(current.removeSuffix("…")) }
        )?.id
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val narrow = narrowSheet()
        if (narrow) {
            // Tour 9, L8 (360 dp at 200 %): the framed « Fermer » left the title a sliver; it goes on its own line.
            Text(tr("Kit de batterie"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { SheetClose(close, "kit_sheet_close") }
            Text(tr("Touche un kit : il remplace les sons des 16 pads. Annuler le remet."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Kit de batterie"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(tr("Touche un kit : il remplace les sons des 16 pads. Annuler le remet."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
                SheetClose(close, "kit_sheet_close")
            }
        }
        listOf(
            KitChoice.BUILT_IN to tr("Dans l'appli"),
            KitChoice.PACK to tr("Packs téléchargés"),
            KitChoice.GM to tr("Kits General MIDI"),
        ).forEach { (group, title) ->
            val list = kits.filter { it.group == group }
            if (list.isEmpty()) return@forEach
            Text(title, style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), maxItemsInEachRow = if (narrow) 1 else 2) {
                list.forEach { kit ->
                    val chosen = kit.id == marked
                    OutlinedButton(
                        onClick = { choose(kit.id) },
                        border = BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) Neon.Cyan else Neon.Outline),
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp).semantics { selected = chosen }.testTag("kit_choice_${kit.id}"),
                    ) {
                        Text(kit.name, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal)
                    }
                }
                if (!narrow && list.size % 2 == 1) Spacer(Modifier.weight(1f))
            }
        }
        // C18-rythme-287: the bank on the phone that does not open says why, instead of the advice to download it.
        val note = kits.firstOrNull { it.group == KitChoice.NOTE }
        if (note != null) {
            Text(note.name, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("kit_sheet_note"))
        } else if (kits.none { it.group != KitChoice.BUILT_IN }) {
            Text(
                // C18T-65, C18-rythme-288: the Mode simple has no Sons tab.
                if (com.pocketstudio.app.settings.SettingsStore.state.collectAsState().value.simpleMode) {
                    tr("Plus de kits : télécharge des packs dans la bibliothèque de sons.")
                } else {
                    tr("Plus de kits : télécharge des packs dans la bibliothèque de sons, ou la banque d'instruments dans Sons › une piste › Instruments.")
                },
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
            )
        }
    }
}

/** What a pad's sheet shows: its sound, its own volume and pan, whether it is cut. */
data class PadSheetUi(
    val lane: Int,
    val name: String,
    val volume: Float,
    val pan: Float,
    val muted: Boolean,
    val hasSample: Boolean,
    /** Sounds of the pad's kind to put on it in one touch (the kit's voices, the packs'). */
    val sounds: List<String> = emptyList(),
    /** The pad is heard alone in a loop now (« Écouter seul »). */
    val alone: Boolean = false,
    /** Mode Pro: the pad's « Couches » show (other sounds for harder hits). */
    val pro: Boolean = false,
    /** The pad's velocity layers: name and the velocity (1..127) each starts from. */
    val layers: List<Pair<String, Int>> = emptyList(),
    /** The pad is fitted to the tempo (« calé au tempo »): it plays its fitted copy only, its layers wait. */
    val fitted: Boolean = false,
    /** The kit's own sound of this pad, as the grid names it (« Kick »). */
    val origin: String = "",
    /** The sound on the pad as the list may write it (its full name), beside [name] (C18T-36, V1-243). */
    val sampleName: String = "",
    /** That name as the song keeps it: in French, with the mark of the app's own sounds ([DefaultNames.ofLibrary]). */
    val savedName: String = sampleName,
) {
    /** The sound of [sounds] on the pad now, -1 for none of them. */
    val current: Int
        get() = if (!hasSample) -1 else sounds.indexOfFirst { it == sampleName }.takeIf { it >= 0 }
            ?: sounds.indexOfFirst { it == name || it.substringBefore(" · ") == name }.takeIf { it >= 0 }
            // C18T-N9, V1-150: a sound of the app's put from the library says its name in the interface's language.
            // S-n9-4: only such a sound: a file of the user's named like the translation is not it.
            ?: sounds.indexOfFirst { o -> o.substringBefore(" · ").let { savedName == it || savedName == DefaultNames.ofLibrary(it) } }
}

fun padSheetUi(p: Project, lane: Int, sounds: List<String>, alone: Boolean = false, pro: Boolean = false): PadSheetUi {
    val strip = p.mixer.channels.getOrNull(Mixer.padChannel(lane))
    val sample = p.drums.lanes[lane].sample
    return PadSheetUi(
        lane, padName(p, lane), strip?.volume ?: 0.8f, p.drums.lanes[lane].pan, strip?.mute == true, sample != null, sounds, alone,
        pro = pro, layers = sample?.layers.orEmpty().map { DefaultNames.shownSample(it.name) to it.from },
        fitted = (sample?.fitBeats ?: 0) > 0,
        origin = padOriginName(p, lane), sampleName = sample?.let { DefaultNames.shownSample(it.name) }.orEmpty(),
        savedName = sample?.name.orEmpty(),
    )
}

/** Callbacks of a pad's sheet. */
class PadSheetActions(
    val pickSound: (Int) -> Unit = {},
    val origin: () -> Unit = {},
    val more: () -> Unit = {},
    val setVolume: (Float) -> Unit = {},
    val setPan: (Float) -> Unit = {},
    val toggleMute: () -> Unit = {},
    /** The pan's gesture ended (one journal line). */
    val panDone: () -> Unit = {},
    /** « ▶ Écouter seul »: this pad alone in a loop (again: it stops); null: not offered. */
    val listenAlone: (() -> Unit)? = null,
    /** The sheet keeps « Écouter seul » going while it shows (the returned call lets go). */
    val holdAlone: () -> (() -> Unit) = { {} },
    /** « Couches »: sound [i] of the sheet's list becomes a layer for the hard hits. */
    val addLayer: (Int) -> Unit = {},
    val removeLayer: (Int) -> Unit = {},
    /** Layer [index] starts from velocity [from] (1..127). */
    val setLayerFrom: (index: Int, from: Int) -> Unit = { _, _ -> },
    /** « Son d'origine » touched: the message of a file that could not be read goes away (C18T-65). */
    val clearError: () -> Unit = {},
    /** V1-090: the pad's sound on an empty live pad; what it says (under way, done, refused) goes to the function given. Null: no button. */
    val toLive: (((String) -> Unit) -> Unit)? = null,
)

/** V1-090: sends drum pad N's sound to an empty live pad and tells what happens; null: nowhere to send it. */
internal val LocalPadToLive = androidx.compose.runtime.staticCompositionLocalOf<((Int, (String) -> Unit) -> Unit)?> { null }

/** V1-090: « Dans le Live », and what came of it just under. */
@Composable
private fun PadToLive(lane: Int, send: ((String) -> Unit) -> Unit) {
    var said by androidx.compose.runtime.saveable.rememberSaveable(lane) { androidx.compose.runtime.mutableStateOf<String?>(null) }
    OutlinedButton(onClick = { send { said = it } }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pad_to_live")) {
        Text(tr("Dans le Live"))
    }
    said?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("pad_to_live_said")) }
}

/** A pad held: its sheet (another sound in one touch, its volume and pan, cut it). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PadSheet(ui: PadSheetUi, actions: PadSheetActions, close: () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    HoldAlone(true, actions.holdAlone)
    val toLive = LocalPadToLive.current
    ScaledBottomSheet(onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("pad_sheet")) {
        PadSheetContent(
            ui,
            PadSheetActions(
                // Heard alone: the sheet stays, so each sound is compared in the loop.
                pickSound = { if (!ui.alone) close(); actions.pickSound(it) }, origin = { if (!ui.alone) close(); actions.origin() }, more = { close(); actions.more() },
                setVolume = actions.setVolume, setPan = actions.setPan, toggleMute = actions.toggleMute, panDone = actions.panDone,
                listenAlone = actions.listenAlone,
                addLayer = actions.addLayer, removeLayer = actions.removeLayer, setLayerFrom = actions.setLayerFrom, clearError = actions.clearError,
                toLive = toLive?.let { send -> { said -> send(ui.lane, said) } },
            ),
            close,
        )
    }
}

@Composable
fun PadSheetContent(ui: PadSheetUi, actions: PadSheetActions, close: () -> Unit) {
    val color = DrumKitInfo.colors[ui.lane]
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val narrow = narrowSheet()
        if (narrow) {
            // Tour 9, L8: same as the kit sheet, « Fermer » under the title on a narrow room.
            Text(tr("Pad %1\$d · %2\$s", ui.lane + 1, ui.name), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color,
                modifier = Modifier.testTag("pad_sheet_title"))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { SheetClose(close, "pad_sheet_close") }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Pad %1\$d · %2\$s", ui.lane + 1, ui.name), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).testTag("pad_sheet_title"))
                SheetClose(close, "pad_sheet_close")
            }
        }
        actions.listenAlone?.let { AloneButton(ui.alone, tr("Écouter seul"), ui.name, "pad_alone", toggle = it) }
        if (ui.alone) Text(tr("Joue en boucle, tout seul : change le son pour comparer."), style = MaterialTheme.typography.bodySmall, color = Neon.Acid)
        Text(tr("Son"), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), maxItemsInEachRow = if (narrow) 1 else 2) {
            // C18T-36 (V1-243, V1-244): the sound on the pad is always there and ticked, the kit's own under the name the grid
            // gives it. A sound that is neither the kit's nor one of the list comes first.
            val current = ui.current
            if (ui.hasSample && current < 0) SoundTile(ui.name, "pad_sound_current", Modifier.weight(1f), current = true) {}
            SoundTile(ui.origin.ifEmpty { tr("Son d'origine") }, "pad_sound_origin", Modifier.weight(1f), current = !ui.hasSample,
                note = tr("Son d'origine").takeIf { ui.origin.isNotEmpty() }) { actions.clearError(); if (ui.hasSample) actions.origin() }
            ui.sounds.forEachIndexed { i, name -> SoundTile(name, "pad_sound_$i", Modifier.weight(1f), current = i == current) { actions.pickSound(i) } }
            OutlinedButton(onClick = actions.more, modifier = Modifier.weight(1f).heightIn(min = 56.dp).testTag("pad_sound_more")) {
                Icon(Icons.Filled.LibraryMusic, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                // Remix testers (Mehdi): « Tous les » cut at one line next to the icon; whole, on two if it must.
                Text(tr("Tous les sons…"), maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
        // Audit ultra round 2, zone 1, n° 6: the number is where the slider is (« 100 % » stood over a slider at 80 %).
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Volume du pad"), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(padVolumeWords(ui.volume), style = MonoStyle, color = Neon.Cyan)
        }
        // Audit ultra tour 0 (seat b): the slider is named as its line says (TalkBack read « curseur » alone).
        val volumeName = tr("Volume du pad")
        ProSlider(value = ui.volume, onValueChange = actions.setVolume, modifier = Modifier.semantics { contentDescription = volumeName }.testTag("pad_volume"))
        // Safe at the edge: a back swipe from the side closes the sheet, it never pans the pad.
        PanRow(tr("Place du pad"), ui.pan, onChange = actions.setPan, onEnd = actions.panDone, tag = "pad_pan")
        FilterChip(
            selected = ui.muted, onClick = actions.toggleMute, colors = pillColors(),
            label = { Text(if (ui.muted) tr("Pad coupé : touche pour l'entendre") else tr("Couper ce pad")) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("pad_mute"),
        )
        actions.toLive?.let { PadToLive(ui.lane, it) }
        if (ui.pro && ui.hasSample) PadLayers(ui, actions)
    }
}

/** « Couches » (Pro): other sounds for the pad's harder hits, each from a strength of its own. */
@Composable
private fun PadLayers(ui: PadSheetUi, actions: PadSheetActions) {
    var choosing by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    val narrow = narrowSheet()
    com.pocketstudio.ui.WithHelp(
        com.pocketstudio.app.help.ScreenHelp.LAYERS, about = listOf("pad_layers", "pad_layer_add", "pad_layer_slider_*", "pad_layer_remove_*"),
    ) {
        Text(tr("Couches"), style = MaterialTheme.typography.titleSmall, modifier = Modifier.testTag("pad_layers"))
    }
    Text(
        tr("Frappe forte : un autre son. Le son du pad garde les coups doux."),
        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
    )
    if (ui.fitted) {
        // LOT-AUDIT-3-1: a pad fitted to the tempo plays its fitted copy only; a layer added there was never heard.
        Text(
            tr("Pad calé au tempo : ses couches ne jouent pas. Remets-le à sa vitesse pour les entendre."),
            style = MaterialTheme.typography.bodySmall, color = Neon.Acid, modifier = Modifier.testTag("pad_layers_fitted"),
        )
    }
    ui.layers.forEachIndexed { i, (name, from) ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
            Text(tr("dès %s", percent((from * 100f / 127f).roundToInt())), style = MonoStyle, color = Neon.Cyan, modifier = Modifier.testTag("pad_layer_from_$i"))
            TextButton(onClick = { actions.removeLayer(i) }, modifier = Modifier.heightIn(min = 48.dp).testTag("pad_layer_remove_$i")) { Text(tr("Retirer")) }
        }
        ProSlider(
            value = from.toFloat(), valueRange = com.pocketstudio.model.PadLayer.FROM_RANGE.first.toFloat()..com.pocketstudio.model.PadLayer.FROM_RANGE.last.toFloat(),
            onValueChange = { actions.setLayerFrom(i, it.roundToInt()) }, label = name, valueText = tr("dès %s", percent((from * 100f / 127f).roundToInt())), modifier = Modifier.testTag("pad_layer_slider_$i"),
        )
    }
    if (!ui.fitted && ui.layers.size < com.pocketstudio.model.PadLayer.MAX && ui.sounds.isNotEmpty()) {
        OutlinedButton(onClick = { choosing = !choosing }, modifier = Modifier.heightIn(min = 48.dp).testTag("pad_layer_add")) {
            Text(if (choosing) tr("Fermer") else tr("Ajouter une couche"))
        }
        if (choosing) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), maxItemsInEachRow = if (narrow) 1 else 2) {
            ui.sounds.forEachIndexed { i, name -> SoundTile(name, "pad_layer_sound_$i", Modifier.weight(1f)) { choosing = false; actions.addLayer(i) } }
        }
    }
}

@Composable
private fun SoundTile(name: String, tag: String, modifier: Modifier, current: Boolean = false, note: String? = null, onClick: () -> Unit) {
    val words: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(name, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            if (note != null) Text(note, style = MaterialTheme.typography.labelSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
    if (current) {
        // Audit ultra round 2, zone 1, n° 6: the sound on the pad now, marked (filled, ✓, said « sur le pad »).
        val said = tr("%s, sur le pad", name)
        androidx.compose.material3.Button(
            onClick = onClick,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Neon.Cyan, contentColor = androidx.compose.ui.graphics.Color.Black),
            modifier = modifier.heightIn(min = 56.dp).semantics(mergeDescendants = true) { contentDescription = said; selected = true }.testTag(tag),
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            words()
        }
        return
    }
    OutlinedButton(onClick = onClick, modifier = modifier.heightIn(min = 56.dp).testTag(tag)) {
        words()
    }
}

/** A pad's volume as its slider shows it (0 to 100 % of its track; the kit's own level is 80 %). */
internal fun padVolumeWords(volume: Float): String = percent((volume.coerceIn(0f, 1f) * 100).roundToInt())
