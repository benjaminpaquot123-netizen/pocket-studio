package com.pocketstudio.app.ui

import com.pocketstudio.ui.pressScale
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.WholeWordsText

/**
 * Renames the open project where its name is (a long press on it in the top bar): a bar right
 * under it, the name selected and the keyboard up, ready to be typed over. OK or the keyboard's ✓
 * keeps it (one undo step); « Annuler » or Retour leaves it as it was. F01, SEA-83: Retour while typing only drops the
 * keyboard (the name typed stays); the next one closes the bar. Lot F31, SEA-63: a name typed and not kept is not lost
 * without a word: that Retour says so first (OK keeps it), and only the one after it closes the bar.
 */
@Composable
fun RenameProjectBar(current: String, onDone: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(TextFieldValue(current, selection = TextRange(0, current.length))) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    var typing by remember { mutableStateOf(false) }
    val parking = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    // The focus is parked on the bar itself (cleared, the window would hand it back to the field out of touch mode).
    var warned by remember { mutableStateOf(false) }
    val changed = name.text.isNotBlank() && name.text.trim() != current.trim()
    BackHandler {
        when {
            typing -> { keyboard?.hide(); runCatching { parking.requestFocus() } }
            changed && !warned -> warned = true
            else -> onDismiss()
        }
    }
    val ok = name.text.isNotBlank()
    Column(
        Modifier.fillMaxWidth().background(Neon.Surface)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 8.dp)
            .focusRequester(parking).focusTarget()
            .testTag("rename_project_bar"),
    ) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // n° 26 (seat F d): the limit said under the name (« 12/40 », then « 40 caractères au plus »), never a silent cut.
        NameField(
            name.text, { if (it != name.text) warned = false; name = TextFieldValue(it, TextRange(it.length)) }, ProjectCatalog.MAX_NAME, tr("Nom du morceau"),
            modifier = Modifier.weight(1f).focusRequester(focus).onFocusChanged { typing = it.hasFocus }.testTag("rename_project_field"),
            onDone = { if (ok) onDone(name.text) },
        )
        // DIALOG-97: in words. A second ✕ beside the field's own (« Effacer ») read as the same button.
        TextButton(
            onClick = onDismiss, contentPadding = PaddingValues(horizontal = 6.dp),
            modifier = Modifier.widthIn(max = 88.dp).testTag("rename_project_cancel"),
        ) { WholeWordsText(tr("Annuler"), maxLines = 1) }
        Button(
            onClick = { onDone(name.text) }, enabled = ok,
            colors = ButtonDefaults.buttonColors(containerColor = Neon.Cyan, contentColor = Neon.OnAccent),
            modifier = Modifier.pressScale(enabled = ok).testTag("rename_project_ok"),
        ) { Text(tr("OK")) }
    }
    if (warned && changed) {
        Text(
            tr("« %s » n'est pas encore gardé : OK pour le garder, Retour encore pour l'oublier.", name.text.trim()),
            style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.padding(top = 4.dp).testTag("rename_project_unsaved"),
        )
    }
    }
}
