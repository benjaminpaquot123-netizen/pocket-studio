package com.pocketstudio.app.export.video

import com.pocketstudio.ui.ScaledBottomSheet

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pocketstudio.app.export.WavExporter
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.videoWindowClosed
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.video.VideoLevels
import com.pocketstudio.model.video.VideoPlan
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.fadingEdges
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sin

/** What the video sheet shows: the part the 30 seconds are about, a picture of the video, the run. */
data class VideoSheetUi(
    /** The part the video is centred on (« Drop »), or null for a loop. */
    val part: String?,
    val seconds: Double,
    val run: VideoExportUi = VideoExportUi(),
    val preview: ImageBitmap? = null,
    /** The song's parts as chips (« 2. Couplet »), empty for a loop; [chosen] is the one shown. */
    val parts: List<String> = emptyList(),
    val chosen: Int = -1,
    /** The part where the voice is first heard (-1: none), marked « ta voix ». */
    val voicePart: Int = -1,
    /** The length chosen, in seconds (the video is shorter when the song is). */
    val length: Int = VideoPlan.SECONDS.toInt(),
)

class VideoSheetActions(
    val create: () -> Unit = {},
    val cancel: () -> Unit = {},
    val share: () -> Unit = {},
    val again: () -> Unit = {},
    val close: () -> Unit = {},
    val choosePart: (Int) -> Unit = {},
    val chooseSeconds: (Int) -> Unit = {},
)

/**
 * A still of the video before it is made: the image a second into the chosen part, its waveform
 * drawn from a made-up level (the real one needs the sound).
 */
fun previewFrame(plan: VideoPlan, renderer: (VideoPlan, VideoLevels.Levels) -> VideoFrameRenderer = { p, l -> VideoFrameRenderer(p, l) }): android.graphics.Bitmap {
    val n = plan.videoFrames.coerceAtLeast(1)
    val rms = FloatArray(n) { i -> (0.18f + 0.12f * sin(i * 0.9f) * sin(i * 0.13f)).coerceIn(0.02f, 1f) }
    val peak = FloatArray(n) { rms[it] * 2.2f }
    val at = plan.sections.firstOrNull { it.start > 0.0 }?.let { ((it.start + 1.0) * plan.fps).toInt() } ?: plan.fps
    return renderer(plan, VideoLevels.Levels(rms, peak)).frame(at.coerceIn(0, n - 1))
}

/** « Vidéo pour les réseaux » as a bottom sheet over the app. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoSheet(ui: VideoSheetUi, actions: VideoSheetActions) {
    // While the video is being made the sheet stays: a swipe would hide the progress, not stop it. REP-V1-GRAVES
    // (V1-002): the refusal is the sheet's own. Material hides a sheet before it asks to close it: refused only in
    // onDismissRequest, the sheet stayed there unseen and took every touch.
    val running by rememberUpdatedState(ui.run.running)
    val mayMove = remember { { to: SheetValue -> to != SheetValue.Hidden || !running } }
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = mayMove)
    ScaledBottomSheet(onDismissRequest = { if (!ui.run.running) actions.close() }, sheetState = state, containerColor = Neon.Surface) {
        VideoSheetContent(ui, actions)
    }
}

@Composable
fun VideoSheetContent(ui: VideoSheetUi, actions: VideoSheetActions, modifier: Modifier = Modifier) {
    val run = ui.run
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 12.dp)
            .navigationBarsPadding().testTag("video_sheet"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Vidéo pour les réseaux"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = actions.close, enabled = !run.running, modifier = Modifier.testTag("video_close")) {
                Icon(Icons.Filled.Close, contentDescription = tr("Fermer"), tint = Neon.TextSecondary)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
            // The picture, at the video's own proportions.
            Box(
                Modifier.width(112.dp).aspectRatio(9f / 16f).clip(RoundedCornerShape(12.dp)).background(Neon.Background)
                    .border(1.dp, Neon.Outline, RoundedCornerShape(12.dp)).testTag("video_preview"),
                contentAlignment = Alignment.Center,
            ) {
                ui.preview?.let { Image(it, contentDescription = tr("Aperçu de la vidéo"), contentScale = ContentScale.Crop) }
                    ?: Icon(Icons.Filled.Movie, contentDescription = null, tint = Neon.TextSecondary, modifier = Modifier.size(36.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    if (ui.part != null) tr("%d secondes autour de « %s »", Math.round(ui.seconds).toInt(), ui.part)
                    else tr("%d secondes de ta partie en boucle", Math.round(ui.seconds).toInt()),
                    style = MaterialTheme.typography.titleSmall, color = Neon.Cyan, modifier = Modifier.testTag("video_part"),
                )
                Text(
                    tr("En vertical (9:16) pour les stories, TikTok ou Reels : la forme d'onde, le nom des parties, ton titre."),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(tr("Une copie va dans Films › BenStudio."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            }
        }
        // Which part, and how long (before it is made).
        if (!run.running && run.file == null) {
            val chip = com.pocketstudio.ui.pillColors()
            if (ui.parts.isNotEmpty()) {
                Text(tr("Quelle partie ?"), style = MaterialTheme.typography.bodyMedium)
                // V1-217: another length moves the video to another part: the row slides so that the part lit is in sight.
                val row = rememberScrollState()
                val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
                var lit by remember { mutableStateOf(0 to 0) }
                val edge = with(androidx.compose.ui.platform.LocalDensity.current) { 28.dp.roundToPx() }
                LaunchedEffect(ui.chosen, ui.length, lit, row.viewportSize) {
                    val (left, right) = lit
                    val room = row.viewportSize
                    if (right > left && room > 0) when {
                        left - edge < row.value -> row.animateScrollTo((left - edge).coerceAtLeast(0))
                        right + edge > row.value + room -> row.animateScrollTo(minOf(right + edge - room, left))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fadingEdges(row).horizontalScroll(row).testTag("video_parts")) {
                    ui.parts.forEachIndexed { i, label ->
                        FilterChip(
                            selected = i == ui.chosen, onClick = { actions.choosePart(i) },
                            label = { Text(if (i == ui.voicePart) tr("%s · ta voix", label) else label) }, colors = chip,
                            modifier = if (i != ui.chosen) Modifier else Modifier.onPlaced {
                                // From the row's start: its right end in Arabic.
                                val x = it.positionInParent().x.toInt()
                                val left = if (rtl) (it.parentLayoutCoordinates?.size?.width ?: 0) - x - it.size.width else x
                                lit = left to left + it.size.width
                            },
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.testTag("video_lengths")) {
                VideoPlan.LENGTHS.forEach { sec ->
                    FilterChip(selected = sec == ui.length, onClick = { actions.chooseSeconds(sec) },
                        label = { Text(tr("%d s", sec)) }, colors = chip)
                }
            }
        }
        when {
            run.running -> {
                // DIALOG-104: a whole sentence with how far it is, up to 100 % (floored: 100 % only once it is all done).
                val pct = kotlin.math.floor(run.progress.coerceIn(0f, 1f) * 100f + 1e-3f).toInt()
                val sound = run.stage == VideoExportUi.Stage.Sound
                Text(
                    if (sound) tr("Je fabrique le son de ta vidéo : %d %%.", pct) else tr("Je monte les images de ta vidéo : %d %%.", pct),
                    style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("video_stage"),
                )
                // The short stage name stays the bar's spoken label.
                val stage = if (sound) tr("Fabrication du son…") else tr("Images et compression…")
                LinearProgressIndicator(
                    progress = { run.progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).testTag("video_progress").semantics { contentDescription = stage },
                    color = Neon.Acid, trackColor = Neon.SurfaceHigh,
                )
                OutlinedButton(onClick = actions.cancel, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("video_cancel")) { Text(tr("Annuler")) }
            }
            run.file != null -> {
                Text(tr("Ta vidéo est prête."), style = MaterialTheme.typography.bodyMedium, color = Neon.Acid, modifier = Modifier.testTag("video_done"))
                Button(onClick = actions.share, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("video_share")) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("  " + tr("Partager la vidéo"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = actions.again, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("video_again")) { Text(tr("En refaire une")) }
            }
            else -> {
                run.error?.let { Text(it, color = Neon.RedText, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("video_error")) }
                Button(onClick = actions.create, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("video_create")) {
                    Icon(Icons.Filled.Movie, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("  " + tr("Créer la vidéo"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(tr("Moins d'une minute, en général."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            }
        }
    }
}

/** The song's parts as the chips say them, each with its moment (V1-222): « 2. Couplet · 0:12 ». */
internal fun videoPartLabels(p: com.pocketstudio.model.Project): List<String> =
    com.pocketstudio.model.video.VideoPlanner.partStarts(p).mapIndexed { i, at -> videoPartName(p, i) + " · " + com.pocketstudio.app.export.shareClock(at.toInt()) }

/** « 2. Couplet »: the part [i] of the song, as « Mes fichiers » names the video about it (V1-193). */
private fun videoPartName(p: com.pocketstudio.model.Project, i: Int): String =
    "${i + 1}. " + com.pocketstudio.model.video.VideoPlanner.partLabel(p, p.song[i].scene)

/**
 * The sheet for the open project: the plan read once when it opens (its picture drawn off the
 * main thread), « Créer la vidéo », then Android's share sheet as soon as the video is made.
 */
@Composable
fun VideoExportRoute(rhythmVm: RhythmViewModel, close: () -> Unit) {
    val context = LocalContext.current
    val vm: VideoExportViewModel = viewModel()
    val run by vm.state.collectAsStateWithLifecycle()
    val choice by vm.choice.collectAsStateWithLifecycle()
    val plan = remember(choice) { vm.plan(rhythmVm) }
    var preview by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(plan) {
        val drawn = withContext(Dispatchers.Default) {
            val (bold, regular) = VideoFrameRenderer.fonts(context)
            runCatching { previewFrame(plan) { p, l -> VideoFrameRenderer(p, l, bold = bold, regular = regular) }.asImageBitmap() }.getOrNull()
        }
        // Lot coquille4 (the motif of « Mes fichiers »): drawn off the main thread, kept on it.
        withContext(Dispatchers.Main) { preview = drawn }
    }
    val send = com.pocketstudio.app.export.rememberFileShare(tr("Partager la vidéo"), tr("Refaire la vidéo")) { vm.reset(); vm.start(rhythmVm) }
    val share = { run.file?.let { send(listOf(it)) }; Unit }
    // Made: the share sheet opens once by itself (noted in the ViewModel: not again when the screen turns).
    LaunchedEffect(run.file) {
        if (run.file != null && !run.autoShared) {
            vm.markShared()
            share()
        }
    }
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    // V1-193: « Mes fichiers » says which part this video is about, and how long it lasts.
    LaunchedEffect(run.file) {
        run.file?.let { com.pocketstudio.app.export.MyExports.noteVideo(context, it.name, if (plan.part in project.song.indices) videoPartName(project, plan.part) else "", plan.seconds) }
    }
    val part = plan.part.takeIf { it in project.song.indices }?.let { com.pocketstudio.model.video.VideoPlanner.partLabel(project, project.song[it].scene) }
    val parts = remember(project) { videoPartLabels(project) }
    val voice = remember(project) { com.pocketstudio.model.video.VideoPlanner.voicePart(project) }
    VideoSheet(
        VideoSheetUi(part = part, seconds = plan.seconds, run = run, preview = preview, parts = parts, chosen = plan.part, voicePart = voice, length = choice.seconds),
        VideoSheetActions(
            create = { vm.start(rhythmVm) },
            cancel = vm::cancel,
            share = share,
            again = vm::reset,
            close = { vm.reset(); rhythmVm.videoWindowClosed(); close() },
            choosePart = vm::choosePart,
            chooseSeconds = vm::chooseSeconds,
        ),
    )
}
