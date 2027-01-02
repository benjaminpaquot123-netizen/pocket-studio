package com.pocketstudio.app.record

import androidx.compose.ui.draw.alpha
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.automirrored.filled.Undo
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
import androidx.compose.ui.unit.em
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
    val density = androidx.compose.ui.platform.LocalDensity.current
    var idleHeight by remember(compact, screenWidth, density.fontScale, com.pocketstudio.ui.LocalUiScale.current, com.pocketstudio.model.i18n.I18n.lang) { mutableStateOf(0.dp) }
    when {
        take == null -> IdleBar(ui, actions, modifier.onSizeChanged { idleHeight = with(density) { it.height.toDp() } }, compact)
        take.phase == TakePhase.DONE -> DoneCard(take, ui.grew, actions, modifier)
        // S-t17mix-1: the height the button has, to the dp. Not known yet (the page opened, or the letters changed, during a
        // take): the button takes its place for that one frame, neither seen nor said, and is measured.
        idleHeight <= 0.dp -> IdleBar(ui, RecordBarActions(), modifier.alpha(0f).clearAndSetSemantics {}.onSizeChanged { idleHeight = with(density) { it.height.toDp() } }, compact)
        else -> RunningBar(ui, take, actions, modifier, idleHeight)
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

/**
 * The count-in and the take, on one line exactly [height] high, the height « ● Enregistrer » had (C18T-35, AIL-27: the
 * keys under the bar do not move under the fingers as the take starts). S-t17mix-1, lot P-06: at every size of letters
 * and every width now, no longer from 115 % on only; its words get smaller before the bar grows.
 */
@Composable
private fun RunningBar(ui: RecordBarUi, take: NoteTakeUi, actions: RecordBarActions, modifier: Modifier, height: Dp) {
    val counting = take.phase == TakePhase.COUNT_IN
    // 48 dp of « Arrêter » and « Annuler » first: on a low bar (lying down) no room above them.
    val edge = ((height - 48.dp) / 2).coerceIn(0.dp, LOW_PAD / 2)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val width = maxWidth
        Row(
            Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(16.dp)).background(Neon.Red.copy(alpha = 0.16f))
                .padding(horizontal = LOW_EDGE, vertical = edge).testTag("record_running"),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LOW_GAP),
        ) {
            if (counting) {
                Text("${take.beatsLeft}", style = lowFigure(), color = Neon.Red, modifier = Modifier.testTag("record_count").semantics { liveRegion = LiveRegionMode.Polite })
                CountInWords(lowCountInRoom(width), height - LOW_PAD, Modifier.weight(1f).height(height - LOW_PAD))
            } else {
                RecDot()
                TakeWords(ui, take, Modifier.weight(1f).height(height - LOW_PAD))
                val side = undoLastWidth(undoLastWord(take.source), ui, take, width - LOW_EDGE * 2 - REC_DOT - lowStopWidth() - LOW_GAP * 3, height - LOW_PAD)
                UndoLast(ui, take.source, side, actions)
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
}

/** What « ↶ » takes off a take played on [source]: one at a time, the last one (V2-358). */
private fun undoLastWord(source: TakeSource): String = if (source == TakeSource.KEYS) tr("Dernière note") else tr("Dernier coup")

/**
 * How wide « ↶ » is, over its [word] on two lines: as wide as they ask in [room], that it shares with [TakeWords], as long
 * as those still read whole; 48 dp at least. The same all along the take: nothing moves under the finger.
 */
@Composable
private fun undoLastWidth(word: String, ui: RecordBarUi, take: NoteTakeUi, room: Dp, height: Dp): Dp {
    val type = MaterialTheme.typography
    val reads = wordsRead()
    val style = undoLastStyle()
    val title = tr("Enregistrement")
    val counter = ui.counter()?.substringAfterLast(" · ")?.replace(Regex("[0-9]+"), "00")
    val kept = (if (take.source == TakeSource.KEYS) take.copy(notes = 99, hits = 0) else take.copy(notes = 0, hits = 99)).shortSummary()
    return remember(reads, word, title, counter, kept, room, height, style) {
        val wanted = generateSequence(48.dp) { it + 2.dp }.takeWhile { it < 96.dp }.firstOrNull { reads(word, style, it - UNDO_EDGE, height, 2, 1f) } ?: 96.dp
        generateSequence(wanted) { it - 2.dp }.takeWhile { it > 48.dp }.firstOrNull { side ->
            reads(title, type.titleMedium.tight(), room - side, height, 1, COUNT_IN_LEAST) &&
                (counter == null || reads(counter, MonoStyle.tight(), room - side, height, 1, COUNT_IN_LEAST)) &&
                reads(kept, type.bodySmall.tight(), room - side, height, 1, COUNT_IN_LEAST)
        } ?: 48.dp
    }
}

@Composable
private fun undoLastStyle() = MaterialTheme.typography.labelSmall.tight()

/** SONS-56: the last note or hit played comes off, the take going on. Always there while it records (greyed until something is played): nothing moves under the finger. */
@Composable
private fun UndoLast(ui: RecordBarUi, source: TakeSource, width: Dp, actions: RecordBarActions) {
    val said = if (source == TakeSource.KEYS) tr("Annuler la dernière note jouée") else tr("Annuler le dernier coup joué")
    androidx.compose.material3.TextButton(
        onClick = actions.undoLast, enabled = ui.canUndoLast,
        shape = RoundedCornerShape(14.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = androidx.compose.material3.LocalContentColor.current),
        modifier = Modifier.width(width).fillMaxHeight().testTag("record_undo_last").semantics { contentDescription = said },
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, Modifier.size(18.dp))
            // V2-358: what goes, said under the arrow as « Arrêter » is under ■.
            WholeWordsText(undoLastWord(source), style = undoLastStyle(), textAlign = TextAlign.Center, minScale = COUNT_IN_LEAST)
        }
    }
}

/** [RunningBar]'s room around its words: its edges, and the gaps between its four places. */
private val LOW_EDGE = 8.dp
private val LOW_GAP = 6.dp
private val REC_DOT = 16.dp
/** « ↶ »'s word never touches the sides of its button. */
private val UNDO_EDGE = 4.dp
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

/** The big figure of the count-in in [RunningBar]: up to 130 %, then its room goes to the words. */
@Composable
private fun lowFigure() = MaterialTheme.typography.displaySmall.let {
    val less = minOf(1f, 1.3f / androidx.compose.ui.platform.LocalDensity.current.fontScale)
    it.copy(fontSize = 34.sp * less, lineHeight = 40.sp * less, fontWeight = FontWeight.Bold)
}

/** Whether a text reads whole, no word cut, in a room given its width, height and lines, at the smallest [WholeWordsText] makes it ([scale] of its size). */
private typealias Reads = (text: String, style: androidx.compose.ui.text.TextStyle, width: Dp, height: Dp, lines: Int, scale: Float) -> Boolean

@Composable
private fun wordsRead(): Reads {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 0)
    return remember(density, measurer) {
        { text, style, width, height, lines, scale ->
            with(density) {
                val r = measurer.measure(
                    text, style.copy(fontSize = style.fontSize * (scale / (fontScale / 1.3f).coerceAtLeast(1f))), maxLines = lines,
                    constraints = androidx.compose.ui.unit.Constraints(maxWidth = width.roundToPx().coerceAtLeast(1), maxHeight = height.roundToPx().coerceAtLeast(1)),
                )
                !r.hasVisualOverflow && !com.pocketstudio.ui.splitsAWord(r, text)
            }
        }
    }
}

/** Lines close together, and closer as the words get smaller: three of them stand in the button's height. */
private fun androidx.compose.ui.text.TextStyle.tight() = copy(lineHeight = 1.15.em, letterSpacing = 0.sp)

@Composable
private fun lowFigureWidth(): Dp {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val figure = androidx.compose.ui.text.rememberTextMeasurer().measure("4", lowFigure()).size.width
    return with(density) { figure.toDp() }
}

/** The words' room beside the figure and « Arrêter », in a bar [width] wide. */
@Composable
private fun lowCountInRoom(width: Dp): Dp = width - LOW_EDGE * 2 - lowFigureWidth() - lowStopWidth() - LOW_GAP * 2

/** « Décompte »'s share of the height, over its sentence. */
private const val LOW_TITLE = 0.42f

/** The smallest the words of the count-in, and those of the take (three lines), are made. */
private const val COUNT_IN_LEAST = 0.72f
private const val TAKE_LEAST = 0.5f

/**
 * « Décompte · Prêt ? » (V1-126; « Décompte » alone where the line has no room for both) and, where it reads, its sentence
 * under it. S-barreprise-3: what is not written is said by TalkBack, « Prêt ? » always before the sentence.
 */
@Composable
private fun CountInWords(room: Dp, height: Dp, modifier: Modifier) {
    val title = tr("Décompte")
    val ready = tr("Prêt ?")
    val both = "$title · $ready"
    val sentence = tr("La prise commence après le décompte.")
    val titles = MaterialTheme.typography.titleMedium.tight()
    val small = MaterialTheme.typography.bodySmall.tight()
    val reads = wordsRead()
    val sentenceToo = reads(title, titles, room, height * LOW_TITLE, 1, COUNT_IN_LEAST) && reads(sentence, small, room, height * (1f - LOW_TITLE), 2, COUNT_IN_LEAST)
    val high = if (sentenceToo) height * LOW_TITLE else height
    val shown = if (reads(both, titles, room, high, 1, COUNT_IN_LEAST)) both else title
    val said = "$title. $ready" + if (sentenceToo) "" else " $sentence"
    Column(modifier, verticalArrangement = Arrangement.Center) {
        Box(Modifier.weight(LOW_TITLE), contentAlignment = Alignment.CenterStart) {
            WholeWordsText(shown, Modifier.semantics { contentDescription = said }, style = titles, maxLines = 1, minScale = COUNT_IN_LEAST)
        }
        if (sentenceToo) Box(Modifier.weight(1f - LOW_TITLE), contentAlignment = Alignment.CenterStart) {
            WholeWordsText(sentence, style = small, color = Neon.TextSecondary, minScale = COUNT_IN_LEAST)
        }
    }
}

/**
 * The take's three lines: « Enregistrement » in one piece (V2-240, R-35-130), where the take is, what it kept (its place
 * blank until the first note). A counter too long for its line (S-barreprise-2: a very long part name) leaves its part's
 * name to TalkBack and keeps its bars.
 */
@Composable
private fun TakeWords(ui: RecordBarUi, take: NoteTakeUi, modifier: Modifier) {
    val type = MaterialTheme.typography
    val counter = ui.counter()
    val counters = MonoStyle.tight()
    val small = type.bodySmall.tight()
    val reads = wordsRead()
    val title = if (counter != null) 0.37f else 0.6f
    val keptShare = if (counter != null) 0.29f else 0.4f
    Column(modifier) {
        Box(Modifier.fillMaxWidth().weight(title), contentAlignment = Alignment.CenterStart) {
            WholeWordsText(tr("Enregistrement"), style = type.titleMedium.tight(), color = Neon.RedText, maxLines = 1, minScale = TAKE_LEAST)
        }
        if (counter != null) BoxWithConstraints(Modifier.fillMaxWidth().weight(1f - title - keptShare), contentAlignment = Alignment.CenterStart) {
            val whole = reads(counter, counters, maxWidth, maxHeight, 1, TAKE_LEAST)
            WholeWordsText(
                if (whole) counter else counter.substringAfterLast(" · "),
                Modifier.testTag("record_counter").semantics { if (!whole) contentDescription = counter },
                style = counters, color = Neon.TextPrimary, maxLines = 1, minScale = TAKE_LEAST,
            )
        }
        BoxWithConstraints(Modifier.fillMaxWidth().weight(keptShare), contentAlignment = Alignment.CenterStart) {
            // Round 3, n° 37 (seat B b, TalkBack): each note kept is said and seen as it is played.
            val kept = take.summary()
            // « Ta prise : 3 notes » where it reads as well as the count-in's sentence, « 3 notes » else.
            if (take.notes > 0 || take.hits > 0) WholeWordsText(
                if (reads(kept, small, maxWidth, maxHeight, 1, COUNT_IN_LEAST)) kept else take.shortSummary(), Modifier.testTag("record_kept").semantics { liveRegion = LiveRegionMode.Polite; contentDescription = kept },
                style = small, color = Neon.TextPrimary, maxLines = 1, minScale = TAKE_LEAST,
            )
        }
    }
}

@Composable
internal fun RecDot() {
    // Tour 10, ANIM-1: the blink steps on the shared grid of what moves (an infinite transition asked for every frame).
    val ms = com.pocketstudio.ui.rememberMovingMillis()
    Box(
        Modifier.size(REC_DOT).graphicsLayer { alpha = com.pocketstudio.ui.movingBreath(ms.value, 500, 0.35f, 1f) }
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
        // Lot P-06 (360 dp at 200 % of text and 130 % of interface: « Gard/er », « Refa/ire », « Remettre en … »): the three on
        // one line only while they read there; else « Remettre en rythme » under the two others, or each on its own line.
        val inARow = words != null && inTimeWords != null
        val floor = labels.fontSize.value * 0.72f
        val longest = listOf(tr("Garder"), tr("Refaire"), tr("Enlever")).map { it to labels }
        val halves = if (inARow) null else sharedWholeWordsSize(longest, (maxWidth - 8.dp) / 2 - BUTTON_TEXT_ROOM, floor)
        val lines = if (inARow) null else sharedWholeWordsSize(longest + ("✓ " + tr("Remettre en rythme") to labels), maxWidth - BUTTON_TEXT_ROOM, floor)
        val size = listOfNotNull(words.takeIf { inARow }, inTimeWords.takeIf { inARow }, halves, lines).minOrNull()?.sp ?: androidx.compose.ui.unit.TextUnit.Unspecified
        val style = labels.copy(fontSize = size)
        val keep: @Composable (Modifier) -> Unit = {
            Button(onClick = actions.keep, contentPadding = ButtonDefaults.TextButtonContentPadding, modifier = it.heightIn(min = 48.dp).testTag("take_keep")) {
                WholeWordsText(tr("Garder"), style = style, textAlign = TextAlign.Center)
            }
        }
        val putInTime: @Composable (Modifier) -> Unit = {
            val inTime = take.strength != null
            OutlinedButton(
                onClick = { actions.inTime(1f) },
                // The way on: in the accent, filled once done.
                colors = if (inTime) ButtonDefaults.outlinedButtonColors(containerColor = Neon.Cyan.copy(alpha = 0.22f), contentColor = Neon.TextPrimary)
                else ButtonDefaults.outlinedButtonColors(contentColor = Neon.Cyan),
                contentPadding = ButtonDefaults.TextButtonContentPadding,
                modifier = it.heightIn(min = 48.dp).testTag("take_in_time")
                    .semantics { if (inTime) contentDescription = tr("Remise en rythme") },
            ) {
                WholeWordsText((if (inTime) "✓ " else "") + tr("Remettre en rythme"), style = style, textAlign = TextAlign.Center)
            }
        }
        val redo: @Composable (Modifier) -> Unit = {
            OutlinedButton(onClick = actions.redo, colors = ButtonDefaults.outlinedButtonColors(contentColor = Neon.TextPrimary), contentPadding = ButtonDefaults.TextButtonContentPadding, modifier = it.heightIn(min = 48.dp).testTag("take_redo")) {
                WholeWordsText(if (take.source == TakeSource.CAPTURE) tr("Enlever") else tr("Refaire"), style = style, textAlign = TextAlign.Center)
            }
        }
        if (inARow) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            keep(Modifier.weight(1f))
            if (take.canPutInTime) putInTime(Modifier.weight(1.3f))
            redo(Modifier.weight(1f))
        } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (halves != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                keep(Modifier.weight(1f))
                redo(Modifier.weight(1f))
            } else {
                keep(Modifier.fillMaxWidth())
                redo(Modifier.fillMaxWidth())
            }
            if (take.canPutInTime) putInTime(Modifier.fillMaxWidth())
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
