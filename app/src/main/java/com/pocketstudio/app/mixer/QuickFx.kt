package com.pocketstudio.app.mixer

import androidx.compose.foundation.relocation.bringIntoViewRequester
import com.pocketstudio.model.retouchedFx
import com.pocketstudio.model.activeFx
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.analysis.drawSpectrumBackdrop
import com.pocketstudio.app.help.Glossary
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Channel
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.fxByAssistant
import com.pocketstudio.model.curvesByAssistant
import com.pocketstudio.model.FxPreset
import com.pocketstudio.model.Macros
import com.pocketstudio.model.SoundKind
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.matchingFx
import com.pocketstudio.model.withFx
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.ui.Knob
import com.pocketstudio.ui.KnobColors
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.WithHelp
import com.pocketstudio.ui.fadingHorizontalScroll
import com.pocketstudio.ui.pillColors
import kotlin.math.roundToInt

/**
 * Tour 9 (F136, « Pour : Pluck » on the Rhodes track): the name of the track whose effects are open, given by the
 * sheet that opens them; the suggested chip says it (« Pour : Rhodes ») rather than the sound's family.
 */
val LocalFxTrackName = androidx.compose.runtime.compositionLocalOf<String?> { null }

class QuickFxActions(
    val setMacro: (ch: Int, macro: Int, value: Float) -> Unit = { _, _, _ -> },
    val setMacroPair: (ch: Int, x: Int, xValue: Float, y: Int, yValue: Float) -> Unit = { _, _, _, _, _ -> },
    val applyFx: (ch: Int, presetId: String) -> Unit = { _, _ -> },
    /** Hold-to-listen: ready-made effect [presetId] heard on strip [ch] while a finger holds its chip (null: back to the saved sound). */
    val audition: (ch: Int, presetId: String?) -> Unit = { _, _ -> },
    /** The ready-made effects starred (kept on the phone, the same for every project). */
    val favourites: kotlinx.coroutines.flow.StateFlow<Set<String>> = kotlinx.coroutines.flow.MutableStateFlow(emptySet()),
    val toggleFavourite: (presetId: String) -> Unit = {},
)

/**
 * The open song, for the curves an ambience takes with it: the panel also opens where no mixer shows (under a sound,
 * the « Effets » window), and [PlayedCurves] is empty there. Left by the open song's view model, taken back when it goes.
 */
internal object SongCurves {
    @Volatile var song: kotlinx.coroutines.flow.StateFlow<com.pocketstudio.model.Project>? = null

    /** The curves of the song strip [ch] is in, as [channel]: the mixer's when it shows, else the open song's. */
    fun of(ch: Int, channel: Channel): List<com.pocketstudio.model.AutomationLane> =
        PlayedCurves.ui?.lanes ?: song?.value?.takeIf { it.mixer.channels.getOrNull(ch) == channel }?.automation.orEmpty()
}

/**
 * Sound play for one track, no technical knobs: ready-made effects named after what they sound
 * like (those that suit [kind] first), then, unless [compact], a pad XY to sweep two of the
 * track's macros at once and the four macros as big knobs.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickFxPanel(ch: Int, channel: Channel, actions: QuickFxActions, kind: SoundKind? = null, compact: Boolean = false) {
    val chipColors = pillColors()
    val ambience = rememberAmbience(ch, channel)
    val current = ambience.current
    val retouched = ambience.retouched
    // P-02 (V2-380): the effects of the ambience just chosen take their place above the chips: its chip is brought back.
    var chosen by remember(ch) { mutableStateOf<String?>(null) }
    val bring = remember(ch) { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    androidx.compose.runtime.LaunchedEffect(chosen) {
        if (chosen != null) {
            repeat(2) { androidx.compose.runtime.withFrameNanos { } }
            bring.bringIntoView()
            chosen = null
        }
    }
    val put: (String) -> Unit = { id -> actions.applyFx(ch, id); chosen = id }
    val suggested = kind?.let { FxPresets.suggestedFor(it, ch) }.orEmpty()
    val favourites by actions.favourites.collectAsState()
    val trackName = LocalFxTrackName.current
    // With suggestions, the families wait behind « Toutes » (unless the one in use is elsewhere).
    val startAll = suggested.isEmpty() || (current != null && current.id != FxPresets.NONE.id && current !in suggested)
    var category by rememberSaveable(ch, kind) {
        mutableStateOf(if (startAll) current?.category?.takeIf { it.isNotEmpty() } ?: FxPresets.CATEGORIES.first() else SUGGESTED)
    }
    // The ambience a finger holds (heard, not chosen).
    var auditioning by remember(ch) { mutableStateOf<String?>(null) }
    // L02 (DIALOG-85): over a chain set by hand (no ready-made ambience matches it), an ambience asks before it overwrites.
    var pending by remember(ch) { mutableStateOf<String?>(null) }
    val effectsSet = channel.activeFx() > 0
    // C18-rythme-390: an ambience puts its own reverb and echo too, so a send above zero asks as well.
    val sendsSet = channel.sends.any { it > 0f }
    // V2-030: the curves drawn on an effect the ambience [id] replaces leave with it (Project.withoutStaleInsertLanes): said before.
    val curvesGone: (String) -> Int = { id ->
        val after = FxPresets.byId(id)?.let(channel::withFx)
        if (after == null) 0 else SongCurves.of(ch, channel).count { (t) ->
            t.kind == AutoTarget.INSERT_PARAM && t.ch == ch && channel.inserts.getOrNull(t.slot)?.type != after.inserts.getOrNull(t.slot)?.type
        }
    }
    // S-60-1: what the assistant put and nobody touched since goes without a question, its curves too (Channel.fxMade).
    val byHand = remember(channel) { !channel.fxByAssistant }
    // C18-rythme-391: the ambience already lit, touched again, is left as it is (put again, it lost the parts ticked for it).
    val choose: (String) -> Unit = { id ->
        if (id != current?.id) { if ((current == null && byHand && (effectsSet || sendsSet)) || (curvesGone(id) > 0 && !channel.curvesByAssistant(ch, SongCurves.of(ch, channel)))) pending = id else put(id) }
    }
    pending?.let { id ->
        com.pocketstudio.ui.ScaledAlertDialog(
            onDismissRequest = { pending = null },
            modifier = Modifier.testTag("fx_overwrite"),
            title = { Text(tr("Remplacer tes effets ?")) },
            text = {
                Text(listOfNotNull(
                    // P-02 (V2-279, V2-379): what leaves, all of it, without saying who put it there.
                    when {
                        effectsSet && sendsSet -> tr("Cette ambiance remplace les effets en place, la réverbe et l'écho de cette piste.")
                        effectsSet -> tr("Cette ambiance remplace les effets en place sur cette piste.")
                        sendsSet -> tr("Cette ambiance remplace la réverbe et l'écho de cette piste.")
                        else -> null
                    },
                    when (curvesGone(id)) {
                        0 -> null
                        1 -> tr("La courbe de l'effet remplacé part aussi (Annuler la rend).")
                        else -> tr("Les courbes des effets remplacés partent aussi (Annuler les rend).")
                    },
                ).joinToString(" "))
            },
            confirmButton = {
                TextButton(onClick = { pending = null; put(id) }, modifier = Modifier.testTag("fx_overwrite_ok")) { Text(tr("Remplacer")) }
            },
            dismissButton = { TextButton(onClick = { pending = null }, modifier = Modifier.testTag("fx_overwrite_cancel")) { Text(tr("Annuler")) } },
        )
    }
    Column(Modifier.fillMaxWidth().testTag("quick_fx_$ch"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Tour 9, F021 (t9-33): the effects window covers the course's card; a step ticked here is said over it.
        com.pocketstudio.app.tuto.TutoTickedOverWindow()
        WithHelp(Glossary.FX_PRESET) { Text(tr("Ambiances toutes prêtes"), style = MaterialTheme.typography.labelLarge, color = Neon.Cyan) }
        Row(Modifier.fadingHorizontalScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (kind != null) {
                FilterChip(selected = category == SUGGESTED, onClick = { category = SUGGESTED }, label = { Text(tr("Pour : %s", trackName ?: tr(kind.label))) },
                    modifier = Modifier.testTag("fx_category_suggested"))
            }
            FilterChip(selected = category == FAVOURITES, onClick = { category = FAVOURITES }, label = { Text(tr("Favoris")) },
                leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("fx_category_favourites"))
            FxPresets.CATEGORIES.forEach { c ->
                FilterChip(selected = category == c, onClick = { category = c }, label = { Text(tr(c)) },
                    modifier = Modifier.testTag("fx_category_$c"))
            }
        }
        // By music style (a preset may suit several).
        Row(Modifier.fadingHorizontalScroll(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(tr("Style :"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, maxLines = 1, softWrap = false)
            FxGenres.ALL.forEach { g ->
                FilterChip(selected = category == GENRE + g, onClick = { category = GENRE + g }, label = { Text(FxGenres.label(g)) },
                    modifier = Modifier.testTag("fx_genre_$g"))
            }
        }
        val shown = when {
            category == SUGGESTED -> suggested
            category == FAVOURITES -> FxPresets.ALL.filter { it.id in favourites }
            category.startsWith(GENRE) -> FxGenres.presets(category.removePrefix(GENRE))
            else -> FxPresets.ALL.filter { it.category == category }
        }
        if (category == FAVOURITES && shown.isEmpty()) {
            Text(tr("Pas encore de favori : choisis une ambiance, puis touche ☆ pour la garder ici."),
                style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("fx_favourites_none"))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            shown.forEach { p ->
                FilterChip(selected = current?.id == p.id || auditioning == p.id, onClick = { choose(p.id) },
                    label = { Text((if (p.id in favourites) "★ " else "") + tr(p.name)) },
                    colors = chipColors,
                    modifier = Modifier.bringIfChosen(p.id == chosen, bring).holdToListen { on ->
                        auditioning = if (on) p.id else null
                        actions.audition(ch, if (on) p.id else null)
                    }.testTag("fx_preset_${p.id}"))
            }
            FilterChip(selected = current?.id == FxPresets.NONE.id, onClick = { choose(FxPresets.NONE.id) },
                label = { Text(tr(FxPresets.NONE.name)) }, colors = chipColors,
                modifier = Modifier.bringIfChosen(chosen == FxPresets.NONE.id, bring).testTag("fx_preset_none"))
        }
        val heldName = auditioning?.let(FxPresets::byId)?.let { tr(it.name) }
        if (heldName != null) {
            Text(tr("À l'écoute : « %s ». Lâche pour revenir au son d'avant.", heldName),
                style = MaterialTheme.typography.bodySmall, color = Neon.Magenta, modifier = Modifier.testTag("fx_auditioning"))
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Two lines whatever it says (testers, lot « tuto 4 »: a knob moved changed it, the box slid under the finger).
                Text(current?.description?.let { tr(it) } ?: retouched?.let { tr("« %s » (retouché)", tr(it.name)) }
                    ?: tr("Touche une ambiance pour l'essayer : tu peux toujours revenir avec Annuler."),
                    Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, minLines = 2)
                if (current != null && current.id != FxPresets.NONE.id) {
                    val starred = current.id in favourites
                    IconButton(onClick = { actions.toggleFavourite(current.id) }, modifier = Modifier.testTag("fx_favourite")) {
                        Icon(
                            if (starred) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = if (starred) tr("Retirer des favoris") else tr("Ajouter aux favoris"),
                            tint = if (starred) Neon.Amber else Neon.TextSecondary,
                        )
                    }
                }
            }
        }
        Text(tr("Garde le doigt sur une ambiance pour l'écouter ; lâche, le son revient."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        if (!compact) {
            XyPad(ch, channel.macros, actions, tapSets = false, defaults = ambience.defaults)
            // P-02 (V2-382): two quick touches give the ambience's own value back, not the bare rest.
            MacroKnobs(ch, channel.macros, actions, defaults = ambience.defaults)
        }
    }
}

/** The ambience of a strip: the [current] one it matches exactly, or the one it was made from ([retouched]). */
internal class Ambience(val current: FxPreset?, val retouched: FxPreset?) {
    /** Where two quick touches put a quick control back: this ambience's own value, the bare rest without one. */
    val defaults: List<Float> = Macros.sanitized((current ?: retouched)?.macros ?: Macros.DEFAULTS)
}

/** [Ambience] of strip [ch]; P-02 (V2-381): the ambience the settings came from is still known once some of them moved. */
@Composable
internal fun rememberAmbience(ch: Int, channel: Channel): Ambience {
    val current = remember(channel) { channel.matchingFx() }
    var lastSeen by rememberSaveable(ch) { mutableStateOf<String?>(null) }
    androidx.compose.runtime.SideEffect { if (current != null) lastSeen = current.id }
    return remember(channel, lastSeen) { Ambience(current, if (current != null) null else channel.retouchedFx(lastSeen?.let(FxPresets::byId))) }
}

private fun Modifier.bringIfChosen(chosen: Boolean, bring: androidx.compose.foundation.relocation.BringIntoViewRequester): Modifier =
    if (chosen) this.bringIntoViewRequester(bring) else this

/**
 * Hold-to-listen on a chip: a finger kept still on it longer than a long press calls [onHold]
 * true, then false when it lifts (also when the chip goes mid-gesture); the chip's own tap is
 * then not made. A quick touch stays a tap, a slide stays a scroll.
 */
private fun Modifier.holdToListen(onHold: (Boolean) -> Unit): Modifier = composed {
    val hold by rememberUpdatedState(onHold)
    val haptics = LocalHapticFeedback.current
    pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val slop = viewConfiguration.touchSlop
            val ended = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                while (true) {
                    val e = awaitPointerEvent(PointerEventPass.Initial)
                    val c = e.changes.firstOrNull { it.id == down.id } ?: break
                    if (!c.pressed || (c.position - down.position).getDistance() > slop) break
                }
                true
            }
            if (ended != null) return@awaitEachGesture
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            hold(true)
            try {
                while (true) {
                    val e = awaitPointerEvent(PointerEventPass.Initial)
                    // Taken here: the chip does not also apply the ambience when the finger lifts.
                    e.changes.forEach { it.consume() }
                    if (e.changes.none { it.pressed }) break
                }
            } finally {
                hold(false)
            }
        }
    }
}

/** Room kept above and below the values of a pad XY for its top and bottom labels. */
internal val XY_INSET = 14.dp

/** A pad XY's value (0 at the bottom, 1 at the top) under a finger at [y] of [height], [inset] kept at each end. */
internal fun xyValue(y: Float, height: Float, inset: Float): Float = (1f - (y - inset) / (height - 2 * inset).coerceAtLeast(1f)).coerceIn(0f, 1f)

/** Where value [v] is drawn on a pad XY of [height] (see [xyValue]). */
internal fun xyPosition(v: Float, height: Float, inset: Float): Float = inset + (1f - v.coerceIn(0f, 1f)) * (height - 2 * inset)

/** The suggestions' tab (not a preset category). */
private const val SUGGESTED = "suggested"

/** The favourites' tab, and the prefix of a style's tab. */
private const val FAVOURITES = "favourites"
private const val GENRE = "genre:"

/**
 * X: the colour (dark ↔ bright); Y: a macro of choice. Double tap: both back to rest. [hint]: the
 * sentence under the pad (the Live page has no room for it).
 */
@Composable
internal fun XyPad(
    ch: Int, macros: List<Float>, actions: QuickFxActions, height: androidx.compose.ui.unit.Dp = 170.dp, hint: Boolean = true,
    background: androidx.compose.ui.graphics.Color? = null,
    /** The output spectrum, drawn faintly behind (read when drawn; the Live page). */
    backdrop: (() -> FloatArray?)? = null,
    /** The macro up-down, fixed (no chips to choose it: the Live page's modes do that). */
    yFixed: Int? = null,
    /** L02 (DIALOG-89): false in a page that scrolls, where a touch that lifts at once is a scroll's start, not a setting. */
    tapSets: Boolean = true,
    /** Where two quick touches put the dot back ([Ambience.defaults]). */
    defaults: List<Float> = Macros.DEFAULTS,
) {
    var chosenY by rememberSaveable(ch) { mutableIntStateOf(Macros.SPACE) }
    val yMacro = yFixed ?: chosenY
    val x = macros[Macros.COLOR]
    val y = macros[yMacro]
    val currentY by rememberUpdatedState(yMacro)
    val dotX by rememberUpdatedState(x)
    val dotY by rememberUpdatedState(y)
    val set by rememberUpdatedState(actions.setMacroPair)
    val rest by rememberUpdatedState(defaults)
    if (yFixed == null) {
        // The label on its own line: never cut at the left of the chips (a small phone, big text).
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(tr("Pad XY, haut-bas :"), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
            HelpDot(Glossary.XY_PAD)
        }
        Row(Modifier.fadingHorizontalScroll(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(Macros.SPACE, Macros.DIRT, Macros.MOTION).forEach { m ->
                FilterChip(selected = yMacro == m, onClick = { chosenY = m }, label = { Text(tr(Macros.NAMES[m])) },
                    modifier = Modifier.testTag("xy_axis_$m"))
            }
        }
    }
    val accent = Neon.Cyan
    val grid = Neon.Outline.copy(alpha = 0.5f)
    val (dark, bright) = Macros.ENDS[Macros.COLOR].let { (a, b) -> tr(a) to tr(b) }
    val (low, high) = Macros.ENDS[yMacro].let { (a, b) -> tr(a) to tr(b) }
    XyLabelled(top = "↑ $high", left = "← $dark", bottom = "↓ $low", right = "$bright →") {
        Box(
            Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(12.dp)).background(background ?: Neon.Surface)
                .pointerInput(ch) {
                    fun send(at: Offset) {
                        val nx = (at.x / size.width).coerceIn(0f, 1f)
                        set(ch, Macros.COLOR, nx, currentY, xyValue(at.y, size.height.toFloat(), XY_INSET.toPx()))
                    }
                    // F024: a slide moves the dot only when it starts on it (within FADER_GRAB); elsewhere it scrolls the page.
                    awaitEachGesture {
                        // Seen even after the double tap's own detector took the touch.
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val dot = Offset(dotX * size.width, xyPosition(dotY, size.height.toFloat(), XY_INSET.toPx()))
                        if ((down.position - dot).getDistance() > FADER_GRAB.toPx()) return@awaitEachGesture
                        val first = awaitTouchSlopOrCancellation(down.id) { c, _ -> c.consume() } ?: return@awaitEachGesture
                        send(first.position)
                        drag(first.id) { c ->
                            c.consume()
                            send(c.position)
                        }
                    }
                }
                .pointerInput(ch, tapSets) {
                    detectTapGestures(
                        onTap = if (!tapSets) null else { at ->
                            set(ch, Macros.COLOR, (at.x / size.width).coerceIn(0f, 1f), currentY, xyValue(at.y, size.height.toFloat(), XY_INSET.toPx()))
                        },
                        onDoubleTap = { set(ch, Macros.COLOR, rest[Macros.COLOR], currentY, rest[currentY]) },
                    )
                }
                .testTag("xy_pad_$ch"),
        ) {
            val haze = Neon.Cyan.copy(alpha = 0.13f)
            Canvas(Modifier.matchParentSize()) {
                backdrop?.let { drawSpectrumBackdrop(it(), haze) }
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                // The values span a band inside the top and bottom edges: the dot at either end stays whole.
                val inset = XY_INSET.toPx()
                drawLine(grid, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), strokeWidth = 2f, pathEffect = dash)
                drawLine(grid, Offset(0f, size.height - inset), Offset(size.width, size.height - inset), strokeWidth = 2f)
                val at = Offset(x * size.width, xyPosition(y, size.height, inset))
                drawCircle(accent.copy(alpha = 0.25f), radius = 34f, center = at)
                drawCircle(accent, radius = 16f, center = at)
            }
        }
    }
    if (hint) {
        Text(tr("Pose le doigt sur le point et glisse pour triturer le son en direct. Deux touchers : retour au son de départ."),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
    }
}

/**
 * A pad XY with its ends written around it, never on it: the dot (at rest or at an end) never
 * hides a word. [top] above it, [left] [bottom] [right] under it; [topEnd]: a hint above, at the right.
 * Left to right in every language: the pad's axes are the screen's (low-pass on the left in Arabic too).
 */
@Composable
internal fun XyLabelled(top: String, left: String, bottom: String, right: String, topEnd: String? = null, pad: @Composable () -> Unit) = com.pocketstudio.ui.LeftToRight {
    val style = MaterialTheme.typography.labelSmall
    val color = Neon.TextSecondary
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (topEnd == null) {
                Text(top, Modifier.weight(1f), style = style, color = color, textAlign = TextAlign.Center)
            } else {
                // The hint gives way first on a narrow pad (it is cut, never glued to the end's name).
                Text(top, Modifier.padding(end = 12.dp), style = style, color = color)
                // On two lines rather than cut (a narrow pad: the 303's beside the effects on a tablet).
                Text(topEnd, Modifier.weight(1f), style = style, color = color, textAlign = TextAlign.End, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        pad()
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.Top) {
            // P-02 (V2-383): each end whole in big text, on several lines rather than cut, a word never split.
            com.pocketstudio.ui.FitText(left, Modifier.weight(1f), style, color, maxLines = 3, min = 7.sp)
            com.pocketstudio.ui.FitText(bottom, Modifier.weight(1f).padding(horizontal = 6.dp), style, color, maxLines = 3, min = 7.sp, textAlign = TextAlign.Center)
            com.pocketstudio.ui.FitText(right, Modifier.weight(1f), style, color, maxLines = 3, min = 7.sp, textAlign = TextAlign.End)
        }
    }
}

@Composable
internal fun MacroKnobs(
    ch: Int, macros: List<Float>, actions: QuickFxActions, size: androidx.compose.ui.unit.Dp = 52.dp,
    /** Where two quick touches put each knob back: the ambience's own values when there is one. */
    defaults: List<Float> = Macros.DEFAULTS,
) {
    // Chantier 8: « Voir le réglage » on a macro: the row of knobs framed, that knob's name said.
    val spot = LocalControlSpot.current?.takeIf { it.kind == com.pocketstudio.model.AutoTarget.MACRO && it.ch == ch && it.param < Macros.COUNT }?.param
    if (spot != null) {
        val m = spot
        SpotFrame("spot_macro_${ch}_$m") {
            Text(tr("Bouton « %s »", tr(Macros.NAMES[m])), style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary)
            MacroKnobRow(ch, macros, actions, size, defaults)
        }
    } else MacroKnobRow(ch, macros, actions, size, defaults)
}

@Composable
private fun MacroKnobRow(ch: Int, macros: List<Float>, actions: QuickFxActions, size: androidx.compose.ui.unit.Dp, defaults: List<Float>) {
    val colors = KnobColors(
        cap = Neon.SurfaceHigh, capEdge = Neon.Outline, pointer = Neon.TextPrimary,
        track = Neon.Outline, value = Neon.Cyan, label = Neon.TextSecondary,
    )
    Row(Modifier.fillMaxWidth()) {
        Macros.NAMES.forEachIndexed { m, name ->
            val v = macros[m]
            // The knob keeps the value it goes back to from its first frame: a new one makes it anew, never under the finger.
            var held by remember { mutableStateOf(false) }
            var back by remember { mutableStateOf(defaults[m]) }
            if (!held && back != defaults[m]) back = defaults[m]
            androidx.compose.runtime.key(back) { Knob(
                value = v,
                onValueChange = { actions.setMacro(ch, m, it) },
                label = tr(name),
                default = back,
                size = size,
                colors = colors,
                valueText = macroText(m, v),
                modifier = Modifier.weight(1f).testTag("macro_${ch}_$m"),
                onHold = { held = it },
            ) }
        }
    }
}

internal fun macroText(m: Int, v: Float): String {
    // L02 (DIALOG-88): each value with its scale (« Brillant 40 % », « 25 % »), never a bare number.
    if (m == Macros.COLOR) {
        val c = ((v - 0.5f) * 200).roundToInt()
        return when {
            c < -2 -> tr("Sombre %s", com.pocketstudio.model.i18n.percent(-c))
            c > 2 -> tr("Brillant %s", com.pocketstudio.model.i18n.percent(c))
            else -> tr("Neutre")
        }
    }
    return if (v < 0.01f) "0" else com.pocketstudio.model.i18n.percent((v * 100).roundToInt())
}

/** One line for a closed strip: the matching ready-made effect, or what is on. */
fun quickFxSummary(c: Channel): String {
    val none = tr("Aucun")
    c.matchingFx()?.let { return if (it.id == FxPresets.NONE.id) none else tr(it.name) }
    val macros = c.macros.mapIndexedNotNull { m, v -> if (v != Macros.DEFAULTS[m]) tr(Macros.NAMES[m]) else null }
    return (listOf(effectsSummary(c.inserts, c.sends)).filter { it != none } + macros).joinToString(" · ").ifEmpty { none }
}
