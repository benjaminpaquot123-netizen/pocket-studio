@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.session

import com.pocketstudio.ui.shrinkToFit
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.pocketstudio.ui.fadingHorizontalScroll
import com.pocketstudio.ui.HelpDot
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material3.Button
import com.pocketstudio.app.help.Glossary
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import com.pocketstudio.ui.aspectRatioAtMost
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import com.pocketstudio.ui.WholeWordsText
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.pocketstudio.ui.ProSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import com.pocketstudio.ui.hit
import com.pocketstudio.ui.pressScale
import com.pocketstudio.ui.padLight
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel

class LivePadsUi(
    val pads: LivePads,
    /** Per pad: 0 off, 1 waiting for its beat, 2 playing. */
    val states: List<Int>,
    /** The pad being set up, or null when the grid is for playing. */
    val editing: Int?,
    /** Drum pads that have a sound of their own (index to name), to reuse on a live pad. */
    val drumSounds: List<Pair<Int, String>> = emptyList(),
    val busy: String? = null,
    /** Seconds recorded so far while the microphone records onto a live pad (null: not recording). */
    val recording: Float? = null,
    /** The project's bar, in beats (3/4: 3): the lengths are said in its bars, as in Pad Live. */
    val beatsPerBar: Int = 4,
    /** V1-029, V1-120: the pad a piece was just put on, to show among the others; emptied once taken in charge. */
    val shown: androidx.compose.runtime.MutableState<Int?>? = null,
)

class LivePadsActions(
    val tap: (Int) -> Unit = {},
    val stopAll: () -> Unit = {},
    val setSize: (Int) -> Unit = {},
    /** Pad to set up, or null to go back to playing. */
    val edit: (Int?) -> Unit = {},
    val import: (Int) -> Unit = {},
    /** The sound library, to put one of its sounds on this pad. */
    val library: (Int) -> Unit = {},
    /** Audio › Générer: a loop made from a sentence. */
    val generate: () -> Unit = {},
    val fromDrumPad: (Int, Int) -> Unit = { _, _ -> },
    val setBeats: (Int, Int) -> Unit = { _, _ -> },
    val setOneShot: (Int, Boolean) -> Unit = { _, _ -> },
    val setGain: (Int, Float) -> Unit = { _, _ -> },
    val clear: (Int) -> Unit = {},
    /** Step 7e: « Garder » a pad's sound in « Ma bibliothèque ». */
    val keep: (Int) -> Unit = {},
    /** The effects box of the live pads' strip (shared with the remix), null: no button. */
    val effects: (() -> Unit)? = null,
    /** The pads on the whole screen, to play them live (null: no button). */
    val fullScreen: (() -> Unit)? = null,
    /** The pads shown: an empty set gets the ready-to-play sounds ([com.pocketstudio.model.LiveStarter]) once. */
    val opened: () -> Unit = {},
    /** The one sound browser for a pad, opened on « Ma bibliothèque » (true) or on the app's sounds (false). */
    val browse: (pad: Int, mine: Boolean) -> Unit = { pad, _ -> library(pad) },
    /** « Enregistrer »: the microphone onto this pad until [stopRecord] (null: not offered). */
    val record: ((Int) -> Unit)? = null,
    val stopRecord: () -> Unit = {},
    /** V1-140: silences a hit that left with the finger, when the same touch opens the pad's settings (null: only one still waiting is taken back). */
    val cut: ((Int) -> Unit)? = null,
)

/** V2-335: why the pads cannot be fewer: the next smaller size would hide a sound (null: nothing to explain). */
internal fun whyNotFewer(pads: LivePads): String? =
    if (pads.size > LivePads.SIZES.first() && pads.stepped(-1) == pads.size) tr("La dernière rangée n'est pas vide : vide ses pads pour en montrer moins.") else null

/** V2-335: the card shows every size at once: the smallest one left, and the pad that keeps the others greyed. */
private fun whyGreyed(pads: LivePads): String? = whyNotFewer(pads) ?: LivePads.SIZES.filter { it < pads.size }.takeIf { s -> s.any { it < pads.used } }?.let { s ->
    val least = s.firstOrNull { it >= pads.used } ?: pads.size
    trCount(least, "Pas moins d'un pad : le pad %2\$s a un son.", "Pas moins de %1\$d pads : le pad %2\$s a un son.", least, com.pocketstudio.app.padlive.padName(pads.used - 1))
}

/** A pad's length in the project's bars, in Pad Live's words (« 1 mes. », « 3 temps » when it is not whole bars). */
private fun beatsLabel(beats: Int, beatsPerBar: Int): String {
    val bar = beatsPerBar.coerceAtLeast(1)
    return if (beats % bar != 0) com.pocketstudio.model.i18n.trCount(beats, "1 temps", "%d temps") else com.pocketstudio.app.ui.barsShort(beats / bar)
}

/** The lengths offered, as in Pad Live's settings: 1 and 2 beats, 1 to 8 bars, and the length the loop has (a take of 3 bars). */
private fun loopLengths(beats: Int, beatsPerBar: Int): List<Int> =
    (listOf(1, 2) + listOf(1, 2, 4, 8).map { it * beatsPerBar.coerceAtLeast(1) }.filter { it <= LivePads.MAX_BEATS } + beats).distinct().sorted()

/** Live pads: a tap switches a sound on (in time), the next tap switches it off. */
@Composable
fun LivePadsCard(ui: LivePadsUi, actions: LivePadsActions) {
    androidx.compose.runtime.LaunchedEffect(Unit) { actions.opened() }
    // V1-029, V1-120: the pad of the piece just put. Its settings brought the Live here (they open the pads' page) and
    // would send the panel to their end, the pad out of sight: they close, and the pad stays chosen until a touch.
    var seen by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Int?>(null) }
    val inSight = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    androidx.compose.runtime.LaunchedEffect(ui.shown?.value, ui.editing) {
        val pad = ui.shown?.value
        if (pad != null) {
            seen = pad
            if (ui.editing != null) actions.edit(null)
            ui.shown.value = null
        } else if (ui.editing != null) {
            seen = null // A pad's settings opened, from here or from the full screen: the piece was seen.
        }
    }
    androidx.compose.runtime.LaunchedEffect(seen, ui.editing) {
        if (seen == null || ui.editing != null) return@LaunchedEffect
        androidx.compose.runtime.withFrameNanos { }
        inSight.bringIntoView()
    }
    NeonCard(accent = Neon.Cyan, modifier = Modifier.testTag("live_pads")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(tr("Pads live"), Modifier.weight(1f), help = com.pocketstudio.app.help.ScreenHelp.LIVE_PADS_CARD)
            actions.effects?.let { open ->
                TextButton(onClick = open, modifier = Modifier.testTag("live_effects")) { Text(tr("Effets")) }
            }
            TextButton(onClick = actions.stopAll, modifier = Modifier.testTag("live_stop_all")) {
                Icon(Icons.Filled.Stop, contentDescription = null)
                Text(" " + tr("Tout couper"))
            }
        }
        Text(
            if (ui.editing == null) tr("Touche un pad pour lancer son son, retouche-le pour l'arrêter. Tout reste calé sur le temps.")
            else tr("Choisis le son du pad %s et sa longueur, puis « Terminé ».", com.pocketstudio.app.padlive.padName(ui.editing)),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(tr("Pads :"), style = MaterialTheme.typography.bodyMedium)
            LivePads.SIZES.forEach { size ->
                FilterChip(
                    selected = ui.pads.size == size,
                    onClick = { actions.setSize(size) },
                    enabled = size >= ui.pads.used,
                    label = { Text("$size") },
                    modifier = Modifier.testTag("live_size_$size"),
                )
            }
        }
        whyGreyed(ui.pads)?.let {
            Text(it, Modifier.testTag("live_pads_why"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
        (0 until ui.pads.size step 4).forEach { start ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in start until start + 4) {
                    LivePad(i, ui.pads.clips.getOrNull(i), ui.beatsPerBar, ui.states.getOrElse(i) { 0 }, ui.editing == i || (ui.editing == null && seen == i), if (seen == i) Modifier.weight(1f).bringIntoViewRequester(inSight).semantics { selected = true } else Modifier.weight(1f)) {
                        seen = null
                        when {
                            ui.editing != null -> actions.edit(i)
                            ui.pads.clips.getOrNull(i) == null -> actions.edit(i)
                            else -> actions.tap(i)
                        }
                    }
                }
            }
        }
        ui.busy?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        // S-57-6: a pad recorded from this card shows it runs, and stops here, as in the full screen's chooser.
        ui.recording?.let { RecordingRow(it, actions.stopRecord) }
        if (ui.editing == null) {
            Row(Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { actions.edit(seen ?: 0) }, modifier = Modifier.weight(1f).fillMaxHeight().testTag("live_edit")) {
                    WholeWordsText(tr("Régler les pads"), textAlign = TextAlign.Center)
                }
                // On stage: the pads big, on the whole screen, with the effects a touch away.
                actions.fullScreen?.let { open ->
                    Button(onClick = open, modifier = Modifier.pressScale().weight(1f).fillMaxHeight().testTag("live_pads_fullscreen")) {
                        Icon(Icons.Filled.Fullscreen, contentDescription = null)
                        WholeWordsText(tr("Plein écran"), Modifier.padding(start = 6.dp), textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            PadEditor(ui.editing, ui.pads.clips.getOrNull(ui.editing), ui.drumSounds, actions, ui.beatsPerBar)
        }
    }
}

@Composable
private fun LivePad(i: Int, clip: LiveClip?, beatsPerBar: Int, state: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    // Empty: hollow. Loaded: in relief. Playing: lit green, with the one light of every pad (n° 25):
    // waiting, its ring still; nothing moves on a pad that does not play.
    val fill = when {
        clip == null -> Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.22f), Color.Black.copy(alpha = 0.3f)))
        state == 2 -> Brush.verticalGradient(listOf(lerp(Neon.Acid, Color.White, 0.2f), Neon.Acid))
        else -> Brush.verticalGradient(listOf(lerp(Neon.SurfaceHigh, Color.White, 0.06f), Neon.SurfaceHigh))
    }
    val border = when {
        selected -> BorderStroke(3.dp, Neon.Cyan)
        clip == null -> BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
        else -> BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
    }
    val haptics = LocalHapticFeedback.current
    val light = com.pocketstudio.ui.rememberPadLight()
    Box(
        modifier.aspectRatioAtMost(1f, 96.dp)
            // The same light tick as every pad of the app.
            .clip(shape).background(fill).border(border, shape)
            .padLight(light, Neon.Acid, playing = clip != null && state == 2, waiting = clip != null && state == 1, corner = 12.dp)
            .clickable { haptics.hit(); onClick() }.testTag("live_pad_$i"),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(4.dp)) {
            val ink = if (state == 2) Color(0xFF14210F) else if (clip == null) Neon.TextSecondary else Neon.TextPrimary
            if (clip == null) Text("+", color = ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 23.sp)
            else {
                // Audit stage 1 (« carte des pads live »): whole words, smaller before they are cut (a small phone,
                // a big font, Hindi or Korean: « Kick 909 », « 2 batt. » fell off the pad's bottom).
                com.pocketstudio.ui.FitText(
                    com.pocketstudio.model.DefaultNames.shownSample(clip.name), Modifier,
                    androidx.compose.ui.text.TextStyle(fontSize = 12.sp, lineHeight = 13.sp), color = ink, fontWeight = FontWeight.Bold,
                    maxLines = 2, min = 8.sp, textAlign = TextAlign.Center,
                )
                com.pocketstudio.ui.FitText(
                    if (clip.oneShot) tr("une fois") else beatsLabel(clip.beats, beatsPerBar), style = androidx.compose.ui.text.TextStyle(fontSize = 10.sp, lineHeight = 12.sp),
                    color = ink.copy(alpha = 0.75f), min = 7.sp, textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** The microphone records a pad: a red dot, the time, and « Arrêter ». */
@Composable
private fun RecordingRow(secs: Float, stop: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Neon.SurfaceHigh).padding(12.dp).testTag("live_card_recording"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(14.dp).clip(RoundedCornerShape(7.dp)).background(Neon.Red))
        Text(
            tr("Enregistrement… %s s", "%.1f".format(com.pocketstudio.model.i18n.I18n.lang.locale, secs)),
            Modifier.padding(start = 10.dp).weight(1f), style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary,
        )
        androidx.compose.material3.Button(onClick = stop, modifier = Modifier.testTag("live_card_stop")) { Text(tr("Arrêter")) }
    }
}

@Composable
private fun PadEditor(pad: Int, clip: LiveClip?, drumSounds: List<Pair<Int, String>>, actions: LivePadsActions, beatsPerBar: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.testTag("live_editor")) {
        Text(tr("Pad %1\$s : %2\$s", com.pocketstudio.app.padlive.padName(pad), clip?.name?.let { com.pocketstudio.model.DefaultNames.shownSample(it) } ?: tr("vide")), style = MaterialTheme.typography.titleSmall)
        Button(onClick = { actions.library(pad) }, modifier = Modifier.pressScale().fillMaxWidth().testTag("live_library")) {
            Icon(Icons.Filled.LibraryMusic, contentDescription = null)
            Text("  " + tr("Bibliothèque de sons"))
        }
        // Tour 10, G-4 (« Génére / r », « De / l'appar / eil » at a large font): side by side while both words stand on
        // one line in half the width, else one under the other, as wide as the card.
        androidx.compose.foundation.layout.BoxWithConstraints {
            val generate = " " + tr("Générer")
            val device = " " + tr("De l'appareil")
            val measurer = androidx.compose.ui.text.rememberTextMeasurer()
            val style = MaterialTheme.typography.labelLarge
            val room = with(androidx.compose.ui.platform.LocalDensity.current) { ((maxWidth - 8.dp) / 2 - EDITOR_PADDING * 2 - EDITOR_ICON).toPx() }
            val side = listOf(generate, device).all { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width <= room }
            val gen = @Composable { m: Modifier ->
                OutlinedButton(onClick = actions.generate, contentPadding = EDITOR_BUTTON, modifier = m.testTag("live_generate")) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, Modifier.size(EDITOR_ICON))
                    com.pocketstudio.ui.WholeWordsText(generate, maxLines = 1)
                }
            }
            val imp = @Composable { m: Modifier ->
                OutlinedButton(onClick = { actions.import(pad) }, contentPadding = EDITOR_BUTTON, modifier = m.testTag("live_import")) {
                    Icon(Icons.Filled.FileOpen, contentDescription = null, Modifier.size(EDITOR_ICON))
                    com.pocketstudio.ui.WholeWordsText(device, maxLines = 1)
                }
            }
            if (side) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { gen(Modifier.weight(1f)); imp(Modifier.weight(1f)) }
            else Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { gen(Modifier.fillMaxWidth()); imp(Modifier.fillMaxWidth()) }
        }
        Text(tr("« Générer » fabrique une boucle à partir d'une phrase (Sons › Voix › Générer), puis la pose sur un pad live libre."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        if (drumSounds.isNotEmpty()) {
            Text(tr("Ou le son d'un pad de batterie :"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            Row(Modifier.fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                drumSounds.forEach { (drum, name) ->
                    OutlinedButton(onClick = { actions.fromDrumPad(pad, drum) }) { Text("${drum + 1}. ${com.pocketstudio.model.DefaultNames.shownSample(name).take(14)}", maxLines = 1) }
                }
            }
        }
        if (clip != null) {
            FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(false to tr("En boucle"), true to tr("Une fois")).forEach { (once, label) ->
                    FilterChip(selected = clip.oneShot == once, onClick = { actions.setOneShot(pad, once) }, label = { Text(label) })
                }
                HelpDot(Glossary.LOOP)
            }
            if (!clip.oneShot) {
                Text(tr("Repart tous les :"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                Row(Modifier.fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    loopLengths(clip.beats, beatsPerBar).forEach { b ->
                        FilterChip(selected = clip.beats == b, onClick = { actions.setBeats(pad, b) }, label = { Text(beatsLabel(b, beatsPerBar)) },
                            modifier = Modifier.testTag("live_beats_$b"))
                    }
                }
            }
            // C18T-36, V1-132: the number beside the name, as the pads of the beat write theirs.
            val volume = com.pocketstudio.model.i18n.percent(kotlin.math.round(clip.gain * 100).toInt())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Volume"), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                Text(volume, Modifier.testTag("live_pad_volume_value"), style = com.pocketstudio.ui.MonoStyle, color = Neon.Cyan)
            }
            ProSlider(value = clip.gain / 2f, onValueChange = { actions.setGain(pad, it * 2f) }, label = tr("Volume"), valueText = volume)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (clip != null) {
                ClearPadButton(pad, Modifier.weight(1f)) { actions.clear(pad) }
            }
            OutlinedButton(onClick = { actions.edit(null) }, modifier = Modifier.weight(1f).testTag("live_done")) { Text(tr("Terminé")) }
        }
    }
}

private val EDITOR_PADDING = 12.dp
private val EDITOR_ICON = 18.dp
private val EDITOR_BUTTON = androidx.compose.foundation.layout.PaddingValues(horizontal = EDITOR_PADDING, vertical = 8.dp)

/**
 * T17-45: « Vider » beside no « Annuler » (these pads have none at hand): the first touch asks « Vider ? », the second
 * empties the pad.
 */
@Composable
internal fun ClearPadButton(pad: Int, modifier: Modifier, clear: () -> Unit) {
    var asked by androidx.compose.runtime.remember(pad) { androidx.compose.runtime.mutableStateOf(false) }
    val tint = if (asked) Neon.RedText else androidx.compose.ui.graphics.Color.Unspecified
    OutlinedButton(onClick = { if (asked) { asked = false; clear() } else asked = true }, modifier = modifier, contentPadding = SHEET_BUTTON_PADDING) {
        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (asked) Neon.RedText else androidx.compose.material3.LocalContentColor.current)
        SheetButtonWord(if (asked) tr("Vider ?") else tr("Vider"), tint)
    }
}

/** The word of a button beside its icon in a pad's sheet: three buttons a row, whole (« Régler » was left out, its icon alone). */
@Composable
internal fun SheetButtonWord(word: String, tint: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified) =
    com.pocketstudio.ui.FitText(word, Modifier.padding(start = 6.dp), style = MaterialTheme.typography.labelLarge, color = tint)

internal val SHEET_BUTTON_PADDING = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp)
