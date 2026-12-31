package com.pocketstudio.app.mixer

import kotlinx.coroutines.flow.first
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.learn.spot
import com.pocketstudio.app.rhythm.AloneListen
import com.pocketstudio.app.rhythm.AloneTarget
import com.pocketstudio.app.ui.SimpleTrack
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.guide.GuideTrack
import com.pocketstudio.model.guide.MixTip
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.fadingEdges
import com.pocketstudio.ui.fadingVerticalEdges
import kotlin.math.log10
import kotlin.math.roundToInt

/** What the Mode simple's « Mix » tab shows: the project's name, its tracks (the drums with their sounds), the master, the tip. */
class SimpleMixUi(
    val projectName: String,
    val tracks: List<SimpleTrack>,
    /** Each drum sound's own level, by pad (its strip's fader). */
    val padVolumes: Map<Int, Float>,
    val masterDb: Float,
    /** « ▶ Partie en boucle » is playing. */
    val looping: Boolean,
    val listening: AloneListen?,
    /** The most urgent tip (null: nothing to say). */
    val tip: MixTip?,
    /** The drum sounds cut on their own (their strip's mute, set in the Mode complet), by pad. */
    val padMutes: Set<Int> = emptySet(),
)

class SimpleMixActions(
    val setVolume: (Int, Float) -> Unit = { _, _ -> },
    /** A fader touched twice: 0 dB (its own undo step). */
    val resetVolume: (Int) -> Unit = {},
    val toggleMute: (Int) -> Unit = {},
    val setMasterDb: (Float) -> Unit = {},
    /** « ▶ Écouter seul » of a track (its song key) or of a drum sound (its pad). */
    val listenAlone: (String) -> Unit = {},
    val listenPadAlone: (Int) -> Unit = {},
    val holdAlone: () -> (() -> Unit) = { {} },
    /** « ▶ Partie en boucle » (again: stop). */
    val loop: () -> Unit = {},
    /** « ↺ Tout remettre à normal »: back to the assistant's levels. */
    val resetAll: () -> Unit = {},
    val applyTip: (MixTip) -> Unit = {},
    /** The drum sounds shown with a meter (empty: none). */
    val meterPads: (Set<Int>) -> Unit = {},
) {
    companion object {
        /** [AloneListen.from] of a sound heard alone from the Mix tab. */
        const val FROM = "mix"
    }
}

/** The output in words, from the master's measures: what the « Sortie » strip says. */
enum class OutputWords { NONE, LOW, GOOD, LOUD, CLIP }

/** Under this short-term loudness (LUFS) the song is « Trop faible »; over [LOUD_LUFS] « Fort et propre ». */
internal const val LOW_LUFS = -18f
internal const val LOUD_LUFS = -10f

/** A peak under this (−60 dBFS) is no song playing. */
private const val HEARD_PEAK = 0.001f

/** How far a song's peaks stand over its loudness (dB), roughly: only for the first seconds, before the loudness is measured. */
private const val PEAK_OVER_LOUDNESS = 10f

/**
 * [loudness] and [meters] as the engine gives them: « Ça sature » when the limiter takes more than
 * 6 dB off or the master goes in 6 dB over full scale, else by the short-term loudness.
 * V1-245: that one needs seconds of sound; until then the level going into the master says it, so « Lance ▶ »
 * leaves as soon as the song is heard.
 */
fun outputWords(loudness: FloatArray, meters: FloatArray): OutputWords {
    val limiter = meters.getOrElse(NativeEngine.METER_LIMITER) { 1f }
    val into = meters.getOrElse(NativeEngine.METER_MASTER_IN) { 0f }
    if (limiter < 0.5f || into > 2f) return OutputWords.CLIP
    val measured = loudness.getOrElse(NativeEngine.LOUDNESS_SHORT_TERM) { NativeEngine.LOUDNESS_NONE }
        .takeIf { it.isFinite() && it > NativeEngine.LOUDNESS_NONE + 1f }
    val lufs = measured ?: if (into > HEARD_PEAK) 20f * log10(into) - PEAK_OVER_LOUDNESS else return OutputWords.NONE
    return when {
        lufs < LOW_LUFS -> OutputWords.LOW
        lufs < LOUD_LUFS -> OutputWords.GOOD
        else -> OutputWords.LOUD
    }
}

internal fun OutputWords.text(): String = when (this) {
    OutputWords.NONE -> tr("Lance ▶")
    OutputWords.LOW -> tr("Trop faible")
    OutputWords.GOOD -> tr("Bien")
    OutputWords.LOUD -> tr("Fort et propre")
    OutputWords.CLIP -> tr("Ça sature")
}

/** A strip's fader position (0..1, 0.8 = 0 dB) shown on the scale; the master's dB put on the same marks (+6 top, 0, −12, −24 bottom). */
internal fun masterPosition(db: Float): Float = if (db >= 0f) 0.8f + db / 6f * 0.2f else (0.8f + db / 12f * 0.4f).coerceAtLeast(0f)

internal fun masterDbAt(pos: Float): Float = if (pos >= 0.8f) (pos - 0.8f) / 0.2f * 6f else (pos - 0.8f) / 0.4f * 12f

/** A meter's height (0..1) for a peak: 0 dBFS on the « 0 » mark, 48 dB under it the bottom. */
internal fun meterPosition(peak: Float): Float {
    if (peak <= 0f || !peak.isFinite()) return 0f
    val db = 20f * log10(peak)
    return if (db >= 0f) (0.8f + db / 6f * 0.2f).coerceAtMost(1f) else ((db + 48f) / 48f * 0.8f).coerceAtLeast(0f)
}

/**
 * The Mode simple's « Mix » tab (owner's mock-up « 1A, en version pro »): « Mix · projet », the
 * loop and « Tout remettre à normal », a line « À toi », every track's strip side by side (its colour, a big
 * fader with its dB marks and its live meter, M and ▶ alone), the drums opening on their sounds,
 * the « Sortie » saying in words how loud it is, one tip at a time with its button.
 * The meters are read only when drawn: a reading recomposes nothing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimpleMixScreen(
    ui: SimpleMixUi, meters: () -> FloatArray, loudness: () -> FloatArray, actions: SimpleMixActions,
    /** The output's words, held (see [rememberOutputWords]); the tip follows the same value. Null: held here. */
    words: (() -> OutputWords)? = null,
) {
    val ownWords = if (words == null) rememberOutputWords(meters, loudness) else null
    val shownWords = words ?: { ownWords!!.value }
    // Closed at first: every track's strip fits on a phone; open, the drums show each sound.
    var drumsOpen by rememberSaveable { mutableStateOf(false) }
    val alone = ui.listening?.target
    com.pocketstudio.app.rhythm.HoldAlone(ui.listening?.from == SimpleMixActions.FROM, actions.holdAlone)
    val drums = ui.tracks.firstOrNull { it.key == com.pocketstudio.model.SongPart.DRUMS }
    // A tutorial's step on a drum sound's level (acid techno: « puis celui du pad Clap »): the drums open on their sounds.
    val asked = com.pocketstudio.app.tuto.TutoHints.strip
    androidx.compose.runtime.LaunchedEffect(asked, drums != null) {
        if (asked != null && drums?.pads.orEmpty().any { Mixer.padChannel(it.lane) == asked }) drumsOpen = true
    }
    val shownPads = if (drumsOpen) drums?.pads.orEmpty().map { it.lane }.toSet() else emptySet()
    val meterPads by rememberUpdatedState(actions.meterPads)
    DisposableEffect(shownPads) {
        meterPads(shownPads)
        onDispose { meterPads(emptySet()) }
    }
    // COQUILLE-7, SEA-39: the Guide's panel (or the tutorial's card) opened under the Mix leaves the page shorter: the
    // faders are brought back whole into view instead of staying cut under the panel.
    val faders = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    var shrunk by remember { mutableStateOf(0) }
    var lastHeight by remember { mutableStateOf(0) }
    var lying by remember { mutableStateOf(false) }
    // Lot REP-T17-MIX, T17-35 (DESIGN rule 17): the ▶ of each track lay under a short screen's edge with nothing to say so.
    val hint = com.pocketstudio.ui.rememberScrollHint()
    val lyingDown = androidx.compose.ui.platform.LocalConfiguration.current.let { it.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE && it.screenHeightDp < 480 }
    // The page itself, moved whole (its scrolls and states with it) between the two frames below.
    val content by rememberUpdatedState<@Composable () -> Unit> {
    Column(
        Modifier.fillMaxSize().verticalScroll(hint.scroll).padding(horizontal = 12.dp, vertical = 8.dp).testTag("simple_mix"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(Modifier.align(Alignment.CenterVertically).padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Mix"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(" · " + ui.projectName, style = MaterialTheme.typography.titleSmall, color = Neon.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                // Hands-on audit M5: the faders, the output's words and « Tout remettre à normal » explained.
                com.pocketstudio.ui.HelpDot(
                    com.pocketstudio.app.help.ScreenHelp.SIMPLE_MIX,
                    about = listOf("mix_fader_#", "mix_pad_fader_#", "mix_out_fader", "mix_out_words", "mix_reset"),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill(if (ui.looping) "■ " + tr("Arrêter") else "▶ " + tr("Partie en boucle"), filled = true, tag = "mix_loop", selected = ui.looping, words = listOf("■ " + tr("Arrêter"), "▶ " + tr("Partie en boucle")), onClick = actions.loop)
                com.pocketstudio.ui.HelpDot(com.pocketstudio.app.help.ScreenHelp.MIX_LOOP, about = listOf("mix_loop"))
            }
            Pill("↺ " + tr("Tout remettre à normal"), filled = false, tag = "mix_reset", onClick = actions.resetAll)
        }
        Text(
            tr("À toi : monte ce qui doit s'entendre, baisse ce qui gêne. Touche ▶ pour écouter une piste seule."),
            style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Neon.Cyan.copy(alpha = 0.12f))
                .drawStartBar(Neon.Cyan).padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp).testTag("mix_hint"),
        )
        // Tour 9 (F026, F027): the heads' one size and height (a strip's head is 2 dp in from 6 dp of padding).
        val heads = remember(ui.tracks, com.pocketstudio.model.i18n.I18n.lang) { ui.tracks.map { t -> (if (t.pads.isNotEmpty()) t.name + " ▸" else t.name) to (STRIP_W - 16.dp) } + (tr("Sortie") to STRIP_W) }
        androidx.compose.runtime.CompositionLocalProvider(
            LocalAloneResumes provides (ui.listening?.resume == true), LocalHeadLook provides rememberHeadLook(heads),
        ) {
        val strips = rememberScrollState()
        // SEA-39: the faders' band in the row (a strip's 6 dp padding, its head, 6 dp), a little room around it.
        val headH = LocalHeadLook.current?.height ?: 40.dp
        val density = LocalDensity.current
        // Not while the tutorial runs: its own reveal brings in the control a step names (two requests cancel each other).
        // V2-133: lying down the page is a strip's height: it opens on the tracks' names with their faders, and comes back
        // to them. Upright too when a shorter page has the room for both; else the faders alone, as before.
        // P-02 (V2-286): a step that names no strip reveals nothing here: the names come with their faders then too, as the
        // Mix opens on that step (its page is short from the first frame, nothing shrank).
        val tutorial = com.pocketstudio.app.tuto.TutoHints.active
        val unnamed = tutorial && asked == null
        androidx.compose.runtime.LaunchedEffect(shrunk, lying, unnamed) {
            if (unnamed) androidx.compose.runtime.snapshotFlow { lastHeight }.first { it > 0 }
            if (if (tutorial) unnamed else shrunk > 0 || lying) with(density) {
                val foot = 12.dp + headH + FADER_H + 4.dp
                val page = lastHeight.toDp()
                // The names under the fade of the page's top edge, not in it.
                val top = when {
                    lying -> 6.dp - EDGE_FADE
                    page >= foot -> (foot - page).coerceAtLeast(6.dp - EDGE_FADE)
                    else -> 8.dp + headH
                }
                faders.bringIntoView(androidx.compose.ui.geometry.Rect(0f, top.toPx(), 1f, if (lying) minOf(foot, top + page).toPx() else foot.toPx()))
            }
        }
        // The tab sits beside the strips, never over them: it covers no control and the row's own end stays faded.
        Row(Modifier.bringIntoViewRequester(faders), verticalAlignment = Alignment.CenterVertically) {
        // Lot REP-MIX, CMA-74: every column as tall as the tallest one (the drums and their « Voir ses sons »), « Sortie » included.
        Row(Modifier.weight(1f).fadingEdges(strips).horizontalScroll(strips).height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ui.tracks.forEach { t ->
                val trackAlone = alone != null && alone == AloneTarget.ofSongKey(t.key)
                if (t.pads.isNotEmpty()) {
                    DrumsGroup(t, drumsOpen, { drumsOpen = !drumsOpen }, trackAlone, ui.padVolumes, ui.padMutes, alone, meters, actions)
                } else {
                    MixStrip(t, trackAlone, meters, actions)
                }
            }
            OutputStrip(ui.masterDb, meters, shownWords, actions.setMasterDb)
        }
        // Tour 9 (S34): more strips (the output's) wait on the right: said, a touch brings them in.
        MoreTracksTab(strips, "mix_more_right")
        }
        }
        // S23: said once, under the volumes (they keep their place and size): which tracks move by themselves.
        ui.tracks.filter { it.volumeCurve }.takeIf { it.isNotEmpty() }?.let { moved ->
            Text(
                tr("%1\$s : %2\$s", moved.joinToString(", ") { it.name }, tr("Une courbe fait bouger ce réglage pendant la lecture.")),
                style = MaterialTheme.typography.bodyMedium, color = Neon.Amber, modifier = Modifier.fillMaxWidth().testTag("mix_curve_note"),
            )
        }
        TipCard(ui.tip, actions.applyTip)
        // V2-073: the ready-made vibes are only on the Pro's Mix: said here, where one looks for them.
        Text(
            tr("Les ambiances d'effets toutes prêtes sont en Pro."),
            Modifier.testTag("mix_vibes_pro"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        )
    }
    }
    val page = remember { androidx.compose.runtime.movableContentOf { content() } }
    // SEA-39: under the Guide's open panel the chip's strip would take the room of a whole fader: the fade alone, there.
    val short = lastHeight > 0 && with(LocalDensity.current) { lastHeight.toDp() } < FADER_H + 8.dp + HINT_STRIP
    Box(Modifier.fillMaxSize().onSizeChanged { if (lastHeight > 0 && it.height < lastHeight) shrunk++; lastHeight = it.height; lying = it.width > it.height && lyingDown }) {
        if (short) Box(Modifier.fadingVerticalEdges(hint.scroll)) { page() }
        else com.pocketstudio.ui.ScrollHintBox(hint, Modifier.fillMaxSize()) { page() }
    }
}

/** Whole at a font of 200 % (« Tout remettre à normal » is wider than a small phone then): over two lines, never cut. */
@Composable
private fun PillText(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(text, modifier, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2, color = color)
}

/** A pill of the header: the main one filled with the accent, the other quiet. */
@Composable
private fun Pill(text: String, filled: Boolean, tag: String, selected: Boolean = false, words: List<String> = emptyList(), onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier.heightIn(min = 48.dp).clip(shape).clickable(role = Role.Button, onClick = onClick).semantics { this.selected = selected }.testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        // Lot REP-T17-MIX, T17-27: a pill whose words change ([words]: all of them) is as big as the biggest of them, so the
        // line it stands on never wraps otherwise and nothing under it moves as the loop starts.
        Box(
            Modifier.clip(shape).background(if (filled) Neon.Cyan else Neon.SurfaceHigh).padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            words.filter { it != text }.forEach { PillText(it, Color.Transparent, Modifier.clearAndSetSemantics {}) }
            PillText(text, if (filled) Neon.OnAccent else Neon.TextPrimary)
        }
    }
}

/** A thin bar of [color] on the start side (the hint's edge), right in right-to-left languages. */
private fun Modifier.drawStartBar(color: Color): Modifier = this.drawBehind {
    val w = 3.dp.toPx()
    val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
    drawRect(color, Offset(x, 0f), Size(w, size.height))
}

private val STRIP_W = 76.dp

private val FADER_H = 184.dp

/** The fade over the page's edges (ui-components' fadingVerticalEdges). */
private val EDGE_FADE = 24.dp

/** What « ↓ La suite » takes under the page (its strip, 64 dp) and the fade over its bottom edge. */
private val HINT_STRIP = 64.dp + 24.dp
private val MINI_W = 84.dp
private val MINI_FADER_H = 120.dp

/**
 * The coloured head of a strip: its name over its colour; [atStart] (the drums open, a head as wide as all their strips):
 * the name where the strips start, not centred past the screen's edge (« Bat » cut at the edge, tour 6).
 */
@Composable
private fun StripHead(name: String, color: Color, modifier: Modifier = Modifier, atStart: Boolean = false) {
    val look = LocalHeadLook.current
    Box(
        modifier.fillMaxWidth().then(if (look != null) Modifier.height(look.height) else Modifier).testTag("mix_head").clip(RoundedCornerShape(6.dp))
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.44f), color.copy(alpha = 0.28f))))
            .drawBehind { drawRect(color, Offset.Zero, Size(size.width, 3.dp.toPx())) }.padding(horizontal = 2.dp, vertical = 4.dp),
        contentAlignment = if (atStart) Alignment.CenterStart else Alignment.Center,
    ) {
        // Tour 6, lot 5 (R1: « Batteri / e ▸ », « Batteri / a » at 130 %, « आउटपुट » at 200 %): smaller before a word is cut
        // in two (FitText: WholeWordsText lets a Hindi word break before its vowel sign), as small as a 64 dp strip needs.
        // Tour 9 (F026): every head at the one size the longest name needs, not each at its own.
        // The open drums' head (a group's head over its strips) starts at the same size and stays where the strips start.
        if (look != null && !atStart) Text(name, style = headStyle(look.size), maxLines = 2, textAlign = TextAlign.Center)
        else com.pocketstudio.ui.FitText(
            name, if (atStart) Modifier.padding(start = 10.dp) else Modifier,
            style = if (look != null) headStyle(look.size) else MaterialTheme.typography.labelMedium.copy(lineHeight = 14.sp),
            fontWeight = FontWeight.Bold, maxLines = 2, textAlign = if (atStart) TextAlign.Start else TextAlign.Center,
            min = if (look != null) minOf(7f, look.size).sp else 7.sp,
        )
    }
}

/** Tour 9 (F026, F027): the one text size and height every head of the Mix is drawn at. */
private class HeadLook(val size: Float, val height: Dp)

private val LocalHeadLook = androidx.compose.runtime.staticCompositionLocalOf<HeadLook?> { null }

@Composable
private fun headStyle(size: Float) = MaterialTheme.typography.labelMedium.let { base ->
    base.copy(fontSize = size.sp, lineHeight = (14f * size / base.fontSize.value).sp, fontWeight = FontWeight.Bold)
}

/**
 * The largest size at which each of [heads] (a name and the width it is drawn in) is whole on two lines at most, no word
 * cut (tour 9, F026: « Batterie » smaller than « Basse » next to it), and the height of the tallest (F027: a head of
 * two lines made its strip taller than the others; the drums' head was 40 dp, the others less).
 */
@Composable
private fun rememberHeadLook(heads: List<Pair<String, Dp>>): HeadLook {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val base = MaterialTheme.typography.labelMedium.fontSize.value
    val style = headStyle(base)
    return remember(heads, density, style) {
        fun layout(text: String, w: Dp, size: Float) = measurer.measure(
            text, style.copy(fontSize = size.sp, lineHeight = (14f * size / base).sp, textAlign = TextAlign.Center), maxLines = 2,
            constraints = androidx.compose.ui.unit.Constraints(maxWidth = with(density) { w.roundToPx() }),
        )
        // Down to 7 sp as the phone's font draws it (FitText's floor), by half a point; 6 sp when a long name needs it
        // at the phone's font at 200 % (« Perkusja ▸ » in a 60 dp head: still 12 sp drawn).
        var size = base
        val floor = 6f
        while (size > floor && heads.any { (t, w) -> !com.pocketstudio.ui.WholeWordsAutoSize.fits(layout(t, w, size), t) }) size -= 0.5f
        val tallest = heads.maxOfOrNull { (t, w) -> layout(t, w, size).size.height } ?: 0
        HeadLook(size, maxOf(40.dp, with(density) { tallest.toDp() } + 8.dp))
    }
}

/** One track's strip: head, fader and meter, the exact dB, M and ▶. */
@Composable
private fun MixStrip(t: SimpleTrack, alone: Boolean, meters: () -> FloatArray, actions: SimpleMixActions, head: Boolean = true) {
    Column(
        Modifier.width(STRIP_W).fillMaxHeight().consoleStrip(RoundedCornerShape(12.dp), 0.45f).padding(6.dp)
            .spot("mix_strip_${t.ch}").testTag("mix_strip_${t.ch}"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (head) StripHead(t.name, t.color)
        StripBody(t, alone, meters, actions)
    }
}

/** C18-morceau-17: a strip's level, nothing once muted (the engine measures it before its mute), as in the Mode complet. */
private fun meterOf(ch: Int, mute: Boolean, meters: () -> FloatArray): () -> Float = { if (mute) 0f else meters().getOrElse(ch) { 0f } }

@Composable
private fun StripBody(t: SimpleTrack, alone: Boolean, meters: () -> FloatArray, actions: SimpleMixActions) {
    MixFader(
        t.volume, { actions.setVolume(t.ch, it) }, { actions.resetVolume(t.ch) }, meterOf(t.ch, t.mute, meters),
        tr("Volume de %s", t.name), faderWords(t.volume), "mix_fader_${t.ch}", top = null, bottom = null, height = FADER_H,
    )
    // R1 (« Normalnie » in Polish at 130 %): smaller before it is cut.
    LevelText(faderWords(t.volume), "mix_db_${t.ch}")
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        com.pocketstudio.app.ui.MuteToggle(t.mute, t.name, "mix_mute_${t.ch}", size = androidx.compose.ui.unit.DpSize(30.dp, 40.dp)) { actions.toggleMute(t.ch) }
        PlayAlone(alone, t.name, "mix_alone_${t.key}") { actions.listenAlone(t.key) }
    }
}

/** A level under its fader, on two lines at most: their room is always kept, so nothing moves under the finger (V2-165). */
@Composable
private fun LevelText(words: String, tag: String? = null, size: Float = 12f, color: androidx.compose.ui.graphics.Color = Neon.TextPrimary) {
    val line = (size + 2f).sp
    val room = with(LocalDensity.current) { line.toDp() } * 2 + 2.dp // the two lines, each rounded up to whole pixels
    Box(Modifier.heightIn(min = room), contentAlignment = Alignment.Center) {
        com.pocketstudio.ui.FitText(
            words, if (tag == null) Modifier else Modifier.testTag(tag), style = MonoStyle.copy(fontSize = size.sp, lineHeight = line),
            color = color, maxLines = 2, min = 7.sp, textAlign = TextAlign.Center,
        )
    }
}

/** The drums: their strip, and (open) one small strip per sound, each with its level, meter and ▶. */
@Composable
private fun DrumsGroup(
    t: SimpleTrack, open: Boolean, toggle: () -> Unit, alone: Boolean, padVolumes: Map<Int, Float>, padMutes: Set<Int>, target: AloneTarget?,
    meters: () -> FloatArray, actions: SimpleMixActions,
) {
    Column(
        Modifier.fillMaxHeight().consoleStrip(RoundedCornerShape(12.dp), 0.45f).padding(6.dp).spot("mix_strip_${t.ch}").testTag("mix_strip_${t.ch}"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier.width(if (open) STRIP_W + (MINI_W + 4.dp) * t.pads.size else STRIP_W)
                .clip(RoundedCornerShape(6.dp))
                .clickable(role = Role.Button, onClickLabel = if (open) tr("Replier") else tr("Voir ses sons"), onClick = toggle)
                .semantics { stateDescription = if (open) tr("ouvert") else tr("fermé") }
                .testTag("mix_drums_expand"),
        ) {
            StripHead(t.name + if (open) " ▾" else " ▸", t.color, atStart = open)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Column(Modifier.width(STRIP_W), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StripBody(t, alone, meters, actions)
                DrumsOpenButton(open, toggle)
            }
            if (open) t.pads.forEach { pad ->
                val ch = Mixer.padChannel(pad.lane)
                val v = padVolumes[pad.lane] ?: Mixer.DEFAULT_VOLUME
                // Cut on its own (its strip's mute): said in the level's place, and its meter rests.
                val cut = pad.lane in padMutes
                val words = if (cut) tr("coupée") else faderWords(v)
                val on = target != null && target.channels.isEmpty() && target.pads == setOf(pad.lane)
                Column(
                    Modifier.width(MINI_W).clip(RoundedCornerShape(8.dp)).background(Neon.Surface.copy(alpha = 0.7f)).padding(vertical = 4.dp)
                        .spot("mix_strip_$ch").testTag("mix_pad_${pad.lane}"),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    // R1 (« Snar / e », « Claquem / ent de … »): the sound's name whole, smaller if it must be.
                    com.pocketstudio.ui.FitText(
                        pad.name, Modifier.heightIn(min = 26.dp), style = MaterialTheme.typography.labelSmall.copy(lineHeight = 12.sp), maxLines = 2, textAlign = TextAlign.Center,
                        min = 6.5.sp,
                    )
                    MixFader(
                        v, { actions.setVolume(ch, it) }, { actions.resetVolume(ch) }, meterOf(ch, t.mute || cut, meters),
                        tr("Volume de %s", pad.name), if (cut) faderWords(v) + ", " + words else words, "mix_pad_fader_${pad.lane}", top = null, bottom = null, height = MINI_FADER_H, mini = true,
                    )
                    LevelText(words, size = 11f, color = if (cut) Neon.Amber else Neon.TextSecondary)
                    PlayAlone(on, pad.name, "mix_pad_alone_${pad.lane}") { actions.listenPadAlone(pad.lane) }
                }
            }
        }
    }
}

/**
 * Lot écrans-1214, A2: the drums say in words that they open on their sounds (« Voir ses sons », a clear chevron), not
 * only by the head's small triangle; open, the same button folds them (« Replier »). Under the strip, so every fader
 * stays at the height of its neighbours'.
 */
@Composable
private fun DrumsOpenButton(open: Boolean, toggle: () -> Unit) {
    // The arrow over the words: the words get the button's whole width (« Ihre Klänge zeigen » whole at a big font size).
    Column(
        Modifier.width(STRIP_W).heightIn(min = 44.dp).clip(RoundedCornerShape(10.dp))
            .border(1.dp, Neon.Cyan.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
            .background(Neon.Cyan.copy(alpha = 0.12f))
            .clickable(role = Role.Button, onClick = toggle)
            .semantics(mergeDescendants = true) { stateDescription = if (open) tr("ouvert") else tr("fermé") }
            .padding(horizontal = 3.dp, vertical = 3.dp).testTag("mix_drums_open"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            // One arrow the app already draws (IconShapes), turned back when the sounds are open.
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null, tint = Neon.Cyan, modifier = Modifier.size(18.dp).rotate(if (open) 180f else 0f),
        )
        com.pocketstudio.ui.FitText(
            if (open) tr("Replier") else tr("Voir ses sons"), Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 12.sp), fontWeight = FontWeight.Bold,
            color = Neon.TextPrimary, maxLines = 2, textAlign = TextAlign.Center, min = 7.sp,
        )
    }
}

/** « Sortie »: the master's level on the same marks, its meter, and in words how loud it is. */
@Composable
private fun OutputStrip(masterDb: Float, meters: () -> FloatArray, words: () -> OutputWords, setDb: (Float) -> Unit) {
    Column(
        // A little wider than a track's strip: « Przesterowuje », « Es übersteuert » whole at a big font size (R1).
        Modifier.width(STRIP_W + 16.dp).fillMaxHeight().consoleStrip(RoundedCornerShape(12.dp), 0.7f, outline = true).padding(6.dp).testTag("mix_out"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        StripHead(tr("Sortie"), Neon.TextSecondary)
        val db = levelWords(masterDb)
        MixFader(
            masterPosition(masterDb), { setDb((masterDbAt(it) * 2f).let(Math::round) / 2f) }, { setDb(0f) }, { meters().getOrElse(Mixer.MASTER) { 0f } },
            tr("Volume de sortie"), db, "mix_out_fader", top = null, bottom = null, height = FADER_H,
        )
        // P-02 (V2-417): its level is read as the tracks' are; how loud it plays stays said under it.
        LevelText(db, "mix_out_db")
        OutputWordsText(words)
    }
}

/**
 * [outputWords] as shown: at most 4 changes a second, and « Ça sature » is held until the next sample when it was read
 * at all during the period (a clip of one reading is not lost between two samples). The Mode simple's tip reads this
 * same state, so the tip and the words always agree (tour 5 « mixwake », review finding 1).
 */
@Composable
fun rememberOutputWords(meters: () -> FloatArray, loudness: () -> FloatArray): androidx.compose.runtime.State<OutputWords> =
    com.pocketstudio.ui.rememberWorstEvery(
        NUMBER_EVERY_MS, worse = { held: OutputWords, now: OutputWords -> if (held == OutputWords.CLIP) held else now },
    ) { outputWords(loudness(), meters()) }

/**
 * How loud it is, in words, under « Sortie »: in a scope of its own, the strip is not composed again when they
 * change, and they change 4 times a second at most (tour 5 « mixwake »: « Ça sature » came and went with each reading).
 */
@Composable
private fun OutputWordsText(wordsNow: () -> OutputWords) {
    val words = wordsNow()
    val color = when (words) {
        OutputWords.CLIP -> Neon.RedText
        OutputWords.LOW -> Neon.Amber
        OutputWords.NONE -> Neon.TextSecondary
        else -> Neon.Acid
    }
    com.pocketstudio.ui.FitText(
        words.text(), Modifier.heightIn(min = 40.dp).testTag("mix_out_words"), style = MaterialTheme.typography.labelLarge.copy(lineHeight = 16.sp),
        color = color, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2, min = 7.5.sp,
    )
}

/** The one tip shown, with the button that does it; when there is none, a word to trust one's ears. */
@Composable
private fun TipCard(tip: MixTip?, apply: (MixTip) -> Unit) {
    val density = LocalDensity.current
    // Lot REP-T17-MIX, T17-27: a tip gone as the music starts shortened the page, scrolled to its end, and the faders came
    // down under the finger: the card keeps the tallest height it had (at this text size, in this width).
    var width by remember { mutableStateOf(0) }
    var tallest by remember(density, width) { mutableStateOf(0) }
    Column(
        Modifier.fillMaxWidth().onSizeChanged { width = it.width; tallest = maxOf(tallest, it.height) }
            .heightIn(min = with(density) { tallest.toDp() })
            .clip(RoundedCornerShape(12.dp)).background(Neon.SurfaceHigh.copy(alpha = 0.6f)).padding(10.dp).testTag("mix_tip"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (tip == null) {
            Text(tr("Aucun conseil pour l'instant : règle à l'oreille."), style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary)
            return@Column
        }
        Text("⚠️ " + tip.text, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("mix_tip_text"))
        Pill(tip.fix, filled = true, tag = "mix_tip_fix") { apply(tip) }
    }
}

/** The sound heard alone began while the music played: its ■ gives the whole mix back, playing (round 2, n° 19). */
private val LocalAloneResumes = androidx.compose.runtime.compositionLocalOf { false }

/** ▶ « Écouter seul » in a strip: the sound alone in a loop at once; ■ everything back (still playing when it played before). */
@Composable
private fun PlayAlone(on: Boolean, name: String, tag: String, toggle: () -> Unit) {
    val back = if (LocalAloneResumes.current) tr("Réécouter toutes les pistes") else tr("Arrêter")
    Box(
        Modifier.size(width = 34.dp, height = 40.dp).clip(RoundedCornerShape(8.dp))
            .background(if (on) Neon.Acid else Neon.Acid.copy(alpha = 0.18f))
            .clickable(role = Role.Button, onClick = toggle)
            .semantics { selected = on; contentDescription = if (on) back else tr("Écouter « %s » seul, en boucle", name) }
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(if (on) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, tint = if (on) Color.Black else Neon.Acid, modifier = Modifier.size(20.dp))
    }
}

/**
 * The big fader: marks of its dB on the start side ([top], 0, −12, [bottom]; none on a small one),
 * its travel and cap, and its meter on the end side (the app's [com.pocketstudio.ui.LevelBar]: green,
 * amber, red in a gradient, its top dissolving into fine pixels, its peak held). A slide moves it from where it is;
 * two touches put it back at 0 dB.
 */
@Composable
private fun MixFader(
    value: Float, onChange: (Float) -> Unit, onReset: () -> Unit, meter: () -> Float, description: String, said: String, tag: String,
    top: String?, bottom: String?, height: Dp, mini: Boolean = false,
) {
    val latest by rememberUpdatedState(value)
    val change by rememberUpdatedState(onChange)
    val reset by rememberUpdatedState(onReset)
    val travel = remember { floatArrayOf(1f) }
    val dragged = remember { booleanArrayOf(false) }
    val padPx = with(LocalDensity.current) { 6.dp.toPx() }
    val measurer = rememberTextMeasurer()
    val labelStyle = MonoStyle.copy(fontSize = 9.sp, color = Neon.TextSecondary)
    val labels = remember(top, bottom, labelStyle) {
        if (top == null || bottom == null) emptyList()
        else listOf(1f to top, 0.8f to "0", 0.4f to "−12", 0f to bottom).map { (pos, s) -> pos to measurer.measure(s, labelStyle) }
    }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val off = Neon.Surface
    val accent = Neon.Cyan
    // Amber from −12 dBFS, red over −1 (on this scale).
    val bar = com.pocketstudio.ui.rememberLevelBar(MIX_ZONES, dissolve = if (mini) 18.dp else 28.dp)
    val peak = com.pocketstudio.ui.rememberPeakHold { meterPosition(meter()) }
    val cap = Neon.TextPrimary
    Canvas(
        Modifier.width(if (mini) 44.dp else 64.dp).height(height)
            // Two touches within 300 ms (by the touches' own times): 0 dB. Nothing consumed: a slide still moves it.
            .pointerInput(Unit) {
                var lastUp = Long.MIN_VALUE / 2
                awaitEachGesture {
                    // Seen before the slide does (the initial pass): a touch that moved is a slide, not a tap.
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    var upAt = -1L
                    while (true) {
                        val c = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                        // A touch that moved as far as a short slide is a slide (the step below), never a tap.
                        if ((c.position - down.position).getDistance() >= SHORT_SLIDE.toPx()) break
                        if (!c.pressed) {
                            upAt = c.uptimeMillis
                            break
                        }
                    }
                    if (upAt < 0) return@awaitEachGesture
                    if (down.uptimeMillis - lastUp < 300L) {
                        lastUp = Long.MIN_VALUE / 2
                        reset()
                    } else {
                        lastUp = upAt
                    }
                }
            }
            .onSizeChanged { travel[0] = (it.height - 2 * padPx).coerceAtLeast(1f) }
            // CMA-75: a short slide on the cap, under the touch slop, still sets it one step (no dead zone).
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (kotlin.math.abs(down.position.y - (padPx + (1f - latest) * travel[0])) > CAP_GRAB_Y.toPx()) return@awaitEachGesture
                    dragged[0] = false
                    val from = latest
                    var last = down.position
                    var sideways = false
                    while (true) {
                        val c = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
                        last = c.position
                        // Sideways past the slop: the strips' row scrolls, the volume stays.
                        if (kotlin.math.abs(c.position.x - down.position.x) > viewConfiguration.touchSlop) sideways = true
                        if (!c.pressed) break
                    }
                    val dx = last.x - down.position.x
                    val dy = last.y - down.position.y
                    if (!dragged[0] && !sideways && kotlin.math.abs(dy) > kotlin.math.abs(dx) && kotlin.math.abs(dy) >= SHORT_SLIDE.toPx()) {
                        change(faderStep(from, from - dy / travel[0]))
                    }
                }
            }
            .capDrag({ padPx + (1f - latest) * travel[0] }, { latest }, { from, dy ->
                dragged[0] = true
                change(faderStep(from, from - dy / travel[0]))
            })
            .semantics {
                contentDescription = description
                stateDescription = said
                progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
                setProgress { v -> change(v.coerceIn(0f, 1f)); true }
                onClick(label = tr("Remettre au volume normal")) { reset(); true }
            }
            .testTag(tag)
            // Its meter redraws it at each frame: in a layer of its own, the strips around it are not recorded again.
            .graphicsLayer(),
    ) {
        val pad = 6.dp.toPx()
        val h = size.height - 2 * pad
        travel[0] = h.coerceAtLeast(1f)
        fun x(v: Float) = if (rtl) size.width - v else v
        fun y(pos: Float) = pad + (1f - pos) * h
        // The marks, on the start side.
        val labelW = if (labels.isEmpty()) 0f else 18.dp.toPx()
        labels.forEach { (pos, layout) ->
            val lx = if (rtl) size.width - layout.size.width else 0f
            drawText(layout, topLeft = Offset(lx, (y(pos) - layout.size.height / 2f).coerceIn(0f, size.height - layout.size.height)))
        }
        val trackW = 4.dp.toPx()
        val trackX = labelW + (size.width - labelW) * 0.42f
        drawFaderSlot(x(trackX), pad, trackW, h, GROOVE)
        // 0 dB across the travel.
        drawLine(MARK, Offset(x(trackX - 9.dp.toPx()), y(0.8f)), Offset(x(trackX + 9.dp.toPx()), y(0.8f)), 1.dp.toPx())
        // The meter beside the travel.
        val mw = (if (mini) 5.dp else 6.dp).toPx()
        val mx = x(trackX + 14.dp.toPx() + if (rtl) mw else 0f)
        drawRoundRect(off, Offset(mx, pad), Size(mw, h), CornerRadius(mw / 2f))
        bar.draw(this, meterPosition(meter()), Offset(mx, pad), Size(mw, h), vertical = true, peak = peak.floatValue)
        // The cap.
        val cy = y(value)
        val capW = (if (mini) 24.dp else 30.dp).toPx()
        val capH = 14.dp.toPx()
        drawFaderCap(x(trackX), cy, capW, capH, cap, accent, 2.dp.toPx())
    }
}

/** Under this, a touch on the cap is a tap (double tap: 0 dB); from it on, a slide (one step at least). */
private val SHORT_SLIDE = 3.dp

/**
 * CMA-75: where a slide from [from] to the finger's [raw] puts a fader of the simple Mix: whole dB steps from the
 * whole dB it stood at, at least one step the finger's way (no dead zone), as many whole steps as the finger went past (no jump);
 * all the way down, silence.
 */
internal fun faderStep(from: Float, raw: Float): Float {
    if (raw <= 0.001f) return 0f
    if (raw >= 0.999f) return 1f
    if (raw == from) return from
    val start = if (from <= 0.001f) com.pocketstudio.model.guide.GuideLevels.faderDb(raw).roundToInt() - 1
    else com.pocketstudio.model.guide.GuideLevels.faderDb(from).roundToInt()
    // Whole steps the finger went past (truncated: the cap never runs ahead of it).
    var steps = (com.pocketstudio.model.guide.GuideLevels.faderDb(raw) - start).toInt()
    if (steps == 0) steps = if (raw > from) 1 else -1
    return com.pocketstudio.model.guide.GuideLevels.faderOf((start + steps).toFloat()).coerceIn(0f, 1f)
}

private val MARK = Color(0x99A0A8B4)
private val GROOVE = Color.Black.copy(alpha = 0.55f)

/** Where the Mix's meters turn amber (−12 dBFS) and red (−1 dBFS), on their scale. */
private val MIX_ZONES = com.pocketstudio.ui.MeterZones(amber = 0.6f, red = 0.785f)
