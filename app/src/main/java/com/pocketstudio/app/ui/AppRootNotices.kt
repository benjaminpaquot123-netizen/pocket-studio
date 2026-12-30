package com.pocketstudio.app.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pocketstudio.app.report.forUser
import com.pocketstudio.app.report.isStorageFull
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.favoritesBackWith
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.firstEmptyScene
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.track
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledAlertDialog
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// The small messages, notices and small windows laid over the studio. Out of AppRoot.kt (lot decoupe-approot).

/**
 * Where the notice's card lies: just above the thumb's bar [bottomBarPx], or, over the Live and Pad Live ([overStage]),
 * whose tabs and « Écouter · Partager » of the take are at the foot, under the page's top row (T17-57); the Live's own
 * take row is up there: under it when there is one ([takes] says when it comes and goes, [spots] where it is).
 */
@Composable
private fun NoticePlace(overStage: Boolean, bottomBarPx: Int, strip: IntRange?, takes: kotlinx.coroutines.flow.StateFlow<com.pocketstudio.app.live.TakeUi>, spots: com.pocketstudio.app.learn.SpotRegistry, asks: ShellAsks, card: @Composable () -> Unit) {
    if (strip != null) return NoticeOnStrip(strip, asks, card)
    fun takeFoot() = spots.find("live_take")?.bottom ?: 0f
    val take by takes.collectAsStateWithLifecycle()
    var takeFootPx by remember { androidx.compose.runtime.mutableFloatStateOf(takeFoot()) }
    LaunchedEffect(overStage, take::class) {
        // The row has its place once the frame that draws it is laid out.
        repeat(2) { androidx.compose.runtime.withFrameNanos { } }
        takeFootPx = takeFoot()
    }
    val density = LocalDensity.current
    val status = with(density) { androidx.compose.foundation.layout.WindowInsets.statusBars.getTop(density).toDp() }
    val place = if (overStage) Modifier.padding(top = maxOf(status + STAGE_TOP_ROW, with(density) { takeFootPx.toDp() }))
    else Modifier.padding(bottom = with(density) { bottomBarPx.toDp() })
    Box(Modifier.fillMaxSize().then(place).zIndex(4f), contentAlignment = if (overStage) Alignment.TopCenter else Alignment.BottomCenter) {
        // Over the studio the page gives the card its room (BarsUnderCard), so that it lies on nothing one can touch.
        Box(Modifier.onSizeChanged { asks.noticePx = if (overStage) 0 else it.height }) { card() }
    }
    androidx.compose.runtime.DisposableEffect(overStage) { onDispose { asks.noticePx = 0 } }
}

/** The height the notice has when it lies on one line over the play strip; null: its card, above the thumb's bar. */
private val LocalNoticeLine = androidx.compose.runtime.compositionLocalOf<androidx.compose.ui.unit.Dp?> { null }

/**
 * REP-RESTES-ECRANS: « Même avec ce message, j'atteins « Enregistrer ». » In very big letters the card took all the room
 * the page had left between the bars: there it lies on one line over the play strip [strip] (pixels from the top), whose
 * tempo the thumb's bar has too, and the page gives nothing up.
 */
@Composable
private fun NoticeOnStrip(strip: IntRange, asks: ShellAsks, card: @Composable () -> Unit) {
    val density = LocalDensity.current
    androidx.compose.runtime.SideEffect { asks.noticePx = 0 }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { asks.stripFolded = false } }
    Box(Modifier.fillMaxSize().padding(top = with(density) { strip.first.toDp() }).zIndex(4f), contentAlignment = Alignment.TopCenter) {
        androidx.compose.runtime.CompositionLocalProvider(LocalNoticeLine provides with(density) { (strip.last - strip.first).toDp() }, content = card)
    }
}

/**
 * Where [NoticeOnStrip] lays the notice, or null: letters not that big, a [fix] offered with it, or no strip to lie on (the
 * bar away: the cut, the Timeline).
 */
@Composable
private fun noticeStrip(shell: Shell, fix: Boolean): IntRange? {
    val barEnd by shell.topBarEndState
    val rowTop by shell.topRowTopState
    val rowHeight by shell.topRowHeightState
    val density = LocalDensity.current
    val letters = density.fontScale * com.pocketstudio.ui.LocalUiScale.current.coerceAtLeast(1f)
    val top = rowTop + rowHeight
    if (fix || letters <= VERY_BIG_LETTERS || rowHeight <= 0 || barEnd < top) {
        androidx.compose.runtime.SideEffect { shell.asks.stripFolded = false }
        return null
    }
    val folds = noticeFoldsStrip(shell, letters)
    androidx.compose.runtime.SideEffect { shell.asks.stripFolded = folds }
    if (folds) return top..top + with(density) { NOTICE_LINE_FOLDED.roundToPx() }
    // The strip's own height, not the bar's: what the bar says under it (the tempo's « Annuler », a crash, a failed save) stays seen.
    val end = top + with(density) { minOf(STRIP_HEIGHT * density.fontScale, NOTICE_LINE_MOST).roundToPx() }
    return (top..end).takeIf { end - top >= with(density) { NOTICE_LINE_LEAST.roundToPx() } }
}

/**
 * In the biggest letters, the voice's page of the Mode complet has more bars than screen and its list no height at all:
 * while the notice is there, the play strip folds, and the notice lies over the tracks' chips, which come up in its place.
 */
@Composable
private fun noticeFoldsStrip(shell: Shell, letters: Float): Boolean {
    val tab by shell.tabState
    val crash by shell.pendingCrashState
    val saveError by shell.saveErrorState
    // « Tempo calé sur … · Annuler » is under the strip for a few seconds, and would fold with it.
    val tempoSaid by shell.rhythmVm.tempoSet.collectAsStateWithLifecycle()
    // So is a take of notes from another page (« Arrêter », « Garder »), and « Rien n'a été joué » ([TakeStrip]).
    val take by shell.rhythmVm.noteTake.collectAsStateWithLifecycle()
    val takeEmpty by shell.rhythmVm.takeEmpty.collectAsStateWithLifecycle()
    return letters > BIGGEST_LETTERS && !shell.simple && !shell.landscape && tab == AppTab.Audio && crash == null && saveError == null &&
        tempoSaid == null && take == null && !takeEmpty
}

private const val BIGGEST_LETTERS = 2.2f

/** The phone's letters by the interface's size, from which the notice's card leaves the page no room. */
private const val VERY_BIG_LETTERS = 1.6f
private val NOTICE_LINE_LEAST = 48.dp
private val NOTICE_LINE_MOST = 96.dp
/** The height of the tracks' chips in the biggest letters: « ← Mon morceau », under them, stays whole. */
private val NOTICE_LINE_FOLDED = 72.dp

/** [content]'s letters at [most] times their usual size at most, the interface's size counted. */
@Composable
private fun LettersUpTo(most: Float, content: @Composable () -> Unit) {
    val d = LocalDensity.current
    val font = minOf(d.fontScale, most / com.pocketstudio.ui.LocalUiScale.current.coerceAtLeast(1f))
    androidx.compose.runtime.CompositionLocalProvider(LocalDensity provides androidx.compose.ui.unit.Density(d.density, font), content = content)
}

/** The notice on one line [high]: its words, which slide, and « Compris » beside them. */
@Composable
private fun NoticeLine(text: String, high: androidx.compose.ui.unit.Dp, onClose: () -> Unit, modifier: Modifier) {
    androidx.compose.material3.Surface(
        modifier = modifier.fillMaxWidth().windowInsetsPadding(SIDE_INSETS).height(high).padding(horizontal = 4.dp).testTag("notice"),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp), color = Neon.SurfaceHigh, shadowElevation = 6.dp,
    ) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            LettersUpTo(1.6f) {
                Text(
                    text, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary,
                    modifier = Modifier.weight(1f).verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(vertical = 6.dp),
                )
            }
            LettersUpTo(1.6f) {
                TextButton(
                    onClick = onClose, colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = Neon.TextPrimary),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("notice_close"),
                ) { Text(tr("Compris"), maxLines = 1, softWrap = false) }
            }
        }
    }
}

/** What the studio's own small windows and messages are asked for (lot C18T-43), apart from the shell's one big function. */
@androidx.compose.runtime.Stable
internal class ShellAsks {
    /** The heights of the notice's card and of the Guide's bubble over the bars, in pixels (0: not there). */
    var noticePx by mutableIntStateOf(0)
    var bubblePx by mutableIntStateOf(0)
    /** The play strip gives its room to the page while the notice is there ([noticeFoldsStrip]). */
    var stripFolded by mutableStateOf(false)
    /** « Enregistrer ma voix » touched in Pad Live's choice of a sound. */
    var voice by mutableStateOf(false)
    /** The microphone track being recorded whose « Supprimer » was touched. */
    var takeTrack by mutableStateOf<Int?>(null)
    /** The pad whose sheet the Guide asked for from a page other than Rythme. */
    var pad by mutableStateOf<Int?>(null)
    /** « L'Acid 303 est déjà là » over its page. */
    var acidThere by mutableStateOf(false)
}

/** The bottom bars, with the room of the card laid just above them (the notice, the Guide's bubble) taken from the page. */
@Composable
internal fun BarsUnderCard(asks: ShellAsks, onBars: (Int) -> Unit, bars: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val room = with(LocalDensity.current) { maxOf(asks.noticePx, asks.bubblePx).toDp() }
    Column {
        Box(Modifier.size(width = 1.dp, height = room))
        Column(Modifier.onSizeChanged { onBars(it.height) }, content = bars)
    }
}

/** V1-165: in the Pro, ● opens the microphone in one touch on the voice's page: the page says so before. */
@Composable
internal fun VoiceDotLine() = Text(
    tr("En haut, ● enregistre tout de suite avec le micro."),
    Modifier.padding(horizontal = 16.dp, vertical = 4.dp).testTag("voice_dot_line"),
    style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
)

/** « Supprimer » of a microphone track while it records: asked first, nothing is thrown away by surprise. */
internal fun askRemoveAudioTrack(asks: ShellAsks, vm: RhythmViewModel, id: Int) {
    if (vm.audioRecording.value?.track == id) asks.takeTrack = id else vm.removeAudioTrack(id)
}

@Composable
private fun DeleteTakeDialog(asks: ShellAsks, vm: RhythmViewModel) {
    val id = asks.takeTrack ?: return
    val close = { asks.takeTrack = null }
    // The question goes with its take: one that ended by itself leaves nothing to stop or keep.
    LaunchedEffect(id) { vm.audioRecording.first { it?.track != id }; close() }
    ScaledAlertDialog(
        onDismissRequest = close,
        modifier = Modifier.testTag("delete_take"),
        title = { Text(tr("Cette piste enregistre")) },
        text = { Text(tr("Ta prise est en cours. Tu peux l'arrêter et la garder, ou supprimer la piste avec elle.")) },
        confirmButton = {
            TextButton(onClick = { close(); if (vm.audioRecording.value?.track == id) vm.stopAudioRecording() }, modifier = Modifier.testTag("delete_take_keep")) { Text(tr("Arrêter et garder ma prise")) }
        },
        dismissButton = {
            TextButton(onClick = { close(); vm.removeAudioTrack(id) }, modifier = Modifier.testTag("delete_take_delete")) { Text(tr("Supprimer la piste"), color = Neon.RedText) }
            TextButton(onClick = close, modifier = Modifier.testTag("delete_take_cancel")) { Text(tr("Annuler")) }
        },
    )
}

/** What [ShellAsks] holds, shown or done over the studio. */
@Composable
private fun ShellAsksHost(asks: ShellAsks, rhythmVm: RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel, simple: Boolean, onAcid: Boolean, quiet: Boolean, toVoice: () -> Unit, toLibrary: () -> Unit, place: @Composable (@Composable () -> Unit) -> Unit) {
    LaunchedEffect(asks.voice) { if (asks.voice) { asks.voice = false; toVoice() } }
    LaunchedEffect(onAcid) { if (!onAcid) asks.acidThere = false }
    DeleteTakeDialog(asks, rhythmVm)
    asks.pad?.let { lane -> GuidePadSheet(lane, simple, rhythmVm, libraryVm, toLibrary = { asks.pad = null; toLibrary() }, close = { asks.pad = null }) }
    if (asks.acidThere && onAcid && !quiet) place {
        val close = { asks.acidThere = false }
        NoticeDialog(tr("L'Acid 303 est déjà là : voici sa page."), undoFavorite = false, lengthen = false, onClose = close, onUndoFavorite = close, onLengthen = close)
    }
}

/** Lot 40: a call (or another app) took the sound and the song stopped: said, until « Compris », once the studio is seen. */
@Composable
private fun SoundTakenNote(quiet: Boolean, generated: () -> Boolean, place: @Composable (@Composable () -> Unit) -> Unit) {
    var taken by rememberSaveable { mutableStateOf(false) }
    // Heard behind the call's own screen too: it is said on coming back.
    val window = androidx.compose.ui.platform.LocalWindowInfo.current
    val life = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(Unit) {
        com.pocketstudio.app.playback.PlaybackService.stops.collect {
            // The app's own players take the sound too: a sound of « Générer », or a file of « Mes exports », a window over
            // the studio (its player is the window's own: seen by the studio no longer holding the touch).
            val ours = generated() || (life.currentState.isAtLeast(Lifecycle.State.RESUMED) && !window.isWindowFocused)
            if (it == com.pocketstudio.app.playback.PlaybackService.SOUND_TAKEN && !ours) taken = true
        }
    }
    if (taken && !quiet) place {
        val close = { taken = false }
        NoticeDialog(tr("Un appel ou une autre appli a pris le son : la lecture s'est arrêtée."), undoFavorite = false, lengthen = false, onClose = close, onUndoFavorite = close, onLengthen = close)
    }
}

/** Lot 32: a demo of « Mes projets » that could not play says so, as « Apprendre » does, instead of its ▶ going quiet. */
@Composable
internal fun DemoFailed(libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel) {
    val packs by libraryVm.packs.collectAsStateWithLifecycle()
    val said = tr("Cette écoute n'a pas pu être préparée : réessaie dans un instant.")
    // One that failed earlier, elsewhere, is not this page's.
    var opened by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (libraryVm.packs.value.message?.contains(said) == true) libraryVm.dismissMessage()
        androidx.compose.runtime.withFrameNanos { }
        opened = true
    }
    if (!opened || packs.message?.contains(said) != true) return
    ScaledAlertDialog(
        onDismissRequest = libraryVm::dismissMessage,
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = libraryVm::dismissMessage, modifier = Modifier.testTag("projects_play_failed_ok")) { androidx.compose.material3.Text(tr("Compris")) }
        },
        text = { androidx.compose.material3.Text(said) },
        containerColor = Neon.Surface,
        modifier = Modifier.testTag("projects_play_failed"),
    )
}

/**
 * C18-rythme-383, N4 point 8: a sound asked for from a pad's sheet (Rythme's or the Guide's) that cannot be read or
 * placed was said on pages closed at that moment alone: it is said over the page one is on ([elsewhere]: a page that
 * writes it itself is open). The page's own line stays until it is left.
 */
@Composable
private fun SoundNotRead(libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel, elsewhere: Boolean) {
    val packs by libraryVm.packs.collectAsStateWithLifecycle()
    val said = listOf(tr("Ce son n'a pas pu être lu."), tr("Un son est encore en train d'être posé ou enregistré : réessaie dans un instant."))
        .firstOrNull { packs.message?.contains(it) == true }
    var read by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(said) { if (said == null) read = null }
    // Read on the page that writes it: not said a second time as that page closes.
    LaunchedEffect(said, elsewhere) { if (elsewhere) read = said }
    if (said == null || elsewhere || read == said) return
    PadRefused(said) { read = said }
}

/** Why a pad did not take its sound, in a window of its own, over the sheet it was asked from. */
@Composable
internal fun PadRefused(words: String, close: () -> Unit) {
    ScaledAlertDialog(
        onDismissRequest = close,
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = close, modifier = Modifier.testTag("pad_refused_ok")) { androidx.compose.material3.Text(tr("Compris")) }
        },
        text = { androidx.compose.material3.Text(words) },
        containerColor = Neon.Surface,
        modifier = Modifier.testTag("pad_refused"),
    )
}

/** C18-rythme-383: a pack deleted (or downloaded) since the Rythme tab was opened: the pads' sheet offers what is on the phone. */
@Composable
private fun PacksReadAgain(rhythmVm: RhythmViewModel, libraryVm: com.pocketstudio.app.library.SoundLibraryViewModel) {
    LaunchedEffect(Unit) { libraryVm.packs.map { it.installed }.distinctUntilChanged().drop(1).collect { rhythmVm.refreshPacks() } }
}

/** Lot 32: what the packs say, without the packs still waiting their turn: a wait is not a failure. */
internal fun withoutQueue(message: String?): String? {
    val queue = tr("Tout se télécharge en ce moment. Dans la file d'attente : %s.", "\u0000").split("\u0000")
    return message?.lines()?.filterNot { it.startsWith(queue[0]) && it.endsWith(queue[1]) }?.joinToString("\n")?.ifEmpty { null }
}

/** The Live's and Pad Live's top row (Retour, ▶, ■): the notice's card starts under it. */
private val STAGE_TOP_ROW = 56.dp

/**
 * The app's notice (a sentence, « Compris », and at most one fix: undo a favourite, lengthen the song).
 * Remix v37.4, n° 2: a card in the app's own window, just above the thumb's bar (AppRoot gives it that place), never a
 * window laid over the bars: ▶ and the tabs stay seen and touchable while it shows; « Compris » or Retour closes it.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun NoticeDialog(
    text: String,
    undoFavorite: Boolean,
    lengthen: Boolean,
    onClose: () -> Unit,
    onUndoFavorite: () -> Unit,
    onLengthen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.activity.compose.BackHandler(onBack = onClose)
    LocalNoticeLine.current?.let { return NoticeLine(text, it, onClose, modifier) }
    androidx.compose.material3.Surface(
        modifier = modifier.fillMaxWidth().windowInsetsPadding(SIDE_INSETS).padding(horizontal = 12.dp, vertical = 8.dp).testTag("notice"),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp), color = Neon.SurfaceHigh, shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
            // Coquille4 (ScreenScanTest census): the notice's sentence says what « Allonger le morceau » is for.
            // Tour 11, mo30-Remix: at a big font on a phone lying down the sentence scrolls instead of being cut.
            val about = if (lengthen) Modifier.semantics(properties = { set(com.pocketstudio.ui.HelpAbout, listOf("notice_lengthen")) }) else Modifier
            Text(
                text, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary,
                modifier = about.padding(end = 8.dp).heightIn(max = 160.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),
            )
            androidx.compose.foundation.layout.FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                // On the card's grey the accent's words read at 3.6:1 only: the fix is a filled button, « Compris » white words.
                val fix = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Neon.Cyan, contentColor = Neon.OnAccent)
                val plain = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = Neon.TextPrimary)
                val tight = androidx.compose.material3.ButtonDefaults.TextButtonContentPadding
                if (undoFavorite) androidx.compose.material3.Button(onClick = onUndoFavorite, colors = fix, contentPadding = tight, modifier = Modifier.testTag("favorite_undo")) { Text(tr("Annuler")) }
                // Tour 6, seat B a (A6): the song past the project's end: the fix offered in the same card.
                else if (lengthen) androidx.compose.material3.Button(onClick = onLengthen, colors = fix, contentPadding = tight, modifier = Modifier.testTag("notice_lengthen")) { Text(tr("Allonger le morceau")) }
                TextButton(onClick = onClose, colors = plain, modifier = Modifier.testTag("notice_close")) { Text(tr("Compris")) }
            }
        }
    }
}

/** COQUILLE-6, DIALOG-90: the name typed for a kept sound is taken: the same name replaces that sound, another keeps it apart. */
@Composable
internal fun KeptNameClashDialog(c: RhythmViewModel.KeptNameClash, resolve: (String) -> Unit, close: () -> Unit) {
    var typed by remember(c) { mutableStateOf(c.name) }
    val same = com.pocketstudio.model.Favorites.cleanName(typed) == c.name
    ScaledAlertDialog(
        onDismissRequest = close,
        title = { Text(tr("Un son gardé s'appelle déjà « %s »", c.name)) },
        text = { com.pocketstudio.app.sounds.KeptNameField(typed, { typed = it }, "kept_clash") },
        confirmButton = {
            TextButton(onClick = { resolve(typed) }, enabled = com.pocketstudio.model.Favorites.cleanName(typed) != null,
                modifier = Modifier.testTag("kept_clash_ok")) { Text(if (same) tr("Remplacer") else tr("Garder")) }
        },
        dismissButton = { TextButton(onClick = close, modifier = Modifier.testTag("kept_clash_cancel")) { Text(tr("Annuler")) } },
        modifier = Modifier.testTag("kept_clash"),
    )
}

/** Why another song is not opened: the open one could not be saved. */
internal fun notSavedText(failed: Throwable): String =
    if (failed.isStorageFull()) tr("Le morceau n'a pas pu être sauvegardé (appareil plein ?) : libère de la place avant d'en ouvrir un autre.")
    else tr("Le morceau n'a pas pu être sauvegardé (%s) : il reste ouvert, réessaie dans un instant.", failed.forUser())

/**
 * T17-43: a kept sound deleted inside a sheet: its « Annuler » at the sheet's foot at once, whatever the scroll (the
 * notice that offers it lies in the page, behind the sheet).
 */
@Composable
internal fun FavoriteRemoved(vm: RhythmViewModel) {
    val notice by vm.notice.collectAsStateWithLifecycle()
    val text = notice?.takeIf(vm::favoritesBackWith) ?: return
    Row(Modifier.fillMaxWidth().background(Neon.SurfaceHigh).padding(start = 16.dp, end = 8.dp).testTag("sheet_favorite_removed"), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.weight(1f).padding(vertical = 8.dp))
        TextButton(onClick = vm::undoFavoriteDelete, modifier = Modifier.testTag("sheet_favorite_undo")) { Text(tr("Annuler"), color = Neon.TextPrimary) }
    }
}

/** The last « Annulé : … » shown: the next one takes its place (several quick ↶ would queue one behind the other). */
private var undoToast: Toast? = null

/** ↶, wherever it is touched (T12-38, CMA-45): one step back, then a short message says what was undone. */
internal fun undoAndSay(vm: RhythmViewModel, context: Context, journal: String? = null) {
    if (journal != null) com.pocketstudio.app.report.Journal.action(journal)
    vm.undo()
    val said = vm.undoneSaid ?: return
    undoToast?.cancel()
    undoToast = Toast.makeText(context.applicationContext, said, Toast.LENGTH_SHORT).also { it.show() }
}

/**
 * A microphone take that ends away from its own page (T17-91), whatever ended it (●, ■, the end of the song): a message
 * says it is kept and on which track, once it is really there. A take that gives nothing says so itself
 * ([RhythmViewModel.stopAudioRecording]).
 */
@Composable
internal fun SayTakesKept(vm: RhythmViewModel, onItsPage: () -> Boolean) {
    val context = LocalContext.current
    val shown by androidx.compose.runtime.rememberUpdatedState(onItsPage)
    LaunchedEffect(vm) {
        fun track(id: Int) = vm.project.value.audioTracks.firstOrNull { it.id == id }
        while (true) {
            val id = vm.audioRecording.first { it != null }?.track ?: continue
            val before = track(id)?.clip
            vm.audioRecording.first { it?.track != id }
            val away = !shown()
            // « Saving » goes up right after the take's end: a frame later it is up, then down once the take is on its track (or lost).
            androidx.compose.runtime.withFrameNanos { }
            vm.takeSaving.first { !it }
            val kept = track(id)?.takeIf { away && it.clip != null && it.clip != before } ?: continue
            val name = com.pocketstudio.model.DefaultNames.shown(kept.name)
            // The Mode simple has no Sons space: the track's name alone, as « Mon morceau » lists it.
            val said = if (SettingsStore.state.value.simpleMode) tr("Ta prise est gardée sur la piste « %s ».", name)
                else tr("Ta prise est gardée sur la piste « %s » (Sons › Voix).", name)
            Toast.makeText(context.applicationContext, said, Toast.LENGTH_LONG).show()
        }
    }
}

/** A copy of the part shown: [keep] gets the copy and its origin (T17-132), even when it is shown at the next bar only. */
internal fun copyPart(vm: RhythmViewModel, keep: (Int, Int) -> Unit, copy: () -> Unit) {
    val before = vm.project.value
    val target = before.firstEmptyScene()
    copy()
    if (target != null && vm.project.value.firstEmptyScene() != target) keep(target, before.scene)
}

@Composable
@NonRestartableComposable
internal fun NoticesAsked(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    // --- as it was in AppRoot()
    val saveErrorState = rhythmVm.session.lastSaveError.collectAsStateWithLifecycle()
    val saveError by saveErrorState
    shell.saveErrorState = saveErrorState
    val noticeState = rhythmVm.notice.collectAsStateWithLifecycle()
    val notice by noticeState
    shell.noticeState = noticeState
    val noticeLengthenState = rhythmVm.noticeLengthen.collectAsStateWithLifecycle()
    val noticeLengthen by noticeLengthenState
    shell.noticeLengthenState = noticeLengthenState
    // v37.6, D3: « La chanson dépasse la fin du morceau » closed once is not said again for that song (it came back
    // each time the song was chosen or a track's sound came back, over the Remix page).
    val pastEndClosedState = rememberSaveable { mutableStateOf(listOf<String>()) }
    var pastEndClosed by pastEndClosedState
    shell.pastEndClosedState = pastEndClosedState
    val pastEndSong = notice?.takeIf { it == noticeLengthen }?.let { rhythmVm.project.value.remix.setId }
    shell.pastEndSong = pastEndSong
    val pastEndQuiet = pastEndSong != null && pastEndSong in pastEndClosed
    shell.pastEndQuiet = pastEndQuiet
    LaunchedEffect(pastEndQuiet, notice) { if (pastEndQuiet) rhythmVm.dismissNotice() }
    // G3 review: a track's sheet or its layers show their notice in their own line, never a window
    // over them that blocks every touch.
    // COQUILLE-6, DIALOG-90: a kept sound's name already taken: « Remplacer », the typed name kept in its field.
    val keptClashState = rhythmVm.keptNameClash.collectAsStateWithLifecycle()
    val keptClash by keptClashState
    shell.keptClashState = keptClashState
    keptClash?.let { c -> KeptNameClashDialog(c, rhythmVm::resolveKeptNameClash, { rhythmVm.dismissKeptNameClash(); rhythmVm.dismissNotice() }) }
    // COQUILLE-6, DIALOG-83: a kept sound touched over the track's own tuning, not kept: asked first.
    val keptAsk by rhythmVm.keptAsk.collectAsStateWithLifecycle()
    keptAsk?.let { k ->
        ScaledAlertDialog(
            onDismissRequest = rhythmVm::dismissKeptAsk,
            confirmButton = { TextButton(onClick = rhythmVm::confirmKeptAsk, modifier = Modifier.testTag("kept_ask_replace")) { Text(tr("Remplacer")) } },
            dismissButton = { TextButton(onClick = rhythmVm::dismissKeptAsk, modifier = Modifier.testTag("kept_ask_cancel")) { Text(tr("Annuler")) } },
            text = { Text(tr("Tes réglages de ce son ne sont pas gardés. Les remplacer par « %s » ?", k.name)) },
            modifier = Modifier.testTag("kept_ask"),
        )
    }
}

@Composable
@NonRestartableComposable
internal fun BoxScope.DoneLine(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val showLive = shell.showLive
    val showTimeline by shell.showTimelineState
    val showLivePads by shell.showLivePadsState
    val guideQuietRec by shell.guideQuietRecState
    val guideQuietTaking by shell.guideQuietTakingState
    val topBarEnd by shell.topBarEndState
    val topRowTop by shell.topRowTopState
    val topRowHeight by shell.topRowHeightState
    // --- as it was in AppRoot()
    // Lot C09 (CMA-29, SEA-04): « Fait : … · Annuler » lies over the top bar, its bottom on the bar's, never over the
    // page (at the page's foot it hid the keys, « Mes fichiers », the blocks). While a take runs it keeps away and its
    // message is let go, not kept: after the take, its « Annuler » would undo the take, not what it names.
    run {
        val done by rhythmVm.done.collectAsStateWithLifecycle()
        val taking = guideQuietRec || guideQuietTaking
        LaunchedEffect(done, taking) { if (done != null && taking) rhythmVm.dismissDone() }
        // Live, Timeline, Live pads: no top bar to lie over; the line stays at the foot as before, touch going through.
        val barShown = !showLive && !showTimeline && !showLivePads
        if (barShown) DoneBar(
            done.takeIf { !taking }, undo = rhythmVm::undoDone, dismiss = rhythmVm::dismissDone, overTopBar = true,
            modifier = Modifier.layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val end = if (topRowHeight >= 0) topRowTop + topRowHeight else topBarEnd
                // Taller than the row (large text): it grows down a little rather than into the status bar.
                layout(placeable.width, placeable.height) { placeable.place(0, maxOf(end - placeable.height, topRowTop, 0)) }
            }.windowInsetsPadding(SIDE_INSETS),
        ) else DoneBar(
            done.takeIf { !taking }, undo = rhythmVm::undoDone, dismiss = rhythmVm::dismissDone,
            modifier = Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(end = 56.dp),
        )
    }
}

@Composable
@NonRestartableComposable
internal fun BoxScope.NoticeOver(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val spots = shell.spots
    val showProjects by shell.showProjectsState
    val trackSheetKey by shell.trackSheetKeyState
    val layersTrack by shell.layersTrackState
    val asks = shell.asks
    val studioCovered = shell.studioCovered
    val notice by shell.noticeState
    val noticeLengthen by shell.noticeLengthenState
    var pastEndClosed by shell.pastEndClosedState
    val pastEndSong = shell.pastEndSong
    val pastEndQuiet = shell.pastEndQuiet
    val keptClash by shell.keptClashState
    val showLive = shell.showLive
    val showPadLive by shell.showPadLiveState
    val bottomBarPx by shell.bottomBarPxState
    // --- as it was in AppRoot()
    // Remix v37.4, n° 2: the notice at the thumb, just above the bars (it lay on them as a window and hid ▶ and the tabs).
    // CI 1224 (JourneyTest): under « Que veux-tu faire ? » (drawn in this window) or « Mes projets » the studio is
    // covered, and its message waits for it: the card took the touch on « Nouveau morceau ».
    notice?.takeIf { trackSheetKey == null && layersTrack == null && keptClash == null && !studioCovered && !showProjects && !pastEndQuiet }?.let { text ->
        val stage = showLive || showPadLive
        val strip = noticeStrip(shell, fix = stage || noticeLengthen == text || rhythmVm.favoritesBackWith(notice))
        NoticePlace(overStage = stage, bottomBarPx = bottomBarPx, strip = strip, takes = rhythmVm.take, spots = spots, asks = asks) {
            NoticeDialog(
                text = text,
                undoFavorite = rhythmVm.favoritesBackWith(notice),
                lengthen = noticeLengthen == text,
                onClose = {
                    pastEndSong?.let { if (it !in pastEndClosed) pastEndClosed = pastEndClosed + it }
                    rhythmVm.dismissNotice()
                },
                onUndoFavorite = rhythmVm::undoFavoriteDelete,
                onLengthen = { rhythmVm.lengthenSongForRemix(); rhythmVm.dismissNotice() },
            )
        }
    }
}

@Composable
@NonRestartableComposable
internal fun BoxScope.AsksOver(shell: Shell) {
    val rhythmVm = shell.rhythmVm
    val generateVm = shell.generateVm
    val libraryVm = shell.libraryVm
    val simple = shell.simple
    val tab by shell.tabState
    val spots = shell.spots
    val showProjects by shell.showProjectsState
    var showLibrary by shell.showLibraryState
    val livePick by shell.livePickState
    val asks = shell.asks
    val studioCovered = shell.studioCovered
    val notice by shell.noticeState
    val showLive = shell.showLive
    var showPadLive by shell.showPadLiveState
    val openVoice = shell.openVoice
    val bottomBarPx by shell.bottomBarPxState
    // --- as it was in AppRoot()
    ShellAsksHost(
        asks, rhythmVm, libraryVm, simple, onAcid = tab == AppTab.Acide, quiet = notice != null || studioCovered || showProjects,
        toVoice = { leavePadLive(rhythmVm); showPadLive = false; openVoice() }, toLibrary = { showLibrary = true },
    ) { card -> NoticePlace(false, bottomBarPx, null, rhythmVm.take, spots, asks, card) }
    SoundNotRead(libraryVm, elsewhere = showLibrary || livePick >= 0 || showProjects)
    PacksReadAgain(rhythmVm, libraryVm)
    SoundTakenNote(quiet = notice != null || studioCovered || showProjects || (asks.acidThere && tab == AppTab.Acide), generated = { generateVm.playing.value }) { card -> NoticePlace(showLive || showPadLive, bottomBarPx, null, rhythmVm.take, spots, asks, card) }
}
