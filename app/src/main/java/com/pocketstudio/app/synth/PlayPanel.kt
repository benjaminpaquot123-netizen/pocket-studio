package com.pocketstudio.app.synth

import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import kotlin.math.roundToInt

import com.pocketstudio.ui.fadingHorizontalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import com.pocketstudio.ui.ProSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.rhythm.ArpUi
import com.pocketstudio.app.rhythm.PlayUi
import com.pocketstudio.ui.Neon

class PlayActions(
    val setBend: (Float) -> Unit = {},
    val setMod: (Float) -> Unit = {},
    val setSustain: (Boolean) -> Unit = {},
    val setArp: (ArpUi) -> Unit = {},
)

private val RATES = listOf(0.5f to "1/32", 1f to "1/16", 2f to "1/8", 4f to "1/4")
private val ARP_MODES: List<String> get() = listOf(tr("Montant"), tr("Descendant"), tr("Aller-retour"), tr("Au hasard"))

/**
 * Live playing under the keyboard: pitch bend (springs back), modulation, sustain pedal and the
 * arpeggiator (hold keys: their notes play one after the other, in time).
 */
@Composable
fun PlayPanel(
    play: PlayUi, actions: PlayActions,
    /**
     * Audit final (09): lying down, Bend, Modul., Sustain and Arpège on one line (the slot between
     * the tools and the keys showed Bend alone on the A11 at 130 %).
     */
    compact: Boolean = false,
    /** C18T-75 (C18-rythme-345): false on a sound « Modul. » does nothing to (a sample, a real instrument, the 808): not offered. */
    modulates: Boolean = true,
) {
    // C18T-04 (C18-langues-22): one line each, never « Modu / l. »; the column grows with the letters, lined up on both rows.
    val names = if (compact) 52.dp else 52.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
    val bend: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        Text(tr("Bend"), style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false, modifier = Modifier.widthIn(min = names))
        ProSlider(
            value = play.bend, onValueChange = actions.setBend, valueRange = -1f..1f,
            onValueChangeFinished = { actions.setBend(0f) },  // a pitch wheel springs back
            modifier = Modifier.weight(1f).testTag("bend"), label = tr("Bend"),
            // Audit ultra round 2, n° 25 (seat B c): TalkBack said « 0.0 »; in semitones, the language's comma.
            valueText = bendText(play.bend),
        )
    }
    val mod: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        Text(tr("Modul."), style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false, modifier = Modifier.widthIn(min = names))
        ProSlider(value = play.mod, onValueChange = actions.setMod, modifier = Modifier.weight(1f).testTag("mod"), label = tr("Modul."),
            valueText = com.pocketstudio.model.i18n.percent((play.mod * 100).roundToInt()))
    }
    val toggles: @Composable () -> Unit = {
        SustainChip(play, actions)
        ArpChip(play, actions)
    }
    Column(Modifier.fillMaxWidth().testTag("play_panel")) {
        if (compact) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                bend()
                if (modulates) mod()
                toggles()
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), content = bend)
            if (modulates) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), content = mod)
        }
        if (!compact || play.arp.on) Row(Modifier.fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (!compact) toggles()
            if (play.arp.on) {
                RATES.forEach { (steps, label) ->
                    FilterChip(selected = play.arp.steps == steps, onClick = { actions.setArp(play.arp.copy(steps = steps)) }, label = { Text(label) })
                }
            }
        }
        if (play.arp.on) {
            Row(Modifier.fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ARP_MODES.forEachIndexed { i, label ->
                    FilterChip(selected = play.arp.mode == i, onClick = { actions.setArp(play.arp.copy(mode = i)) }, label = { Text(label) })
                }
                (1..4).forEach { o ->
                    FilterChip(selected = play.arp.octaves == o, onClick = { actions.setArp(play.arp.copy(octaves = o)) },
                        label = { Text(trCount(o, "1 octave", "%d oct.")) })
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Longueur des notes"), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                Text(com.pocketstudio.model.i18n.percent((play.arp.gate * 100).roundToInt()), color = Neon.Cyan)
            }
            ProSlider(value = play.arp.gate, onValueChange = { actions.setArp(play.arp.copy(gate = it.coerceIn(0.05f, 1f))) }, label = tr("Longueur des notes"), valueText = com.pocketstudio.model.i18n.percent((play.arp.gate * 100).roundToInt()))
            Text(tr("Garde des touches enfoncées : l'arpège les joue à tour de rôle, en rythme."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
    }
}

@Composable
private fun SustainChip(play: PlayUi, actions: PlayActions) = FilterChip(
    selected = play.sustain, onClick = { actions.setSustain(!play.sustain) }, label = { Text(tr("Sustain")) }, modifier = Modifier.testTag("sustain"),
)

@Composable
private fun ArpChip(play: PlayUi, actions: PlayActions) = FilterChip(
    selected = play.arp.on, onClick = { actions.setArp(play.arp.copy(on = !play.arp.on)) }, label = { Text(tr("Arpège")) }, modifier = Modifier.testTag("arp"),
)

/** C18T-75 (C18-rythme-426): the Mode simple has no [PlayPanel]; « Sustain » or « Arpège » left on in Pro still plays, so it shows, to switch it off. */
@Composable
internal fun LitPlayChips(play: PlayUi, actions: PlayActions) {
    if (play.sustain) SustainChip(play, actions)
    if (play.arp.on) ArpChip(play, actions)
}

/** The bend in semitones (the wheel's ±1 is ±[com.pocketstudio.app.midi.MidiViewModel.BEND_RANGE]): « 0,0 demi-ton », « +1,5 demi-ton ». */
internal fun bendText(bend: Float): String {
    val semis = bend * com.pocketstudio.app.midi.MidiViewModel.BEND_RANGE
    val shown = String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%.1f", kotlin.math.abs(semis)).let { if (semis >= 0.05f) "+$it" else if (semis <= -0.05f) "−$it" else it }
    return if (kotlin.math.abs(semis) >= 1.95f) tr("%s demi-tons", shown) else tr("%s demi-ton", shown)
}
