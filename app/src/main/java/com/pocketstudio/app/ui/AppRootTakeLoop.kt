package com.pocketstudio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon

// The line over a take that loops. Out of AppRoot.kt (lot decoupe-approot).

/** The line of a one-bar loop grown to four by the take under way; [top]: the top bar's end, in pixels. */
@Composable
private fun TakeLoopLine(rhythmVm: RhythmViewModel, landscape: Boolean, top: () -> Int) {
    // Lot C01 (SONS-48): the four bars' line floats over the page's top, under the top bar: in the top bar it made the
    // page shorter at the take's start, and the keys moved under the finger.
    val loopGrown by rhythmVm.takeLoopGrown.collectAsStateWithLifecycle()
    val loopSong by rhythmVm.takeLoopSong.collectAsStateWithLifecycle()
    // Lot C10 (SONS-51): the line speaks of the take under way; once it is finished, the line goes.
    val loopTaking by rhythmVm.recording.collectAsStateWithLifecycle()
    if (loopGrown && loopTaking) {
        // Said where the eyes are during the count-in, without a window in front of the keys.
        // At least the tracks row it lies over, so no edge of it shows under the line.
        Row(
            Modifier.offset { androidx.compose.ui.unit.IntOffset(0, top()) }.fillMaxWidth().heightIn(min = 56.dp).background(Neon.Surface).windowInsetsPadding(SIDE_INSETS).padding(start = 12.dp, end = 4.dp).testTag("take_loop_grown"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(
                    // Lot C10 (SONS-51): the same plain words in Simple and Pro, without « ↶ » (↶ Annuler still gives the one bar back).
                    tr("Tu as 4 mesures pour jouer ta mélodie, puis elle recommence."),
                    style = MaterialTheme.typography.bodySmall, maxLines = if (landscape) 2 else 4, overflow = TextOverflow.Ellipsis,
                )
                // T12-68: the melody is longer now, and the song's parts that play it with it: said, never silently (SONS-51: no « boucle »).
                Text(
                    tr("Ta mélodie dure maintenant 4 mesures.") + if (loopSong) " " + tr("Les parties du morceau qui la jouent s'allongent aussi.") else "",
                    style = MaterialTheme.typography.bodySmall, color = Neon.Amber, maxLines = if (landscape) 2 else 4, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("take_loop_longer"),
                )
            }
            TextButton(onClick = rhythmVm::dismissTakeLoop) { Text(tr("Compris")) }
        }
    }
}

@Composable
@NonRestartableComposable
internal fun ColumnScope.TakeStrip(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val tab by shell.tabState
    // --- as it was in AppRoot()
    // A take started from the top bar on a tab without its own record bar: its count-in, its
    // counter and the choice after it (Garder, Remettre en rythme, Refaire), under the bar.
    // A take that ended with nothing played, on a tab without its own record bar: said here.
    val stripEmpty by rhythmVm.takeEmpty.collectAsStateWithLifecycle()
    if (stripEmpty && tab !in RECORD_BAR_TABS) {
        Text(
            tr("Rien n'a été joué pendant la prise."), style = MaterialTheme.typography.bodySmall, color = Neon.Amber,
            modifier = Modifier.fillMaxWidth().background(Neon.Surface).windowInsetsPadding(SIDE_INSETS).padding(horizontal = 12.dp, vertical = 6.dp).testTag("take_empty"),
        )
    }
    val stripTake by rhythmVm.noteTake.collectAsStateWithLifecycle()
    if (stripTake != null && tab !in RECORD_BAR_TABS) {
        val source = stripTake?.source ?: takeSourceOf(tab)
        com.pocketstudio.app.record.RecordBar(
            com.pocketstudio.app.record.recordBarUi(rhythmVm, tr("Enregistrer"), source),
            com.pocketstudio.app.record.recordBarActions(rhythmVm, source),
            modifier = Modifier.windowInsetsPadding(SIDE_INSETS).padding(horizontal = 8.dp, vertical = 4.dp),
            compact = true,
        )
    }
}

@Composable
@NonRestartableComposable
internal fun BoxScope.TakeLoopOver(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val landscape = shell.landscape
    val showLive = shell.showLive
    val showTimeline by shell.showTimelineState
    val showLivePads by shell.showLivePadsState
    val topBarEnd by shell.topBarEndState
    // --- as it was in AppRoot()
    if (!showLive && !showTimeline && !showLivePads) TakeLoopLine(rhythmVm, landscape, top = { topBarEnd })
}
