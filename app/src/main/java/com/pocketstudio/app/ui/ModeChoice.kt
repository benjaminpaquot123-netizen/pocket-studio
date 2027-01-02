package com.pocketstudio.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.app.settings.ProjectModes
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.ScaledDialog
import com.pocketstudio.ui.WholeWordsAutoSize


/** The mode's name as the interface says it: « Simple » or « Pro » (inside, Pro is the full mode). */
fun modeName(simple: Boolean): String = if (simple) tr("Simple") else tr("Pro")

/** Simple mode in a few words, with its tabs counted (audit ultra tour 0, seat b: it said 4, the bar shows [SimpleTab]'s 5). */
fun simpleModeBlurb(): String = tr("Pour débuter : %d onglets, de gros boutons et des mots de tous les jours.", SimpleTab.entries.size)

/**
 * The step every new project goes through (owner, 2026-10-29): « Simple ou Pro ? », two big
 * cards, none chosen beforehand; the last choice made carries a « Ton dernier choix » mark.
 * [tuto]: for « J'apprends », each card says the tutorial's level it gives (Simple: the simple one).
 */
@Composable
fun ModeStep(choose: (simple: Boolean) -> Unit, back: () -> Unit, tuto: Boolean = false) {
    val context = LocalContext.current
    val last = remember { ProjectModes.last(context) }
    BoxWithConstraints(Modifier.fillMaxSize().testTag("mode_step"), contentAlignment = Alignment.TopCenter) {
        // Lot F08, DIALOG-18: side by side only lying down; standing (a tablet, an unfolded foldable) the two cards
        // spread across the width put the far one out of the other hand's thumb, so they stack as on a phone.
        val wide = maxWidth >= 600.dp && maxWidth > maxHeight
        val screen = maxHeight
        // Lot écrans-1214, A4: how far up a thumb reaches from a bottom corner (≈ 500 dp, the bench's rule) across
        // half this width; the first card's middle stays below that line.
        val half = maxWidth.value / 2f
        val reach = kotlin.math.sqrt((500f * 500f - half * half).coerceAtLeast(0f)).dp
        com.pocketstudio.ui.ReadingWidth(maxWidth = 760.dp) {
            // Tour 5, F d #2 (t5-04): the question at the top, the cards at the bottom, where a thumb (left or right)
            // reaches; a short screen (landscape, big text) scrolls as before.
            // Lot écrans-1214, A4 (replaces Tour 11 R204's « whole step in the middle », ModeStepCenteredTest still
            // bounds it): the title, the text, the picture and the cards stand together; the block starts at the top,
            // lowered only as much as keeps the first card's middle within a thumb's reach, never lower than centred:
            // no dark band above the question, the cards in the middle of a phone.
            val gap = 12.dp
            androidx.compose.ui.layout.Layout(
                content = {
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = back, modifier = Modifier.testTag("mode_step_back")) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Retour"))
                            }
                            Text(tr("Simple ou Pro ?"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        }
                        Text(
                            if (tuto) tr("Le mode choisit aussi le niveau du tuto. Tu pourras changer de mode à tout moment avec la pastille en haut.")
                            else tr("Comment veux-tu voir ce morceau ? Tu pourras changer à tout moment avec la pastille en haut."),
                            style = MaterialTheme.typography.bodyLarge, color = Neon.TextSecondary, modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                    // Tour 7, D1 (grave, owner 2026-11-14): the space the cards leave above them (they stay where a thumb
                    // reaches) was a dark hole that read as « loading »; it shows the two modes' screens, big, instead.
                    ModesPreview(Modifier.fillMaxWidth())
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        ModeCards(mark = last?.let { it to tr("Ton dernier choix") }, tuto = tuto, wide = wide, choose = choose)
                    }
                },
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).heightIn(min = screen)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) { measurables, c ->
                val loose = c.copy(minWidth = c.maxWidth, minHeight = 0)
                val g = gap.roundToPx()
                val head = measurables[0].measure(loose.copy(maxHeight = androidx.compose.ui.unit.Constraints.Infinity))
                val cards = measurables[2].measure(loose.copy(maxHeight = androidx.compose.ui.unit.Constraints.Infinity))
                val room = (c.minHeight - head.height - cards.height - 2 * g).coerceAtLeast(0)
                val picture = measurables[1].measure(loose.copy(maxHeight = room))
                val block = head.height + g + picture.height + g + cards.height
                val height = maxOf(c.minHeight, block)
                val free = height - block
                // The first card's middle, from the block's top; the screen's top is 8 dp above this layout's.
                val firstCard = if (wide) cards.height else (cards.height - g) / 2
                val firstMiddle = block - cards.height + firstCard / 2
                val pad = 8.dp.roundToPx()
                val lowest = screen.roundToPx() - reach.roundToPx() + 24.dp.roundToPx() - pad - firstMiddle
                val top = lowest.coerceIn(0, free / 2)
                layout(c.maxWidth, height) {
                    head.placeRelative(0, top)
                    picture.placeRelative((c.maxWidth - picture.width) / 2, top + head.height + g)
                    cards.placeRelative(0, top + head.height + g + picture.height + g)
                }
            }
        }
    }
}

/**
 * The two modes' little screens side by side, as big as the [modifier]'s room allows (up to 520 dp high), centred;
 * nothing when the room is too short (landscape, big text).
 */
@Composable
private fun ModesPreview(modifier: Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        // Tour 11, R204: as high as the width lets the two pictures stand side by side (each is 58/84 as wide as
        // high, 28 dp between), up to 520 dp: on a tall screen the 260 dp cap left a 400 dp dark band.
        val high = minOf(maxHeight - 16.dp, (maxWidth - 28.dp) * (84f / 116f), 520.dp)
        if (high >= 72.dp) {
            Row(Modifier.testTag("mode_step_picture"), horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                ModePicture(true, Neon.Cyan, high)
                ModePicture(false, Neon.Cyan, high)
            }
        }
    }
}

/**
 * The two cards: Simple then Pro. [mark]: one of them carries a small label (« Ton dernier
 * choix », « En ce moment »), it is never chosen for the user. Side by side when [wide].
 */
@Composable
fun ModeCards(mark: Pair<Boolean, String>?, tuto: Boolean = false, wide: Boolean = false, choose: (Boolean) -> Unit) {
    val simple: @Composable (Modifier) -> Unit = { m ->
        ModeCard(
            true, tr("Simple"), simpleModeBlurb(),
            if (tuto) tr("Avec le tuto Simple") else null, mark?.takeIf { it.first }?.second, m,
        ) { choose(true) }
    }
    val pro: @Composable (Modifier) -> Unit = { m ->
        ModeCard(
            false, tr("Pro"), tr("Pour aller loin : tous les outils, structure, sons, mix et live."),
            if (tuto) tr("Avec le tuto Pro") else null, mark?.takeIf { !it.first }?.second, m,
        ) { choose(false) }
    }
    if (wide) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            simple(Modifier.weight(1f).fillMaxHeight())
            pro(Modifier.weight(1f).fillMaxHeight())
        }
    } else {
        simple(Modifier.fillMaxWidth())
        pro(Modifier.fillMaxWidth())
    }
}

/**
 * One mode: its little picture, its name, who it is for and what is seen, a chevron-less big touch.
 * Tour 10, mo16 and MISC-05: with big text the badge goes under the name instead of « En ce mom… » (or a lone dot),
 * the picture steps aside when the words would have too little room, and the words shrink rather than split.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModeCard(simple: Boolean, title: String, line: String, tuto: String?, mark: String?, modifier: Modifier, onClick: () -> Unit) {
    // Tour 11, mo3: both modes in the accent orange (the sky blue was a third accent, DESIGN rule 15).
    val color = Neon.Cyan
    val shape = RoundedCornerShape(18.dp)
    // A plain Layout, not BoxWithConstraints: side by side on a tablet the cards take their height from intrinsics
    // (Row.height(IntrinsicSize.Min)), which a subcomposition cannot give.
    androidx.compose.ui.layout.Layout(
        content = {
            ModePicture(simple, color)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = color,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                    if (mark != null) {
                        Text(
                            mark, style = MaterialTheme.typography.labelMedium, color = color, maxLines = 1, softWrap = false,
                            autoSize = WholeWordsAutoSize(9.sp, MaterialTheme.typography.labelMedium.fontSize),
                            modifier = Modifier.align(Alignment.CenterVertically).clip(RoundedCornerShape(50))
                                .background(color.copy(alpha = 0.16f)).padding(horizontal = 8.dp, vertical = 2.dp).testTag("mode_mark"),
                        )
                    }
                }
                Text(
                    line, style = MaterialTheme.typography.bodyLarge, color = Neon.TextPrimary.copy(alpha = 0.88f),
                    autoSize = WholeWordsAutoSize(11.sp, MaterialTheme.typography.bodyLarge.fontSize),
                )
                if (tuto != null) Text(
                    tuto, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = color,
                    autoSize = WholeWordsAutoSize(10.sp, MaterialTheme.typography.bodyMedium.fontSize),
                )
            }
        },
        modifier = modifier.heightIn(min = 120.dp)
            .showcasePanel(shape, accent = color.copy(alpha = 0.85f), edge = if (mark != null) 2.dp else 1.5.dp, wash = 0.15f)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp)
            .testTag(if (simple) "mode_card_simple" else "mode_card_pro"),
        measurePolicy = ModeCardPolicy,
    )
}

/** Picture beside the words while they keep 170 « 100 % text » dp; heights given straight for Row.height(IntrinsicSize.Min). */
private object ModeCardPolicy : androidx.compose.ui.layout.MeasurePolicy {
    private fun androidx.compose.ui.unit.Density.picture(width: Int) =
        width != androidx.compose.ui.unit.Constraints.Infinity && (width.toDp() - PICTURE_ROOM) / maxOf(1f, fontScale) >= 170.dp

    override fun androidx.compose.ui.layout.MeasureScope.measure(
        ms: List<androidx.compose.ui.layout.Measurable>, c: androidx.compose.ui.unit.Constraints,
    ): androidx.compose.ui.layout.MeasureResult {
        val picture = c.hasBoundedWidth && picture(c.maxWidth)
        val gap = 16.dp.roundToPx()
        val pic = if (picture) ms[0].measure(androidx.compose.ui.unit.Constraints()) else null
        val room = if (c.hasBoundedWidth) c.maxWidth - (pic?.let { it.width + gap } ?: 0) else androidx.compose.ui.unit.Constraints.Infinity
        val words = ms[1].measure(
            androidx.compose.ui.unit.Constraints(
                minWidth = if (c.hasBoundedWidth) room.coerceAtLeast(0) else 0, maxWidth = room.coerceAtLeast(0), maxHeight = c.maxHeight,
            ),
        )
        val w = if (c.hasBoundedWidth) c.maxWidth else (pic?.let { it.width + gap } ?: 0) + words.width
        val h = maxOf(words.height, pic?.height ?: 0, c.minHeight).coerceAtMost(c.maxHeight)
        return layout(w, h) {
            pic?.place(0, (h - pic.height) / 2)
            words.place(pic?.let { it.width + gap } ?: 0, (h - words.height) / 2)
        }
    }

    private fun androidx.compose.ui.layout.IntrinsicMeasureScope.height(
        ms: List<androidx.compose.ui.layout.IntrinsicMeasurable>, width: Int, max: Boolean,
    ): Int {
        val pic = picture(width)
        val room = if (pic) (width - ms[0].maxIntrinsicWidth(Int.MAX_VALUE) - 16.dp.roundToPx()).coerceAtLeast(0) else width
        val words = if (max) ms[1].maxIntrinsicHeight(room) else ms[1].minIntrinsicHeight(room)
        return maxOf(words, if (pic) ms[0].maxIntrinsicHeight(Int.MAX_VALUE) else 0)
    }

    override fun androidx.compose.ui.layout.IntrinsicMeasureScope.minIntrinsicHeight(
        ms: List<androidx.compose.ui.layout.IntrinsicMeasurable>, width: Int,
    ) = height(ms, width, max = false)

    override fun androidx.compose.ui.layout.IntrinsicMeasureScope.maxIntrinsicHeight(
        ms: List<androidx.compose.ui.layout.IntrinsicMeasurable>, width: Int,
    ) = height(ms, width, max = true)

    override fun androidx.compose.ui.layout.IntrinsicMeasureScope.minIntrinsicWidth(
        ms: List<androidx.compose.ui.layout.IntrinsicMeasurable>, height: Int,
    ) = ms[1].minIntrinsicWidth(height)

    override fun androidx.compose.ui.layout.IntrinsicMeasureScope.maxIntrinsicWidth(
        ms: List<androidx.compose.ui.layout.IntrinsicMeasurable>, height: Int,
    ) = ms[0].maxIntrinsicWidth(height) + 16.dp.roundToPx() + ms[1].maxIntrinsicWidth(height)
}

/** The picture (58 dp) and the gap after it (16 dp). */
private val PICTURE_ROOM = 74.dp

/**
 * A little phone screen: Simple, four big pads and four big tabs; Pro, a grid of steps, a row of
 * faders and more, smaller tabs. Drawn, so it follows the theme and the size of the text.
 */
@Composable
private fun ModePicture(simple: Boolean, color: Color, high: androidx.compose.ui.unit.Dp = 84.dp) {
    val ink = Neon.TextPrimary.copy(alpha = 0.55f)
    val frame = Neon.Outline
    val k = high / 84.dp
    Box(
        Modifier.size(width = high * 58f / 84f, height = high).clip(RoundedCornerShape(10.dp * k)).background(Neon.Background)
            .border(1.5.dp, frame, RoundedCornerShape(10.dp * k)),
    ) {
        Canvas(Modifier.fillMaxSize().padding(6.dp * k)) {
            val w = size.width
            val h = size.height
            val r = CornerRadius((4.dp * k).toPx())
            if (simple) {
                val gap = (4.dp * k).toPx()
                val cell = (w - gap) / 2
                for (i in 0 until 4) {
                    val x = (i % 2) * (cell + gap)
                    val y = (i / 2) * (cell + gap)
                    drawRoundRect(if (i == 0) color else color.copy(alpha = 0.45f), Offset(x, y), Size(cell, cell), r)
                }
                val tabW = (w - 3 * (3.dp * k).toPx()) / 4
                for (i in 0 until 4) drawRoundRect(ink, Offset(i * (tabW + (3.dp * k).toPx()), h - (9.dp * k).toPx()), Size(tabW, (9.dp * k).toPx()), r)
            } else {
                val gap = (2.dp * k).toPx()
                val cols = 6
                val step = (w - (cols - 1) * gap) / cols
                for (row in 0 until 3) for (c in 0 until cols) {
                    val on = (row + c) % 3 == 0
                    drawRoundRect(if (on) color else ink.copy(alpha = 0.3f), Offset(c * (step + gap), row * (step + gap)), Size(step, step), CornerRadius((2.dp * k).toPx()))
                }
                val top = 3 * (step + gap) + (4.dp * k).toPx()
                val fadersH = h - top - (10.dp * k).toPx()
                listOf(0.6f, 0.9f, 0.4f, 0.75f, 0.5f, 0.85f).forEachIndexed { i, f ->
                    val x = i * (step + gap) + step / 2
                    drawLine(ink.copy(alpha = 0.4f), Offset(x, top), Offset(x, top + fadersH), (1.5.dp * k).toPx())
                    drawRoundRect(color, Offset(x - step / 2.5f, top + fadersH * (1 - f)), Size(step / 1.25f, (3.dp * k).toPx()), CornerRadius((1.dp * k).toPx()))
                }
                val tabW = (w - 5 * (2.dp * k).toPx()) / 6
                for (i in 0 until 6) drawRoundRect(ink, Offset(i * (tabW + (2.dp * k).toPx()), h - (6.dp * k).toPx()), Size(tabW, (6.dp * k).toPx()), CornerRadius((2.dp * k).toPx()))
            }
        }
    }
}

/** [ModeStep] over the whole screen (the starts that are not on a page of their own). */
@Composable
fun ModeStepDialog(choose: (Boolean) -> Unit, back: () -> Unit, tuto: Boolean = false) {
    ScaledDialog(onDismissRequest = back, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = Neon.Background, modifier = Modifier.fillMaxSize()) { ModeStep(choose, back, tuto) }
    }
}

/**
 * The top bar's chip: « Simple » or « Pro », readable and quiet (a thin outline in the mode's
 * colour); a touch opens [ModeSwitchDialog]. A 30 dp chip inside a 48 dp touch target.
 */
@Composable
fun ModeChip(simple: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, max: Dp = modeChipMax(simple)) {
    // Tour 11, mo3: both modes in the accent orange (the sky blue was a third accent, DESIGN rule 15).
    val color = Neon.Cyan
    val name = modeName(simple)
    // Its smallest size, as WholeWordsAutoSize has it (9 sp, no larger past 130 %).
    val smallest = modeWordWidth(simple, (9f / (androidx.compose.ui.platform.LocalDensity.current.fontScale / 1.3f).coerceAtLeast(1f)).sp)
    Box(
        modifier.heightIn(min = 48.dp).widthIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClickLabel = tr("Changer de mode"), onClick = onClick)
            .semantics { contentDescription = tr("Mode %s. Toucher pour changer de mode.", name) }
            .testTag("top_mode"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = color, maxLines = 1,
            overflow = TextOverflow.Ellipsis, softWrap = false,
            // V1-250: a word still too wide at its smallest takes some of the margins (« Eenvo… » in a 130 % font).
            // Audit ultra tour 0 (seat b, 130 %): « Si… »; the word smaller, whole, in the chip's budget.
            autoSize = com.pocketstudio.ui.WholeWordsAutoSize(9.sp, MaterialTheme.typography.labelLarge.fontSize),
            modifier = Modifier.widthIn(max = max).clip(RoundedCornerShape(15.dp)).background(color.copy(alpha = 0.12f))
                .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(15.dp))
                .padding(horizontal = if (smallest + 1.dp > max - 20.dp) 4.dp else 10.dp, vertical = 5.dp).testTag("top_mode_text"),
        )
    }
}

/**
 * The widest the top bar's mode chip gets (its budget in [topBarLayout]): « Pro » is short in every
 * language, which leaves the scene its letter on a usual phone.
 */
internal fun modeChipMax(simple: Boolean) = if (simple) 72.dp else 56.dp

/**
 * V1-198, V1-250: the width at which the chip says its whole word at the usual size (« Eenvoudig »), never under [modeChipMax].
 * The top bar gives it where nothing else has to go for it.
 */
@Composable
internal fun modeChipWhole(simple: Boolean): Dp =
    // The text's own 10 dp padding on both sides, and one more dp for the rounding.
    (modeWordWidth(simple, MaterialTheme.typography.labelLarge.fontSize) + 21.dp).coerceIn(modeChipMax(simple), 160.dp)

/** The mode's word at [size], in the chip's bold. */
@Composable
private fun modeWordWidth(simple: Boolean, size: androidx.compose.ui.unit.TextUnit): Dp {
    val style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = size)
    val word = androidx.compose.ui.text.rememberTextMeasurer().measure(modeName(simple), style, softWrap = false, maxLines = 1).size.width
    return with(androidx.compose.ui.platform.LocalDensity.current) { word.toDp() }
}

/**
 * « Mode de ce projet »: the two cards, the one shown marked « En ce moment », and what changes
 * (the screens and the words, never the song). A touch on the other one switches and closes.
 */
@Composable
fun ModeSwitchDialog(simple: Boolean, choose: (Boolean) -> Unit, close: () -> Unit) {
    // Rapport v34, MODE-1215 D1: Retour sent to the studio (the robot, predictive back) closes this window first,
    // never the studio under it (registered last, so it comes before the studio's own Retour).
    androidx.activity.compose.BackHandler { close() }
    ScaledDialog(onDismissRequest = close, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = Neon.Background, shape = RoundedCornerShape(20.dp), modifier = Modifier.padding(16.dp).widthIn(max = 560.dp)) {
            // Tour 10, MISC-05: « Fermer » stays under the cards, outside what scrolls (big text pushed it out of sight).
            Column(Modifier.padding(vertical = 8.dp)) {
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("mode_switch"),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(tr("Mode de ce morceau"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        tr("Ton morceau ne change pas : seuls les écrans et les mots changent. Il garde le mode choisi."),
                        style = MaterialTheme.typography.bodyLarge, color = Neon.TextSecondary,
                    )
                    ModeCards(mark = simple to tr("En ce moment"), choose = { v -> if (v != simple) choose(v); close() })
                }
                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp), contentAlignment = Alignment.CenterEnd) {
                    TextButton(onClick = close, modifier = Modifier.heightIn(min = 48.dp).testTag("mode_switch_close")) { Text(tr("Fermer")) }
                }
            }
        }
    }
}
