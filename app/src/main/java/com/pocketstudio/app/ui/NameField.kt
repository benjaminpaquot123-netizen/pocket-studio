package com.pocketstudio.app.ui

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.filled.Clear
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.takeWhole
import com.pocketstudio.ui.Neon

/**
 * A name to type over (a project, a track, a part): Audit ultra round 1, n° 26 (seats E b, F d).
 * - The name is selected whenever the field takes the focus, so what is typed replaces it (« Audio 1Chitarra »).
 * - Its limit is said before anything is cut: « 12/40 » under it, then « 40 caractères au plus » once reached
 *   (« rythme » became « rythm » without a word).
 * - [autoFocus] (DIALOG-43): a window opened only to type a name gives it the focus at once, so the keyboard comes up
 *   and the first letter typed replaces the name, without a touch on the field first.
 */
@Composable
fun NameField(
    name: String,
    onName: (String) -> Unit,
    max: Int,
    label: String,
    modifier: Modifier = Modifier,
    onDone: (() -> Unit)? = null,
    autoFocus: Boolean = false,
) {
    val focus = remember { FocusRequester() }
    val typeAgain = keyboardBack(focus)
    // The keyboard too: the focus alone does not bring it up on every phone.
    if (autoFocus) LaunchedEffect(Unit) {
        runCatching { focus.requestFocus() }
        // Asked before the field has begun to take the typing, the keyboard's coming is forgotten.
        repeat(2) { androidx.compose.runtime.withFrameNanos { } }
        runCatching { typeAgain() }
    }
    var field by remember { mutableStateOf(TextFieldValue(name, TextRange(0, name.length))) }
    if (field.text != name) field = TextFieldValue(name, TextRange(name.length))
    // The focus just came (a touch on the field): the touch's own cursor does not undo the selection.
    var focusing by remember { mutableStateOf(false) }
    // REV-230 m5: only the touch's own cursor, right with the focus, is swallowed; a focus without a touch (keyboard,
    // TalkBack) forgets it soon, so the user's first cursor move is kept.
    FocusSettles(focusing) { focusing = false }
    var full by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = field,
        onValueChange = { v ->
            // The touch's cursor only (relecture tour 1, mineur: a CJK or Korean keyboard's first
            // composition, same text, was swallowed with it).
            if (focusing && v.text == field.text && v.composition == null) {
                focusing = false
                return@OutlinedTextField
            }
            focusing = false
            full = v.text.length >= max
            // Cut on whole letters (an emoji's pair, a letter and its sign never split).
            val kept = if (v.text.length > max) v.text.takeWhole(max).let { TextFieldValue(it, TextRange(it.length)) } else v
            field = kept
            if (kept.text != name) onName(kept.text)
        },
        singleLine = true,
        label = { Text(label) },
        trailingIcon = clearButton(field.text) { field = TextFieldValue(""); full = false; onName(""); typeAgain() },
        supportingText = {
            Text(
                if (full) tr("%d caractères au plus", max) else "${field.text.length}/$max",
                color = if (full) Neon.Amber else Neon.TextSecondary,
            )
        },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = if (onDone != null) ImeAction.Done else ImeAction.Default),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        modifier = modifier.focusRequester(focus).onFocusChanged { f ->
            if (f.isFocused) {
                field = field.copy(selection = TextRange(0, field.text.length))
                focusing = true
            }
        },
    )
}

/**
 * Audit ultra round 2, n° 26 (seat B c « Nom du son », back from round 1): every field that holds a
 * name or a number to type over (a kept sound, my sound, the song to share, a part's bars) is this
 * one: what it holds is selected when it takes the focus, so what is typed replaces it
 * (« Mon son 1Pluie » before). [value] in, the text typed out ([onValueChange], free to cut it).
 */
@Composable
fun SelectAllTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    supportingText: (@Composable () -> Unit)? = null,
) {
    val focus = remember { FocusRequester() }
    val typeAgain = keyboardBack(focus)
    var field by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    if (field.text != value) field = TextFieldValue(value, TextRange(value.length))
    // The focus just came (a touch on the field): the touch's own cursor does not undo the selection.
    var focusing by remember { mutableStateOf(false) }
    // REV-230 m5: only the touch's own cursor, right with the focus, is swallowed; a focus without a touch (keyboard,
    // TalkBack) forgets it soon, so the user's first cursor move is kept.
    FocusSettles(focusing) { focusing = false }
    OutlinedTextField(
        value = field,
        onValueChange = { v ->
            // The touch's cursor only (a CJK or Korean keyboard's first composition, same text, goes through).
            if (focusing && v.text == field.text && v.composition == null) {
                focusing = false
                return@OutlinedTextField
            }
            focusing = false
            field = v
            if (v.text != value) onValueChange(v.text)
        },
        enabled = enabled,
        singleLine = singleLine,
        label = label,
        trailingIcon = if (enabled) clearButton(field.text) { field = TextFieldValue(""); onValueChange(""); typeAgain() } else null,
        supportingText = supportingText,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier.focusRequester(focus).onFocusChanged { f ->
            if (f.isFocused) {
                field = field.copy(selection = TextRange(0, field.text.length))
                focusing = true
            }
        },
    )
}

/**
 * Audit ultra round 3, n° 16 (seat D b, « Proje adı »: a second touch on the field put the cursor after the name, the new
 * one went behind it, « aucun moyen simple d'effacer »): ✕ at the end of every name field empties it in one touch.
 */
private fun clearButton(text: String, clear: () -> Unit): (@Composable () -> Unit)? =
    if (text.isEmpty()) null else ({
        androidx.compose.material3.IconButton(onClick = clear, modifier = Modifier.testTag("name_clear")) {
            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.Clear, contentDescription = tr("Effacer"))
        }
    })

/** T12-36: ✕ empties the field to type another name, so the field takes the focus and the keyboard comes up with it. */
@Composable
private fun keyboardBack(focus: FocusRequester): () -> Unit {
    val keyboard = LocalSoftwareKeyboardController.current
    return {
        runCatching { focus.requestFocus() }
        keyboard?.show()
    }
}

/** How long after a focus the touch's own cursor may still come (it comes in the same frames). */
private const val TOUCH_CURSOR_MS = 300L

@Composable
private fun FocusSettles(focusing: Boolean, settle: () -> Unit) {
    LaunchedEffect(focusing) {
        if (focusing) {
            kotlinx.coroutines.delay(TOUCH_CURSOR_MS)
            settle()
        }
    }
}
