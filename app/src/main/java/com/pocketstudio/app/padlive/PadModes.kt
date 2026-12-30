package com.pocketstudio.app.padlive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.ui.barsShort
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadMode
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ProSlider
import com.pocketstudio.ui.ScaledBottomSheet
import com.pocketstudio.ui.pillColors

/** LP-34: a pad's name, short enough for its square. */
internal const val PAD_NAME_MAX = 24

/** T18-13, V2-091: the choice of a pad's sound is open over Pad Live: closed, the sheet it was opened from comes back. */
internal val LocalPadSoundChoice = compositionLocalOf { false }

/**
 * A pad's settings (its corner touched, or a long touch for TalkBack): how it plays (« Coup », «
 * Boucle », « Tenir »), its « un seul à la fois » group, a loop's length, its volume, another
 * sound, « Vider ». Each change is one undo step and is heard at once.
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun PadSettingsSheet(pad: Int, clip: LiveClip, actions: PadLiveActions, beatsPerBar: Int = 4, changing: () -> Unit = {}, close: () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val chips = pillColors()
    ScaledBottomSheet(onDismissRequest = close, sheetState = state, containerColor = Neon.Surface, modifier = Modifier.testTag("padlive_settings")) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                tr("Pad %1\$s%2\$d : %3\$s", PadLive.PAGE_NAMES[PadLive.pageOf(pad)], pad % PadLive.PAGE_SIZE + 1, DefaultNames.shownSample(clip.name)),
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Neon.TextPrimary,
            )
            com.pocketstudio.ui.WithHelp(com.pocketstudio.app.help.ScreenHelp.PADLIVE_MODES, about = listOf("padlive_mode_shot", "padlive_mode_loop", "padlive_mode_hold")) {
                Text(tr("Quand je touche le pad"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary)
            }
            val mode = PadLive.modeOf(clip)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    PadMode.SHOT to tr("Coup : il joue une fois"),
                    PadMode.LOOP to tr("Boucle : un toucher lance, un autre arrête"),
                    PadMode.HOLD to tr("Tenir : il joue tant que j'appuie"),
                ).forEach { (m, label) ->
                    FilterChip(selected = mode == m, onClick = { actions.setMode(pad, m) }, label = { Text(label) }, colors = chips,
                        modifier = Modifier.testTag("padlive_mode_${m.name.lowercase()}"))
                }
            }
            com.pocketstudio.ui.WithHelp(com.pocketstudio.app.help.ScreenHelp.PADLIVE_GROUPS, about = listOf("padlive_group_*")) {
                Text(tr("Un seul à la fois"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary)
            }
            Text(
                tr("Les pads d'un même groupe se coupent entre eux (charley ouvert et fermé)."),
                style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (0..PadLive.GROUPS).forEach { g ->
                    FilterChip(
                        selected = clip.group == g, onClick = { actions.setGroup(pad, g) },
                        label = { Text(if (g == 0) tr("Aucun") else tr("Groupe %d", g)) }, colors = chips,
                        modifier = Modifier.testTag("padlive_group_$g"),
                    )
                }
            }
            if (!clip.oneShot) {
                Text(tr("Longueur de la boucle"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // LP-45: in the project's own bars (3/4: a bar is 3 beats), with the length the loop has (a take of 3 bars).
                    val bar = beatsPerBar.coerceAtLeast(1)
                    val lengths = (listOf(1, 2) + listOf(1, 2, 4, 8).map { it * bar }.filter { it <= LivePads.MAX_BEATS } + clip.beats).distinct().sorted()
                    lengths.forEach { b ->
                        FilterChip(
                            selected = clip.beats == b, onClick = { actions.setBeats(pad, b) },
                            label = { Text(if (b % bar != 0) com.pocketstudio.model.i18n.trCount(b, "1 temps", "%d temps") else barsShort(b / bar)) }, colors = chips,
                            modifier = Modifier.testTag("padlive_beats_$b"),
                        )
                    }
                }
            }
            Text(tr("Volume"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary)
            ProSlider(clip.gain, { actions.setGain(pad, it) }, valueRange = 0f..2f, label = tr("Volume"), valueText = com.pocketstudio.model.i18n.percent(kotlin.math.round(clip.gain * 100).toInt()), modifier = Modifier.testTag("padlive_gain"))
            PadSoundSettings(pad, clip, actions)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { close(); changing(); actions.browse(pad) }, modifier = Modifier.weight(1f).testTag("padlive_change_sound")) {
                    Text(tr("Changer le son"))
                }
                OutlinedButton(onClick = { close(); actions.clear(pad) }, modifier = Modifier.weight(1f).testTag("padlive_clear")) {
                    Text(tr("Vider"))
                }
            }
            // LP-34: a take put on a pad is named here (« Ma prise 1 » had no way to change in Pad Live).
            // Last: above, it pushed « Changer le son » below the sheet, one gesture more (PadLiveTouchCountTest).
            var typed by remember(pad) { mutableStateOf(DefaultNames.shownSample(clip.name)) }
            androidx.compose.runtime.DisposableEffect(pad) {
                actions.nameOpen(pad)
                onDispose { actions.nameDone() }
            }
            com.pocketstudio.ui.WithHelp(
                com.pocketstudio.ui.Help(tr("Nom"), tr("Le nom écrit sur le pad. Change-le pour retrouver ton son d'un coup d'œil : le son, lui, ne change pas.")), Modifier.fillMaxWidth(), about = listOf("padlive_name_field"),
            ) {
                com.pocketstudio.app.ui.NameField(
                    typed, { typed = it; actions.setName(pad, it) }, PAD_NAME_MAX, tr("Nom"),
                    modifier = Modifier.weight(1f).testTag("padlive_name_field"),
                )
            }
        }
    }
}

/**
 * Lot B2: the pad's own sound: « Hauteur » (an octave down to an octave up, its length with it),
 * « À l'envers », « Attaque » (each pass fades in) and « Fin » (stopped, it fades out). Heard at once.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun PadSoundSettings(pad: Int, clip: LiveClip, actions: PadLiveActions) {
    val chips = pillColors()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(tr("Hauteur"), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary, modifier = Modifier.weight(1f))
        OutlinedButton(
            onClick = { actions.setPitch(pad, clip.pitch - 1) }, enabled = clip.pitch > -LiveClip.PITCH_RANGE,
            modifier = Modifier.testTag("padlive_pitch_down"),
        ) { Text("−") }
        Text(
            pitchWords(clip.pitch), style = MaterialTheme.typography.titleMedium, color = Neon.TextPrimary,
            modifier = Modifier.testTag("padlive_pitch"),
        )
        OutlinedButton(
            onClick = { actions.setPitch(pad, clip.pitch + 1) }, enabled = clip.pitch < LiveClip.PITCH_RANGE,
            modifier = Modifier.testTag("padlive_pitch_up"),
        ) { Text("+") }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = clip.reverse, onClick = { actions.setReverse(pad, !clip.reverse) }, label = { Text(tr("À l'envers")) }, colors = chips,
            modifier = Modifier.testTag("padlive_reverse"),
        )
    }
    com.pocketstudio.ui.WithHelp(com.pocketstudio.app.help.ScreenHelp.PADLIVE_SHAPE, about = listOf("padlive_attack", "padlive_release")) {
        Text(tr("Attaque : %s", secondsWords(clip.attack)), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary)
    }
    ProSlider(clip.attack, { actions.setAttack(pad, it) }, valueRange = 0f..1f, label = tr("Attaque"), valueText = secondsWords(clip.attack), modifier = Modifier.testTag("padlive_attack"))
    Text(tr("Fin : %s", secondsWords(clip.release)), style = MaterialTheme.typography.labelLarge, color = Neon.TextSecondary)
    ProSlider(clip.release, { actions.setRelease(pad, it) }, valueRange = 0f..2f, label = tr("Fin"), valueText = secondsWords(clip.release), modifier = Modifier.testTag("padlive_release"))
}

/** « +3 », « −5 », « 0 » demi-tons. */
internal fun pitchWords(semitones: Int): String = when {
    semitones > 0 -> com.pocketstudio.model.i18n.trCount(semitones, "+%d demi-ton", "+%d demi-tons")
    semitones < 0 -> com.pocketstudio.model.i18n.trCount(-semitones, "−%d demi-ton", "−%d demi-tons")
    else -> tr("normale")
}

/** « net » for none, else « 0,25 s ». */
internal fun secondsWords(seconds: Float): String =
    if (seconds < 0.005f) tr("nette") else tr("%s s", String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%.2f", seconds))
