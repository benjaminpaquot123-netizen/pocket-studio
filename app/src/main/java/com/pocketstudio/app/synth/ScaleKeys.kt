package com.pocketstudio.app.synth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.acid.noteName
import com.pocketstudio.app.settings.KeyLayout
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Scale
import com.pocketstudio.ui.Neon

/** REV-118 (L25): the highest key any layout shows, Do8 (the piano roll's highest row too). */
internal const val KEYS_TOP = 108

/** How the full piano from [first] is drawn: its octaves, and a closing Do on top. */
internal data class KeysSpan(val octaves: Int, val topC: Boolean)

/**
 * The full piano's [wide] octaves from [first]; at the top of the range (REV-118) only the octaves that
 * stay under Do8, closed by Do8 itself, so no key is drawn that plays nothing.
 */
internal fun keysSpan(first: Int, wide: Int): KeysSpan {
    if (first + 12 * wide - 1 <= KEYS_TOP) return KeysSpan(wide, false)
    val octaves = maxOf(1, (KEYS_TOP - first) / 12)
    return KeysSpan(octaves, first + 12 * octaves <= KEYS_TOP)
}

/** The Scale layout's keys from [octaveStart]: the key's notes over an octave and the octave. */
internal fun scaleKeyNotes(octaveStart: Int, harmony: Harmony): List<Int> {
    val scale = if (harmony.scale == Scale.Off) Scale.Major else harmony.scale
    val root = if (harmony.scale == Scale.Off) 0 else Math.floorMod(harmony.root, 12)
    // REV-118: at the top of the range, the key's octave an octave lower rather than notes above Do8.
    val start = if (octaveStart + root + 12 > KEYS_TOP) octaveStart - 12 else octaveStart
    return scale.intervals.map { start + root + it } + (start + root + 12)
}

/** The highest note [layout]'s keys play at [octave] (what [PlayKeys] draws). */
internal fun playKeysTop(layout: KeyLayout, octave: Int, wideOctaves: Int, harmony: Harmony): Int {
    val first = 12 * (octave + 1)
    return when (layout) {
        KeyLayout.TwoOctaves -> keysSpan(first, wideOctaves).let { first + 12 * it.octaves - if (it.topC) 0 else 1 }
        KeyLayout.OneOctave -> first + 12
        KeyLayout.Scale -> scaleKeyNotes(first, harmony).max()
    }
}

/**
 * The keys to play, in the layout chosen above them: piano ([KeyLayout.TwoOctaves] wide, or one
 * octave from Do to Do with every note named) or the notes of the key only ([KeyLayout.Scale]).
 */
@Composable
internal fun PlayKeys(
    layout: KeyLayout,
    octave: Int,
    /** Octaves of the full piano (2 upright, 3 lying down). */
    wideOctaves: Int,
    harmony: Harmony,
    english: Boolean,
    onNoteOn: (Int, Float) -> Unit,
    onNoteOff: (Int) -> Unit,
    height: Dp,
    tag: String = "keyboard",
    keyTag: String = "key",
) = com.pocketstudio.ui.LeftToRight {
    val first = 12 * (octave + 1)
    when (layout) {
        // The Do keys are named, to find one's way on the keyboard.
        KeyLayout.TwoOctaves -> keysSpan(first, wideOctaves).let { span ->
            Keyboard(
                firstNote = first, octaves = span.octaves, onNoteOn = onNoteOn, onNoteOff = onNoteOff, height = height,
                harmony = harmony, tag = tag, keyTag = keyTag, topC = span.topC, label = { n -> if (n % 12 == 0) keyedNote(n, english, harmony) else null },
            )
        }
        KeyLayout.OneOctave -> Keyboard(
            firstNote = first, octaves = 1, onNoteOn = onNoteOn, onNoteOff = onNoteOff, height = height,
            harmony = harmony, tag = tag, keyTag = keyTag, topC = true, label = { n -> keyedNote(n, english, harmony) },
        )
        KeyLayout.Scale -> ScaleKeys(first, harmony, english, onNoteOn, onNoteOff, height, tag, keyTag)
    }
}

/** CMA-34: a key's name as the roll says it: spelt as the song's key writes it (« Mi♭ » in Do mineur), else the usual one. */
internal fun keyedNote(note: Int, english: Boolean, harmony: Harmony): String =
    if (harmony.scale == com.pocketstudio.model.Scale.Off) noteName(note, english) else harmony.noteName(note, english)

/**
 * Only the notes of the song's key, from its root to the root an octave up, as wide bars that
 * carry their name (GarageBand's "Scale" keyboard, Push's "In key"): no wrong note possible.
 * Without a key, the white keys (Do major).
 */
@Composable
private fun ScaleKeys(
    octaveStart: Int,
    harmony: Harmony,
    english: Boolean,
    onNoteOn: (Int, Float) -> Unit,
    onNoteOff: (Int) -> Unit,
    height: Dp,
    tag: String,
    keyTag: String,
) {
    val scale = if (harmony.scale == Scale.Off) Scale.Major else harmony.scale
    val root = if (harmony.scale == Scale.Off) 0 else Math.floorMod(harmony.root, 12)
    val notes = scaleKeyNotes(octaveStart, harmony)
    val key = Harmony(root, scale)
    Row(Modifier.fillMaxWidth().height(height).testTag(tag), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        notes.forEachIndexed { i, note ->
            ScaleKey(
                // Spelt as the key writes it (Mi♭ mineur: Sol♭, not Fa♯), as the chord pads name their chords.
                note = note, name = key.noteName(note, english), octave = com.pocketstudio.model.NoteNames.octave(note, english), degree = i + 1, isRoot = i == 0 || i == notes.lastIndex,
                onNoteOn = onNoteOn, onNoteOff = onNoteOff, modifier = Modifier.weight(1f).fillMaxHeight().testTag("${keyTag}_$note"),
            )
        }
    }
}

@Composable
private fun ScaleKey(
    note: Int,
    name: String,
    /** SYNTH-6 (SONS-28): the octave as the selector counts it (« Octave 3 » plays « Do 3 » in Do Ré Mi). */
    octave: Int,
    degree: Int,
    isRoot: Boolean,
    onNoteOn: (Int, Float) -> Unit,
    onNoteOff: (Int) -> Unit,
    modifier: Modifier,
) {
    var down by remember { mutableStateOf(false) }
    // C18T-04 (C18-live-26, C18-notes-01): the gesture outlives a change of track or of « Accords »: read at each touch.
    val playOn by rememberUpdatedState(onNoteOn)
    val playOff by rememberUpdatedState(onNoteOff)
    val shape = RoundedCornerShape(10.dp)
    // The root (the note the song turns around) in the accent colour, the others ivory.
    val base = if (isRoot) lerp(Neon.Cyan, Color.White, 0.55f) else Color(0xFFF2F2EE)
    val face = if (down) Neon.Cyan else base
    Box(
        modifier
            .then(if (down) Modifier.shadow(12.dp, shape, ambientColor = Neon.Cyan, spotColor = Neon.Cyan) else Modifier)
            .clip(shape)
            .background(Brush.verticalGradient(0f to lerp(face, Color.Black, 0.05f), 0.9f to face, 1f to lerp(face, Color.Black, 0.2f)))
            .border(1.dp, Color.Black.copy(alpha = 0.22f), shape)
            .playable("$name $octave", start = { onNoteOn(note, 0.8f) }, stop = { onNoteOff(note) })
            .pointerInput(note) {
                detectTapGestures(onPress = { at ->
                    down = true
                    // Let go on what played it, whatever changed meanwhile: no stuck note.
                    val release = playOff
                    playOn(note, (0.35f + 0.65f * at.y / size.height).coerceIn(0.2f, 1f))
                    try {
                        tryAwaitRelease()
                    } finally {
                        down = false
                        release(note)
                    }
                })
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        val ink = if (down) Neon.OnAccent else Color(0xFF3C4047)
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 8.dp)) {
            Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = ink, maxLines = 1, softWrap = false)
            Text("$degree", style = MaterialTheme.typography.labelSmall, color = ink.copy(alpha = 0.85f))
        }
    }
}
