package com.pocketstudio.app.record

import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.pocketstudio.app.learn.spot
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.model.i18n.percent
import com.pocketstudio.app.rhythm.keepTakeAndSay
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.WholeWordsText
import com.pocketstudio.ui.pillColors
import kotlin.math.roundToInt

/** What an editor's record bar shows. */
class RecordBarUi(
    /** The take recording or just done (null: none, the bar offers « ● Enregistrer »). */
    val take: NoteTakeUi?,
    /** The button's words in this editor (« Enregistrer ma mélodie »). */
    val label: String,
    /** The take's counter (« Couplet · mes. 5/16 »), read only where it is shown. */
    val counter: () -> String? = { null },
    /** Something was played lately: « Garder ce que je viens de jouer » shows. */
    val canKeepPlayed: Boolean = false,
    /** The loop's bars before and after what was played was kept, when it grew (T17-94). */
    val grew: Pair<Int, Int>? = null,
    /** False while another recording (the microphone, the Live page) is on. */
    val enabled: Boolean = true,
    /** The last take ended with nothing played: said under the button. */
    val empty: Boolean = false,
    /** The bar's « ? » (on the keys: where the notes go, what the count-in's figure is); null: none. */
    val help: com.pocketstudio.ui.Help? = null,
    /** During the take: something played that « Annuler la dernière note » can take back (SONS-56). */
    val canUndoLast: Boolean = false,
)

class RecordBarActions(
    /** ● Enregistrer, and ■ Arrêter during the take (also during its count-in). */
    val record: () -> Unit = {},
    val keep: () -> Unit = {},
    val inTime: (Float) -> Unit = {},
    val asPlayed: () -> Unit = {},
    val redo: () -> Unit = {},
    val keepPlayed: () -> Unit = {},
    /** During the take: the last note or hit played comes off (SONS-56). */
    val undoLast: () -> Unit = {},
)

/**
 * « ● Enregistrer » where the music is played (Clavier, Notes, 303, Rythme): one big red button;
 * then the count-in in big (« 4 · 3 · 2 · 1 »), the take's counter (« Couplet · mes. 5/16 ») and
 * ■ Arrêter; then the choice that follows in one touch: Garder, Remettre en rythme (the strength
 * and « Comme joué » under it once chosen), Refaire. [compact]: one line less (lying down).
 */
@Composable
fun RecordBar(ui: RecordBarUi, actions: RecordBarActions, modifier: Modifier = Modifier, compact: Boolean = false) {
    val take = ui.take
    // Lot REP-T17-MIX, T17-24: the count-in and the take stand as tall as « ● Enregistrer » and its second line did: the
    // keys under the bar do not rise under the fingers as the take starts.
    val screenWidth = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
    var idleHeight by remember(compact, screenWidth) { mutableStateOf(0.dp) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    when {
        take == null -> IdleBar(ui, actions, modifier.onSizeChanged { idleHeight = with(density) { it.height.toDp() } }, compact)
        take.phase == TakePhase.DONE -> DoneCard(take, ui.grew, actions, modifier)
        else -> RunningBar(ui, take, actions, modifier, maxOf(56.dp, idleHeight))
    }
}

@Composable
private fun IdleBar(ui: RecordBarUi, actions: RecordBarActions, modifier: Modifier, compact: Boolean) {
    Column(modifier.fillMaxWidth()) {
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
    val height = if (compact) 48.dp else 56.dp
    val keepWords = " " + tr("Garder ce que je viens de jouer")
    // Tour 11, G-3 (360 dp at 130 %: « Enregistrer ma mé… », « Garder ce que je… »): side by side only while both
    // read in full on two lines at a size that reads; else « Garder ce que je viens de jouer » takes its own line.
    // Lot F18, SONS-48 (tour 4: « Enregistrer » moved under the finger as « Garder ce que je viens de jouer » came): the
    // second place is always there (« Garder… » greyed while there is nothing to keep, « Rien n'a été joué » in it after
    // an empty take), so « ● Enregistrer » and the keys under the bar never move when it changes.
    val sideBySide = run {
        val labels = MaterialTheme.typography.labelLarge
        val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 0)
        val density = androidx.compose.ui.platform.LocalDensity.current
        val countIn = measurer.measure(" 1", labels).size.width.let { with(density) { it.toDp() } } + 16.dp + 18.dp
        val help = if (ui.help != null) 48.dp + 8.dp else 0.dp
        val button = (maxWidth - countIn - help - 16.dp) / 2 - BUTTON_ICON_ROOM
        sharedWholeWordsSize(
            listOf(" " + ui.label to labels.copy(fontWeight = FontWeight.SemiBold), keepWords to labels), button, IDLE_READS,
        ) != null
    }
    // Lot REP-T17-MIX, T17-24 (the first note or pad pushed the keys and the grid down 64 dp under the finger, as the line
    // of « Garder ce que je viens de jouer » came): where the second place stands depends on the room only, never on
    // whether there is something to keep or to say, so the bar's height never changes.
    // - side by side while both read in full (G-3);
    // - else a square in the row, an icon and its word « Garder » (48 dp at least), as long as the words of
    //   « ● Enregistrer » read in full beside it (RECBAR-48), without its ● if they need its room (lots C02-R, CŒUR-R2);
    // - a line of its own only where the square does not fit: always kept, it pushes the notes under the tabs, on a
    //   phone of 852 dp too (BenchTour1Test).
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    // One width for « Garder » and « Vide »: « ● Enregistrer » does not move after an empty take.
    val square = run {
        val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 0)
        val density = androidx.compose.ui.platform.LocalDensity.current
        val word = listOf(tr("Garder"), tr("Vide")).maxOf { measurer.measure(it, squareWord(fontScale), maxLines = 1).size.width }
        maxOf(48.dp, with(density) { word.toDp() } + 4.dp)
    }
    val besideSquare = run {
        val labels = MaterialTheme.typography.labelLarge
        val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 0)
        val density = androidx.compose.ui.platform.LocalDensity.current
        val countIn = measurer.measure(" 1", labels).size.width.let { with(density) { it.toDp() } } + 16.dp + 18.dp
        val help = if (ui.help != null) 48.dp + 8.dp else 0.dp
        maxWidth - countIn - help - square - 16.dp
    }
    val words = listOf(" " + ui.label to MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
    val squareFits = (!compact || fontScale < LARGE_TEXT) && sharedWholeWordsSize(words, besideSquare - BUTTON_ICON_ROOM, IDLE_READS) != null
    val tight = !sideBySide && !squareFits && (!compact || fontScale < LARGE_TEXT) && sharedWholeWordsSize(words, besideSquare - TIGHT_ROOM, IDLE_READS) != null
    val ownLine = !sideBySide && !tight && !squareFits
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(Modifier.fillMaxWidth().testTag("record_bar"), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(
            onClick = actions.record, enabled = ui.enabled,
            colors = ButtonDefaults.buttonColors(containerColor = Neon.Red, contentColor = Color.Black),
            contentPadding = if (tight) androidx.compose.foundation.layout.PaddingValues(horizontal = TIGHT_ROOM / 2) else ButtonDefaults.ButtonWithIconContentPadding,
            modifier = Modifier.weight(1f).heightIn(min = height).spot("record_start", tr("Enregistrer ici")).testTag("record_start"),
        ) {
            if (!tight) Icon(Icons.Filled.FiberManualRecord, contentDescription = null, Modifier.size(18.dp))
            WholeWordsText(" " + ui.label, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
        // Audit ultra round 1 (n° 31): the count-in beside « Enregistrer » (it was at the bottom of Réglages), on the same line.
        CountInChoice(compact = true, modifier = Modifier.heightIn(min = height))
        if (sideBySide) SecondPlace(ui, actions, keepWords, Modifier.weight(1f).heightIn(min = height))
        else if (!ownLine) SecondSquare(ui, actions, keepWords.trim(), Modifier.width(square).heightIn(min = 48.dp))
        ui.help?.let { com.pocketstudio.ui.HelpDot(it, about = listOf("record_start", "record_count_in", "keep_played")) }
    }
    // Lot C18T-10: from 150 % up, the whole sentence on this line took 91 dp and hid the bottom of the keys (360 dp at
    // 200 %): the icon and its word, side by side, 48 dp high.
    if (ownLine && fontScale >= LARGE_TEXT) SecondSquare(ui, actions, keepWords.trim(), Modifier.fillMaxWidth().heightIn(min = 48.dp), inLine = true)
    else if (ownLine) SecondPlace(ui, actions, keepWords, Modifier.fillMaxWidth().heightIn(min = height))
    }
    }
    }
}

/** Beside « ● Enregistrer » (or under it), always in its place: « Rien n'a été joué » after an empty take, else « Garder… ». */
@Composable
private fun SecondPlace(ui: RecordBarUi, actions: RecordBarActions, words: String, modifier: Modifier) {
    if (ui.empty) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text(
                tr("Rien n'a été joué pendant la prise."), style = MaterialTheme.typography.bodySmall, color = Neon.Amber,
                textAlign = TextAlign.Center, modifier = Modifier.testTag("take_empty"),
            )
        }
    } else {
        KeepPlayed(ui, actions, words, modifier)
    }
}

/** The second place in the row, an icon over its word, or [inLine] on its own line, an icon beside it; TalkBack says the whole sentence. */
@Composable
private fun SecondSquare(ui: RecordBarUi, actions: RecordBarActions, words: String, modifier: Modifier, inLine: Boolean = false) {
    if (ui.empty) {
        val said = tr("Rien n'a été joué pendant la prise.")
        SquareWords(Icons.Filled.Info, tr("Vide"), "empty_word", Neon.Amber, modifier.semantics { contentDescription = said }.testTag("take_empty"), inLine)
    } else {
        val on = ui.enabled && ui.canKeepPlayed
        val ink = MaterialTheme.colorScheme.onSurface
        SquareWords(
            Icons.Filled.History, tr("Garder"), "keep_word", if (on) ink else ink.copy(alpha = 0.38f),
            modifier.then(if (inLine) Modifier.border(1.dp, ink.copy(alpha = if (on) 0.5f else 0.12f), CircleShape).clip(CircleShape) else Modifier.clip(RoundedCornerShape(12.dp)))
                .clickable(enabled = on, role = Role.Button, onClick = actions.keepPlayed)
                .semantics { contentDescription = words }.testTag("keep_played"),
            inLine,
        )
    }
}

/** The word under the icon: it grows with the text up to 130 %, then leaves its room to « ● Enregistrer ». */
@Composable
private fun squareWord(fontScale: Float) = MaterialTheme.typography.labelSmall.let {
    val less = minOf(1f, 1.3f / fontScale)
    it.copy(fontSize = it.fontSize * less, lineHeight = it.lineHeight * less)
}

@Composable
private fun SquareWords(icon: androidx.compose.ui.graphics.vector.ImageVector, word: String, tag: String, ink: Color, modifier: Modifier, inLine: Boolean) {
    if (inLine) {
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, Modifier.size(24.dp), tint = ink)
            Text(word, style = MaterialTheme.typography.labelLarge, color = ink, maxLines = 1, softWrap = false, modifier = Modifier.clearAndSetSemantics { testTag = tag })
        }
    } else Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(icon, contentDescription = null, Modifier.size(24.dp), tint = ink)
        Text(word, style = squareWord(androidx.compose.ui.platform.LocalDensity.current.fontScale), color = ink, maxLines = 1, softWrap = false, modifier = Modifier.clearAndSetSemantics { testTag = tag })
    }
}

@Composable
private fun KeepPlayed(ui: RecordBarUi, actions: RecordBarActions, words: String, modifier: Modifier) {
    OutlinedButton(
        onClick = actions.keepPlayed, enabled = ui.enabled && ui.canKeepPlayed,
        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
        modifier = modifier.testTag("keep_played"),
    ) {
        Icon(Icons.Filled.History, contentDescription = null, Modifier.size(18.dp))
        WholeWordsText(words, textAlign = TextAlign.Center)
    }
}

/** A button with an icon: its padding (16 dp before, 24 after) and its 18 dp icon, beside the words. */
private val BUTTON_ICON_ROOM = 16.dp + 24.dp + 18.dp

/** The record bar's words read at this size or larger (12 sp of 14), or take a line of their own. */
private const val IDLE_READS = 12f

/** The same without its icon, where the words need its room (lot REP-T17-MIX): 6 dp on each side of the words. */
private val TIGHT_ROOM = 12.dp

/** Lot CŒUR-R, RECBAR-48: from this text size up, the second place keeps its own line (no square in the row). */
private const val LARGE_TEXT = 1.5f

/** A text button's padding (12 dp each side), beside the words. */
private val BUTTON_TEXT_ROOM = 24.dp

/**
 * The largest size, by half points from each style's own down to [floor] sp, at which every text reads in full in
 * [width] on two lines without cutting a word; null: one of them does not at [floor].
 */
@Composable
private fun sharedWholeWordsSize(texts: List<Pair<String, androidx.compose.ui.text.TextStyle>>, width: androidx.compose.ui.unit.Dp, floor: Float): Float? {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 0)
    val density = androidx.compose.ui.platform.LocalDensity.current
    val px = with(density) { width.roundToPx() }
    return androidx.compose.runtime.remember(texts, px, floor, density) {
        if (px <= 0) return@remember null
        var shared = Float.MAX_VALUE
        for ((text, style) in texts) {
            var size = style.fontSize.value
            var fit: Float? = null
            while (size >= floor) {
                val r = measurer.measure(
                    text, style.copy(fontSize = size.sp), maxLines = 2,
                    constraints = androidx.compose.ui.unit.Constraints(maxWidth = px),
                )
                if (!r.hasVisualOverflow && !com.pocketstudio.ui.splitsAWord(r, text)) { fit = size; break }
                size -= 0.5f
            }
            shared = minOf(shared, fit ?: return@remember null)
        }
        shared
    }
}

@Composable
private fun RunningBar(ui: RecordBarUi, take: NoteTakeUi, actions: RecordBarActions, modifier: Modifier, height: Dp) {
    val counting = take.phase == TakePhase.COUNT_IN
    // T17-24: one height from the count-in to the last note, the tallest it has been.
    var tallest by remember(androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp) { mutableStateOf(0.dp) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val counterAtStart = remember { androidx.compose.runtime.snapshots.Snapshot.withoutReadObservation { ui.counter() } } ?: ""
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxWidth()) {
        val frame = Modifier.fillMaxWidth().onSizeChanged { tallest = maxOf(tallest, with(density) { it.height.toDp() }) }.heightIn(min = maxOf(height, tallest))
            .clip(RoundedCornerShape(16.dp)).background(Neon.Red.copy(alpha = 0.16f))
            .padding(horizontal = 12.dp, vertical = 4.dp).testTag("record_running")
        // C18T-35 (AIL-27): with bigger letters both shapes below stand taller than « ● Enregistrer » did.
        val big = density.fontScale * com.pocketstudio.ui.LocalUiScale.current.coerceAtLeast(1f) >= com.pocketstudio.app.synth.BIG_LETTERS
        if (big && lowTakeReads(take.source, counterAtStart, maxWidth, height)) LowTake(ui, take, actions, maxWidth, height)
        else if (!wordsStayBeside(take, counterAtStart, maxWidth - 24.dp)) StackedTake(ui, take, actions, frame)
        else Row(
            frame,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (counting) {
                // Big, where the eyes are: the beats left before the take.
                Text(
                    "${take.beatsLeft}", style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp), color = Neon.Red,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.widthIn(min = 40.dp).testTag("record_count").semantics { liveRegion = LiveRegionMode.Polite },
                )
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    // The place of the take's three lines, blank (34 dp: its « Annuler » less this big figure): the bar does not grow as the take starts.
                    Column(Modifier.padding(end = 34.dp).graphicsLayer { alpha = 0f }.clearAndSetSemantics {}) {
                        Text(tr("Enregistrement"), style = MaterialTheme.typography.titleMedium)
                        Text(ui.counter() ?: " ", style = MonoStyle, maxLines = 2)
                        Text(take.copy(notes = 1).summary(), style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    }
                    Column {
                        CountInTitle()
                        Text(tr("La prise commence après le décompte."), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                    }
                }
            } else {
                RecDot()
                Column(Modifier.weight(1f)) {
                    Text(tr("Enregistrement"), style = MaterialTheme.typography.titleMedium, color = Neon.RedText)
                    Counter(ui.counter)
                    // Round 3, n° 37 (seat B b, TalkBack): each note kept is said and seen as it is played.
                    if (take.notes > 0 || take.hits > 0) {
                        Text(
                            take.summary(), style = MaterialTheme.typography.bodySmall, color = Neon.TextPrimary, maxLines = 2,
                            modifier = Modifier.testTag("record_kept").semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    } else {
                        // Its place, blank until the first note: the keys under the bar do not go down under the finger.
                        Text(
                            take.copy(notes = 1).summary(), style = MaterialTheme.typography.bodySmall, maxLines = 2,
                            modifier = Modifier.graphicsLayer { alpha = 0f }.clearAndSetSemantics {},
                        )
                    }
                }
            }
            if (!counting) {
                UndoLast(ui, actions)
            }
            StopTake(actions)
        }
    }
}

/** SONS-56: the last note or hit played comes off, the take going on. Always there while it records (greyed until something is played): nothing moves under the finger. */
@Composable
private fun UndoLast(ui: RecordBarUi, actions: RecordBarActions) {
    IconButton(
        onClick = actions.undoLast, enabled = ui.canUndoLast,
        modifier = Modifier.size(48.dp).testTag("record_undo_last"),
    ) {
        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = tr("Annuler la dernière note jouée"))
    }
}

@Composable
private fun StopTake(actions: RecordBarActions) {
    Button(
        onClick = actions.record,
        colors = ButtonDefaults.buttonColors(containerColor = Neon.Red, contentColor = Color.Black),
        contentPadding = ButtonDefaults.TextButtonContentPadding,
        modifier = Modifier.heightIn(min = 48.dp).testTag("record_stop"),
    ) {
        Icon(Icons.Filled.Stop, contentDescription = null, Modifier.size(18.dp))
        Text(" " + tr("Arrêter"), maxLines = 1)
    }
}

/** [LowTake]'s room around its words: its edges, the dot, « Annuler », and the gaps between its four places. */
private val LOW_EDGE = 8.dp
private val LOW_GAP = 6.dp
private val LOW_DOT = 16.dp
/** Above and under its words together. */
private val LOW_PAD = 4.dp

/** What the take kept, in few words (TalkBack says the whole sentence). */
private fun NoteTakeUi.shortSummary(): String = listOfNotNull(
    trCount(notes, "1 note", "%d notes").takeIf { notes > 0 }, trCount(hits, "1 coup", "%d coups").takeIf { hits > 0 },
).joinToString(" · ")

/** « ■ » over its word: as wide as the word, 48 dp at least. */
@Composable
private fun lowStopWidth(): Dp {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val word = androidx.compose.ui.text.rememberTextMeasurer().measure(tr("Arrêter"), squareWord(density.fontScale), maxLines = 1, softWrap = false).size.width
    return maxOf(48.dp, with(density) { word.toDp() } + 10.dp)
}

/** The big figure of the count-in in [LowTake]: up to 130 %, then its room goes to the words. */
@Composable
private fun lowFigure() = MaterialTheme.typography.displaySmall.let {
    val less = minOf(1f, 1.3f / androidx.compose.ui.platform.LocalDensity.current.fontScale)
    it.copy(fontSize = 34.sp * less, lineHeight = 40.sp * less, fontWeight = FontWeight.Bold)
}

/** Whether a text reads whole, no word cut, in a room given its width, height and lines, at the smallest [WholeWordsText] makes it. */
private typealias Reads = (text: String, style: androidx.compose.ui.text.TextStyle, width: Dp, height: Dp, lines: Int) -> Boolean

@Composable
private fun wordsRead(): Reads {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 0)
    return remember(density, measurer) {
        { text, style, width, height, lines ->
            with(density) {
                val shrink = 0.72f / (fontScale / 1.3f).coerceAtLeast(1f)
                val r = measurer.measure(
                    text, style.copy(fontSize = style.fontSize * shrink, lineHeight = style.lineHeight * shrink), maxLines = lines,
                    constraints = androidx.compose.ui.unit.Constraints(maxWidth = width.roundToPx().coerceAtLeast(1), maxHeight = height.roundToPx().coerceAtLeast(1)),
                )
                !r.hasVisualOverflow && !com.pocketstudio.ui.splitsAWord(r, text)
            }
        }
    }
}

@Composable
private fun lowFigureWidth(): Dp {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val figure = androidx.compose.ui.text.rememberTextMeasurer().measure("4", lowFigure()).size.width
    return with(density) { figure.toDp() }
}

/** The words' room beside the figure and « Arrêter », in a bar [width] wide. */
@Composable
private fun lowCountInRoom(width: Dp): Dp = width - LOW_EDGE * 2 - lowFigureWidth() - lowStopWidth() - LOW_GAP * 2

/** Whether [LowTake]'s words read whole, count-in and take, in a bar [width] wide and [height] high. */
@Composable
private fun lowTakeReads(source: TakeSource, counterAtStart: String, width: Dp, height: Dp): Boolean {
    val reads = wordsRead()
    val type = MaterialTheme.typography
    val beside = lowCountInRoom(width)
    val inTake = width - LOW_EDGE * 2 - LOW_DOT - 48.dp - lowStopWidth() - LOW_GAP * 3
    val title = tr("Décompte")
    // The longest it gets: two figures each (« 88 notes · 88 coups »); the keys play notes only.
    val kept = NoteTakeUi(source, TakePhase.RECORDING, notes = 88, hits = if (source == TakeSource.KEYS) 0 else 88).shortSummary()
    return remember(reads, type, beside, inTake, title, kept, counterAtStart, height) {
        val high = height - LOW_PAD
        reads(counterAtStart, STACKED_COUNTER, inTake, high * LOW_COUNTER, 2) && reads(kept, type.bodySmall, inTake, high * (1f - LOW_COUNTER), 1) &&
            reads(title, type.titleMedium, beside, high, 1)
    }
}

/** The counter's share of [LowTake]'s height; what the take kept has the rest. */
private const val LOW_COUNTER = 0.66f

/** « Décompte »'s share of the height, over its sentence. */
private const val LOW_TITLE = 0.42f

/** « Décompte » and, where it reads, its sentence under it (else TalkBack alone says it: the figure and the word tell enough). */
@Composable
private fun LowCountIn(room: Dp, height: Dp, modifier: Modifier) {
    val type = MaterialTheme.typography
    val sentence = tr("La prise commence après le décompte.")
    val title = tr("Décompte")
    val reads = wordsRead()
    val both = reads(title, type.titleMedium, room, height * LOW_TITLE, 1) && reads(sentence, type.bodySmall, room, height * (1f - LOW_TITLE), 2)
    Column(modifier, verticalArrangement = Arrangement.Center) {
        if (both) {
            Box(Modifier.weight(LOW_TITLE), contentAlignment = Alignment.CenterStart) { WholeWordsText(title, style = type.titleMedium, maxLines = 1) }
            Box(Modifier.weight(1f - LOW_TITLE), contentAlignment = Alignment.CenterStart) { WholeWordsText(sentence, style = type.bodySmall, color = Neon.TextSecondary) }
        } else WholeWordsText(title, Modifier.semantics { contentDescription = "$title. $sentence" }, style = type.titleMedium, maxLines = 1)
    }
}

/**
 * C18T-35 (AIL-27: with the app or the phone at 115 % and more, the count-in and the take stood 37 to 110 dp taller than
 * « ● Enregistrer » and pushed the keys down under the fingers as the take started): the same take on one line, exactly
 * [height] high, the height the bar had.
 */
@Composable
private fun LowTake(ui: RecordBarUi, take: NoteTakeUi, actions: RecordBarActions, width: Dp, height: Dp) {
    val counting = take.phase == TakePhase.COUNT_IN
    val type = MaterialTheme.typography
    val said = tr("Enregistrement")
    Row(
        Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(16.dp)).background(Neon.Red.copy(alpha = 0.16f))
            .padding(horizontal = LOW_EDGE, vertical = LOW_PAD / 2).testTag("record_running"),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LOW_GAP),
    ) {
        if (counting) {
            Text("${take.beatsLeft}", style = lowFigure(), color = Neon.Red, modifier = Modifier.testTag("record_count").semantics { liveRegion = LiveRegionMode.Polite })
            LowCountIn(lowCountInRoom(width), height - LOW_PAD, Modifier.weight(1f).fillMaxHeight())
        } else {
            Box(Modifier.semantics { contentDescription = said }) { RecDot() }
            Column(Modifier.weight(1f)) {
                Box(Modifier.fillMaxWidth().weight(LOW_COUNTER), contentAlignment = Alignment.CenterStart) {
                    val counter = ui.counter()
                    if (counter != null) WholeWordsText(counter, Modifier.testTag("record_counter"), style = STACKED_COUNTER, color = Neon.TextPrimary)
                    // No counter there: the title, where it reads (the dot says it else).
                    else BoxWithConstraints { if (wordsRead()(said, type.titleMedium, maxWidth, maxHeight, 1)) WholeWordsText(said, Modifier.clearAndSetSemantics { }, style = type.titleMedium, maxLines = 1) }
                }
                // Its place kept until the first note.
                Box(Modifier.fillMaxWidth().weight(1f - LOW_COUNTER), contentAlignment = Alignment.CenterStart) {
                    val whole = take.summary()
                    if (take.notes > 0 || take.hits > 0) WholeWordsText(
                        take.shortSummary(), Modifier.testTag("record_kept").semantics { liveRegion = LiveRegionMode.Polite; contentDescription = whole },
                        style = type.bodySmall, color = Neon.TextPrimary, maxLines = 1,
                    )
                }
            }
            UndoLast(ui, actions)
        }
        Button(
            onClick = actions.record,
            colors = ButtonDefaults.buttonColors(containerColor = Neon.Red, contentColor = Color.Black),
            shape = RoundedCornerShape(14.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            modifier = Modifier.width(lowStopWidth()).fillMaxHeight().testTag("record_stop"),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.Stop, contentDescription = null, Modifier.size(22.dp))
                Text(tr("Arrêter"), style = squareWord(androidx.compose.ui.platform.LocalDensity.current.fontScale), maxLines = 1, softWrap = false)
            }
        }
    }
}

/** V1-126: the figure's own name, then « Prêt ? » where the line has room for both (the bar does not grow for it). */
@Composable
private fun CountInTitle() = androidx.compose.foundation.layout.BoxWithConstraints {
    val style = MaterialTheme.typography.titleMedium
    val both = tr("Décompte") + " · " + tr("Prêt ?")
    val fits = androidx.compose.ui.text.rememberTextMeasurer().measure(both, style, softWrap = false).size.width <= constraints.maxWidth
    Text(if (fits) both else tr("Décompte"), style = style)
}

/**
 * Lot REP-BARRE-PRISE: whether the take's words stay beside its buttons in [width]: always under 150 %, and past it while
 * they read there (« Enregistrement » on one line, the count-in's sentence on three, the counter and what the take kept
 * on two, no word cut). The counter as the bar came: it changes with the parts, and the bar must not change its shape
 * during a take.
 */
@Composable
private fun wordsStayBeside(take: NoteTakeUi, counterAtStart: String, width: Dp): Boolean {
    val density = androidx.compose.ui.platform.LocalDensity.current
    if (density.fontScale < LARGE_TEXT) return true
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 0)
    val type = MaterialTheme.typography
    val title = tr("Enregistrement")
    val sentence = tr("La prise commence après le décompte.")
    val kept = take.copy(notes = 88, hits = 88).summary()
    val stop = " " + tr("Arrêter")
    return remember(width, density, type, title, sentence, kept, stop, counterAtStart) {
        with(density) {
            // « Arrêter » (its icon, 12 dp on each side), then the dot and « Annuler » or the count-in's figure, 10 dp between them.
            val beside = width - measurer.measure(stop, type.labelLarge).size.width.toDp() - 18.dp - BUTTON_TEXT_ROOM - 10.dp
            val figure = maxOf(40.dp, measurer.measure("4", type.displaySmall.copy(fontSize = 40.sp, fontWeight = FontWeight.Bold)).size.width.toDp())
            fun reads(text: String, style: androidx.compose.ui.text.TextStyle, room: Dp, lines: Int): Boolean {
                val r = measurer.measure(text, style, constraints = androidx.compose.ui.unit.Constraints(maxWidth = room.roundToPx().coerceAtLeast(1)))
                return r.lineCount <= lines && !com.pocketstudio.ui.splitsAWord(r, text)
            }
            val inTake = beside - 16.dp - 48.dp - 20.dp
            reads(title, type.titleMedium, inTake, 1) && reads(counterAtStart, MonoStyle, inTake, 2) && reads(kept, type.bodySmall, inTake, 2) &&
                reads(sentence, type.bodySmall, beside - figure - 10.dp, 3)
        }
    }
}

/** The counter's own line height said: [WholeWordsText] would take the taller one of the text around it. */
private val STACKED_COUNTER = MonoStyle.copy(lineHeight = 17.sp, letterSpacing = 0.sp)

/**
 * Lot REP-BARRE-PRISE: the take's bar where its words do not read beside its buttons (360 dp at 200 %: the count-in stood
 * 267 dp tall and pushed the bottom of the keys under the tabs): three lines, each as tall in the count-in as in the take,
 * so neither the keys under the bar nor « Arrêter » move.
 */
@Composable
private fun StackedTake(ui: RecordBarUi, take: NoteTakeUi, actions: RecordBarActions, modifier: Modifier) {
    val counting = take.phase == TakePhase.COUNT_IN
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    val type = MaterialTheme.typography
    val unseen = Modifier.graphicsLayer { alpha = 0f }.clearAndSetSemantics {}
    // The figure is big already: it grows up to 130 %, then leaves its room to the words.
    val figure = type.displaySmall.let {
        val less = minOf(1f, 1.3f / fontScale)
        it.copy(fontSize = 40.sp * less, lineHeight = it.lineHeight * less, fontWeight = FontWeight.Bold)
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)) {
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) {
            // Its place kept, blank, during the take.
            Row(if (counting) Modifier else unseen, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${if (counting) take.beatsLeft else 4}", style = figure, color = Neon.Red,
                    modifier = Modifier.widthIn(min = 40.dp).then(if (counting) Modifier.testTag("record_count").semantics { liveRegion = LiveRegionMode.Polite } else Modifier),
                )
                Text(tr("La prise commence après le décompte."), style = type.bodySmall, color = Neon.TextSecondary, modifier = Modifier.weight(1f))
            }
            if (counting) WholeWordsText(tr("Enregistrement"), unseen.padding(end = 84.dp), style = type.titleMedium, maxLines = 1)
            else Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                RecDot()
                WholeWordsText(tr("Enregistrement"), Modifier.weight(1f), style = type.titleMedium, color = Neon.RedText, maxLines = 1)
                UndoLast(ui, actions)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                Text(" ", style = STACKED_COUNTER, minLines = 2, modifier = unseen)
                WholeWordsText(tr("Décompte"), if (counting) Modifier else unseen, style = type.titleMedium, maxLines = 1)
                ui.counter()?.let { WholeWordsText(it, if (counting) unseen else Modifier.testTag("record_counter"), style = STACKED_COUNTER, color = Neon.TextPrimary) }
            }
            StopTake(actions)
        }
        Box(contentAlignment = Alignment.CenterStart) {
            // Its line kept at its full size (the words shrink, and their line with them): « Arrêter » does not move at a note.
            Text(take.copy(notes = 88, hits = 88).summary(), style = type.bodySmall, maxLines = 1, softWrap = false, modifier = unseen)
            // Round 3, n° 37 (seat B b, TalkBack): each note kept is said and seen as it is played.
            if (!counting && (take.notes > 0 || take.hits > 0)) WholeWordsText(
                take.summary(), Modifier.testTag("record_kept").semantics { liveRegion = LiveRegionMode.Polite },
                style = type.bodySmall, color = Neon.TextPrimary, maxLines = 1,
            )
        }
    }
}

/** The part and the bar, read where shown (it changes once a bar). */
@Composable
private fun Counter(counter: () -> String?) {
    val text = counter() ?: return
    Text(text, style = MonoStyle, color = Neon.TextPrimary, maxLines = 2, modifier = Modifier.testTag("record_counter"))
}

@Composable
internal fun RecDot() {
    // Tour 10, ANIM-1: the blink steps on the shared grid of what moves (an infinite transition asked for every frame).
    val ms = com.pocketstudio.ui.rememberMovingMillis()
    Box(
        Modifier.size(16.dp).graphicsLayer { alpha = com.pocketstudio.ui.movingBreath(ms.value, 500, 0.35f, 1f) }
            .clip(CircleShape).background(Neon.Red),
    )
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun DoneCard(take: NoteTakeUi, grew: Pair<Int, Int>?, actions: RecordBarActions, modifier: Modifier) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Neon.SurfaceHigh)
            .padding(10.dp).testTag("take_done"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(take.summary(), style = MaterialTheme.typography.titleSmall, modifier = Modifier.testTag("take_summary"))
        // T17-94: the loop the user plays over got longer: said here, where the keeping is.
        if (grew != null && take.source == TakeSource.CAPTURE) {
            Text(
                tr("La boucle s'allonge : %1\$s, maintenant %2\$d.", trCount(grew.first, "1 mesure", "%d mesures"), grew.second),
                style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary, modifier = Modifier.testTag("take_loop_grew"),
            )
        }
        // Tour 11, mo17 (« ✓ Remettre en rythme » smaller than on the card above; Opnieuw, Weghalen under Houden): the
        // three words share one size, the same on every card (the longest of each place's words decides, ✓ included).
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        val labels = MaterialTheme.typography.labelLarge
        val unit = (maxWidth - 16.dp) / 3.3f
        val words = sharedWholeWordsSize(listOf(tr("Garder") to labels, tr("Refaire") to labels, tr("Enlever") to labels), unit - BUTTON_TEXT_ROOM, labels.fontSize.value * 0.72f)
        val inTimeWords = sharedWholeWordsSize(listOf("✓ " + tr("Remettre en rythme") to labels), unit * 1.3f - BUTTON_TEXT_ROOM, labels.fontSize.value * 0.72f)
        val size = if (words != null && inTimeWords != null) minOf(words, inTimeWords).sp else androidx.compose.ui.unit.TextUnit.Unspecified
        val style = labels.copy(fontSize = size)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = actions.keep, contentPadding = ButtonDefaults.TextButtonContentPadding, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("take_keep")) {
                WholeWordsText(tr("Garder"), style = style, textAlign = TextAlign.Center)
            }
            if (take.canPutInTime) {
                val inTime = take.strength != null
                OutlinedButton(
                    onClick = { actions.inTime(1f) },
                    // The way on: in the accent, filled once done.
                    colors = if (inTime) ButtonDefaults.outlinedButtonColors(containerColor = Neon.Cyan.copy(alpha = 0.22f), contentColor = Neon.TextPrimary)
                    else ButtonDefaults.outlinedButtonColors(contentColor = Neon.Cyan),
                    contentPadding = ButtonDefaults.TextButtonContentPadding,
                    modifier = Modifier.weight(1.3f).heightIn(min = 48.dp).testTag("take_in_time")
                        .semantics { if (inTime) contentDescription = tr("Remise en rythme") },
                ) {
                    WholeWordsText((if (inTime) "✓ " else "") + tr("Remettre en rythme"), style = style, textAlign = TextAlign.Center)
                }
            }
            OutlinedButton(onClick = actions.redo, colors = ButtonDefaults.outlinedButtonColors(contentColor = Neon.TextPrimary), contentPadding = ButtonDefaults.TextButtonContentPadding, modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("take_redo")) {
                WholeWordsText(if (take.source == TakeSource.CAPTURE) tr("Enlever") else tr("Refaire"), style = style, textAlign = TextAlign.Center)
            }
        }
        }
        if (take.tuned) {
            // For pros: how far onto the sixteenths, and back as played (nothing was lost).
            androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val chip = pillColors()
                FilterChip(selected = take.strength == null, onClick = actions.asPlayed, label = { Text(tr("Comme joué")) }, colors = chip, modifier = Modifier.testTag("take_as_played"))
                IN_TIME_STRENGTHS.forEach { k ->
                    val pct = (k * 100).roundToInt()
                    FilterChip(
                        selected = take.strength == k, onClick = { actions.inTime(k) }, label = { Text(percent(pct)) }, colors = chip,
                        modifier = Modifier.testTag("take_strength_$pct"),
                    )
                }
            }
        }
    }
}

/** The record bar of an editor, wired to the ViewModel: [label] on its button, takes of [source]. */
@Composable
fun recordBarUi(vm: com.pocketstudio.app.rhythm.RhythmViewModel, label: String, source: TakeSource): RecordBarUi {
    val take by vm.noteTake.collectAsStateWithLifecycle()
    val empty by vm.takeEmpty.collectAsStateWithLifecycle()
    // T17-92: only what this bar's own button keeps (see [com.pocketstudio.app.rhythm.RhythmViewModel.keepPlayed]).
    val canKeep by when (source) {
        TakeSource.KEYS -> vm.canKeepKeys
        TakeSource.PADS -> vm.canKeepPads
        else -> vm.canKeepPlayed
    }.collectAsStateWithLifecycle()
    val grew by vm.keptLoop.collectAsStateWithLifecycle()
    val mic by vm.audioRecording.collectAsStateWithLifecycle()
    val live by vm.take.collectAsStateWithLifecycle()
    val canUndoLast by vm.takeCanUndo.collectAsStateWithLifecycle()
    val project by vm.project.collectAsStateWithLifecycle()
    val session by vm.sessionUi.collectAsStateWithLifecycle()
    // Changes once a bar at most, read only by the counter.
    val bar = vm.playBar.collectAsStateWithLifecycle()
    return RecordBarUi(
        take, label,
        counter = { takeCounter(project, session.shownSongIndex, bar.value) },
        // The 303's take records its knobs: nothing played on keys or pads to keep there.
        canKeepPlayed = canKeep && source != TakeSource.ACID,
        grew = grew,
        enabled = mic == null && !live.running,
        empty = empty,
        canUndoLast = canUndoLast,
        // Hands-on audit M5: recording on the keys, where a beginner looked for the notes.
        help = if (source == TakeSource.KEYS) com.pocketstudio.app.help.ScreenHelp.RECORD_KEYS else null,
    )
}

fun recordBarActions(
    vm: com.pocketstudio.app.rhythm.RhythmViewModel, source: TakeSource,
    /** The Mode simple's « Enregistrer ma mélodie »: on « Ma mélodie » (see [com.pocketstudio.app.rhythm.RhythmViewModel.recordMelodyTake]). */
    melody: Boolean = false,
) = RecordBarActions(
    record = { if (melody) vm.recordMelodyTake() else vm.recordTake(source) }, keep = vm::keepTakeAndSay, inTime = vm::takeInTime, asPlayed = vm::takeAsPlayed,
    redo = vm::redoTake, keepPlayed = { vm.keepPlayed(source) }, undoLast = vm::undoLastTakeGesture,
)
