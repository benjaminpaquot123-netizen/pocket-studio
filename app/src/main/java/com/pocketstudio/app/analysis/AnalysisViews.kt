@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.pocketstudio.app.analysis

import com.pocketstudio.app.help.Glossary
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.NeonCard
import com.pocketstudio.ui.SectionLabel
import kotlin.math.abs
import kotlin.math.roundToInt
import com.pocketstudio.model.i18n.tr

/**
 * Spectrum bars (from [Spectrum.bands]): lows on the left, highs on the right.
 * Lot F55, CMA-53: it opens at the foot of the master card, below the fold on a phone; once shown it
 * brings itself (bars and legend) into view, so tapping « Analyseur de spectre » visibly shows the curve.
 */
@Composable
fun SpectrumView(bands: FloatArray?, modifier: Modifier = Modifier) {
    val bar = Neon.Cyan
    val hot = Neon.Amber
    val empty = Neon.Outline
    val seen = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    androidx.compose.runtime.LaunchedEffect(Unit) { seen.bringIntoView() }
    Column(modifier.fillMaxWidth().bringIntoViewRequester(seen), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(110.dp).testTag("spectrum")) {
            val n = bands?.size ?: 40
            val gap = 2.dp.toPx()
            val w = (size.width - gap * (n - 1)) / n
            for (i in 0 until n) {
                val db = bands?.getOrNull(i) ?: Spectrum.MIN_DB
                val h = ((db - Spectrum.MIN_DB) / -Spectrum.MIN_DB).coerceIn(0f, 1f) * size.height
                val x = i * (w + gap)
                drawRoundRect(empty, Offset(x, size.height - 2f), Size(w, 2f))
                if (h > 0f) drawRoundRect(if (db > -6f) hot else bar, Offset(x, size.height - h), Size(w, h), CornerRadius(2f))
            }
        }
        // Lot C18T-10, C18-remix-167: the bars go from left to right in every language, their legend too.
        // V2-200 (lot P-06): each word in the middle of its own bars (the lows to 250 Hz, the highs from 4 kHz).
        com.pocketstudio.ui.LeftToRight {
            val parts = listOf(tr("Graves") to 0.33f, tr("Médiums") to 0.43f, tr("Aigus") to 0.24f)
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
            val style = legendStyle(parts, maxWidth)
            Row(Modifier.fillMaxWidth().testTag("spectrum_legend")) {
                parts.forEach { (word, part) ->
                    Text(word, style = style, color = Neon.TextSecondary, textAlign = TextAlign.Center, maxLines = 1, softWrap = false,
                        modifier = Modifier.weight(part))
                }
            }
            }
        }
    }
}

/** One size for the legend's words: the labels' own, smaller only where one of them would not read whole in its part of [width]. */
@Composable
private fun legendStyle(parts: List<Pair<String, Float>>, width: androidx.compose.ui.unit.Dp): androidx.compose.ui.text.TextStyle {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 0)
    val density = androidx.compose.ui.platform.LocalDensity.current
    val label = MaterialTheme.typography.labelSmall
    return androidx.compose.runtime.remember(parts, width, density, label, measurer) {
        val room = with(density) { width.toPx() }
        fun sized(k: Float) = label.copy(fontSize = label.fontSize * k, letterSpacing = label.letterSpacing * k)
        var k = 1f
        while (k > 0.4f && parts.any { (word, part) -> measurer.measure(word, sized(k), softWrap = false, maxLines = 1).size.width + 2f > room * part }) k -= 0.04f
        sized(k)
    }
}

/** A guitar's six strings in standard tuning, low to high: E2 A2 D3 G3 B3 E4 (MIDI notes). */
val GUITAR_STRINGS = listOf(40, 45, 50, 55, 59, 64)

/** The index in [GUITAR_STRINGS] of the string closest to the note heard ([midi] and [cents] off it). */
fun nearestString(midi: Int, cents: Double): Int {
    val heard = midi + cents / 100.0
    return GUITAR_STRINGS.indices.minBy { abs(GUITAR_STRINGS[it] - heard) }
}

/** The tuner: the note heard, a needle for how far off it is, the frequency, and a guitar's strings. */
@Composable
fun TunerView(reading: TunerReading?, micOk: Boolean?, englishNotes: Boolean) {
    // A comfortable width on a tablet: the needle does not stretch across a screen lying down.
    com.pocketstudio.ui.ReadingWidth(maxWidth = 520.dp) {
    // Tour 10, T10: lying down (a tablet's landscape), the tuner sits in the middle of the page, not one card at its top.
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
    // The screen's own shape (the reading width above is narrower than the page lying down).
    val lying = androidx.compose.ui.platform.LocalConfiguration.current.orientation ==
        android.content.res.Configuration.ORIENTATION_LANDSCAPE && maxHeight != androidx.compose.ui.unit.Dp.Infinity
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).then(if (lying) Modifier.heightIn(min = maxHeight) else Modifier)
            .padding(16.dp).testTag("tuner"),
        verticalArrangement = Arrangement.spacedBy(16.dp, if (lying) Alignment.CenterVertically else Alignment.Top),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NeonCard(modifier = Modifier.fillMaxWidth()) {
            // Tour 10, MISC-24: « Tuner » stayed English in Turkish; a title of its own, said in every language.
            SectionLabel(tr("Accorder ton instrument"), help = Glossary.TUNER)
            when {
                micOk == null -> Text(tr("Ouverture du micro…"), color = Neon.TextSecondary)
                !micOk -> Text(tr("Le micro n'a pas pu être ouvert (autorisation, ou une prise est en cours)."), color = Neon.Amber)
                reading == null -> Text(tr("Joue ou chante une note près de l'appareil."), color = Neon.TextSecondary)
            }
            val inTune = reading != null && abs(reading.cents) < 5
            Text(
                reading?.let { com.pocketstudio.model.NoteNames.withOctave(it.midi, englishNotes, sharp = "♯") } ?: "—",
                fontSize = 64.sp, fontWeight = FontWeight.Bold,
                color = if (inTune) Neon.Acid else Neon.TextPrimary,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            val needle = if (inTune) Neon.Acid else Neon.Amber
            val scale = Neon.Outline
            Canvas(Modifier.fillMaxWidth().height(48.dp)) {
                val mid = size.width / 2
                for (c in -50..50 step 10) {
                    val x = mid + c / 50f * (size.width / 2 - 8f)
                    drawLine(scale, Offset(x, size.height * (if (c == 0) 0.1f else 0.4f)), Offset(x, size.height * 0.9f), strokeWidth = if (c == 0) 4f else 2f)
                }
                reading?.let {
                    val x = mid + (it.cents.toFloat().coerceIn(-50f, 50f) / 50f) * (size.width / 2 - 8f)
                    drawCircle(needle, 12.dp.toPx() / 2, Offset(x, size.height / 2), style = Stroke(width = 6f))
                    drawLine(needle, Offset(x, 0f), Offset(x, size.height), strokeWidth = 6f)
                }
            }
            Text(
                reading?.let {
                    val c = it.cents.roundToInt()
                    "${"%.1f".format(com.pocketstudio.model.i18n.I18n.lang.locale, it.hz)} Hz · " + when {
                        // The same test as the green (C18-remix-43): 4.7 cents showed green and « trop haut de 5 cents ».
                        inTune -> tr("juste")
                        c < 0 -> com.pocketstudio.model.i18n.trCount(-c, "trop bas de 1 cent", "trop bas de %d cents")
                        else -> com.pocketstudio.model.i18n.trCount(c, "trop haut de 1 cent", "trop haut de %d cents")
                    }
                } ?: " ",
                style = MonoStyle, color = Neon.TextSecondary, modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            GuitarStrings(reading, englishNotes)
        }
        Text(tr("Accorde ta guitare, ta basse ou ta voix avant d'enregistrer une piste audio."), style
 = MaterialTheme.typography.bodySmall,
            color = Neon.TextSecondary)
    }
    }
    }
}

/** "Guitare : E2 A2 D3 G3 B3 E4", the string nearest to the note heard lit (green once in tune). */
@Composable
private fun GuitarStrings(reading: TunerReading?, englishNotes: Boolean) {
    val nearest = reading?.let { nearestString(it.midi, it.cents) }
    Text(tr("Guitare (accordage standard)"), style = MaterialTheme.typography.labelMedium, color = Neon.TextSecondary)
    Row(Modifier.fillMaxWidth().testTag("tuner_strings"), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GUITAR_STRINGS.forEachIndexed { i, note ->
            val lit = i == nearest
            val onIt = lit && reading?.midi == note
            val color = when {
                onIt && abs(reading!!.cents) < 5 -> Neon.Acid
                lit -> Neon.Cyan
                else -> Neon.Outline
            }
            Box(
                Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(8.dp))
                    .background(if (lit) color.copy(alpha = 0.2f) else Color.Transparent)
                    .border(if (lit) 2.dp else 1.dp, color, RoundedCornerShape(8.dp))
                    .testTag("tuner_string_$i"),
                contentAlignment = Alignment.Center,
            ) {
                Text(com.pocketstudio.model.NoteNames.withOctave(note, englishNotes, sharp = "♯"), style = MaterialTheme.typography.labelLarge,
                    color = if (lit) color else Neon.TextSecondary, maxLines = 1)
            }
        }
    }
}

/** The output spectrum as faint bars from the bottom (lows on the left), behind a pad. */
fun DrawScope.drawSpectrumBackdrop(bands: FloatArray?, color: Color) {
    if (bands == null || bands.isEmpty()) return
    val n = bands.size
    val w = size.width / n
    for (i in 0 until n) {
        val h = ((bands[i] - Spectrum.MIN_DB) / -Spectrum.MIN_DB).coerceIn(0f, 1f) * size.height
        if (h > 0f) drawRect(color, Offset(i * w + 1f, size.height - h), Size((w - 2f).coerceAtLeast(1f), h))
    }
}
