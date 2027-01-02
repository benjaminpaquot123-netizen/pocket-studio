package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.export.keepsPeaks
import com.pocketstudio.app.export.Loudness
import com.pocketstudio.app.help.Glossary
import com.pocketstudio.app.learn.spot
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LoudnessTarget
import com.pocketstudio.model.LoudnessTargets
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.ui.ProSlider
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.WithHelp
import com.pocketstudio.ui.pillColors
import kotlin.math.roundToInt

/** A loudness or a true peak for the screen: "−8,1", or "—" before there is one. */
internal fun loudnessText(value: Float): String =
    if (value <= NativeEngine.LOUDNESS_NONE + 1f || !value.isFinite()) "—" else LoudnessTargets.format(value.toDouble())

/** « Volume −8,1 LUFS · fort, comme en club »: the master's short-term loudness, in a number with its unit (REV-249) and in words. */
internal fun loudnessChipText(values: FloatArray, aim: String? = null): String {
    val lufs = values.getOrElse(NativeEngine.LOUDNESS_SHORT_TERM) { NativeEngine.LOUDNESS_NONE }
    val text = loudnessText(lufs)
    // Lot F35, SEA-67-bis: with a target, the chip names it and its level (« visé : Club · −8 LUFS »), read or not yet.
    if (aim != null) return if (text == "—") tr("Volume : — · visé : %s", aim) else tr("Volume %1\$s LUFS · visé : %2\$s", text, aim)
    return if (text == "—") tr("Volume : —") else tr("Volume %1\$s · %2\$s", "$text LUFS", Loudness.describe(lufs.toDouble()))
}

/** The target the chip names (« Club · −8 LUFS », « Auto (Techno) · −9 LUFS »), null without one. */
internal fun chipAim(choice: TargetChoice, styleLufs: Float, freeLufs: Float?, styleName: String?): String? =
    if (choice == TargetChoice.OFF) null else targetChipLabel(choice, LoudnessTargets.shown(choice, styleLufs, freeLufs), styleName)

/**
 * « −8,1 LUFS · crête −1,2 dBTP »: the master's short-term loudness and its true peak since ▶, each with its unit
 * (REV-249), written as at sharing (AIDE-CRETE). [playing]: nothing read yet, but ▶ was touched already (AIDE-MESURE).
 */
internal fun loudnessDetailsText(values: FloatArray, playing: Boolean = false): String {
    val lufs = loudnessText(values.getOrElse(NativeEngine.LOUDNESS_SHORT_TERM) { NativeEngine.LOUDNESS_NONE })
    val peak = loudnessText(values.getOrElse(NativeEngine.LOUDNESS_TRUE_PEAK) { NativeEngine.LOUDNESS_NONE })
    // T12-79: before a reading, words that say how to get one; a peak never reads as a bare « — ».
    return when {
        lufs == "—" && peak == "—" && playing -> tr("Volume et crête : en cours de mesure, attends un instant")
        lufs == "—" && peak == "—" -> tr("Volume et crête : touche ▶ pour les mesurer")
        lufs == "—" -> tr("Volume pas encore mesuré · crête %s dBTP", peak)
        peak == "—" -> tr("%s LUFS · crête pas encore mesurée", lufs)
        else -> tr("%s LUFS · crête %s dBTP", lufs, peak)
    }
}

/**
 * Holds the highest of the last [readings] values given: the true peak of the last 50 ms
 * ([NativeEngine.LOUDNESS_RECENT_PEAK]) kept a second, so that a peak light stays lit long enough to be seen.
 */
class PeakHold(private val readings: Int = 20) {
    private var held = NativeEngine.LOUDNESS_NONE
    private var age = 0

    fun update(fresh: Float): Float {
        if (fresh >= held || ++age >= readings) {
            held = fresh
            age = 0
        }
        return held
    }
}

/**
 * The compact reading near the master: short-term loudness and the true peak since ▶; amber
 * while a peak went over −1 dBTP in the last second ([NativeEngine.LOUDNESS_RECENT_PEAK], held by
 * [PeakHold] in the ViewModel): a clip light. [values] is read when the text changes, not at each reading.
 */
@Composable
internal fun LoudnessChip(values: () -> FloatArray, modifier: Modifier = Modifier, aim: String? = null) {
    // Tour 5 « mixwake »: a new text 4 times a second at most (not at each reading), drawn in a layer of its own.
    val text by com.pocketstudio.ui.rememberChangesEvery(NUMBER_EVERY_MS, values, aim) { loudnessChipText(values(), aim) }
    val hot by com.pocketstudio.ui.rememberChangesOf(values) { values().getOrElse(NativeEngine.LOUDNESS_RECENT_PEAK) { -100f } > -1f }
    Text(
        text, style = MonoStyle, color = if (hot) Neon.Amber else Neon.Cyan,
        modifier = modifier.graphicsLayer().testTag("loudness_chip"),
    )
}

/** How often a number read from the engine (loudness, limiter) may change on the Mix: a number must stay to be read. */
internal const val NUMBER_EVERY_MS = 250L

/** What [target] aims at in a project whose « Auto » is [styleLufs] (« Club »: never under it). */
internal fun shownLufs(target: LoudnessTarget, styleLufs: Float): Float? = when (target) {
    LoudnessTarget.AUTO -> styleLufs
    LoudnessTarget.CLUB -> LoudnessTargets.clubLufs(styleLufs)
    else -> LoudnessTargets.lufs(target, null)
}

/** The project's style as the assistant shows it (« Techno »), null without one. */
internal fun shownStyleName(style: String?): String? = style?.let { com.pocketstudio.model.StarterWizard.style(it) }?.let { s -> tr(s.name) }

/** A chip of « Volume visé »: « Auto (Techno) · −7,5 LUFS » names the style, « Club · −7,5 LUFS » (audit ultra round 2, n° 9). */
internal fun targetChipLabel(choice: TargetChoice, lufs: Float?, styleName: String?): String =
    if (choice == TargetChoice.AUTO && styleName != null) {
        val name = tr("Auto (%s)", styleName)
        lufs?.let { tr("%1\$s · %2\$s LUFS", name, LoudnessTargets.formatTarget(it)) } ?: name
    } else LoudnessTargets.label(choice, lufs)

/** The chips of « Volume visé », in the order shown: the one target of the app (audit ultra round 1). */
internal val TARGET_CHOICES = listOf(TargetChoice.AUTO, TargetChoice.CLUB, TargetChoice.STREAMING, TargetChoice.APPLE, TargetChoice.FREE, TargetChoice.OFF)

/**
 * What « Volume visé » says under its chips, for [choice] at [lufs]. [styleLufs]: « Auto »'s; a style already
 * as loud as a club makes « Club » aim at the same volume, and its hint says so (audit ultra round 2, n° 9).
 * [loop]: only the loop is exported, measured whole (SEA-59).
 */
internal fun targetHint(choice: TargetChoice, lufs: Float?, styleLufs: Float? = null, loop: Boolean = false): String {
    val v = LoudnessTargets.formatTarget(lufs ?: 0f)
    return when (choice) {
        TargetChoice.AUTO -> tr("Le volume des morceaux de ce style (%s LUFS), mesuré sur le passage le plus fort. La sortie monte ou baisse doucement pour y arriver ; l'export s'en approche autant qu'il peut sans écraser le son.", v)
        TargetChoice.CLUB -> if (styleLufs != null && lufs == styleLufs)
            tr("Fort, comme en club (%s LUFS), mesuré sur le passage le plus fort. Ton style sonne déjà aussi fort : ici, Club et Auto visent le même volume.", v)
        else tr("Fort, comme en club (%s LUFS), mesuré sur le passage le plus fort. La sortie monte doucement pour y arriver ; l'export s'en approche autant qu'il peut sans écraser le son.", v)
        TargetChoice.STREAMING -> if (loop) tr("%s LUFS sur toute la boucle : le volume où Spotify et YouTube ramènent tous les morceaux.", v)
        else tr("%s LUFS sur tout le morceau : le volume où Spotify et YouTube ramènent tous les morceaux.", v)
        TargetChoice.APPLE -> if (loop) tr("%s LUFS sur toute la boucle : le volume où Apple Music ramène les morceaux.", v)
        else tr("%s LUFS sur tout le morceau : le volume où Apple Music ramène les morceaux.", v)
        TargetChoice.FREE -> if (loop) tr("%s LUFS sur toute la boucle, la valeur que tu choisis.", v)
        else tr("%s LUFS sur tout le morceau, la valeur que tu choisis.", v)
        TargetChoice.OFF -> tr("Le volume reste celui que tu règles ; la sortie est seulement protégée contre la saturation.")
    }
}

/**
 * Audit ultra round 3 (n° 10, seats A d 3-4, F b 26): « Volume visé » where the song is exported (« Prêt à
 * partager ? », the export card), the project's one target, the same as in Mix: [choice] as it is set,
 * [styleLufs] what « Auto » aims at, [freeLufs] the free value, [styleName] the style shown.
 */
data class TargetPick(val choice: TargetChoice, val styleLufs: Float = LoudnessTargets.DEFAULT_LUFS, val freeLufs: Float? = null, val styleName: String? = null) {
    companion object {
        /** The project's target as Mix shows it ([courseStyle]: the course it is played in, lot RESTES R2). */
        fun of(p: com.pocketstudio.model.Project, courseStyle: String? = null): TargetPick = LoudnessTargets.styleOf(p, courseStyle).let { style ->
            TargetPick(LoudnessTargets.choiceOf(p.mixer), LoudnessTargets.forStyle(style, p.mixVersion), p.mixer.pro?.targetLufs, shownStyleName(style))
        }
    }
}

/** The chips offered where one exports: the common targets, and the one set in Mix when it is another (Apple Music, Libre). */
internal fun quickTargets(choice: TargetChoice): List<TargetChoice> =
    QUICK_TARGETS.let { if (choice in it) it else it.dropLast(1) + choice + it.last() }

private val QUICK_TARGETS = listOf(TargetChoice.STREAMING, TargetChoice.CLUB, TargetChoice.AUTO, TargetChoice.OFF)

/**
 * « Volume visé » in short, where one exports: its chips (tagged « [tag]_<choice> ») and what the one chosen
 * does. Choosing changes the project's target, the one of Mix ([MasterLoudnessPanel]): one setting, never two.
 * [loop]: only the loop is exported.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TargetPicker(pick: TargetPick, choose: (TargetChoice) -> Unit, tag: String, enabled: Boolean = true, note: String? = null, loop: Boolean = false) {
    Column(Modifier.testTag(tag), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        WithHelp(
            com.pocketstudio.app.help.ScreenHelp.exportTarget(pick.styleLufs, quickTargets(pick.choice), loop),
            about = listOf("${tag}_*"),
        ) {
            Text(tr("Volume visé"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f, fill = false))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            quickTargets(pick.choice).forEach { c ->
                FilterChip(
                    selected = pick.choice == c, onClick = { if (c != pick.choice) choose(c) }, enabled = enabled,
                    label = { Text(targetChipLabel(c, LoudnessTargets.shown(c, pick.styleLufs, pick.freeLufs), pick.styleName)) },
                    colors = pillColors(Neon.Cyan), modifier = Modifier.testTag("${tag}_${c.name}"),
                )
            }
        }
        Text(
            listOfNotNull(targetHint(pick.choice, LoudnessTargets.shown(pick.choice, pick.styleLufs, pick.freeLufs), pick.styleLufs, loop), note).joinToString(" "),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("${tag}_hint"),
        )
    }
}

/**
 * The master's loudness in full (now, over 3 s, since ▶) and « Volume visé »: the one loudness
 * target of the app (audit ultra round 1, n° 13-15: the master pro's own row is gone): the style's,
 * a club's, streaming's, Apple Music's, a free value, or none. [styleLufs]: what « Auto » aims at
 * for this project; [freeLufs]: the free value when [choice] is [TargetChoice.FREE].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MasterLoudnessPanel(
    values: () -> FloatArray, choice: TargetChoice, freeLufs: Float?, styleLufs: Float, choose: (TargetChoice, Float?) -> Unit,
    /** The project's style, shown (« Techno »): « Auto (Techno) », told apart from « Club » (audit ultra round 2, n° 9); null: « Auto (style) ». */
    styleName: String? = null,
    /** Whether the piece plays now: without a reading yet, the details say to wait, not to touch ▶ (AIDE-MESURE). */
    playing: () -> Boolean = { false },
) {
    val target = when (choice) {
        TargetChoice.OFF -> LoudnessTarget.OFF
        TargetChoice.AUTO -> LoudnessTarget.AUTO
        TargetChoice.CLUB -> LoudnessTarget.CLUB
        else -> LoudnessTarget.STREAMING
    }
    // Tour 5 « jank »: the line of readings changes at each reading (20 a second while playing); it is read only
    // by its Text, under « Détails ». The panel (its chips, its hint) is composed again only when the gain added
    // or the loss shown change (to the tenth of a dB).
    val line by remember(values) {
        derivedStateOf {
            val v = values()
            tr(
                "Maintenant %s · sur 3 s %s · depuis ▶ %s LUFS",
                loudnessText(v.getOrElse(NativeEngine.LOUDNESS_MOMENTARY) { -100f }),
                loudnessText(v.getOrElse(NativeEngine.LOUDNESS_SHORT_TERM) { -100f }),
                loudnessText(v.getOrElse(NativeEngine.LOUDNESS_INTEGRATED) { -100f }),
            )
        }
    }
    val drive by remember(values) {
        derivedStateOf { (values().getOrElse(NativeEngine.LOUDNESS_DRIVE) { 0f } * 10f).roundToInt() / 10f }
    }
    val loss by remember(values) {
        derivedStateOf { ((values().getOrElse(NativeEngine.LOUDNESS_LOSS) { 0f }.takeIf { it.isFinite() } ?: 0f) * 10f).roundToInt() / 10f }
    }
    // The units (LUFS, dBTP) and the three readings under « Détails »: a beginner reads the words above.
    var details by rememberSaveable { mutableStateOf(false) }
    // Lot F35, SEA-53: brought into view when the user opens them, not when the Mix comes back with them still open.
    var asked by remember { mutableStateOf(false) }
    TextButton(onClick = { details = !details; asked = details }, modifier = Modifier.testTag("loudness_details")) {
        Text(if (details) tr("Masquer les détails") else tr("Détails"), style = MaterialTheme.typography.labelMedium)
    }
    // Testers (lot « tuto 5 »): opened at the screen's bottom, the details were under the tutorial's panel: brought into view.
    val detailsInView = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    androidx.compose.runtime.LaunchedEffect(asked) { if (asked) { kotlinx.coroutines.delay(60); detailsInView.bringIntoView() } }
    if (details) {
        val playsNow by rememberUpdatedState(playing)
        val detail by remember(values) { derivedStateOf { loudnessDetailsText(values(), playsNow()) } }
        androidx.compose.foundation.layout.Column(Modifier.bringIntoViewRequester(detailsInView)) {
            Text(detail, style = MonoStyle, color = Neon.TextSecondary, modifier = Modifier.testTag("loudness_chip_details"))
            WithHelp(Glossary.LUFS) {
                Text(line, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("loudness_readings"))
            }
        }
    }
    WithHelp(
        // A project without a style: the generic help (the same values).
        if (styleLufs == LoudnessTargets.DEFAULT_LUFS) com.pocketstudio.app.help.ScreenHelp.MASTER_TARGET else com.pocketstudio.app.help.ScreenHelp.masterTarget(styleLufs),
        about = listOf("loudness_target_*", "pro_target_slider")) {
        Text(tr("Volume visé"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f, fill = false))
    }
    val colors = pillColors(Neon.Cyan)
    FlowRow(Modifier.spot("mixer_target"), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        TARGET_CHOICES.forEach { c ->
            // « Libre » reads its value only once chosen (until then, the name alone).
            val lufs = if (c == TargetChoice.FREE && choice != TargetChoice.FREE) null else LoudnessTargets.shown(c, styleLufs, freeLufs)
            FilterChip(
                selected = choice == c, onClick = { choose(c, if (c == TargetChoice.FREE) freeLufs else null) },
                label = { Text(targetChipLabel(c, lufs, styleName)) },
                colors = colors, modifier = Modifier.testTag(if (c == TargetChoice.FREE) "pro_target_free" else "loudness_target_${c.name}"),
            )
        }
    }
    if (choice == TargetChoice.FREE) {
        val v = freeLufs ?: LoudnessTargets.FREE_START_LUFS
        ProSlider(
            value = v, onValueChange = { choose(TargetChoice.FREE, (it * 2).roundToInt() / 2f) },
            valueRange = com.pocketstudio.model.MasterPro.MIN_LUFS..com.pocketstudio.model.MasterPro.MAX_LUFS,
            label = tr("Volume visé"), valueText = tr("%s LUFS", LoudnessTargets.formatTarget(v)),
            modifier = Modifier.testTag("pro_target_slider"),
        )
    }
    Text(targetHint(choice, LoudnessTargets.shown(choice, styleLufs, freeLufs), styleLufs), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
        modifier = Modifier.testTag("loudness_target_hint"))
    // Lot F31, SEA-67: « Volume −14,0 · comme la musique en streaming » was read under « Club » with nothing said of Club:
    // the target aimed at and where the song is, side by side, so the two numbers are read together.
    val aim = LoudnessTargets.shown(choice, styleLufs, freeLufs)
    if (target != LoudnessTarget.OFF && aim != null) TargetVsHeardLine(values, targetChipLabel(choice, aim, styleName), aim)
    // No reading yet (the engine not playing, a test without one) reads −100: never « −100 dB », as if the song were silenced.
    if (target != LoudnessTarget.OFF && drive != 0f && drive.isFinite() && kotlin.math.abs(drive) < 40f) {
        Text(
            tr("Gain ajouté pour la cible : %s dB", (if (drive > 0f) "+" else "") + LoudnessTargets.format(drive.toDouble())),
            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("loudness_drive"),
        )
    }
    if (target != LoudnessTarget.OFF && loss >= 0.1f) LossLine(loss.toDouble(), Modifier.testTag("loudness_loss"))
}

/**
 * Lot F31, SEA-67: « Visé : Club · ton morceau est à −9,2 LUFS. ». Its own scope, its number changed 4 times a second
 * at most (like [LoudnessChip]): read at the panel's level, each reading composed the whole panel again (its chips).
 */
@Composable
private fun TargetVsHeardLine(values: () -> FloatArray, label: String, aim: Float) {
    val heard by com.pocketstudio.ui.rememberChangesEvery(NUMBER_EVERY_MS, values) {
        val v = values().getOrElse(NativeEngine.LOUDNESS_SHORT_TERM) { NativeEngine.LOUDNESS_NONE }
        if (v <= NativeEngine.LOUDNESS_NONE + 1f || !v.isFinite()) null else (v * 10f).roundToInt() / 10f
    }
    val now = heard ?: return
    Text(
        if (kotlin.math.abs(now - aim) <= 1f) tr("Visé : %1\$s · ton morceau y est (%2\$s LUFS).", label, LoudnessTargets.format(now.toDouble()))
        else tr("Visé : %1\$s · ton morceau est à %2\$s LUFS.", label, LoudnessTargets.format(now.toDouble())),
        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("loudness_vs_target"),
    )
}

/**
 * S5, in plain words: what the master chain takes off the loudest moments to reach the volume
 * asked (the clipper and the limiter's loss, in dB); amber past 3, where it starts to flatten the Drop.
 */
@Composable
internal fun LossLine(lossDb: Double, modifier: Modifier = Modifier) {
    Text(
        lossText(lossDb),
        style = MaterialTheme.typography.bodySmall, color = if (lossDb > 3.05) Neon.Amber else Neon.TextSecondary, modifier = modifier,
    )
}

/** « Pour sonner aussi fort, les crêtes sont tassées de 2,1 dB (3 au plus, le Drop garde son punch). » */
internal fun lossText(lossDb: Double): String =
    if (lossDb > 3.05) tr("Pour sonner aussi fort, les crêtes sont tassées de %s dB : c'est beaucoup, le son perd de son punch.", LoudnessTargets.format(lossDb))
    else tr("Pour sonner aussi fort, les crêtes sont tassées de %s dB (3 au plus : le son garde son punch).", LoudnessTargets.format(lossDb))

/** "3 min 12 s" (or "48 s"). */
internal fun durationText(seconds: Double): String {
    val total = seconds.roundToInt()
    return if (total >= 60) tr("%d min %d s", total / 60, total % 60) else tr("%d s", total)
}

/**
 * The file was written without the limiter. Its bits say it, not the chip, which may be touched after the export:
 * a WAV is in 32-bit float for that reason alone, unless its bits were picked by hand (then the chip is all there is).
 */
internal fun madeWithoutLimiter(export: ExportUi): Boolean =
    export.writtenFormat == com.pocketstudio.app.rhythm.ExportFormat.Wav && (if (export.pro.bits == null) export.writtenBits == 32 else export.noLimiter)

/**
 * The end of an export (the mix; not separate tracks), in plain words (phase 38): « Prêt à
 * partager » or what to fix, its length, how loud it is, its peak (checked again after the M4A's
 * compression), the format; the pro readings under it.
 */
@Composable
internal fun ExportReportLine(export: ExportUi) {
    if (export.loudness == null) return
    val summary = export.summary ?: return
    // V1-146: « Sans limiteur (pour le mastering) » makes a WAV under the target on purpose: no gap, no amber line.
    val limited = !madeWithoutLimiter(export)
    val kept = !limited && summary.keepsPeaks
    // Audit ultra round 2 (n° 9, seat A d): never a green « Prêt » above a gap from the target, and the level
    // said against the target it aimed at (a club export read « comme la musique en streaming »).
    val (verdict, green) = com.pocketstudio.app.export.exportVerdict(summary, export.bilan, limited)
    Column(Modifier.testTag("export_summary"), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            (if (green) "✓ " else "") + verdict,
            style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = if (green) Neon.Acid else Neon.Amber, modifier = Modifier.testTag("export_verdict"),
        )
        listOfNotNull(
            summary.durationLine(), export.bilan?.takeIf { limited }?.levelWords() ?: summary.levelLine(),
            // Kept whole in the file: the figure is on the line under it, with nothing to fear.
            summary.peakLine().takeUnless { kept }, summary.formatLine(),
        ).forEach {
            Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
        }
    }
    // Audit ultra round 1 (n° 15): the numbers (LUFS, dBTP), the target and why the loudness differs from it.
    export.bilan?.let { b ->
        WithHelp(Glossary.LUFS) {
            Text(b.levelLine(), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary,
                modifier = Modifier.weight(1f, fill = false).testTag("export_report"))
        }
        Text(b.targetLine(), style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("export_target"))
        export.lossDb?.takeIf { it >= 0.1 }?.let { LossLine(it, Modifier.testTag("export_loss")) }
        b.whyLine()?.takeIf { limited }?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Neon.Amber,
                modifier = Modifier.testTag("export_short"))
        }
    }
    // Lot E: the pro readings (LRA, maxima, PLR, correlation, mono), under a touch.
    export.proReport?.let { r ->
        var pro by rememberSaveable { mutableStateOf(false) }
        WithHelp(com.pocketstudio.app.help.ScreenHelp.PRO_READINGS, about = listOf("export_pro_readings")) {
            TextButton(onClick = { pro = !pro }, modifier = Modifier.testTag("export_pro_readings")) {
                Text(if (pro) tr("Masquer les mesures pro") else tr("Mesures pro"), style = MaterialTheme.typography.labelMedium)
            }
        }
        if (pro) {
            Column(Modifier.testTag("export_pro_lines")) {
                com.pocketstudio.app.export.ProReport.lines(r, export.decodedPeakDb).forEach {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary)
                }
                if (!com.pocketstudio.app.export.ProReport.monoSafe(r)) {
                    Text(tr("Attention : en mono (une enceinte, un club), une partie du son s'annule."), style = MaterialTheme.typography.bodySmall, color = Neon.Amber)
                }
            }
        }
    }
}
