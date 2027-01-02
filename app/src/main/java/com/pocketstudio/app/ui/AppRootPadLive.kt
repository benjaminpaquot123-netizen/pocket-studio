package com.pocketstudio.app.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.only
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.rhythm.recordOntoLivePad
import com.pocketstudio.app.rhythm.restoreSongVersionOrSay
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.ScaledAlertDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

// Pad Live: its page, its microphone, the pads sent to it. Out of AppRoot.kt (lot decoupe-approot).

/** C18-live-119: Pad Live left: the take of what is played ends and waits in its window, as ● would do, and the Live's own too. V2-093: so does the challenge's tempo. */
internal fun leavePadLive(rhythmVm: RhythmViewModel) {
    rhythmVm.padLive.challenge.giveTempoBack()
    rhythmVm.padLive.played.endForCut()
    rhythmVm.leaveLiveEndingTake()
}

/**
 * V1-090: drum pad [lane]'s sound on the first empty live pad, [say] told what happens: its own file as it is, else the
 * kit's sound made into one, as the library puts it.
 */
internal fun drumPadToLive(
    vm: RhythmViewModel, library: com.pocketstudio.app.library.SoundLibraryViewModel, scope: kotlinx.coroutines.CoroutineScope, lane: Int,
    say: (String) -> Unit,
) {
    val p = vm.project.value
    val sample = p.drums.lanes.getOrNull(lane)?.sample
    val name = com.pocketstudio.app.rhythm.padName(p, lane)
    val pads = 0 until com.pocketstudio.model.LivePads.MAX
    fun already(pad: Int) = say(tr("« %1\$s » est déjà sur le pad %2\$s : pas de copie.", name, com.pocketstudio.app.padlive.padName(pad)))
    fun full() = say(tr("Les 16 pads live sont pris : vides-en un dans Live › Pads."))
    fun done(pad: Int) = say(tr("« %1\$s » est sur le pad %2\$s.", name, com.pocketstudio.app.padlive.padName(pad)))
    val free = pads.firstOrNull { p.live.at(it) == null }
    if (sample != null) {
        pads.firstOrNull { p.live.at(it)?.file == sample.file }?.let { return already(it) }
        val pad = free ?: return full()
        vm.liveFromDrumPad(pad, lane)
        return done(pad)
    }
    val stored = com.pocketstudio.app.rhythm.DrumKitInfo.names[lane]
    // The name alone does not make it the kit's sound: what the pad holds is read once the kit's is there.
    val named = pads.filter { p.live.at(it)?.name == stored }
    if (free == null && named.isEmpty()) return full()
    if (!com.pocketstudio.engine.NativeEngine.isAvailable) return say(tr("Ce son n'a pas pu être lu."))
    if (free != null) say(tr("%1\$s vers le pad %2\$s…", name, com.pocketstudio.app.padlive.padName(free)))
    var read = false
    var unread: kotlinx.coroutines.Job? = null
    library.use(com.pocketstudio.app.library.SoundRef.Kit(lane)) { pcm ->
        read = true
        unread?.cancel()
        scope.launch {
            val live = vm.project.value.live
            val same = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                named.firstOrNull { i -> live.at(i)?.let { c -> runCatching { vm.padSamples.read(c.file).data.contentEquals(pcm.data) }.getOrDefault(false) } == true }
            }
            if (same != null) return@launch already(same)
            val pad = pads.firstOrNull { vm.project.value.live.at(it) == null } ?: return@launch full()
            if (!vm.placeOnLivePad(pad, pcm, stored, oneShot = true)) return@launch say(tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
            // Said once it is there, or why it is not (a full phone).
            val end = vm.sampleTask.first { vm.project.value.live.at(pad) != null || it !is com.pocketstudio.app.rhythm.SampleTask.Busy }
            if (vm.project.value.live.at(pad) != null) done(pad)
            else say((end as? com.pocketstudio.app.rhythm.SampleTask.Failed)?.message ?: tr("Ce son n'a pas pu être lu."))
        }
    }
    // The library calls back only with the sound: not readable, it says so on its own page, not open here.
    if (!read) unread = scope.launch {
        val words = tr("Ce son n'a pas pu être lu.")
        library.packs.first { words in it.message.orEmpty() }
        say(words)
    }
}

/**
 * « Enregistrer » on a pad of the Live: the permission first when it is missing ([refused] without it), then the count,
 * over the pad's sheet (which hides the page's own line), with « Annuler ».
 */
@Composable
internal fun rememberLivePadMic(vm: RhythmViewModel, refused: () -> Unit): (Int) -> Unit {
    val context = LocalContext.current
    // The pad waits here while the permission is asked.
    var asked by rememberSaveable { mutableIntStateOf(-1) }
    var counting by rememberSaveable { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted && asked >= 0) counting = vm.recordOntoLivePad(asked) else if (!granted) refused()
    }
    if (counting) {
        val count = vm.sampleTask.collectAsStateWithLifecycle().value as? SampleTask.Busy
        LaunchedEffect(count == null) { if (count == null) counting = false }
        if (count != null) ScaledAlertDialog(
            onDismissRequest = vm::cancelResample,
            properties = androidx.compose.ui.window.DialogProperties(dismissOnClickOutside = false),
            modifier = Modifier.testTag("live_count"),
            text = { Text(count.message, style = MaterialTheme.typography.titleLarge) },
            confirmButton = { TextButton(onClick = vm::cancelResample, modifier = Modifier.testTag("live_count_cancel")) { Text(tr("Annuler")) } },
        )
    }
    return { pad ->
        asked = pad
        if (hasMic(context)) counting = vm.recordOntoLivePad(pad) else permission.launch(Manifest.permission.RECORD_AUDIO)
    }
}

/**
 * The live pads on the whole screen (from Morceau or the Live page's Pads), with the Live page's
 * effects sliding in: the same state, the same gestures as there.
 */
@Composable
internal fun LivePadsRoute(
    vm: RhythmViewModel,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    close: () -> Unit,
    openEffects: (Int) -> Unit,
    padsActions: com.pocketstudio.app.session.LivePadsActions,
) = LiveStateHost(vm, lifecycleOwner, liveEditing = null) { ui, pads ->
    val columns = com.pocketstudio.app.live.liveColumnsOf(ui.project)
    val tracks = columns.map { it.name to it.color }
    val actions = liveActionsOf(vm, back = close, openEffects = openEffects)
    val fx = rememberSaveable(saver = com.pocketstudio.app.live.LiveFxState.Saver) { com.pocketstudio.app.live.LiveFxState() }
    var versionsOpen by rememberSaveable { mutableStateOf(false) }
    var tempoOpen by rememberSaveable { mutableStateOf(false) }
    com.pocketstudio.app.session.LivePadsFullScreen(
        pads, padsActions, close,
        tempoBpm = ui.project.tempoBpm, beatsPerBar = ui.project.beatsPerBar, playing = ui.playing, clockOf = ui.clockOf,
        colorOf = { i, clip -> com.pocketstudio.app.session.livePadColor(clip, i, tracks) },
        // ▶ means the same as on the Live page: the scene shown, not the song.
        togglePlay = { if (ui.playing) vm.togglePlay() else vm.launchRow(ui.project.scene) },
        effects = { m -> com.pocketstudio.app.live.LiveFx(ui, columns, actions, m, fx) },
        // The Live take from here too: the pads played are kept with it.
        record = { com.pocketstudio.app.live.RecordButton(ui.take, actions.record) },
        banner = { com.pocketstudio.app.live.TakeBanner(ui, actions, showReady = false, openVersions = { versionsOpen = true }) },
        // Lot 4a: « − 113 + » always at hand; the figure opens the tempo sheet, everything follows live.
        tempo = com.pocketstudio.app.session.StageTempo(nudge = vm::nudgeTempo, open = { tempoOpen = true }),
    )
    if (tempoOpen) {
        LaunchedEffect(Unit) { vm.beginTempoSheet() }
        TempoSheet(ui.project.tempoBpm, TempoActions(set = vm::setSheetTempo, tap = vm::tapSheetTempo, lead = ui.project.tempoLead, backToLead = vm::backToLeadTempo), onClose = { tempoOpen = false })
    }
    if (versionsOpen) {
        com.pocketstudio.app.record.SongVersionsSheet(
            ui.project,
            com.pocketstudio.app.record.SongVersionsActions(restore = { versionsOpen = false; vm.restoreSongVersionOrSay(it) }, drop = vm::dropSongVersion, close = { versionsOpen = false }),
        )
    }
}
