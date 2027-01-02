package com.pocketstudio.app.ui

import android.content.res.Configuration
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.fadingEdges
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

// The tab Audio: its pages, « Générer », the tuner. Out of AppRoot.kt (lot decoupe-approot).

@Composable
@NonRestartableComposable
internal fun ColumnScope.SimpleAudioHead(shell: Shell, inPage: Boolean = false) {
    val trail = shell.trail
    val audioPage by shell.audioPageState
    // Lot REP-PAGE-AUDIO: in very big letters « Ma voix » draws it itself, at the top of what scrolls.
    if (!inPage && audioPage == 0 && voicePageScrollsWhole()) return
    val go = shell.go
    val trailBack = shell.trailBack
    val guideTakesBack = shell.guideTakesBack
    // --- as it was in AppRoot()
    // Audit final (03 G4, 05, 08): the page asked for (« Ma voix » too, it used to be
    // forced to the Remix), alone, and back to the song.
    // T17-14, T17-15: « Ma voix » gives back the screen it was opened from, else home; the Remix, the song.
    val backLabel = if (audioPage == 1) tr("Mon morceau") else trail.last?.label ?: tr("Accueil")
    val audioBack = { if (audioPage == 1) { trail.clear(); go(AppTab.Morceau) } else trailBack() }
    androidx.activity.compose.BackHandler(enabled = !guideTakesBack, onBack = audioBack)
    // The title goes under the way back when they do not fit side by side (one letter a line at 200 % before), 12 dp from
    // the edge as the page's words; the button stands 8 dp before that, as it always did.
    val before = Modifier.layout { button, room ->
        val out = 8.dp.roundToPx()
        val placed = button.measure(room.copy(maxWidth = room.maxWidth + out))
        layout(placed.width - out, placed.height) { placed.placeRelative(-out, 0) }
    }
    FlowRow(Modifier.fillMaxWidth().background(Neon.Surface).padding(start = 12.dp, end = 4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = audioBack, modifier = before.heightIn(min = 48.dp).testTag("remix_back")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(" " + backLabel)
        }
        Text(
            simpleAudioTitle(audioPage), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Neon.Cyan,
            modifier = Modifier.testTag("simple_audio_title"),
        )
    }
}

@Composable
@NonRestartableComposable
internal fun ColumnScope.AudioPages(shell: Shell) {
    val trail = shell.trail
    var audioPage by shell.audioPageState
    val trailBack = shell.trailBack
    val tutoFolded = shell.tutoFolded
    val guideTakesBack = shell.guideTakesBack
    // --- as it was in AppRoot()
    // Owner (2026-10-29): opened from elsewhere in the project, the Remix shows its way back there.
    val from = trail.last
    // REP-TUTO-6: in the biggest letters the way back stands beside the pages, not over them: the bars left the tracks no height.
    val beside = from != null && barsTakeThePage()
    if (from != null) androidx.activity.compose.BackHandler(enabled = !guideTakesBack && !tutoFolded, onBack = trailBack)
    if (from != null && !beside) {
        TextButton(onClick = trailBack, modifier = Modifier.heightIn(min = 48.dp).testTag("remix_back")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(" " + from.label)
        }
    }
    // Scrollable: whole words on a small phone or with big text (never "Remi/x").
    // Tour 6, R19 (seats B a 21, G a 12: « Générer » cut at the edge, no sign the row went on): the edge
    // where pages wait fades and shows « › » (« ‹ » before), gone once that end is in view.
    val pagesScroll = androidx.compose.foundation.rememberScrollState()
    if (!com.pocketstudio.app.remix.cutOnScreen.value) Row(Modifier.fillMaxWidth().background(Neon.Surface), verticalAlignment = Alignment.CenterVertically) {
        if (from != null && beside) androidx.compose.material3.IconButton(onClick = trailBack, modifier = Modifier.size(48.dp).testTag("remix_back")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour") + ", " + from.label, modifier = Modifier.size(24.dp))
        }
        Box(Modifier.weight(1f)) {
        // (The same row as before, « Secondary » being the one that takes its scroll's state.)
        BarLetters(cap = barsTakeThePage()) {
        androidx.compose.material3.SecondaryScrollableTabRow(
            selectedTabIndex = audioPage, modifier = Modifier.fadingEdges(pagesScroll), scrollState = pagesScroll,
            containerColor = Neon.Surface, contentColor = Neon.Cyan, edgePadding = 8.dp,
        ) {
            listOf(tr("Pistes audio"), tr("Remix"), tr("Accordeur"), tr("Générer")).forEachIndexed { i, label ->
                Tab(selected = audioPage == i, onClick = { audioPage = i }, text = { Text(label, maxLines = 1, softWrap = false) }, modifier = Modifier.testTag("audio_page_$i"))
            }
        }
        }
        if (pagesScroll.canScrollForward) MoreAside(forward = true, Modifier.align(Alignment.CenterEnd).testTag("audio_pages_more"))
        if (pagesScroll.canScrollBackward) MoreAside(forward = false, Modifier.align(Alignment.CenterStart).testTag("audio_pages_before"))
        }
    }
}

/**
 * REP-TUTO-6: a phone upright, the interface at 130 % and the phone's letters at 200 %: the bars of the Mode complet are
 * taller than what they leave, and « Enregistrer » could not be reached on the voice's page.
 */
@Composable
internal fun barsTakeThePage(): Boolean =
    LocalConfiguration.current.orientation != Configuration.ORIENTATION_LANDSCAPE &&
        LocalDensity.current.fontScale * com.pocketstudio.ui.LocalUiScale.current.coerceAtLeast(1f) > BARS_LETTERS

private const val BARS_LETTERS = 2.2f

/** The bars' letters there, as the notice's: [most] times their usual size at most, the interface's size counted. */
@Composable
internal fun BarLetters(cap: Boolean, most: Float = 1.6f, content: @Composable () -> Unit) {
    val d = LocalDensity.current
    val font = if (cap) minOf(d.fontScale, most / com.pocketstudio.ui.LocalUiScale.current.coerceAtLeast(1f)) else d.fontScale
    androidx.compose.runtime.CompositionLocalProvider(LocalDensity provides androidx.compose.ui.unit.Density(d.density, font), content = content)
}

@Composable
@NonRestartableComposable
internal fun ColumnScope.GeneratePage(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val generateVm = shell.generateVm
    // --- as it was in AppRoot()
    val installed by generateVm.installed.collectAsStateWithLifecycle()
    val download by generateVm.download.collectAsStateWithLifecycle()
    val genState by generateVm.state.collectAsStateWithLifecycle()
    val prompt by generateVm.prompt.collectAsStateWithLifecycle()
    val seconds by generateVm.seconds.collectAsStateWithLifecycle()
    val generated by generateVm.result.collectAsStateWithLifecycle()
    val previewPlaying by generateVm.playing.collectAsStateWithLifecycle()
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    val transport by rhythmVm.transport.collectAsStateWithLifecycle()
    val task by rhythmVm.sampleTask.collectAsStateWithLifecycle()
    DisposableEffect(Unit) {
        generateVm.visible = true
        onDispose {
            generateVm.visible = false
            generateVm.stopPreview()
        }
    }
    com.pocketstudio.app.generate.GenerateScreen(
        com.pocketstudio.app.generate.GenerateUi(
            installed, download, genState, prompt, seconds,
            result = generated?.name,
            resultSeconds = generated?.pcm?.seconds ?: 0.0,
            playing = previewPlaying,
            projectBpm = project.tempoBpm.roundToInt(),
            selectedPad = transport.selectedPad,
            placeTask = when (val t = task) {
                is SampleTask.Busy -> t.message
                is SampleTask.Failed -> t.message
                else -> null
            },
        ),
        com.pocketstudio.app.generate.GenerateActions(
            download = generateVm::downloadModel,
            cancelDownload = generateVm::cancelDownload,
            setPrompt = generateVm::setPrompt,
            setSeconds = generateVm::setSeconds,
            generate = generateVm::generate,
            cancel = generateVm::cancel,
            dismissError = generateVm::dismissError,
            play = generateVm::play,
            stop = generateVm::stopPreview,
            toPad = { generated?.let { rhythmVm.placeOnPad(it.pcm, it.name) } },
            toLive = { generated?.let { rhythmVm.placeOnLive(it.pcm, it.name) } },
            toAudioTrack = { generated?.let { rhythmVm.placeOnAudioTrack(it.pcm, it.name) } },
            discard = generateVm::discard,
            removeModel = generateVm::removeModel,
        ),
    )
}

@Composable
@NonRestartableComposable
internal fun ColumnScope.TunerPage(shell: Shell) {
    val context = shell.context
    val rhythmVm = shell.rhythmVm
    val lifecycleOwner = shell.lifecycleOwner
    var permissionHelp by shell.permissionHelpState
    // --- as it was in AppRoot()
    val reading by rhythmVm.tuner.collectAsStateWithLifecycle()
    val micOk by rhythmVm.tunerMic.collectAsStateWithLifecycle()
    val settings by SettingsStore.state.collectAsStateWithLifecycle()
    var granted by remember { mutableStateOf(hasMic(context)) }
    // Back from the device's settings (« Autoriser le micro » there): read again.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = hasMic(context) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        if (!it) permissionHelp = MIC_REFUSED
    }
    if (granted) {
        LaunchedEffect(Unit) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { rhythmVm.runTuner() }
        }
        com.pocketstudio.app.analysis.TunerView(reading, micOk, settings.englishNotes)
    } else {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(tr("L'accordeur écoute le micro : autorise-le pour t'accorder."))
            Button(onClick = { ask.launch(Manifest.permission.RECORD_AUDIO) }) { Text(tr("Autoriser le micro")) }
        }
    }
}
