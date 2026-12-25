package com.pocketstudio.app.live

import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.settings.KeyLayout
import com.pocketstudio.app.synth.PlayKeys
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.NoteNames
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.fadingHorizontalScroll
import com.pocketstudio.ui.fadingVerticalEdges
import com.pocketstudio.ui.pillColors

/** The width that gives fourteen white keys about 40 dp each (a tablet, a phone lying down). */
private val TWO_OCTAVES_FROM = 540.dp

/** The keys where the panel has the room, and the least that still takes a finger with the names in view under the black keys. */
private val KEYS_HEIGHT = 150.dp
private val KEYS_LEAST = 88.dp

/** C18-live-31: the keyboard as it was left (its octave, the key's notes or a piano), held by the Live page through its tabs. */
@androidx.compose.runtime.Stable
internal class LiveNotesState(octave: Int = 4, inKey: Boolean = true) {
    var octave by mutableIntStateOf(octave)
    var inKey by mutableStateOf(inKey)

    companion object {
        /** Kept through a rotation. */
        val Saver: Saver<LiveNotesState, Any> = listSaver(save = { listOf(it.octave, it.inKey) }, restore = { LiveNotesState(it[0] as Int, it[1] as Boolean) })
    }
}

/**
 * The Live page's « Notes »: play an instrument track live, on the notes of the key (no wrong
 * note) or on a piano. During a take the notes go into it, each on its sixteenth, in the part the
 * track plays.
 */
@Composable
internal fun LiveNotes(
    ui: LiveScreenUi, actions: LiveActions, modifier: Modifier = Modifier,
    keyboard: LiveNotesState = rememberSaveable(saver = LiveNotesState.Saver) { LiveNotesState() },
) {
    val tracks = ui.project.instrumentTracks
    Column(modifier.testTag("live_notes"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (ui.cellRecording?.key == com.pocketstudio.model.SongPart.DRUMS) {
            Text(
                tr("Joue aux pads : ils vont dans la case. Retouche-la pour arrêter."),
                style = MaterialTheme.typography.bodySmall, color = Neon.Red, modifier = Modifier.padding(horizontal = 2.dp),
            )
            LiveDrumPads(List(8) { com.pocketstudio.app.rhythm.padName(ui.project, it) }, actions.drumHit)
            return@Column
        }
        if (tracks.isEmpty()) {
            Text(tr("Pas de piste à jouer : ajoute une piste dans Synthé."), style = MaterialTheme.typography.bodyMedium)
            return@Column
        }
        var chosen by rememberSaveable { mutableIntStateOf(ui.selectedTrack?.takeIf { s -> tracks.any { it.id == s } } ?: tracks.first().id) }
        // Lot 4b: a cell recording plays its own track (the drums: their pads, below).
        val rec = ui.cellRecording
        val recId = rec?.key?.takeIf { it.startsWith("inst:") }?.removePrefix("inst:")?.toIntOrNull()
        androidx.compose.runtime.LaunchedEffect(recId) { if (recId != null) chosen = recId }
        val id = tracks.firstOrNull { it.id == chosen }?.id ?: tracks.first().id
        // C18-live-28: said only of the cell these keys write into (its own track's, or the 303's; never an audio cell or another track's).
        val intoCell = rec != null && (rec.key == com.pocketstudio.model.SongPart.ACID || recId == id)
        // Step 4f: a MIDI keyboard plays the track shown here (its notes go where these keys' go).
        androidx.compose.runtime.LaunchedEffect(id) { actions.selectTrack(id) }
        val octave = keyboard.octave
        val inKey = keyboard.inKey
        val chip = pillColors()
        val settings by com.pocketstudio.app.settings.SettingsStore.state.collectAsState()
        KeysUnderHead(
            head = {
                Row(Modifier.fillMaxWidth().systemGestureExclusion().fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tracks.forEach { t ->
                        FilterChip(
                            selected = t.id == id, onClick = { chosen = t.id }, label = { Text(DefaultNames.shown(t.name), maxLines = 1) }, colors = chip,
                            modifier = Modifier.testTag("live_notes_track_${t.id}"),
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = inKey, onClick = { keyboard.inKey = true }, label = { Text(tr("Gamme")) }, colors = chip, modifier = Modifier.testTag("live_notes_scale"))
                    FilterChip(selected = !inKey, onClick = { keyboard.inKey = false }, label = { Text(tr("Clavier")) }, colors = chip, modifier = Modifier.testTag("live_notes_piano"))
                    Box(Modifier.weight(1f))
                    IconButton(onClick = { keyboard.octave = (octave - 1).coerceAtLeast(1) }, enabled = octave > 1) { Icon(Icons.Filled.Remove, contentDescription = tr("Octave plus grave")) }
                    Text(NoteNames.pitchClass(12 * (octave + 1), settings.englishNotes) + octave, style = MonoStyle, color = Neon.Cyan)
                    IconButton(onClick = { keyboard.octave = (octave + 1).coerceAtMost(7) }, enabled = octave < 7) { Icon(Icons.Filled.Add, contentDescription = tr("Octave plus aiguë")) }
                }
                Text(
                    if (intoCell) tr("Tes notes vont dans la case. Retouche-la pour arrêter : la boucle se cale sur la mesure.")
                    else if (ui.take is TakeUi.Recording) tr("Tes notes s'ajoutent à la boucle de la partie que joue la piste, comme un looper, chacune sur sa double croche.")
                    else tr("Joue en direct. Avec ●, tes notes vont dans la prise."),
                    style = MaterialTheme.typography.bodySmall, color = if (intoCell || ui.take is TakeUi.Recording) Neon.Red else Neon.TextSecondary,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
            },
            keys = {
                // A glissando from the screen's edge plays, it does not go back.
                BoxWithConstraints(Modifier.systemGestureExclusion()) {
                    // C18T-04 (V1-151): two octaves only where a finger finds each white key; else one, its closing Do with it.
                    val piano = if (maxWidth >= TWO_OCTAVES_FROM) KeyLayout.TwoOctaves else KeyLayout.OneOctave
                    PlayKeys(
                        if (inKey) KeyLayout.Scale else piano, octave, 2, ui.project.harmony, settings.englishNotes,
                        onNoteOn = { pitch, velocity -> actions.noteOn(id, pitch, velocity) }, onNoteOff = { pitch -> actions.noteOff(id, pitch) },
                        height = KEYS_HEIGHT, tag = "live_notes_keys", keyTag = "live_note",
                    )
                }
            },
        )
    }
}

/**
 * The settings of the keyboard above, the keys pinned below. In a low panel (a small phone in big letters) the keys keep
 * at least [KEYS_LEAST] and the settings scroll above them: a finger sliding on the keys never scrolls, so no note is cut.
 */
@Composable
private fun KeysUnderHead(head: @Composable () -> Unit, keys: @Composable () -> Unit) {
    val scroll = rememberScrollState()
    Layout(
        content = {
            Column(
                Modifier.testTag("live_notes_head").fadingVerticalEdges(scroll, 12.dp).verticalScroll(scroll),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) { head() }
            Box { keys() }
        },
    ) { (top, bottom), room ->
        val gap = 8.dp.roundToPx()
        val whole = top.maxIntrinsicHeight(room.maxWidth)
        val least = KEYS_LEAST.roundToPx()
        val keysRoom = if (room.hasBoundedHeight) (room.maxHeight - whole - gap).coerceIn(least, maxOf(least, KEYS_HEIGHT.roundToPx())) else KEYS_HEIGHT.roundToPx()
        val low = bottom.measure(Constraints(maxWidth = room.maxWidth, maxHeight = minOf(keysRoom, room.maxHeight)))
        val high = top.measure(Constraints(maxWidth = room.maxWidth, maxHeight = if (room.hasBoundedHeight) (room.maxHeight - low.height - gap).coerceAtLeast(0) else whole))
        layout(room.maxWidth, high.height + gap + low.height) {
            high.placeRelative(0, 0)
            low.placeRelative(0, high.height + gap)
        }
    }
}
