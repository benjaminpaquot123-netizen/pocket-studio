package com.pocketstudio.app.midi

import com.pocketstudio.ui.named
import com.pocketstudio.ui.ScaledDropdownMenu

import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.NoteNames
import com.pocketstudio.app.help.Glossary
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel

class MidiActions(
    val connect: (String) -> Unit = {},
    val disconnect: () -> Unit = {},
    val scanBluetooth: () -> Unit = {},
    val setFollowClock: (Boolean) -> Unit = {},
    val setSendClock: (Boolean) -> Unit = {},
    /** « Importer des notes »: a MIDI file's notes into the current scene (null: the song's own view model does it). */
    val importMidi: ((android.net.Uri) -> Unit)? = null,
)

/** MIDI learn: knobs already mapped, settings that can be, the one waiting for a knob. */
class LearnUi(
    /** Controller number and what it moves. */
    val mappings: List<Pair<Int, String>> = emptyList(),
    /** Every setting a knob can move: its label and an opaque key for [learn]. */
    val targets: List<Pair<String, Any>> = emptyList(),
    val waiting: String? = null,
    val learn: (Any?) -> Unit = {},
    val remove: (Int) -> Unit = {},
)

/** MIDI keyboards and controllers: connect, see what arrives, follow another machine's clock. */
@Composable
fun MidiScreen(
    ui: MidiUi,
    actions: MidiActions,
    learn: LearnUi = LearnUi(),
    autoKnobs: (@Composable () -> Unit)? = null,
    /** « Contrôleur MIDI »: the controller found, its profile, its legend, « Apprendre », the monitor. */
    controller: (@Composable () -> Unit)? = null,
) {
    // A page to read: centred at a comfortable width on a tablet.
    com.pocketstudio.ui.ReadingWidth {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp).testTag("midi"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NeonCard {
                SectionLabel(tr("Clavier MIDI"), help = Glossary.MIDI)
                if (!ui.available) {
                    Text(tr("Cet appareil ne gère pas le MIDI."), color = Neon.Amber)
                    return@NeonCard
                }
                val connected = ui.sources.firstOrNull { it.id == ui.connected }
                Text(
                    if (connected != null) tr("Connecté : %s (%s)", connected.name, connected.kind)
                    else tr("Branche un clavier en USB (il se connecte tout seul) ou cherche-le en Bluetooth."),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (connected != null) Neon.Acid else Neon.TextPrimary,
                )
                Text(ui.last ?: tr("En attente…"), style = MonoStyle, color = Neon.Cyan, modifier = Modifier.testTag("midi_last"))
                ui.sources.forEach { s ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (s.kind == "Bluetooth") Icons.Filled.Bluetooth else Icons.Filled.Piano, contentDescription = null, tint = Neon.TextSecondary)
                        Text(s.name, Modifier.weight(1f).padding(start = 8.dp))
                        if (s.id == ui.connected) TextButton(onClick = actions.disconnect) { Text(tr("Déconnecter")) }
                        else TextButton(onClick = { actions.connect(s.id) }, modifier = Modifier.testTag("midi_connect_${s.id}")) { Text(tr("Connecter")) }
                    }
                }
                OutlinedButton(onClick = actions.scanBluetooth, enabled = !ui.scanning, modifier = Modifier.fillMaxWidth().testTag("midi_scan")) {
                    Icon(Icons.Filled.Bluetooth, contentDescription = null)
                    Text("  " + if (ui.scanning) tr("Recherche en cours…") else tr("Chercher un clavier Bluetooth"))
                }
                // The pads' notes named as the settings name notes (MIDI 36 is Do1 in Do Ré Mi, C2 in C D E).
                val english = com.pocketstudio.app.settings.SettingsStore.state.collectAsState().value.englishNotes
                Text(
                    tr("Les notes jouent le Synthé. Sur le canal 10, les notes %1\$s à %2\$s (36 à 51) tapent les 16 pads.", NoteNames.withOctave(36, english), NoteNames.withOctave(51, english)),
                    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                )
            }
            MidiFileCard(actions)
            // ACID-ASSIST-1, LP-64: without MIDI, said once above, the MIDI settings below are greyed and do not answer.
            NoMidiGreyed(ui.available, "midi_greyed_controller") { controller?.invoke() }
            NeonCard {
                SectionLabel(tr("Horloge"))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Suivre l'horloge MIDI"), style = MaterialTheme.typography.bodyLarge)
                        Text(tr("Tempo, départ et arrêt viennent de l'autre machine (boîte à rythmes, ordinateur…)."),
                            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                    }
                    Switch(checked = ui.followClock, onCheckedChange = actions.setFollowClock, enabled = ui.available, modifier = Modifier.testTag("midi_follow").named(tr("Suivre l'horloge MIDI")))
                }
                ui.clockBpm?.let { Text(tr("Tempo reçu : %.1f BPM", it), style = MonoStyle, color = Neon.Cyan) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Envoyer l'horloge MIDI"), style = MaterialTheme.typography.bodyLarge)
                        Text(tr("L'appareil branché suit ton tempo, ton départ et ton arrêt."),
                            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                    }
                    Switch(checked = ui.sendClock, onCheckedChange = actions.setSendClock, enabled = ui.available, modifier = Modifier.testTag("midi_send_clock").named(tr("Envoyer l'horloge MIDI")))
                }
            }
            // The automatic knobs first (phase 39): MIDI learn is for whoever wants more.
            NoMidiGreyed(ui.available, "midi_greyed_knobs") { autoKnobs?.invoke() }
            LearnCard(learn, ui.available)
        }
    }
}

/**
 * F16, LP-62: a MIDI file imported from the MIDI page too (it was only in the Synthé's « Importer des notes »), with or
 * without a keyboard: its notes go into the current scene (piano roll, drum pads, tempo), as from the Synthé.
 */
@Composable
private fun MidiFileCard(actions: MidiActions) {
    val owner = androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner.current
    val pick = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val import = actions.importMidi
        if (import != null) {
            import(uri)
        } else if (owner != null) {
            // The same view model as the app's (one store, no navigation graph): the import lands in the song shown.
            androidx.lifecycle.ViewModelProvider(owner)[com.pocketstudio.app.rhythm.RhythmViewModel::class.java].importMidi(uri)
        }
    }
    NeonCard {
        SectionLabel(tr("Fichier MIDI"))
        OutlinedButton(
            onClick = { pick.launch(arrayOf("audio/midi", "audio/x-midi", "application/x-midi", "application/octet-stream")) },
            modifier = Modifier.fillMaxWidth().testTag("midi_import"),
        ) {
            Text(tr("Importer des notes"))
        }
        Text(tr("  Un fichier MIDI (.mid)").trim(), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    }
}

/**
 * ACID-ASSIST-1, LP-64: [content] as it is with MIDI, else faded and deaf: no touch reaches it, TalkBack and the keyboard
 * do not see its controls (the page above says why once), and a vertical drag started on it still scrolls the page,
 * handed to the parent scroll through nested scroll.
 */
@Composable
private fun NoMidiGreyed(available: Boolean, tag: String, content: @Composable () -> Unit) {
    if (available) { content(); return }
    val dispatcher = remember { NestedScrollDispatcher() }
    val connection = remember { object : NestedScrollConnection {} }
    Box(
        Modifier.testTag(tag).alpha(0.38f).nestedScroll(connection, dispatcher).pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitPointerEvent(PointerEventPass.Initial).changes.forEach { change ->
                        val dy = change.position.y - change.previousPosition.y
                        if (change.pressed && change.previousPressed && dy != 0f) {
                            dispatcher.dispatchPostScroll(Offset.Zero, Offset(0f, dy), NestedScrollSource.UserInput)
                        }
                        change.consume()
                    }
                }
            }
        },
    ) { Box(Modifier.clearAndSetSemantics { }) {
        androidx.compose.runtime.CompositionLocalProvider(LocalNoMidi provides true) { content() }
    } }
}

@Composable
private fun LearnCard(learn: LearnUi, available: Boolean = true) {
    // C18-rythme-336: the page left, the next knob turned would still be tied to the setting waiting here.
    val now by androidx.compose.runtime.rememberUpdatedState(learn)
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { if (now.waiting != null) now.learn(null) } }
    NeonCard(modifier = Modifier.testTag("midi_learn")) {
        SectionLabel(tr("Boutons du contrôleur (MIDI learn)"), help = Glossary.MIDI_LEARN)
        Text(
            tr("Associe un bouton ou un fader de ton contrôleur à un réglage : choisis le réglage, puis tourne le bouton."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
        learn.mappings.forEach { (cc, label) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Bouton %d", cc), style = MonoStyle, color = Neon.Cyan, modifier = Modifier.padding(end = 8.dp))
                Text(label, Modifier.weight(1f), maxLines = 2)
                TextButton(onClick = { learn.remove(cc) }) { Text(tr("Retirer")) }
            }
        }
        if (learn.waiting != null) {
            Text(tr("Tourne maintenant le bouton pour « %s »…", learn.waiting), color = Neon.Amber, modifier = Modifier.testTag("midi_learning"))
            TextButton(onClick = { learn.learn(null) }) { Text(tr("Annuler")) }
        } else {
            var open by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { open = true }, enabled = available, modifier = Modifier.fillMaxWidth().testTag("midi_learn_add")) { Text(tr("Associer un bouton")) }
                ScaledDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                    learn.targets.forEach { (label, key) ->
                        DropdownMenuItem(text = { Text(label) }, onClick = { open = false; learn.learn(key) })
                    }
                }
            }
        }
    }
}
