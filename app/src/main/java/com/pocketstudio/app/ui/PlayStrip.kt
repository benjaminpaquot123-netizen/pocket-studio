package com.pocketstudio.app.ui

import com.pocketstudio.model.heardSceneSteps
import com.pocketstudio.ui.ScaledDropdownMenu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import com.pocketstudio.app.learn.spot
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneLabel
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.songBars
import com.pocketstudio.model.songStepOf
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.RollingText
import com.pocketstudio.ui.Neon

/**
 * Where the music is, or where ▶ starts: part [name], bar [bar] (from 1) of [bars]. [loop]: the
 * part loops (« ⟳ Partie »), the bars are the part's; else they are the whole song's.
 */
data class PlayPosition(
    val name: String, val bar: Int, val bars: Int, val loop: Boolean = false,
    /** Tour 6 lot 7 (U1): the part queued to come next (« Jouer depuis… » while the song plays), null: none. */
    val next: String? = null,
    /** S-n7-5: the beat of [bar] (from 1) while it plays, null: not said (stopped, a start is a bar's first beat). */
    val beat: Int? = null,
) {
    /**
     * REP-TUTO-4, T17-30 and TUTOB-35: stopped, [name] is where the song starts and not the part shown (« départ » is
     * said beside the bar). Out of the constructor: the same place in the song stays the same position.
     */
    var start: Boolean = false
        internal set
}

/** How a part is named in the strip: its section name (« Refrain »), else its scene's letter. */
fun partName(p: Project, scene: Int): String =
    p.sceneLabel(scene).takeIf { it.isNotBlank() }?.let(Scene::shownLabel) ?: Scene.NAMES.getOrElse(scene) { "?" }

/**
 * The position said under the top bar. Playing the song: the part playing ([songIndex]) and the
 * song's bar [bar] (from 0, -1 not known yet). Playing a scene in a loop: that scene's bar.
 * Stopped: where ▶ starts, the part [playFrom] of the song, or the scene shown with [loopPart].
 * Null: nothing to say (stopped, no song).
 */
fun playPosition(p: Project, playing: Boolean, songIndex: Int, bar: Int, playFrom: Int, loopPart: Boolean, queued: Int = -1): PlayPosition? {
    val spb = p.stepsPerBar.coerceAtLeast(1)
    val songBars = p.songBars.coerceAtLeast(1)
    // Tour 6, P6 (coquille2): its audio bricks counted too (a 6-bar take put in the Live: « mesure 3/6 », not « 1/1 »).
    val sceneBars = ((p.heardSceneSteps(p.scene) + spb - 1) / spb).coerceAtLeast(1)
    val song = p.song
    return when {
        playing && songIndex >= 0 && songIndex < song.size -> {
            val start = p.songStepOf(songIndex) / spb
            PlayPosition(
                partName(p, song[songIndex].scene),
                // V1-228: past the song's end (it loops), back at its start, as Structure and the timeline count it.
                com.pocketstudio.app.session.stepInSong(if (bar >= 0) bar else start, songBars) + 1, songBars,
                // Tour 6 lot 7 (U1): the part queued (« Jouer depuis… » while the song plays), said until it comes.
                next = queued.takeIf { it in song.indices && it != songIndex }?.let { partName(p, song[it].scene) },
            )
        }
        // V1-069: « ▶ le morceau » without a song, « À la fin : s'arrêter »: one pass, no loop.
        playing -> PlayPosition(partName(p, p.scene), bar.coerceIn(0, sceneBars - 1) + 1, sceneBars, loop = !com.pocketstudio.app.rhythm.partPlaysOnce)
        song.isEmpty() -> null
        loopPart -> PlayPosition(partName(p, p.scene), 1, sceneBars, loop = true)
        else -> {
            // Stopped: where ▶ starts (review G1, tour 9: naming the edited part needs ▶ to start there too, the view model's).
            val from = playFrom.takeIf { it in song.indices } ?: 0
            PlayPosition(partName(p, song[from].scene), p.songStepOf(from) / spb + 1, songBars).also { it.start = song[from].scene != p.scene }
        }
    }
}

/** What the play strip shows. */
class PlayStripUi(
    val tempoBpm: Double,
    /** The project has a song: ▶ plays it (unless [loopPart]); « ⟳ Partie » and « Jouer depuis… » show. */
    val hasSong: Boolean,
    val loopPart: Boolean,
    val playing: Boolean,
    /** The position: read where it is shown, so only that text follows the bars (once a bar). */
    val position: () -> PlayPosition?,
    /** The song's parts, named as « Jouer depuis… » lists them. */
    val parts: List<String> = emptyList(),
    /** The tracks soloed: the strip says it itself (V2-009: [SoloBanner] under it pushed the page down). */
    val soloed: List<String> = emptyList(),
    /** Phase 36: the « ? » that labels the screen, lit while the labels show (null: no « ? » here). */
    val helpOn: Boolean? = null,
    /** « ⟳ Partie » shown (with a song); false: the Mode simple's lighter strip. */
    val loopChip: Boolean = true,
    /** Lot 4d: false where the page shows the tempo itself (the Live page's bar). */
    val showTempo: Boolean = true,
    /** V2-111: the names of the pads' loops sounding: said with a ■ that stops them (empty: nothing). */
    val padLoops: List<String> = emptyList(),
)

class PlayStripActions(
    /** A touch on the tempo: the tempo sheet (keypad, ready-made tempos, tap). */
    val openTempo: () -> Unit = {},
    /** − and + a BPM beside the tempo (the Live page; null: the tempo alone). */
    val nudgeTempo: ((Int) -> Unit)? = null,
    val setLoopPart: (Boolean) -> Unit = {},
    /** « Jouer depuis… »: the song from that part. */
    val playFrom: (Int) -> Unit = {},
    /** « Jouer depuis… › Tout le morceau, du début »: the whole song from its first bar, « ⟳ Boucler » off. */
    val playWholeSong: () -> Unit = {},
    /** The « Solo » chip: every solo off. */
    val clearSolos: () -> Unit = {},
    /** « ? »: the screen's labels shown, or hidden again. */
    val toggleHelp: () -> Unit = {},
    /** A long press on « ? »: « Signaler un bug » (null: none). */
    val reportBug: (() -> Unit)? = null,
    /** V2-111: the ■ beside the pads' loops: every pad stops. */
    val stopPads: () -> Unit = {},
)

/**
 * Right under the top bar, on every tab: the tempo (a touch to change it), where the music is
 * (or where ▶ starts; a touch to play from another part), the « Solo » chip when the strip has
 * to say it ([PlayStripUi.soloed]), and « ⟳ Partie », under ▶: on, ▶ loops the part being edited
 * instead of playing the song. Every control is touchable over the strip's whole height (48 dp).
 */
@Composable
fun PlayStrip(ui: PlayStripUi, actions: PlayStripActions) = BoxWithConstraints(
    Modifier.fillMaxWidth()
        .background(lerp(Neon.Background, Color.Black, 0.1f))
        .drawBehind { drawLine(Color.White.copy(alpha = 0.07f), Offset(0f, size.height - 1f), Offset(size.width, size.height - 1f), 1f) }
        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
) {
    // Taller with a big text size (the position is two lines), never shorter than STRIP_HEIGHT.
    // Tour 5, lot « langues »: a tall script (Arabic, Hindi) makes the position's two lines taller than the font says
    // (« المازورة 1/3 » was cut at its foot, even at 100 %): a little more room for them.
    val tall = com.pocketstudio.model.i18n.I18n.lang in TALL_SCRIPTS
    // Lot TUTO-ECRANS: the tall script's room is a floor, not a product: at 200 % the two lines already have 80 dp (Arabic
    // at 360 dp left no whole grid cell above the tutorial with 112 dp).
    val height = STRIP_HEIGHT * maxOf(LocalDensity.current.fontScale, if (tall) TALL_SCRIPT_ROOM else 1f)
    // A narrow strip (a small phone, a big text size): the chips keep their icon alone, so the
    // position keeps its words (never « … / me »). The Solo chip gives way first.
    // The « ? » (phase 36) takes a chip's room too.
    val roomForWords = maxWidth / maxOf(1f, LocalDensity.current.fontScale)
    // V2-111: a solo and the pads' loops at once on a phone: « ⟳ » off gives its place to the names until one of them stops.
    val crowded = ui.padLoops.isNotEmpty() && ui.soloed.isNotEmpty() && roomForWords < CROWDED_BELOW
    val loop = ui.hasSong && ui.loopChip && (ui.loopPart || !crowded)
    val chips = (if (ui.soloed.isNotEmpty()) 1 else 0) + (if (loop) 1 else 0) + (if (ui.helpOn != null) 1 else 0)
    // Tour 10, F105-reste: the room as the words see it (a big text size makes it narrower: « Boucler » at 200 % left the
    // part's name « Re… » on a 360 dp phone).
    val room = roomForWords
    val soloIconOnly = ui.soloed.isNotEmpty() && room < COMPACT_BELOW
    // On, « ⟳ Boucler » keeps its word where it fits beside the « ? » (remix lot 1: an orange ⟳ alone did
    // not say that ▶ loops one part instead of playing the song); off, its icon is enough.
    val loopIconOnly = ui.hasSong && (
        if (ui.loopPart) room < (if (chips >= 3) COMPACT_BELOW else LOOP_WORD_BELOW)
        else room < (if (chips >= 2) COMPACT_BELOW else 300.dp)
        )
    // Tour 9, F105: a narrow strip with a big text size puts « BPM » under the tempo's figure, so the position keeps the
    // room for its bars whole (« 1/84 » was cut at 200 % on a 360 dp phone).
    // Tour 10, F105-reste: a phone under 300 dp of room (360 dp at 130 %) too, so the part's name reads whole (« Par… »).
    val tempoStacked = crowded || maxWidth < COMPACT_BELOW && (LocalDensity.current.fontScale > 1.25f || room < NARROW_BELOW)
    Row(
        Modifier.fillMaxWidth().height(height).padding(horizontal = 6.dp).testTag("play_strip"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val nudge = actions.nudgeTempo
        if (nudge != null) {
            // « − 113 + »: always at hand on the Live page (held, they repeat); the figure opens the sheet.
            RepeatingIconButton({ nudge(-1) }, Modifier.widthIn(min = TOUCH_HEIGHT).requiredHeight(TOUCH_HEIGHT).testTag("top_tempo_minus")) {
                Icon(Icons.Filled.Remove, contentDescription = tr("Tempo moins"), modifier = Modifier.size(18.dp))
            }
            TempoButton(ui.tempoBpm, actions.openTempo, tempoStacked)
            RepeatingIconButton({ nudge(+1) }, Modifier.widthIn(min = TOUCH_HEIGHT).requiredHeight(TOUCH_HEIGHT).testTag("top_tempo_plus")) {
                Icon(Icons.Filled.Add, contentDescription = tr("Tempo plus"), modifier = Modifier.size(18.dp))
            }
        } else if (ui.showTempo) {
            TempoButton(ui.tempoBpm, actions.openTempo, tempoStacked)
        }
        // V2-111: the pads' loops are named over where the song is, their ■ beside: one place for both, whatever the width.
        if (ui.padLoops.isEmpty()) PositionLabel(ui, actions, Modifier.weight(1f), arrow = room >= NARROW_BELOW)
        else Row(Modifier.weight(1f).testTag("top_pads"), verticalAlignment = Alignment.CenterVertically) {
            PositionLabel(ui, actions, Modifier.weight(1f, fill = false), arrow = room >= COMPACT_BELOW, loops = shortList(ui.padLoops))
            StopPadLoops(ui.padLoops, actions.stopPads)
        }
        if (ui.soloed.isNotEmpty()) SoloChip(ui.soloed, actions.clearSolos, iconOnly = soloIconOnly)
        if (loop) LoopPartChip(ui.loopPart, actions.setLoopPart, iconOnly = loopIconOnly)
        ui.helpOn?.let { on -> HelpLabelsButton(on, actions.toggleHelp, actions.reportBug) }
    }
}

/**
 * The strip's height: 40 dp (the top bar, this strip and the « Prochaine étape » line cost 120 dp
 * together on a phone). Each control is still touchable over [TOUCH_HEIGHT], both ways (DESIGN.md,
 * rule 4): its touch target overflows the strip by 4 dp above and below, into the bars' margins.
 */
val STRIP_HEIGHT = 40.dp

/** The least touch target of each control of the strip. */
val TOUCH_HEIGHT = 48.dp

/** Under this width, a solo and the pads' loops together leave no place for « ⟳ » off. */
private val CROWDED_BELOW = 480.dp

/** Under this width, the strip's chips show their icon alone. */
private val COMPACT_BELOW = 400.dp

/** Under this width « ⟳ Boucler », on, shows its icon alone (with the « ? » beside it: the position keeps its 96 dp). */
private val LOOP_WORD_BELOW = 340.dp

/** The height of a chip's drawn pill, inside its 48 dp touch target. */
private val CHIP_HEIGHT = 32.dp

/** The scripts whose lines stand taller than their font size says (tour 5, lot « langues »). */
private val TALL_SCRIPTS = setOf(com.pocketstudio.model.i18n.Lang.AR, com.pocketstudio.model.i18n.Lang.HI)
private const val TALL_SCRIPT_ROOM = 1.4f

/** Under this room the tempo puts « BPM » under its figure and the position drops its ▾: the part's name keeps its room. */
private val NARROW_BELOW = 300.dp

/** The least width of the position: its part's name and « mes. 9/60 » stay readable whatever the chips. */
private val POSITION_MIN = 96.dp

/** A control of the strip: 48 dp of touch target both ways, centred on the strip's height. */
private fun Modifier.control(): Modifier = widthIn(min = TOUCH_HEIGHT).requiredHeight(TOUCH_HEIGHT)

/** The tempo in a small dark window, like a hardware display; a touch opens the tempo sheet. */
@Composable
private fun TempoButton(bpm: Double, open: () -> Unit, stacked: Boolean = false) {
    val shape = RoundedCornerShape(8.dp)
    val said = tr("Tempo : %d BPM", Math.round(bpm).toInt())
    // Touched over the strip's whole height; the window drawn smaller inside.
    Box(
        // Tour 5, lot « langues » (200 % in Arabic: « السرعة » past the strip's foot): it grows with the font, as the position.
        Modifier.widthIn(min = TOUCH_HEIGHT).requiredHeightIn(min = TOUCH_HEIGHT).clip(shape)
            .clickable(role = Role.Button, onClickLabel = tr("Changer le tempo"), onClick = open)
            .semantics(mergeDescendants = true) { contentDescription = said }
            .spot("top_tempo", tr("Tempo"))
            .testTag("top_tempo"),
        contentAlignment = Alignment.Center,
    ) {
        val window = Modifier.clip(shape).background(Color.Black.copy(alpha = 0.35f)).border(1.dp, Color.White.copy(alpha = 0.08f), shape)
        if (stacked) Column(window.padding(horizontal = 6.dp, vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            RollingText("${Math.round(bpm)}", style = MonoStyle.copy(fontSize = 16.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold), color = Neon.Cyan)
            Text(tr("BPM"), style = MaterialTheme.typography.labelSmall.copy(lineHeight = 12.sp), color = Neon.TextSecondary, maxLines = 1)
        } else Row(window.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.Bottom) {
            RollingText("${Math.round(bpm)}", style = MonoStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold), color = Neon.Cyan)
            Text(" " + tr("BPM"), style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary)
        }
    }
}

/**
 * Tour 9, F105: the bar, its figures always whole. The longest of « mesure 9/84 », « mes. 9/84 » and « 9/84 » that fits the
 * room left (a narrow phone, a big text size, a long script); the figures alone at worst.
 * Tour 11, mo26 and MISC-20: the Mode simple never says « mes. »; « mesure 9/84 » gets smaller (down to 9 sp, 7 sp at a big text size) before
 * the figures go alone.
 * S-n7-5: with a [beat], « mes. 9.2/84 »; where no choice holds it, the bar alone as before.
 */
@Composable
internal fun BarsFitting(bar: Int, bars: Int, color: Color, beat: Int? = null) = BoxWithConstraints {
    val base = MonoStyle.copy(fontSize = 14.sp, lineHeight = 16.sp)
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val everyday = com.pocketstudio.model.i18n.I18n.everyday
    // Measured with the bar's widest figures, so the words do not come and go as the bars roll.
    val widest = bars.toString().replace(Regex("\\d"), "8").toInt()
    val least = if (androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f) 7 else 9
    val lang = com.pocketstudio.model.i18n.I18n.lang
    // Lot L17 (FIX-TE2 left): the pick reads only the widest figures, never the bar played: it is measured once per
    // room, language and length, not again at each bar (~100 measures a bar when nothing fits).
    val widestBeat = beat?.toString()?.replace(Regex("\\d"), "8")?.toInt()
    val pick = remember(widest, bars, widestBeat, everyday, least, lang, constraints, base, measurer) {
        // (text measured, its style), from the most said to the least; the index says the words.
        val choices = buildList {
            if (everyday) {
                // At a big text size a small sp still draws big letters: it may go further down there.
                for (size in 14 downTo least) add(0 to base.copy(fontSize = size.sp, lineHeight = 16.sp))
            } else {
                add(1 to base)
            }
            add(2 to base)
        }
        var said = widestBeat
        fun probe(kind: Int) = barWords(kind, widest, bars, said)
        // Lot FIX-TE: a tall script (Arabic) at 200 % draws its line taller than its font says (44 dp for 14 sp): under the
        // part's name only ~31 dp are left in the strip, and « المازورة 1/3 » was cut at its foot. Each choice must fit in
        // height too; when none does, the same choices a size smaller (never under 7 sp), tried only then.
        fun fits(kind: Int, style: androidx.compose.ui.text.TextStyle) =
            measurer.measure(probe(kind), style, maxLines = 1, softWrap = false).also { barsMeasured++ }.size.let { it.width <= constraints.maxWidth && it.height <= constraints.maxHeight }
        val smaller = choices.asSequence().flatMap { (kind, style) ->
            val from = style.fontSize.value.toInt() - 1
            (from downTo BAR_LEAST_SP).asSequence().map { kind to style.copy(fontSize = it.sp) }
        }
        // Lot FIX-TE2: when no size fits the height (a strip too short for any line), the bare figures are no shorter than the
        // words: the height buys nothing there, so the longest choice that fits the width is kept (« mes. 2/3 », not « 2/3 »),
        // at the least size, cut as little as it can be (a tall script).
        fun fitsWidth(kind: Int, style: androidx.compose.ui.text.TextStyle) =
            measurer.measure(probe(kind), style, maxLines = 1, softWrap = false).also { barsMeasured++ }.size.width <= constraints.maxWidth
        fun whole() = choices.firstOrNull { (kind, style) -> fits(kind, style) }
            ?: smaller.firstOrNull { (kind, style) -> fits(kind, style) }
            ?: choices.asSequence().map { (kind, style) -> kind to style.copy(fontSize = BAR_LEAST_SP.sp) }
                .firstOrNull { (kind, style) -> fitsWidth(kind, style) }
        val withBeat = if (said != null) whole() else null
        if (withBeat == null) said = null
        (withBeat ?: whole() ?: choices.last()) to (withBeat != null)
    }
    val (choice, saysBeat) = pick
    val (kind, style) = choice
    val text = barWords(kind, bar, bars, beat.takeIf { saysBeat })
    RollingText(text, style = style, color = color, maxLines = 1, softWrap = false, modifier = Modifier.testTag("top_position_bar"))
}

/** The bar's words: « mesure 9/84 » (0), « mes. 9/84 » (1), « 9/84 » (2); with its [beat], « mes. 9.2/84 » (every language writes « 9/84 »). */
private fun barWords(kind: Int, bar: Int, bars: Int, beat: Int? = null): String = when (kind) {
    0 -> tr("mesure %1\$d/%2\$d", bar, bars)
    1 -> tr("mes. %1\$d/%2\$d", bar, bars)
    else -> "$bar/$bars"
}.let { if (beat == null) it else it.replace("$bar/$bars", "$bar.$beat/$bars") }

/**
 * T18-11, V2-137: the word under the name (« en boucle », « départ »). No line height of its own: a fixed one stays as tall
 * while the letters get smaller, so in Arabic at 200 % the auto size went down to a dot of 1 sp to make it fit.
 */
@Composable
private fun underNameStyle() = MaterialTheme.typography.labelSmall.copy(lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified)

/** How many times the bar's words were measured (lot L17, FIX-TE2: a bar change must not measure them again). */
@androidx.annotation.VisibleForTesting internal var barsMeasured = 0

/** The least size of the bar's words when a tall script leaves them little height (lot FIX-TE). */
private const val BAR_LEAST_SP = 7

/**
 * V2-111: « Kick, Nappe » over the part playing and its bar; the song stopped, over « en boucle ». A touch still lists the
 * parts to play from. [loopIcon] false: the lit « ⟳ » chip beside says it already.
 */
@Composable
private fun LoopsOverPosition(loops: String, pos: PlayPosition?, playing: Boolean, loopIcon: Boolean) = Column {
    Text(
        loops, style = MaterialTheme.typography.labelLarge.copy(lineHeight = 16.sp), fontWeight = FontWeight.Bold, color = Neon.Acid,
        maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
        autoSize = com.pocketstudio.ui.WholeWordsAutoSize(11.sp, MaterialTheme.typography.labelLarge.fontSize),
        modifier = Modifier.testTag("top_pads_names"),
    )
    if (!playing || pos == null) Text(
        tr("en boucle"), style = underNameStyle(), color = Neon.Acid, maxLines = 1, softWrap = false,
        autoSize = com.pocketstudio.ui.WholeWordsAutoSize(BAR_LEAST_SP.sp, MaterialTheme.typography.labelSmall.fontSize),
    ) else if (pos.next != null) Text(
        tr("%s : ensuite", pos.next), style = MaterialTheme.typography.labelMedium.copy(lineHeight = 16.sp), color = Neon.Amber,
        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.testTag("top_position_next"),
    ) else Row(verticalAlignment = Alignment.CenterVertically) {
        val color = if (pos.loop) Neon.Cyan else Neon.TextSecondary
        if (pos.loop && loopIcon) Icon(Icons.Filled.Repeat, contentDescription = tr("en boucle"), tint = color, modifier = Modifier.padding(end = 3.dp).size(12.dp))
        Text(
            pos.name, style = underNameStyle(), color = color, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
            autoSize = com.pocketstudio.ui.WholeWordsAutoSize(BAR_LEAST_SP.sp, MaterialTheme.typography.labelSmall.fontSize),
            modifier = Modifier.weight(1f, fill = false).padding(end = 4.dp),
        )
        Box(Modifier.weight(1f, fill = false)) { BarsFitting(pos.bar, pos.bars, color, pos.beat) }
    }
}

/** "Refrain · mes. 17/60" (green while it plays); with a song, a touch lists its parts to play from. */
@Composable
private fun PositionLabel(ui: PlayStripUi, actions: PlayStripActions, modifier: Modifier, arrow: Boolean = true, loops: String? = null) {
    var open by remember { mutableStateOf(false) }
    // Read here only: the bars move this text, not the strip.
    val pos = ui.position()
    val pickable = ui.hasSong && ui.parts.isNotEmpty()
    Box(modifier) {
        if (pos != null || loops != null) {
            // Green while it plays (DESIGN.md: green is « ça joue », as ▶ is), the accent while a part loops.
            val color = when {
                ui.playing -> Neon.Acid
                pos?.loop == true -> Neon.Cyan
                else -> Neon.TextSecondary
            }
            // The part's name over the bar: both stay readable on a narrow phone or a big text size.
            Row(
                // Audit ultra round 1, n° 38 (seat F a, 200 %): its second line « mes. 1/8 » was cut at a 48 dp height; the strip
                // grows with the font, the position with it (48 dp of touch at least).
                Modifier.widthIn(min = TOUCH_HEIGHT).requiredHeightIn(min = TOUCH_HEIGHT).widthIn(min = POSITION_MIN).clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = pickable, role = Role.Button, onClickLabel = tr("Jouer depuis une partie")) { open = true }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .spot("top_position", tr("Jouer d'une partie"))
                    .testTag("top_position"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (loops != null) Box(Modifier.weight(1f, fill = false)) { LoopsOverPosition(loops, pos, ui.playing, loopIcon = !ui.loopPart) }
                else if (pos != null) Column(Modifier.weight(1f, fill = false)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (pos.loop) {
                            Icon(
                                Icons.Filled.Repeat, contentDescription = tr("en boucle"), tint = color,
                                modifier = Modifier.padding(end = 3.dp).size(14.dp).testTag("top_position_loop"),
                            )
                        }
                        // Tour 10, F105-reste: at 130 % the name read « Par… »; it gets a little smaller before it is cut.
                        Text(
                            pos.name, style = MaterialTheme.typography.labelLarge.copy(lineHeight = 16.sp), fontWeight = FontWeight.Bold, color = color,
                            maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
                            autoSize = com.pocketstudio.ui.WholeWordsAutoSize(11.sp, MaterialTheme.typography.labelLarge.fontSize),
                        )
                    }
                    // The bar rolls to the next one, as on a studio display. Audit ultra round 2, n° 24 (seat A a): « mes. » said
                    // in a whole word in the Mode simple.
                    // Tour 6 lot 7 (U1): a part queued is said in place of the bar until it comes (« Refrain : ensuite »).
                    if (pos.next != null) Text(
                        tr("%s : ensuite", pos.next), style = MaterialTheme.typography.labelMedium.copy(lineHeight = 16.sp), color = Neon.Amber,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.testTag("top_position_next"),
                    ) else if (pos.loop) {
                        // C12 (tour 13, compo simple, screen 109): ▶ « cette partie » looped with only a small icon to say it.
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                tr("en boucle"), style = underNameStyle(), color = color, maxLines = 1, softWrap = false,
                                // T18-11: under a tall script's name at 200 % ~31 dp are left: the word gets smaller before it is cut.
                                autoSize = com.pocketstudio.ui.WholeWordsAutoSize(BAR_LEAST_SP.sp, MaterialTheme.typography.labelSmall.fontSize),
                                modifier = Modifier.padding(end = 4.dp).testTag("top_position_loop_word"),
                            )
                            Box(Modifier.weight(1f, fill = false)) { BarsFitting(pos.bar, pos.bars, color, pos.beat) }
                        }
                    } else if (pos.start) {
                        // REP-TUTO-4, T17-30: the name above is the song's start, not the part shown. Half the room each, so
                        // both stay whole at a big text size.
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                tr("départ"), style = underNameStyle(), color = color, maxLines = 1, softWrap = false,
                                autoSize = com.pocketstudio.ui.WholeWordsAutoSize(BAR_LEAST_SP.sp, MaterialTheme.typography.labelSmall.fontSize),
                                modifier = Modifier.weight(1f, fill = false).padding(end = 4.dp).testTag("top_position_start_word"),
                            )
                            Box(Modifier.weight(1f, fill = false)) { BarsFitting(pos.bar, pos.bars, color, pos.beat) }
                        }
                    } else BarsFitting(pos.bar, pos.bars, color, pos.beat)
                }
                if (pickable && arrow) Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
        }
        ScaledDropdownMenu(expanded = open, onDismissRequest = { open = false }, modifier = Modifier.testTag("play_from_menu")) {
            Text(
                tr("Jouer depuis…"), style = MaterialTheme.typography.labelSmall, color = Neon.TextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            // Remix lot 1: the plain way to hear the whole song, first, whatever ▶ was set to loop.
            DropdownMenuItem(
                text = { Text(tr("Tout le morceau, du début"), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Neon.Acid) },
                onClick = {
                    open = false
                    actions.playWholeSong()
                },
                modifier = Modifier.testTag("play_from_whole"),
            )
            ui.parts.forEachIndexed { i, name ->
                DropdownMenuItem(
                    text = { Text("${i + 1} · $name", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    onClick = {
                        open = false
                        actions.playFrom(i)
                    },
                    modifier = Modifier.testTag("play_from_$i"),
                )
            }
        }
    }
}

/** V2-111: one touch stops the pads' loops still sounding after the Live page is left. */
@Composable
private fun StopPadLoops(names: List<String>, stop: () -> Unit) {
    val said = tr("Arrêter « %s »", names.joinToString(", "))
    Box(
        Modifier.requiredSize(TOUCH_HEIGHT).clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClickLabel = said, onClick = stop)
            .semantics { contentDescription = said }.testTag("top_pads_stop"),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(CHIP_HEIGHT).clip(RoundedCornerShape(10.dp)).background(Neon.Acid), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Stop, contentDescription = null, tint = Neon.OnAccent, modifier = Modifier.size(20.dp))
        }
    }
}

/** « ⟳ Partie »: lit in the accent while on (▶ then loops the part being edited). */
@Composable
private fun LoopPartChip(on: Boolean, set: (Boolean) -> Unit, iconOnly: Boolean = false) {
    val shape = RoundedCornerShape(16.dp)
    val state = if (on) tr("activé") else tr("désactivé")
    val content = if (on) Neon.OnAccent else Neon.TextSecondary
    // A plain Row, not a Material component: its touch target is made 48 dp here.
    Box(
        Modifier.control()
            .clip(shape)
            .toggleable(value = on, role = Role.Switch, onValueChange = set)
            .semantics {
                contentDescription = tr("Boucler la partie au lieu de jouer le morceau")
                stateDescription = state
            }
            .spot("top_loop_part", tr("Boucler la partie"))
            .testTag("top_loop_part"),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            // REV-248 (L35): at least the chip's height, taller when a large font needs it (the strip grows with it).
            Modifier.heightIn(min = CHIP_HEIGHT).clip(shape)
                .background(if (on) Neon.Cyan else Color.Transparent)
                .border(1.dp, if (on) Neon.Cyan else Neon.Outline, shape)
                .padding(start = 8.dp, end = if (iconOnly) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Repeat, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
            if (!iconOnly) {
                Text(tr("Boucler"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = content, maxLines = 1, modifier = Modifier.padding(start = 4.dp))
            }
        }
    }
}

/**
 * « Solo » in amber, in the strip on every tab while a track is soloed: a touch hears
 * every track again. Says which tracks, for a screen reader.
 */
@Composable
private fun SoloChip(names: List<String>, clearAll: () -> Unit, iconOnly: Boolean = false) {
    val shape = RoundedCornerShape(16.dp)
    val said = tr("Solo actif sur %s", shortList(names.map(com.pocketstudio.model.DefaultNames::shown)))
    Box(
        Modifier.control().clip(shape)
            .clickable(role = Role.Button, onClickLabel = tr("Désactiver tous les solos"), onClick = clearAll)
            .semantics(mergeDescendants = true) { contentDescription = said }
            .testTag("solo_chip"),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.height(CHIP_HEIGHT).clip(shape).background(Neon.Amber).padding(start = 8.dp, end = if (iconOnly) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Headphones, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
            if (!iconOnly) {
                Text(tr("Solo"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.Black, maxLines = 1, modifier = Modifier.padding(start = 4.dp))
            }
        }
    }
}

/**
 * The tracks soloed in [p] that the engine really solos (strips in use), named as the mixer
 * names them: while there is one, only the soloed tracks are heard, everywhere and in the export.
 */
fun soloedTracks(p: Project): List<String> {
    val strips = mixerStrips(p)
    return RhythmViewModel.usedStrips(p).filter { p.mixer.channels.getOrNull(it)?.solo == true }.sorted().map { ch ->
        if (Mixer.isPad(ch)) tr("Pad %d de Batterie", ch - Mixer.FIRST_PAD + 1)
        else strips.firstOrNull { it.ch == ch }?.name?.let { com.pocketstudio.model.DefaultNames.shown(it) } ?: "?"
    }
}

/** "Batterie, Basse" ; beyond two, "Batterie, Basse +2". */
private fun shortList(names: List<String>): String =
    if (names.size <= 2) names.joinToString(", ") else names.take(2).joinToString(", ") + " +${names.size - 2}"

/**
 * « Solo actif sur Batterie : tout désactiver », a band of its own. T18-11, V2-009: the app no longer shows it
 * (it pushed the tracks down); the strip's « Solo » chip ([SoloChip]) says it everywhere. Only tests still draw it.
 */
@Composable
fun SoloBanner(soloed: List<String>, clearAll: () -> Unit) {
    if (soloed.isEmpty()) return
    // Tour 11, mo9-Solo: the app's own track names in the interface's language (« Solo on Drums »), whoever hands them.
    val names = soloed.map(com.pocketstudio.model.DefaultNames::shown)
    Row(
        Modifier.fillMaxWidth().background(Neon.Amber)
            .clickable(role = Role.Button, onClickLabel = tr("Désactiver tous les solos"), onClick = clearAll)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .heightIn(min = 40.dp)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("solo_banner"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Headphones, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
        // Tour 10, A4-G6: at 130 % « Solo actif sur Batterie, Acid 303… » lost the rest of the list. The longest list that
        // fits its two lines whole, the others counted (« Batterie +3 »); never cut before « +n ».
        BoxWithConstraints(Modifier.padding(start = 8.dp).weight(1f)) {
            val style = MaterialTheme.typography.bodyMedium
            val measurer = androidx.compose.ui.text.rememberTextMeasurer()
            val room = constraints.maxWidth
            val text = remember(names, room, style, com.pocketstudio.model.i18n.I18n.lang) {
                (names.size downTo 1).asSequence()
                    .map { k -> tr("Solo actif sur %s", names.take(k).joinToString(", ") + if (k < names.size) " +${names.size - k}" else "") }
                    .firstOrNull { measurer.measure(it, style, maxLines = 2, constraints = androidx.compose.ui.unit.Constraints(maxWidth = room)).let { l -> !l.hasVisualOverflow } }
                    ?: tr("Solo actif sur %s", names.first() + if (names.size > 1) " +${names.size - 1}" else "")
            }
            Text(
                text, style = style, color = Color.Black, maxLines = 2, overflow = TextOverflow.Ellipsis,
                autoSize = com.pocketstudio.ui.WholeWordsAutoSize(11.sp, style.fontSize),
            )
        }
        Spacer(Modifier.size(8.dp))
        Text(
            tr("Tout désactiver"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.Black, maxLines = 1,
            modifier = Modifier.clip(RoundedCornerShape(14.dp)).border(1.5.dp, Color.Black, RoundedCornerShape(14.dp)).padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

/**
 * Phase 36, « ? qui étiquette l'écran »: one touch shows a label on each main control of the
 * screen, one more hides them. Lit in amber while they show.
 */
@Composable
private fun HelpLabelsButton(on: Boolean, toggle: () -> Unit, reportBug: (() -> Unit)? = null) {
    Box(
        Modifier.control().clip(CircleShape)
            .then(
                // A long press: « Signaler un bug », where help is looked for (the toggle stays one touch).
                if (reportBug == null) Modifier.toggleable(value = on, role = Role.Switch, onValueChange = { toggle() })
                else Modifier.combinedClickable(role = Role.Switch, onClick = toggle, onLongClick = reportBug, onLongClickLabel = tr("Signaler un bug"))
                    .semantics { toggleableState = androidx.compose.ui.state.ToggleableState(on) },
            )
            .semantics { contentDescription = tr("Étiqueter l'écran") }
            .testTag("help_labels_button").spot("help_labels_button"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(if (on) Neon.Amber else Color.Transparent).border(1.dp, if (on) Neon.Amber else Neon.Outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (on) Color.Black else Neon.TextSecondary)
        }
    }
}
