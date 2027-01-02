@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.pocketstudio.app.export

import com.pocketstudio.ui.ScaledBottomSheet

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.pocketstudio.app.mixer.HardLimiting
import com.pocketstudio.app.mixer.LIMITER_METER
import com.pocketstudio.app.mixer.StripInfo
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SharedName
import com.pocketstudio.app.rhythm.renameForSharing
import com.pocketstudio.app.rhythm.shareNotStartedGivesBack
import com.pocketstudio.app.rhythm.sharingNow
import com.pocketstudio.app.rhythm.stripSounds
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.LoudnessTarget
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.Remix
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.app.learn.spot
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.remixOverrunSeconds
import com.pocketstudio.model.withRemixCutAtSongEnd
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.launch
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.pocketstudio.model.LoudnessTargets
import com.pocketstudio.ui.MonoStyle
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.SCROLL_FADE
import com.pocketstudio.ui.fadingVerticalEdges
import com.pocketstudio.ui.pillColors
import kotlin.math.roundToInt

/**
 * The format « Prêt à partager ? » sends (SharedPreferences "share"): M4A (small, plays
 * everywhere) until the user picks WAV (studio quality); the last choice is kept for next time.
 */
class SharePrefs(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var format by mutableStateOf(parse(prefs.getString(KEY, null)))
        private set

    fun choose(format: ExportFormat) {
        val f = if (format == ExportFormat.Wav) ExportFormat.Wav else ExportFormat.M4a
        this.format = f
        prefs.edit().putString(KEY, f.name).apply()
    }

    companion object {
        const val PREFS = "share"
        private const val KEY = "format"

        /** Only M4A and WAV are offered here (FLAC stays in the Mixeur's « Autres exports »). */
        fun parse(saved: String?): ExportFormat = if (saved == ExportFormat.Wav.name) ExportFormat.Wav else ExportFormat.M4a
    }
}

/**
 * What the master's meters say, for « Prêt à partager ? ». [limiterHard]: the Mixeur's
 * « Le limiteur travaille fort » watch ([HardLimiting]) fired while the sheet was open and the
 * song played, with no loudness target (with one, the master chain works hard on purpose: see
 * [shareLevels]). [masterDb]: the master's gain, for the one-touch fix (6 dB lower), offered only
 * while [canLowerMaster] (a target would give the 6 dB straight back).
 *
 * [lufs] (integrated since ▶, in LUFS) and [truePeakDb] (since ▶, in dBTP) come from the master
 * section's loudness meter: the sheet shows the loudness under the duration, and a true peak
 * above [TRUE_PEAK_MAX_DB] counts as saturation too.
 */
data class ShareLevels(
    val limiterHard: Boolean = false,
    val masterDb: Float = 0f,
    val lufs: Double? = null,
    val truePeakDb: Double? = null,
    val canLowerMaster: Boolean = true,
    /** S5: what the master chain takes off for the loudness target (dB), as its estimate reads it; null without a target. */
    val lossDb: Double? = null,
) {
    val saturates: Boolean get() = limiterHard || (truePeakDb ?: Double.NEGATIVE_INFINITY) > TRUE_PEAK_MAX_DB

    /** The fix can still lower the master by [Mixer.HINT_STEP_DB]. */
    val canLower: Boolean get() = canLowerMaster && masterDb - Mixer.HINT_STEP_DB >= Mixer.MASTER_MIN_DB

    companion object {
        /** A streaming service's ceiling: above it, the M4A clips once decoded. */
        const val TRUE_PEAK_MAX_DB = -1.0
    }
}

/**
 * The levels of [p] as the sheet reads them: [loudness] is the master meter's reading
 * ([RhythmViewModel.loudness], laid out as [NativeEngine.LOUDNESS_INTEGRATED]…, [NativeEngine.LOUDNESS_NONE]
 * for none yet) and [limiterHard] the Mixeur's watch. With a target ([Mixer.target]), the master
 * chain pulls the limiter hard on purpose (up to 6 LU): the watch says nothing then, and lowering
 * the master is no fix (the target's drive would undo it); the true peak still tells the truth.
 */
fun shareLevels(p: Project, loudness: FloatArray, limiterHard: Boolean): ShareLevels {
    val noTarget = p.mixer.target == LoudnessTarget.OFF
    fun reading(i: Int) = loudness.getOrElse(i) { NativeEngine.LOUDNESS_NONE }.takeIf { it > NativeEngine.LOUDNESS_NONE + 1f }?.toDouble()
    return ShareLevels(
        limiterHard = limiterHard && noTarget, masterDb = p.mixer.masterDb,
        lufs = reading(NativeEngine.LOUDNESS_INTEGRATED), truePeakDb = reading(NativeEngine.LOUDNESS_TRUE_PEAK),
        canLowerMaster = noTarget,
        lossDb = if (noTarget) null else loudness.getOrNull(NativeEngine.LOUDNESS_LOSS)?.toDouble()?.takeIf { it.isFinite() && it >= 0.1 },
    )
}

/** One line of « Prêt à partager ? »: something that would make the shared song sound wrong, and its fix. */
sealed class ShareCheck {
    /** A warning (amber), or a hint (grey) the user may well want as it is. */
    open val warning: Boolean get() = false

    /** Tracks soloed ([names]; the remix's own stems soloed: [stems]): nothing else would be heard. Fix: « Tout réactiver ». */
    data class Solo(val names: List<String>, val stems: List<Int> = emptyList()) : ShareCheck() {
        override val warning get() = true
    }

    /**
     * Tracks muted in the mixer although they play in the song ([names], their strips [chs]): said,
     * not changed by itself (it may be wanted); « Tout réentendre » brings them back.
     */
    data class Muted(val names: List<String>, val chs: List<Int> = emptyList(), val stems: List<Int> = emptyList()) : ShareCheck()

    /** Nothing to hear at all. */
    data object Empty : ShareCheck() {
        override val warning get() = true
    }

    /** No song yet: the scene is shared looped, [bars] bars long. Fix: « Modifier le morceau ». */
    data class NoSong(val bars: Int) : ShareCheck()

    /** A song of a single short part ([seconds] long). Fix: « Modifier le morceau ». */
    data class Short(val seconds: Int) : ShareCheck()

    /**
     * Chantier 10 (G16, T5-Ec-28): the remix's song goes on [seconds] past the song's end, where the file stops:
     * its end will be cut. [canCut]: « Couper la chanson à la fin » would change something (not when the song comes in
     * after the end: nothing of it is before the cut).
     */
    data class RemixOverrun(val seconds: Int, val canCut: Boolean = true) : ShareCheck() {
        override val warning get() = true
    }

    /** The limiter works hard (or the true peak goes over −1 dBTP). Fix: the master 6 dB lower, or the Mixeur. */
    data object Saturation : ShareCheck() {
        override val warning get() = true
    }

    /** V1-143: « B · sans le master » still on in Mix: what is heard is not the file. Fix: the master heard again. */
    data object WithoutMaster : ShareCheck() {
        override val warning get() = true
    }
}

/** A song made of one part shorter than this (in seconds) is pointed out. */
const val SHORT_SONG_SECONDS = 30

/** How long the shared file lasts, in seconds: the whole song, or the scene looped [loopBars] bars. */
fun shareSeconds(p: Project, loopBars: Int): Int {
    val steps = if (p.song.isNotEmpty()) p.song.sumOf { p.partSteps(it).toLong() } else loopBars.toLong() * p.stepsPerBar
    // A sixteenth lasts 15/bpm seconds.
    return (steps * 15.0 / p.tempoBpm).roundToInt()
}

/**
 * Everything « Prêt à partager ? » points out before the song leaves the phone, in the order it
 * shows them: a solo left on, tracks muted although they play, nothing to hear, no song yet or a
 * single short part, the remix's song cut at the end, saturation. [strips]: the mixer's strips (their names); [loopBars]: the
 * length of the scene shared when there is no song.
 */
fun shareChecks(p: Project, strips: List<StripInfo>, levels: ShareLevels, loopBars: Int, listen: Int = com.pocketstudio.engine.NativeEngine.LISTEN_MASTER): List<ShareCheck> = buildList {
    val channels = p.mixer.channels
    fun name(s: StripInfo) = DefaultNames.shown(s.name)
    val soloed = strips.filter { channels.getOrNull(it.ch)?.solo == true }
    val sounding = stripSounds(p, song = p.song.isNotEmpty()).filter { it.second }.map { it.first.second }.toSet()
    // Audit ultra round 3 (n° 12, seat F b 58): the remix's song is four stems, each muted or soloed on its own
    // (a « MR » version without the voice): « aucune piste coupée » was said over a muted voice.
    val remixHeard = Remix.STRIP in sounding && channels.getOrNull(Remix.STRIP)?.mute != true
    val remixName = strips.firstOrNull { it.ch == Remix.STRIP }?.let(::name) ?: "Remix"
    fun stemName(stem: Int) = com.pocketstudio.app.remix.StemRouting.stemLabel(stem) + " (" + remixName + ")"
    val stems = if (remixHeard) Remix.SHOWN_ORDER.filter { it < p.remix.stems.size } else emptyList()
    val soloStems = stems.filter { p.remix.stems[it].solo }
    if (soloed.isNotEmpty() || soloStems.isNotEmpty()) add(ShareCheck.Solo(soloed.map(::name) + soloStems.map(::stemName), soloStems))
    // F09, CMA-91 (tour 3, seat E c #46): every track muted is said, one with nothing to play too (« Synth » was left out).
    val muted = strips.filter { channels.getOrNull(it.ch)?.mute == true }
    val mutedStems = stems.filter { p.remix.stems[it].mute }
    if (muted.isNotEmpty() || mutedStems.isNotEmpty()) add(ShareCheck.Muted(muted.map(::name) + mutedStems.map(::stemName), muted.map { it.ch }, mutedStems))
    when {
        sounding.isEmpty() -> add(ShareCheck.Empty)
        p.song.isEmpty() -> add(ShareCheck.NoSong(loopBars))
        p.song.size == 1 && shareSeconds(p, loopBars) < SHORT_SONG_SECONDS -> add(ShareCheck.Short(shareSeconds(p, loopBars)))
    }
    if (remixHeard) p.remixOverrunSeconds().takeIf { it > 0 }?.let { add(ShareCheck.RemixOverrun(it, canCut = p.withRemixCutAtSongEnd() != p)) }
    if (levels.saturates) add(ShareCheck.Saturation)
    if (listen == com.pocketstudio.engine.NativeEngine.LISTEN_WITHOUT) add(ShareCheck.WithoutMaster)
}

/**
 * What the name field starts with: the project's own name as the app shows it (audit ultra round 3, n° 13, seat
 * F d 71: « Beat for Tom (copie) » in the English app), or a suggestion when the app gave it one.
 */
fun initialShareName(name: String): String =
    if (ShareSong.isDefaultName(name)) ShareSong.suggestedName(DefaultNames.shown(name)) else DefaultNames.shown(name).trim()

/**
 * Audit ultra round 3 (n° 13, seat F b 41): the name typed for the shared song renames the project only while
 * the project still has a name the app gave it (« Mon projet 3 »): a version named « Spring night (MR) » leaves
 * the project « Spring night » as it is (it was renamed at each export).
 */
fun shareRenamesProject(projectName: String, typed: String): Boolean {
    val clean = typed.trim()
    return clean.isNotEmpty() && ShareSong.isDefaultName(projectName) && clean != DefaultNames.shown(projectName).trim() && clean != projectName.trim()
}

/**
 * F09, DIALOG-65 (seats t9-02, t9-26, t9-40): whether « Partager » renames the project. [choice]: the switch « Renommer
 * aussi le projet » once touched (null while untouched); [typed]: a name was typed in the field.
 */
fun shareRenameOn(choice: Boolean?, typed: Boolean): Boolean = choice ?: typed

/**
 * F09, SEA-61 (tour 4, seat E b): the format « Partager » (top bar) sends. [picked]: a chip touched in this sheet;
 * [mixChosen]/[mixFormat]: the format picked in Mix; [saved]: the sheet's own last choice (M4A or WAV).
 */
fun shareFormat(picked: ExportFormat?, mixChosen: Boolean, mixFormat: ExportFormat, saved: ExportFormat): ExportFormat =
    picked ?: if (mixChosen) mixFormat else saved

/** "2:38" from seconds. */
fun shareClock(seconds: Int): String = String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%d:%02d", seconds / 60, seconds % 60)

/**
 * Chantier 1 of the hands-on audit (G1, recette tel-06: « perdu pour régler la longueur »): the loop's length, shown and
 * set in « Prêt à partager ? » when the project has no song yet. [bars]: the length sent (the same setting as Mix's
 * « Longueur de la boucle »); [options]: the lengths offered.
 */
data class LoopPick(val bars: Int, val options: List<Int>) {
    companion object {
        /** The lengths a beginner is offered (Mix offers 1 and 2 bars too). */
        val BARS = listOf(4, 8, 16, 32)

        /** [bars] chosen among [BARS], the length in use and, when a voice or the remix's song ends later, that end ([audioBars]). */
        fun of(bars: Int, sceneBars: Int, audioBars: Int): LoopPick {
            val toTheEnd = audioBars.coerceAtMost(RhythmViewModel.MAX_LONG_EXPORT_BARS).takeIf { it > sceneBars }
            return LoopPick(bars, (BARS + bars + listOfNotNull(toTheEnd)).distinct().sorted())
        }
    }
}

/** What « Prêt à partager ? » shows. [running]: an export is already being made. */
data class ShareSheetUi(
    val name: String,
    val seconds: Int,
    val parts: Int,
    val checks: List<ShareCheck>,
    /** Tour 9, F125: the song's rows (a part played twice counts twice, as the home and Structure count them). */
    val rows: Int = parts,
    /** Tour 9, F122: « Partager » renames a default-named project too (off: it keeps its name). */
    val renameProject: Boolean = true,
    val format: ExportFormat = ExportFormat.M4a,
    val playing: Boolean = false,
    val running: Boolean = false,
    val canLower: Boolean = true,
    /** The song's loudness, once the master's meter gives it (see [ShareLevels.lufs]). */
    val lufs: Double? = null,
    /** Its true peak, in dBTP (under « détails »). */
    val truePeakDb: Double? = null,
    /** The project's own name now (« Mon projet 1 »): said when « Partager » will rename it ([name] differs). */
    val projectName: String? = null,
    /** The project, for the Remix rights reminder (lot C, [com.pocketstudio.app.remix.RightsLine]). */
    val rightsProject: com.pocketstudio.model.Project? = null,
    /** S5: how much the loudest moments are tassés for the volume ([ShareLevels.lossDb]). */
    val lossDb: Double? = null,
    /**
     * Audit ultra round 3 (n° 10): the loudness target the file will aim at, chosen here (the project's one target,
     * the same as in Mix); null: not offered (Mode simple: no jargon).
     */
    val target: com.pocketstudio.app.mixer.TargetPick? = null,
    /** The loop's length to pick (no song yet: a part goes out looped); null: the whole song goes out. */
    val loop: LoopPick? = null,
    /** Lot 6, U2: the loudness the file aims at (the project's target, LUFS); null: no target. */
    val exportLufs: Double? = null,
    /** C9: the last export's file and folder, said once it is made ([exportDoneText]); null: none yet. */
    val done: String? = null,
    /** Lot L19 (LOT-AIDE-1): the Mode simple's word when the volume aimed at is not reached ([shareShortLine]); null: reached. */
    val short: String? = null,
)

/**
 * Lot L19 (LOT-AIDE-1, REV-222): the Mode simple says it when the file will stay short of its volume target because the
 * master stops before crushing the hits (what it takes off is at its cap). [lufs]: the song's loudness heard; [targetLufs]:
 * the target the file aims at; [lossDb]: what the chain takes off; [wholeSong]: the target is the whole song's (else the
 * Drop's, whose own loudness the sheet does not read: the reason alone is said then). Null: reached, or nothing to say.
 */
internal fun shareShortLine(lufs: Double?, targetLufs: Double?, lossDb: Double?, wholeSong: Boolean): String? {
    if (targetLufs == null || lossDb == null) return null
    if (wholeSong) return TargetReach.short(targetLufs, lufs, null, lossDb)?.let { TargetReach.words(it, targetLufs) + " " + whyAndWhatToDo() }
    // The Drop's target: at the Drop's cap (as [TargetReach.short] reads it, 0.5 LU from it), the Drop stays under.
    return whyAndWhatToDo().takeIf { lossDb >= TargetReach.CAP_DROP - 0.5 }
}

/** Lot P-03, V2-198: under the target, the reason and what to do; no file made yet, none to make again. */
private fun whyAndWhatToDo(): String = TargetReach.why() + " " + tr("Pour t'en approcher : baisse un peu les graves.")

/**
 * Lot 6, U2: what the file of [p] aims at (its one loudness target), in LUFS; null without a target. Lot CAPTURES-SUITE,
 * R2: an unstyled project in a course of [courseStyle] aims at that style's target, as its export does.
 */
fun shareExportLufs(p: Project, courseStyle: String? = null): Double? = LoudnessTargets.of(p, courseStyle)?.toDouble()

class ShareSheetActions(
    val setName: (String) -> Unit = {},
    /** Tour 9, F122: « Renommer aussi le projet » turned on or off. */
    val renameProject: (Boolean) -> Unit = {},
    val setFormat: (ExportFormat) -> Unit = {},
    /** « Partager »: the name kept, the song exported in the format chosen, then Android's share sheet. */
    val share: () -> Unit = {},
    /** ▶ the whole song once more (or stop it). */
    val listen: () -> Unit = {},
    /** « Tout réactiver »: no solo left. */
    val unsolo: () -> Unit = {},
    /** « Baisser le volume général »: the master 6 dB lower. */
    val lowerMaster: () -> Unit = {},
    /** « Voir dans Mix » (null: not offered, the Mode simple has no Mix). */
    val toMixer: (() -> Unit)? = {},
    /** « Tout réentendre »: the muted strips given heard again. */
    val unmute: (List<Int>) -> Unit = {},
    /** Audit ultra round 3 (n° 12): the remix's stems muted ([com.pocketstudio.model.Remix.stems] indices) heard again. */
    val unmuteStems: (List<Int>) -> Unit = {},
    /** The remix's soloed stems back to normal. */
    val unsoloStems: (List<Int>) -> Unit = {},
    /** « Modifier le morceau »: the song's parts (the Morceau tab, which the button is named after). */
    val toStructure: () -> Unit = {},
    /** « Autres exports »: separate tracks, MIDI, FLAC… (Mixeur › Exporter). */
    val otherExports: () -> Unit = {},
    /** « Vidéo pour les réseaux »: 30 s of the song in 9:16 (phase 39). */
    val video: () -> Unit = {},
    val close: () -> Unit = {},
    /** Audit ultra round 3 (n° 10): « Volume visé » chosen here (the project's target, as in Mix). */
    val chooseTarget: (com.pocketstudio.model.TargetChoice) -> Unit = {},
    /** Audit ultra round 3 (n° 13, seat F d 22, 61): the project itself (.zip), to go on with it on another device; null: not offered. */
    val sendProject: (() -> Unit)? = null,
    /** « Longueur de la boucle » picked here ([LoopPick]): the same setting as Mix's. */
    val setLoopBars: (Int) -> Unit = {},
    /** Chantier 10: « Allonger le morceau »: parts added until the remix's song ends in the song. */
    val lengthenForRemix: () -> Unit = {},
    /** Chantier 10: « Couper la chanson à la fin »: the remix's song stops with the song, faded. */
    val cutRemix: () -> Unit = {},
    /** V1-143: « Réécouter avec le master »: the listening put back on the master. */
    val listenMaster: () -> Unit = {},
    /** V1-240: WAV without the limiter, which is Mix's own export: goes there with it chosen. */
    val noLimiter: () -> Unit = {},
)

/** « Prêt à partager ? » as a bottom sheet above the tab it was opened from. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareSheet(ui: ShareSheetUi, actions: ShareSheetActions, simple: Boolean = false) {
    // Opened whole: the « Partager » button is never below the fold.
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ScaledBottomSheet(onDismissRequest = actions.close, sheetState = state, containerColor = Neon.Surface) {
        ShareSheetContent(ui, actions, simple = simple)
    }
}

/**
 * The sheet's content: the name (already filled in), how long the song lasts, the checks with
 * their one-touch fixes, M4A or WAV, and one big « Partager ». The rarer exports are a link away.
 */
@Composable
fun ShareSheetContent(
    ui: ShareSheetUi, actions: ShareSheetActions, modifier: Modifier = Modifier, page: Boolean = false,
    /** The Mode simple's words (its tracks are in « Mes pistes », it has no Mix). */
    simple: Boolean = page,
) {
    // Audit final (09): « Partager » stays in a footer under what scrolls, never below the fold (the
    // A11 lying down at 130 % cut it in half at the screen's bottom).
    // Little room (a phone at 130 %: about 430 dp between the bars): « Mes fichiers » under « Partager » keeps its name
    // alone, so that what scrolls above (the name, the duration) keeps a line more.
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxWidth()) {
    val short = constraints.hasBoundedHeight && maxHeight < 500.dp
    // Tour 9, F123 (seat t9-74, en, 200 %): so narrow that M4A and WAV take a line each, the pinned chips left what
    // scrolls a band where the name field showed only its label. There, M4A / WAV scroll with the rest, under the name.
    val cramped = constraints.hasBoundedHeight && maxHeight < 380.dp && maxWidth < 300.dp
    val room = constraints
    // Lot F31-B, SEA-14: a plain state, not a saved one: the tab kept per screen (AppRoot) opened again where it was
    // left (scrolled to « Autres fichiers »), its title out of sight. Envoyer always opens at its top.
    val scroll = remember { androidx.compose.foundation.ScrollState(0) }
    // Tour 8, captures8: the sheet ends where « Mes fichiers » does (a 12 dp empty band lay under it, in both modes).
    Column(
        Modifier.fillMaxWidth().then(if (page) (if (room.hasBoundedHeight) Modifier.fillMaxHeight() else Modifier) else Modifier.navigationBarsPadding())
            .testTag("share_sheet")
            .then(if (page) Modifier else Modifier.staysWhileScrollingBack(scroll))
            // V1-065, V1-091: a slide on the footer, or on the empty room under it, scrolls the page too.
            .scrollable(scroll, androidx.compose.foundation.gestures.Orientation.Vertical, reverseDirection = true),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
    // Lot 6, U4 / U15 / N7 (seats A c, F a, H a, D a): the line cut by the bottom edge, right above the pinned M4A / WAV
    // row, looked covered by it. Rule 17 (« Tout défilement se voit »): the cut edge fades while more waits below (and
    // the top edge once scrolled), its band tagged for the screen scans (LayoutScan).
    // Tour 6, control seat Ac-2 (E3, screen 40): the sheet opened with « Autres fichiers » and its « ? » cut in half by
    // the bottom edge, right above the pinned M4A / WAV row. What scrolls now ends where a line ends: its height is cut
    // down to the top of the first line that does not fit whole ([snapHeight]), so every line shows whole or not at all.
    var stops by remember { mutableStateOf(SnapStops()) }
    val topPad = if (page) 12.dp else 0.dp
    // Lot F31-B, SEA-16 / SEA-70: little room (large text, a short phone, an export running) left what scrolls a band
    // smaller than the title and the name, or than a whole line (« Autres fichiers » never read whole), and squeezed
    // « Mes fichiers » to nothing. There, the footer scrolls with the rest instead of being pinned: everything reads
    // whole, in order, from the title down to « Mes fichiers ». Neither the footer nor the lines depend on the mode.
    var footerPx by remember { mutableStateOf(0) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    // V1-216 (lying down): a target chosen brings the volume line, taller than the rest: the footer was no longer pinned and
    // M4A / WAV and « Partager » left the screen at the touch. Pinned when the target is touched, it stays so.
    var held by remember(room, footerPx) { mutableStateOf(false) }
    val pinned = held || with(density) {
        val lines = stops.lines
        !room.hasBoundedHeight || lines.size < 2 || footerPx == 0 || run {
            val gap = 12.dp.roundToPx()
            val free = room.maxHeight - footerPx - gap
            val tallest = lines.filter { it.whole }.maxOfOrNull { it.bottom - it.top } ?: 0
            free >= maxOf(topPad.roundToPx() + lines[1].bottom, tallest + gap + SCROLL_FADE.roundToPx())
        }
    }
    val chooseTarget: (com.pocketstudio.model.TargetChoice) -> Unit = { held = pinned; actions.chooseTarget(it) }
    // V1-218: the end message comes under the title, out of sight for who scrolled down to share: the top comes back.
    LaunchedEffect(ui.done) { if (ui.done != null) scroll.animateScrollTo(0) }
    val body: @Composable () -> Unit = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Tour 7 lot 5 D3: one title in both modes (the page said other words than the sheet).
                // Tour 11, MISC-04: the fade alone did not say a button waited below: a hint in words, a touch on it brings
                // the rest up. Correctif RER: on the fade's band it lay over the last line in sight. Correctif RER-2: on a line
                // of its own under what scrolls, it took that line from it (« Rien à entendre » fell below the edge). It sits
                // on the title's line now: it costs no line and lies over nothing. When the title and the hint do not fit side
                // by side (large text, 200 %), the title keeps the width and the hint goes under it, instead of squeezing the
                // title to one letter per line.
                androidx.compose.ui.layout.Layout(content = {
                    Text(tr("Prêt à partager ?"), // Little room: the title on one line, so that the duration under the name stays in sight.
                        style = if (short) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    MoreBelowHint(scroll)
                }, modifier = Modifier.weight(1f)) { ms, c ->
                    val free = c.copy(minWidth = 0, minHeight = 0)
                    val hint = ms.getOrNull(1)?.measure(free)
                    if (hint == null) {
                        val t = ms[0].measure(free)
                        return@Layout layout(c.maxWidth, t.height) { t.placeRelative(0, 0) }
                    }
                    if (ms[0].maxIntrinsicWidth(c.maxHeight) + hint.width <= c.maxWidth) {
                        val t = ms[0].measure(free.copy(maxWidth = c.maxWidth - hint.width))
                        val h = maxOf(t.height, hint.height)
                        layout(c.maxWidth, h) {
                            t.placeRelative(0, (h - t.height) / 2)
                            hint.placeRelative(c.maxWidth - hint.width, (h - hint.height) / 2)
                        }
                    } else {
                        val t = ms[0].measure(free)
                        val gap = 4.dp.roundToPx()
                        layout(c.maxWidth, t.height + gap + hint.height) {
                            t.placeRelative(0, 0)
                            hint.placeRelative(-8.dp.roundToPx(), t.height + gap) // its own 8 dp start padding: aligned on the title
                        }
                    }
                }
                // Phase 36: the Mode simple's « Envoyer » tab is this page: nothing to close.
                if (!page) IconButton(onClick = actions.close, modifier = Modifier.testTag("share_close")) {
                    Icon(Icons.Filled.Close, contentDescription = tr("Fermer"), tint = Neon.TextSecondary)
                }
            }
            // C9: the file the last export made, and its folder, right under the title (no need to look for it).
            ui.done?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary, modifier = Modifier.testTag("share_done")) }
            // T12-04 (tri v25, seat Aa): a warning (a muted track, a solo, nothing to hear…) is read before « Partager »: right
            // under the title, whole in sight when the page opens, not behind « ↓ La suite » under the name, the loop and the target.
            // « Pas encore de morceau » alone is no warning: it says how the loop leaves, and stays by its length (SharePathTest).
            val warnings = ui.checks.filter { it !is ShareCheck.NoSong }
            if (warnings.isNotEmpty()) Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.testTag("share_checks")) {
                ui.checks.forEach { check -> CheckRow(check, ui, actions, simple) }
            }
            // « Partager » renames the project too (a default « Mon projet 3 » becomes the name typed): the label says so.
            // Lot 6, U16 (seat F a #66): otherwise the label is « Nom » alone (it read « Nom du morceau envoyé », « already
            // sent? », after a share closed without sending); the line under it says the project keeps its name.
            // Round 2, n° 26: the name selected at the touch, what is typed replaces it.
            // Tour 9, F122 (seats t9-02, t9-26): known before exporting, and avoidable: « Renommer aussi le projet » off,
            // the project keeps its default name.
            val canRename = ui.projectName?.let { ShareSong.isDefaultName(it) } == true
            val renames = ui.renameProject && (ui.projectName?.let { shareRenamesProject(it, ui.name) || ShareSong.isDefaultName(it) } ?: true)
            com.pocketstudio.app.ui.SelectAllTextField(
                value = ui.name, onValueChange = actions.setName, label = { Text(if (renames) tr("Nom du morceau") else tr("Nom")) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth().testTag("share_name"),
            )
            // Testers (lot « tuto 4 »): « Mon projet 1 » became « Mon morceau » without a word.
            // Tour 9, F122: the sentence is the switch's own label (one line, not two): the bars under it stay whole in sight.
            val old = ui.projectName?.let { DefaultNames.shown(it).trim() }?.takeIf { it.isNotEmpty() && it != ui.name.trim() && ui.name.isNotBlank() }
            val sentence: (@Composable (Modifier) -> Unit)? = old?.let {
                { m: Modifier ->
                    if (renames) Text(tr("« Partager » renomme « %s » en « %s ».", wholeName(it), wholeName(ui.name.trim())), style = MaterialTheme.typography.bodySmall,
                        color = Neon.TextSecondary, modifier = m.testTag("share_renames"))
                    else Text(tr("Le morceau garde son nom « %s ».", wholeName(it)), style = MaterialTheme.typography.bodySmall,
                        color = Neon.TextSecondary, modifier = m.testTag("share_keeps_name"))
                }
            }
            // Tour 9 (base-rouges2): the switch row is 48 dp tall; under the name it pushed « Longueur de la boucle » out of
            // a small phone's sight (« partager » took a scroll, budget 3 touches, G1). It sits under the loop's length now;
            // the label of the name field above still says whether the project is renamed.
            // V2-040: one line whole or not at all (the pinned formats cut it in two); once another name is typed, it comes
            // right under that name, before what is only read.
            val renameRow: @Composable () -> Unit = {
                Row(
                    Modifier.layoutId(WHOLE_LINE).fillMaxWidth().heightIn(min = 48.dp)
                        .toggleable(value = ui.renameProject, role = Role.Switch, onValueChange = actions.renameProject)
                        .testTag("share_rename_project"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // V1-177, V1-183: what the switch does is always written, and under it what comes of it, on as well as off.
                    Column(Modifier.weight(1f)) {
                        Text(tr("Renommer aussi le morceau"), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag("share_rename_label"))
                        if (renames || old == null) sentence?.invoke(Modifier)
                        else Text(tr("Seul le fichier s'appelle « %1\$s » : le morceau garde son nom « %2\$s ».", wholeName(ui.name.trim()), wholeName(old)),
                            style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.testTag("share_keeps_name"))
                    }
                    Switch(checked = ui.renameProject, onCheckedChange = null, modifier = Modifier.padding(start = 8.dp))
                }
            }
            val nameTyped = canRename && ui.name.trim() != initialShareName(ui.projectName.orEmpty())
            if (!canRename) sentence?.invoke(Modifier) else if (nameTyped) renameRow()
            if (cramped) FormatChips(ui, actions, simple)
            // How long it lasts, and one last listen (the saturation is checked while it plays).
            // Tour 8, R (seat 3a #64): one line whole or not at all; the edge cut it under the clock (hi, 130 %) and
            // « ▶ सुनो » showed as an empty outline.
            Column(Modifier.layoutId(WHOLE_LINE)) {
                // V1-223: where the words beside « Écouter » no longer have the room of their longest one (200 %), it goes under them.
                androidx.compose.ui.layout.Layout(measurePolicy = BesideOrUnder(8.dp, fill = true), content = {
                    // V1-201: the count beside the clock while its words are whole there, else under it, over the whole width.
                    androidx.compose.ui.layout.Layout(measurePolicy = BesideOrUnder(10.dp, fill = false), content = {
                        Text(shareClock(ui.seconds), style = MonoStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold), color = Neon.Cyan,
                            modifier = Modifier.testTag("share_duration"))
                        // Its own column beside the clock: wrapped (130 %), its second line no longer runs into the clock.
                        Text(
                            // Lot UI-RESTES, CS-8 (tour 13): one count of parts, the distinct ones, the same on every screen
                            // (the rows, « avec les reprises : 23 », read as a second number of parts).
                            // Trap N3, T14 N16: a song whose rows repeat parts says both counts (« 8 passages · 3 parties
                            // différentes »); the distinct count alone read as the song's length.
                            if (ui.parts == 0) tr("une partie en boucle")
                            else if (ui.rows > ui.parts) trCount(ui.rows, "1 passage", "%d passages") + " · " +
                                trCount(ui.parts, "1 partie différente", "%d parties différentes")
                            else trCount(ui.parts, "1 partie", "%d parties"),
                            style = MaterialTheme.typography.bodyMedium, color = Neon.TextSecondary,
                        )
                    })
                    // Lot F31, SEA-64: the pill's rounded ends are clipped out of its touch area; the box around it takes a touch
                    // there (the button, hit first, keeps its own), so anywhere on « Écouter » plays.
                    androidx.compose.foundation.layout.Box(
                        Modifier.pointerInput(actions.listen) { detectTapGestures(onTap = { actions.listen() }) },
                    ) {
                        OutlinedButton(onClick = actions.listen, modifier = Modifier.heightIn(min = 48.dp).testTag("share_listen")) {
                            Icon(if (ui.playing) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(" " + if (ui.playing) tr("Arrêter") else tr("Écouter"), maxLines = 1)
                        }
                    }
                })
                // Under both, over the whole width: beside « Écouter » in large text, a word a line, it was taller than the screen.
                // Lot 6, U2 (seat A c): the level said is the one the file will have (its target), not the one heard while
                // it played (« streaming (−14) » said of a file aiming at −8,5). Tour 6, control seat Ac-2 (new, screen 40):
                // Pro said what played too (« −13,0, comme la musique en streaming » under « Club »): both modes say the
                // file's level, with the same words and the same number (E1); the reading heard stays under « détails ».
                (ui.exportLufs ?: ui.lufs)?.let { lufs ->
                    // Plain words first; the units (LUFS, dBTP) under « détails », for whoever knows them.
                    var details by rememberSaveable { mutableStateOf(false) }
                    // Tour 6, control seat Ac-3 (screen 45): beside a sentence on two lines, « détails ? » read in its middle
                    // (« comme la musique de détails ? club »): the sentence whole, then « détails » and its « ? » under it.
                    // V2-199: a file not made yet has no volume of its own: the figure is the one aimed at, and says so.
                    val figure = String.format(com.pocketstudio.model.i18n.I18n.lang.locale, "%.1f", lufs).replace('-', '−')
                    val words = shareLevelWords(lufs, ui.exportLufs?.let { ui.target?.choice })
                    Text(
                        // R-56-lufs: a target met on the loudest passage leaves the whole file a little under it: said where it is measured.
                        shareSigned(if (ui.exportLufs != null && ui.parts > 0 && ui.target?.choice.let { it == com.pocketstudio.model.TargetChoice.CLUB || it == com.pocketstudio.model.TargetChoice.AUTO })
                            tr("Volume visé : %1\$s sur le passage le plus fort, %2\$s. Le fichier entier mesure un peu moins.", figure, words)
                        else if (ui.exportLufs != null) tr("Volume visé : %1\$s, %2\$s", figure, words) else tr("Volume : %s, %s", figure, words)),
                        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.fillMaxWidth().testTag("share_loudness"),
                    )
                    // T17-82: without a volume aimed at, the figure is what was heard since ▶, not the file's: it says so.
                    if (ui.exportLufs == null) Text(
                        tr("Entendu jusqu'ici : le fichier peut avoir un autre volume."),
                        style = MaterialTheme.typography.bodySmall, color = Neon.TextSecondary, modifier = Modifier.fillMaxWidth().testTag("share_loudness_heard"),
                    )
                    if (!simple) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (details) tr("masquer") else tr("détails"), style = MaterialTheme.typography.labelSmall, color = Neon.Cyan,
                            modifier = Modifier.clickable(role = Role.Button) { details = !details }.padding(6.dp).testTag("share_details"),
                        )
                        if (!simple) com.pocketstudio.ui.HelpDot(com.pocketstudio.app.help.Glossary.LUFS, about = listOf("share_details"))
                    }
                    if (details && !simple) {
                        Text(
                            // Tour 9, F121 (seat t9-22): the reading is the one heard while listening, not the file's.
                            shareSigned(shareLevelDetails(lufs, ui.lufs, ui.truePeakDb, ui.playing)),
                            style = MonoStyle.copy(fontSize = 12.sp), color = Neon.TextSecondary, modifier = Modifier.testTag("share_loudness_details"),
                        )
                    }
                    if (!simple) ui.lossDb?.let { com.pocketstudio.app.mixer.LossLine(it, Modifier.testTag("share_loss")) }
                    // Lot L19 (LOT-AIDE-1): the Mode simple has no LossLine; it is told when the volume aimed at is not reached.
                    if (simple) ui.short?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = Neon.Amber, modifier = Modifier.fillMaxWidth().testTag("share_short"))
                    }
                }
            }
            // G1: how long the loop sent lasts, set where the song leaves (it was five levels away, under Mix › « Avancé », and
            // out of reach in the Mode simple); the duration above follows at once.
            ui.loop?.let { loop ->
                Column(Modifier.testTag("share_loop")) {
                    Text(tr("Longueur de la boucle"), style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        loop.options.forEach { bars ->
                            val label = trCount(bars, "%d mesure", "%d mesures")
                            FilterChip(
                                selected = loop.bars == bars, onClick = { actions.setLoopBars(bars) }, enabled = !ui.running,
                                // The number alone on the chip (four fit a phone's line); TalkBack hears « 16 mesures ».
                                label = { Text("$bars", color = sharePillInk(loop.bars == bars), modifier = Modifier.semantics { contentDescription = label }) },
                                colors = sharePillColors(), modifier = Modifier.heightIn(min = 48.dp).testTag("share_bars_$bars"),
                            )
                        }
                    }
                }
            }
            if (canRename && !nameTyped) renameRow()
            // Audit ultra round 3 (n° 10, seats A d 3, F b 26): the target chosen here, where the song leaves (it was only
            // said, « se règle dans Mix », and only once set there). The same setting as Mix's. Pro keeps it above the checks.
            // Tour 7 lot 5 D3: the same plain target chips in both modes (Pro's LUFS stay in Mix and under « détails »).
            if (!simple || ui.checks.isEmpty()) ui.target?.let { SimpleTargetPicker(it, chooseTarget, enabled = !ui.running) }
            // No warning: « Tout est prêt » (or the loop's note) after the target (Tour6ExportsTargetInSightTest); warnings are up top (T12-04).
            if (warnings.isEmpty()) Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = (if (ui.checks.isEmpty()) Modifier.layoutId(WHOLE_LINE) else Modifier).testTag("share_checks")) {
                if (ui.checks.isEmpty()) {
                    CheckLine(Icons.Filled.CheckCircle, Neon.Acid, tr("Tout est prêt : aucun solo oublié, aucune piste coupée."), "share_check_ok", merged = true)
                }
                ui.checks.forEach { check -> CheckRow(check, ui, actions, simple) }
            }
            // Tour 6, seat A c (E1): in the Mode simple, a warning (« Rien à entendre »…) keeps its place at the top of what
            // scrolls and the target comes under it; with nothing to fix, the target comes first, in sight when the page
            // opens (control seat Ac-2: under « Tout est prêt » it fell below the edge on a phone): two touches, no scroll.
            if (simple && ui.checks.isNotEmpty()) ui.target?.let { SimpleTargetPicker(it, chooseTarget, enabled = !ui.running) }
            OutlinedButton(onClick = actions.video, enabled = !ui.running, modifier = Modifier.layoutId(WHOLE_LINE).fillMaxWidth().heightIn(min = 48.dp).testTag("share_video")) {
                Icon(Icons.Filled.Movie, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("  " + tr("Vidéo pour les réseaux · 30 s"), maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            // The formats' « ? » sits here, at the end of the line about the other formats: beside the M4A / WAV
            // chips it did not fit a 360 dp phone and fell alone on a line of its own.
            Row(Modifier.layoutId(WHOLE_LINE), verticalAlignment = Alignment.CenterVertically) {
            // Chantier 2 (G3): the shared link row. Lot 2: the Mode simple has no Mix (the line takes it to the full mode).
            com.pocketstudio.ui.LinkRow(
                tr("Autres fichiers"), onClick = actions.otherExports, modifier = Modifier.weight(1f).testTag("share_other"), icon = Icons.Filled.LibraryMusic,
                subtitle = if (simple) tr("Piste par piste, MIDI, FLAC… (passe en mode Pro)") else tr("Piste par piste, MIDI, FLAC… dans Mix"),
                subtitleModifier = Modifier.testTag("share_other_where"),
            )
                com.pocketstudio.ui.HelpDot(com.pocketstudio.app.help.Glossary.FORMATS, about = listOf("share_format_*"))
            }
            // Audit ultra round 3 (n° 13, seat F d 22, 61): the project itself, to go on with it elsewhere, where one sends
            // (it was only in Mes projets › ⋯).
            actions.sendProject?.let { send ->
                Row(Modifier.layoutId(WHOLE_LINE), verticalAlignment = Alignment.CenterVertically) {
                    // Tour 6, seat A c (E6): one touch here opens Android's share menu (it sends the .zip, it does not save it
                    // on its own): the line says « Partager » (the app's one verb, answer 1A), so the word matches what the touch does.
                    com.pocketstudio.ui.LinkRow(
                        tr("Partager le morceau (.zip)"), onClick = send, modifier = Modifier.weight(1f).testTag("share_project"), icon = Icons.Filled.Archive,
                        subtitle = tr("Pour un autre appareil ou une copie de sécurité"), enabled = !ui.running,
                    )
                    // Round 3 integration: its « ? », as the other exports' line has one (what a project file is, where it opens).
                    com.pocketstudio.ui.HelpDot(
                        com.pocketstudio.ui.Help(tr("Partager le morceau (.zip)"), tr("Pour le reprendre sur un autre appareil : un fichier .zip avec tous ses sons, à ouvrir là-bas dans Mes projets › Importer.")),
                        about = listOf("share_project"),
                    )
                }
            }
            // Tour 6, seat A c (E3): a scrollable tail the height of the fade band, so the last line (« Autres fichiers », the
            // « .zip » line) can scroll fully clear of the fade and never looks covered by the pinned M4A / WAV row.
            androidx.compose.foundation.layout.Spacer(Modifier.height(SCROLL_FADE))
    }
    val footer: @Composable () -> Unit = {
    Column(Modifier.fillMaxWidth().onSizeChanged { if (it.height != footerPx) footerPx = it.height }, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Testers (lot « tuto 4 »): M4A or WAV stays in sight with « Partager » (a short page, the tutorial's
        // panel under it, cut the chips in half at the scroll's edge).
        if (!cramped) FormatChips(ui, actions, simple, Modifier.padding(horizontal = 20.dp))
        ui.rightsProject?.let { com.pocketstudio.app.remix.RightsLine(it, Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) }
        // Lot F30, DIALOG-66: an export running (this sheet's, or a video's, a stems' made elsewhere) is said in words over
        // « Partager », its progress with it, and « Partager » waits for it: a greyed button alone said nothing.
        val elsewhere by ExportRun.state.collectAsStateWithLifecycle()
        val busy = ui.running || elsewhere != null
        if (busy) {
            val percent = elsewhere?.let { " · ${(it.fraction * 100).roundToInt()} %" }.orEmpty()
            Text(
                tr("Un partage est déjà en cours : attends qu'il finisse.") + percent,
                style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp).testTag("share_running"),
            )
        } else if (ui.name.isBlank()) {
            // T17-48: « Partager » greyed for want of a name says what it waits for.
            Text(
                tr("Donne un nom à ton morceau pour le partager."),
                style = MaterialTheme.typography.bodyMedium, color = Neon.TextPrimary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp).testTag("share_needs_name"),
            )
        }
        Button(
            onClick = actions.share, enabled = ui.name.isNotBlank() && !busy,
            // Tour 10 (N23): while it exports, « Partager » still reads (4.5:1), on a grey panel instead of the dimmed orange.
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                disabledContainerColor = Neon.SurfaceHigh, disabledContentColor = Neon.TextPrimary,
            ),
            modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth().heightIn(min = 56.dp).spot("share_go", tr("Partager")).testTag("share_go"),
        ) {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(20.dp))
            Text("  " + tr("Partager"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        // G2 (recette tel-03: « bloqué » once the file was sent): the files made, right under « Partager », in sight
        // without scrolling in both modes (it was the last line of what scrolls, drawn as a plain sentence).
        MyExportsButton("share_my_exports", Modifier.padding(horizontal = 20.dp), compact = short)
    }
    }
    if (pinned) {
    androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().weight(1f, fill = false).layout { measurable, c ->
        val h = if (c.hasBoundedHeight) snapHeight(stops, topPad.roundToPx(), c.maxHeight) else c.maxHeight
        val p = measurable.measure(c.copy(minHeight = minOf(c.minHeight, h), maxHeight = h))
        // Tour 8, captures8: the scrollable tail is there for a sheet that scrolls; when all of it fits (nothing to
        // scroll), the sheet ends at its last line and the tail no longer leaves an empty band above M4A / WAV.
        val lines = stops.lines
        val fits = lines.size >= 2 && topPad.roundToPx() + lines.last().bottom <= p.height
        val shown = if (fits) maxOf(c.minHeight, topPad.roundToPx() + lines[lines.size - 2].bottom) else p.height
        layout(p.width, shown) { p.place(0, 0) }
    }) {
    SnapColumn(
        Modifier.fillMaxWidth().fadingVerticalEdges(scroll, SCROLL_FADE).verticalScroll(scroll).padding(horizontal = 20.dp).padding(top = topPad),
        gap = 12.dp, onStops = { if (it != stops) stops = it }, content = body,
    )
        if (scroll.canScrollForward) {
            androidx.compose.foundation.layout.Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(SCROLL_FADE).testTag("scroll_hint_fade"),
            )
        }
    }
        footer()
    } else {
        // The same snap as when pinned: the bottom edge ends where a line ends, never across a whole line.
        Column(
            Modifier.fillMaxWidth().layout { measurable, c ->
                val h = if (c.hasBoundedHeight) snapHeight(stops, topPad.roundToPx(), c.maxHeight) else c.maxHeight
                val p = measurable.measure(c.copy(minHeight = minOf(c.minHeight, h), maxHeight = h))
                layout(p.width, p.height) { p.place(0, 0) }
            }.fadingVerticalEdges(scroll, SCROLL_FADE).verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SnapColumn(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = topPad),
                gap = 12.dp, onStops = { if (it != stops) stops = it }, content = body,
            )
            footer()
        }
    }
    }
    }
}

/**
 * Lot P-03, V1-170: a slide that began in a scrolled list only brings the list back to its top. What is left of it went to
 * the bottom sheet, which slid away and closed. From the top of the list, a slide down still closes the sheet.
 */
@Composable
private fun Modifier.staysWhileScrollingBack(scroll: androidx.compose.foundation.ScrollState): Modifier {
    val keep = remember(scroll) {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            var scrolledBack = false
            override fun onPostScroll(
                consumed: androidx.compose.ui.geometry.Offset, available: androidx.compose.ui.geometry.Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource,
            ) = if (scrolledBack && available.y > 0f) available.copy(x = 0f) else androidx.compose.ui.geometry.Offset.Zero
            override suspend fun onPostFling(
                consumed: androidx.compose.ui.unit.Velocity, available: androidx.compose.ui.unit.Velocity,
            ) = if (scrolledBack && available.y > 0f) available.copy(x = 0f) else androidx.compose.ui.unit.Velocity.Zero
        }
    }
    return pointerInput(keep) {
        awaitEachGesture {
            // Seen before the list and the sheet, and never consumed: each new finger down says where the list was.
            awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial)
            keep.scrolledBack = scroll.value > 0
        }
    }.nestedScroll(keep)
}

/**
 * Two things on a line, [gap] between them: beside one another while each has the room of its longest word, else the
 * second under the first, over the whole width. [fill]: a row of its own, the second at its end (centred on the first);
 * else words that follow one another, on the same bottom line.
 */
private class BesideOrUnder(private val gap: androidx.compose.ui.unit.Dp, private val fill: Boolean) : androidx.compose.ui.layout.MeasurePolicy {
    override fun androidx.compose.ui.layout.MeasureScope.measure(
        measurables: List<androidx.compose.ui.layout.Measurable>, constraints: androidx.compose.ui.unit.Constraints,
    ): androidx.compose.ui.layout.MeasureResult {
        val (first, second) = measurables
        val free = constraints.copy(minWidth = 0, minHeight = 0)
        // The one whose width is its own: « Écouter » at the end of the row, the clock at the start of the words.
        val fixed = (if (fill) second else first).measure(free)
        val other = if (fill) first else second
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth
        else fixed.width + gap.roundToPx() + other.maxIntrinsicWidth(androidx.compose.ui.unit.Constraints.Infinity)
        val rest = width - fixed.width - gap.roundToPx()
        val beside = rest >= other.minIntrinsicWidth(androidx.compose.ui.unit.Constraints.Infinity)
        val words = other.measure(
            if (!beside) free.copy(minWidth = if (fill) width else 0) else free.copy(minWidth = if (fill) rest else 0, maxWidth = rest),
        )
        val (a, b) = if (fill) words to fixed else fixed to words
        val w = if (fill) width else if (beside) a.width + gap.roundToPx() + b.width else maxOf(a.width, b.width)
        val h = if (beside) maxOf(a.height, b.height) else a.height + b.height
        // At least the width asked: a narrower one would be centred in it.
        return layout(maxOf(w, constraints.minWidth), h) {
            a.placeRelative(0, if (!beside) 0 else if (fill) (h - a.height) / 2 else h - a.height)
            b.placeRelative(if (fill) w - b.width else if (beside) a.width + gap.roundToPx() else 0, if (!beside) a.height else if (fill) (h - b.height) / 2 else h - b.height)
        }
    }

    /** The longest word of the two: the default asks the measuring above, which answers for the whole width. */
    override fun androidx.compose.ui.layout.IntrinsicMeasureScope.minIntrinsicWidth(
        measurables: List<androidx.compose.ui.layout.IntrinsicMeasurable>, height: Int,
    ): Int = measurables.maxOf { it.minIntrinsicWidth(height) }
}

/** « ↓ La suite », on the title's line: while more waits below, a touch brings the rest up. */
@Composable
private fun MoreBelowHint(scroll: androidx.compose.foundation.ScrollState) {
    if (!scroll.canScrollForward) return
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Text(
        "↓ " + tr("La suite"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = Neon.TextPrimary, maxLines = 2, // 2: at 200 % the words wrap rather than lose « suite »
        modifier = Modifier.padding(start = 8.dp).heightIn(min = 24.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(50)).background(Neon.SurfaceHigh)
            .clickable(role = androidx.compose.ui.semantics.Role.Button, onClickLabel = tr("Faire défiler")) {
                scope.launch { scroll.animateScrollTo(scroll.maxValue) }
            }
            .padding(horizontal = 12.dp, vertical = 2.dp).testTag("share_more_below")
            // Its own words (« La suite », « Faire défiler ») say what it does, as a notice's sentence explains its
            // button (HelpAbout): no « ? » to add (ScreenScanTest census, HELP).
            .semantics { contentDescription = tr("La suite"); set(com.pocketstudio.ui.HelpAbout, listOf("share_more_below")) },
    )
}

/** M4A or WAV: the chips say what they are (« M4A · pour partager »), on one line on a phone, no « Format » before them. */
@Composable
private fun FormatChips(ui: ShareSheetUi, actions: ShareSheetActions, simple: Boolean, modifier: Modifier = Modifier) {
    FlowRow(
        modifier, itemVerticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val chips = listOf(ExportFormat.M4a to tr("M4A · pour partager"), ExportFormat.Wav to tr("WAV · qualité max"))
        // F09, SEA-61: FLAC is shown only when Mix picked it (the file goes out as FLAC).
        (if (ui.format == ExportFormat.Flac) chips + (ExportFormat.Flac to tr("FLAC (sans perte, léger)")) else chips).forEach { (format, label) ->
            FilterChip(
                selected = ui.format == format, onClick = { actions.setFormat(format) }, label = { Text(label) },
                colors = pillColors(), modifier = Modifier.heightIn(min = 48.dp).testTag("share_format_${format.name}"),
            )
        }
        // V1-240: « Sans limiteur » was only found folded in Mix. Not a chip: it opens Mix's export with it chosen.
        if (ui.format == ExportFormat.Wav && !simple) {
            // Short, so that it stands on the WAV chip's own line, in big text too: a line more pushed « Volume visé » out of sight.
            val spoken = tr("Sans limiteur : dans Mix")
            OutlinedButton(
                onClick = actions.noLimiter, enabled = !ui.running, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = spoken }.testTag("share_no_limiter"),
            ) { Text(tr("Sans limiteur") + " ›", maxLines = 1) }
        }
    }
}

/**
 * The words of the share line's level: the target's own when the file aims at Club or Streaming (bench replay of Ac-2:
 * « Club · −8 LUFS » chosen, the line said « très fort (les plateformes le baisseront) »), else what [lufs] sounds like.
 */
internal fun shareLevelWords(lufs: Double, choice: com.pocketstudio.model.TargetChoice?): String = when (choice) {
    com.pocketstudio.model.TargetChoice.CLUB -> tr("fort, comme la musique de club")
    com.pocketstudio.model.TargetChoice.STREAMING -> shareStreamingWords()
    // Tour 9, F121 (seat t9-59): Auto aims at the style's level (−9 for a techno), not « club ».
    com.pocketstudio.model.TargetChoice.AUTO -> tr("le volume habituel de ton style")
    else -> Loudness.describe(lufs).let { if (it == tr("comme la musique en streaming (−14)")) shareStreamingWords() else it }
}

/** Tour 9, F121 (seats t9-14, t9-22): « (−14) » alone meant nothing: the unit and whose level it is. */
internal fun shareStreamingWords(): String = tr("comme la musique en streaming (−14 LUFS, le niveau de Spotify et YouTube)")

/**
 * Tour 9, F030: in a right-to-left interface each signed number of « Partager » (« −14 », « −14,4 ») keeps its minus
 * on its left, glued to its digits: the sign and the digits form one left-to-right isolate ([wholeFigures]). Arabic
 * read « 14− » (the bidi algorithm put a bare minus on the right). T17-144: its unit with it. Unchanged left to right.
 */
internal fun shareSigned(text: String): String = wholeFigures(text)

/**
 * One line of [SnapColumn]: where it starts and ends, in pixels; [whole]: never to be cut by the edge ([WHOLE_LINE]);
 * [rows]: for a whole line made of rows (« Volume visé » and its chips), where each row after the first starts, from the
 * line's top: the edge may fall between two of them ([SnapRows]).
 */
internal data class SnapLine(val top: Int, val bottom: Int, val whole: Boolean, val rows: List<Int> = emptyList())

/** The lines of [SnapColumn], top to bottom. */
internal data class SnapStops(val lines: List<SnapLine> = emptyList())

/** The layout id of a line that shows whole or not at all (a link row and its « ? »): [snapHeight]. */
internal const val WHOLE_LINE = "whole_line"

/**
 * The height of what scrolls, at most [max] px: [max] itself, unless the bottom edge would cut a [SnapLine.whole] line;
 * then down to that line's top (the gap above it at the bottom), so it shows whole once scrolled, never cut in half.
 * [pad]: the space above the lines.
 */
internal fun snapHeight(stops: SnapStops, pad: Int, max: Int): Int {
    val cut = stops.lines.firstOrNull { pad + it.bottom > max } ?: return max
    if (!cut.whole || pad + cut.top >= max || pad + cut.top <= 0) return max
    // Lot FIX-CV19, C1: a whole line of rows (« Volume visé », two rows of chips at 130 %) is cut between two of its rows,
    // not at its top: cut whole, it left a band of empty room above the pinned row and hid the target as the sheet opened.
    return pad + cut.top + (cut.rows.lastOrNull { pad + cut.top + it < max } ?: 0)
}

/**
 * The layout id of a [WHOLE_LINE] made of rows (a [FlowRow] of chips): [rows] is where each row after the first starts,
 * from the line's top, as its chips report it once placed ([SnapLine.rows]).
 */
internal class SnapRows {
    var rows by mutableStateOf(emptyList<Int>())
    private val tops = HashMap<Int, Int>()

    /** Chip [index] now starts [top] px below the line's top. */
    fun placed(index: Int, top: Int) {
        if (tops.put(index, top) == top) return
        val starts = tops.values.distinct().sorted().drop(1)
        if (starts != rows) rows = starts
    }
}

/** A column of lines [gap] apart that says where each line is ([onStops]), for [snapHeight]. */
@Composable
private fun SnapColumn(modifier: Modifier, gap: androidx.compose.ui.unit.Dp, onStops: (SnapStops) -> Unit, content: @Composable () -> Unit) {
    androidx.compose.ui.layout.Layout(content, modifier) { measurables, c ->
        val g = gap.roundToPx()
        val loose = c.copy(minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity)
        val placeables = measurables.map { it.measure(loose) }
        val lines = ArrayList<SnapLine>()
        var y = 0
        placeables.forEachIndexed { i, p ->
            if (i > 0) y += g
            val id = measurables[i].layoutId
            lines += SnapLine(y, y + p.height, id == WHOLE_LINE || id is SnapRows, (id as? SnapRows)?.rows.orEmpty())
            y += p.height
        }
        onStops(SnapStops(lines))
        layout(c.maxWidth.takeIf { c.hasBoundedWidth } ?: (placeables.maxOfOrNull { it.width } ?: 0), y) {
            var at = 0
            placeables.forEachIndexed { i, p ->
                if (i > 0) at += g
                p.place(0, at)
                at += p.height
            }
        }
    }
}

/**
 * Tour 6, seat A c (E1): « Volume visé » in the Mode simple. The same setting as Pro's « Volume visé » (it changes
 * the project's one target), in plain words and with no LUFS: a « streaming » or a « club » file is two touches away
 * without going Pro. [pick] is the project's target; [choose] sets it (as Pro's TargetPicker does).
 */
@Composable
private fun SimpleTargetPicker(pick: com.pocketstudio.app.mixer.TargetPick, choose: (com.pocketstudio.model.TargetChoice) -> Unit, enabled: Boolean) {
    // Bench replay after its « ? » came (screen 8): a row of its own for the words and the « ? » (48 dp), then the chips
    // on two rows, did not fit above the pinned row on a phone, and the page opened without « Streaming » and « Club ».
    // One flowing block instead: the words, the chips, the « ? ». Lot UI-RESTES, P-g15: « Désactivée » is always
    // offered, so the limiter is cut from any preset (Club included), not only when it already is the target.
    // Lot FIX-CV19, C1: a whole line, but the edge may fall between its rows of chips ([SnapRows]).
    val targets = com.pocketstudio.app.mixer.quickTargets(pick.choice)
    val snap = remember(targets.size) { SnapRows() }
    FlowRow(
        Modifier.layoutId(snap).testTag("share_target"), itemVerticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(tr("Volume visé"), style = MaterialTheme.typography.bodyMedium)
        // The common choices, in the same order as Pro, with plain names (« Club », « Streaming »), no LUFS.
        targets.forEachIndexed { i, c ->
            FilterChip(
                selected = pick.choice == c, onClick = { if (c != pick.choice) choose(c) }, enabled = enabled,
                label = { Text(com.pocketstudio.model.LoudnessTargets.label(c, null), color = sharePillInk(pick.choice == c)) },
                colors = sharePillColors(),
                modifier = Modifier.heightIn(min = 48.dp).testTag("share_target_${c.name}")
                    .onPlaced { snap.placed(i, it.positionInParent().y.toInt()) },
            )
        }
        // Its « ? », in plain words made of the level's own (translated) words: no LUFS in the Mode simple.
        com.pocketstudio.ui.HelpDot(
            com.pocketstudio.ui.Help(tr("Volume visé"), listOf(
                tr("Streaming") + " : " + shareStreamingWords(),
                tr("Club") + " : " + tr("fort, comme la musique de club"),
            ).joinToString("\n").let(::shareSigned)),
            about = listOf("share_target_*"),
        )
    }
}

/** One check: what is wrong in plain words, then its one-touch fix. */
@Composable
private fun CheckRow(check: ShareCheck, ui: ShareSheetUi, actions: ShareSheetActions, simple: Boolean) {
    val icon = if (check.warning) Icons.Filled.Warning else Icons.Filled.Info
    val color = if (check.warning) Neon.Amber else Neon.TextSecondary
    when (check) {
        is ShareCheck.Solo -> {
            CheckLine(icon, color, tr("Solo actif sur %s : les autres pistes ne s'entendront pas.", check.names.joinToString(", ")), "share_check_solo")
            Fixes { FixButton(tr("Tout réactiver"), "share_fix_solo", onClick = { actions.unsolo(); if (check.stems.isNotEmpty()) actions.unsoloStems(check.stems) }) }
        }
        is ShareCheck.Muted -> {
            val names = check.names.joinToString(", ")
            CheckLine(
                icon, color,
                if (simple) tr("Coupé dans Mes pistes, donc absent du fichier : %s.", names) else tr("Coupé (muet), donc absent du fichier : %s.", names),
                "share_check_muted",
            )
            if (check.chs.isNotEmpty() || check.stems.isNotEmpty()) Fixes {
                FixButton(tr("Tout réentendre"), "share_fix_muted", onClick = { actions.unmute(check.chs); if (check.stems.isNotEmpty()) actions.unmuteStems(check.stems) })
            }
        }
        ShareCheck.Empty ->
            CheckLine(icon, color, tr("Rien à entendre pour l'instant : pose un rythme ou quelques notes d'abord."), "share_check_empty")
        is ShareCheck.NoSong -> {
            CheckLine(icon, color, trCount(check.bars, "Pas encore de morceau : ta partie part en boucle (1 mesure).", "Pas encore de morceau : ta partie part en boucle (%d mesures)."), "share_check_no_song")
            Fixes { FixButton(tr("Modifier le morceau"), "share_fix_structure", actions.toStructure) }
        }
        is ShareCheck.Short -> {
            CheckLine(icon, color, tr("Une seule partie de %s : ajoute un couplet, un refrain, une fin…", shareClock(check.seconds)), "share_check_short")
            Fixes { FixButton(tr("Modifier le morceau"), "share_fix_structure", actions.toStructure) }
        }
        is ShareCheck.RemixOverrun -> {
            CheckLine(icon, color, tr("La chanson dépasse la fin du morceau de %s : sa fin sera coupée.", shareClock(check.seconds)), "share_check_remix_overrun")
            Fixes {
                FixButton(tr("Allonger le morceau"), "share_fix_remix_longer", actions.lengthenForRemix)
                if (check.canCut) FixButton(tr("Couper la chanson à la fin"), "share_fix_remix_cut", actions.cutRemix, outlined = true)
            }
        }
        ShareCheck.Saturation -> {
            CheckLine(icon, color, tr("Le son risque de saturer : il est trop fort pour le fichier."), "share_check_saturation")
            Fixes {
                if (ui.canLower) FixButton(tr("Baisser le volume général"), "share_fix_master", actions.lowerMaster)
                actions.toMixer?.let { FixButton(tr("Voir dans Mix"), "share_fix_mixer", it, outlined = true) }
            }
        }
        ShareCheck.WithoutMaster -> {
            CheckLine(icon, color, tr("Tu écoutes sans le master : le fichier, lui, passera par le master."), "share_check_without_master")
            Fixes { FixButton(tr("Réécouter avec le master"), "share_fix_without_master", actions.listenMaster) }
        }
    }
}

@Composable
private fun CheckLine(icon: ImageVector, color: Color, text: String, tag: String, merged: Boolean = false) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp),
        // Tour 9, F126: the green check and its sentence read as one line, never a lone picture without a meaning.
        // Warnings keep their ⚠ apart: the bench writes it before the sentence (BenchSelfTest).
        modifier = Modifier.fillMaxWidth().testTag(tag).then(if (merged) Modifier.semantics(mergeDescendants = true) {} else Modifier)) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.padding(top = 1.dp).size(20.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = if (color == Neon.TextSecondary) Neon.TextPrimary else color, modifier = Modifier.weight(1f))
    }
}

/** The fixes under a check, lined up with its text (past the icon). */
@Composable
private fun Fixes(content: @Composable () -> Unit) {
    FlowRow(Modifier.fillMaxWidth().padding(start = 30.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

/**
 * Tour 10 (N23): [pillColors] with switched-off chips that still read at 4.5:1 while the song exports
 * (Material's default dims the label to 38 %: « Streaming » read at 3.2:1, « Désactivée » at 2.7:1).
 */
@Composable
private fun sharePillColors() = androidx.compose.material3.FilterChipDefaults.filterChipColors(
    containerColor = Neon.SurfaceHigh.copy(alpha = 0.55f),
    labelColor = Neon.TextSecondary,
    iconColor = Neon.TextSecondary,
    selectedContainerColor = Neon.Cyan,
    selectedLabelColor = Neon.OnAccent,
    selectedLeadingIconColor = Neon.OnAccent,
    selectedTrailingIconColor = Neon.OnAccent,
    disabledContainerColor = Neon.SurfaceHigh.copy(alpha = 0.55f),
    disabledLabelColor = Neon.TextSecondary,
    disabledLeadingIconColor = Neon.TextSecondary,
    disabledTrailingIconColor = Neon.TextSecondary,
    disabledSelectedContainerColor = Neon.Cyan,
)

/** The chip's ink, set on its words: a switched-off chip keeps the ink it had on (dark on the accent when chosen). */
@Composable
private fun sharePillInk(selected: Boolean) = if (selected) Neon.OnAccent else Neon.TextSecondary

@Composable
private fun FixButton(text: String, tag: String, onClick: () -> Unit, outlined: Boolean = false) {
    if (outlined) {
        OutlinedButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp).testTag(tag)) { Text(text, maxLines = 1) }
    } else {
        // Audit stage 5 (one main action per screen): a fix is outlined in the accent, never filled
        // like « Partager » (the tonal button wore the same orange: three orange buttons, which first?).
        OutlinedButton(
            onClick = onClick, modifier = Modifier.heightIn(min = 48.dp).testTag(tag),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Neon.Cyan),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Neon.Cyan),
        ) { Text(text, maxLines = 1) }
    }
}

/**
 * « Prêt à partager ? » for the open project: the checks read from the project and, while the
 * sheet is open, from the master's meters (the Mixeur's « travaille fort » watch, the loudness
 * meter's LUFS and true peak: [shareLevels]); « Partager »
 * renames the project when the name changed, closes the sheet and exports in the format chosen
 * ([ShareSongProgress] shows the progress, then Android's share sheet). [toStructure],
 * [toMixer] and [otherExports] go where the fixes are made (the sheet closes first).
 */
@Composable
fun ShareSheetRoute(
    rhythmVm: RhythmViewModel,
    prefs: SharePrefs,
    close: () -> Unit,
    toStructure: () -> Unit,
    /** « Voir dans Mix » (null: not offered, the Mode simple has no Mix). */
    toMixer: (() -> Unit)?,
    otherExports: () -> Unit,
    video: () -> Unit = {},
    /** Phase 36: the Mode simple's « Envoyer » tab, a page rather than a sheet ([close] is not called). */
    page: Boolean = false,
    /** The Mode simple's words and fixes (the « Envoyer » page always is). */
    simple: Boolean = page,
    /** Audit ultra round 3 (n° 13): « Envoyer le projet » (.zip, to go on elsewhere); null: not offered. */
    sendProject: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val project by rhythmVm.project.collectAsStateWithLifecycle()
    val transport by rhythmVm.transport.collectAsStateWithLifecycle()
    val export by rhythmVm.export.collectAsStateWithLifecycle()
    val meters = rhythmVm.meters.collectAsStateWithLifecycle()
    val loudness by rhythmVm.loudness.collectAsStateWithLifecycle()
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    // Tour 11 (B a): a format picked in the Mix (M4A or WAV) is the one this sheet starts from, so the way back to
    // the Mix (« Autres fichiers », which carries this sheet's format) never swaps it for another; FLAC is left alone.
    LaunchedEffect(rhythmVm) {
        val e = rhythmVm.export.value
        if (e.formatChosen && e.format != ExportFormat.Flac && e.format != prefs.format) prefs.choose(e.format)
    }
    LaunchedEffect(rhythmVm) { lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) { rhythmVm.pollMeters() } }
    // The Mixeur's own watch on the limiter; once it fired, the line stays until fixed.
    val watch = remember { HardLimiting() }
    var hard by remember { mutableStateOf(false) }
    LaunchedEffect(watch) {
        var now = 0L
        while (true) {
            if (watch.update(meters.value.getOrElse(LIMITER_METER) { 1f }, now)) hard = true
            kotlinx.coroutines.delay(HardLimiting.READ_MS)
            now += HardLimiting.READ_MS
        }
    }
    // Audit final: only a name typed here is kept (per project); otherwise the field follows the
    // project's own name (another project opened, a rename elsewhere), never a stale one.
    var edited by rememberSaveable(rhythmVm.projectId) { mutableStateOf<String?>(null) }
    // Tour 9, F122: « Renommer aussi le projet », per project. F09, DIALOG-65: untouched, it follows the field: on
    // once a name is typed, off while the field shows the suggestion (the project keeps « Mon projet 1 »).
    var renameChoice by rememberSaveable(rhythmVm.projectId) { mutableStateOf<Boolean?>(null) }
    // V2-129: a share cancelled, or a trip to the video, gives back the name typed for it, on the page as in the sheet opened again.
    val back by rhythmVm.shareKept.back.collectAsStateWithLifecycle()
    LaunchedEffect(back, rhythmVm.projectId) {
        val kept = back ?: return@LaunchedEffect
        if (kept.projectId == rhythmVm.projectId) {
            edited = kept.name
            renameChoice = kept.renameChoice
        }
        rhythmVm.shareKept.back.value = null
    }
    val typed = edited?.let { SharedName(rhythmVm.projectId, it, renameChoice) }
    val renameOn = shareRenameOn(renameChoice, typed = edited != null)
    val name = edited ?: initialShareName(project.name)
    // T5-8MES: the length Mix shows and sends (the default loop until one is picked), not a second count of its own.
    val loopBars = export.bars
    // F09, SEA-61: a FLAC picked in Mix is sent as is (M4A and WAV already reach [prefs] above), until a chip is touched.
    var picked by rememberSaveable(rhythmVm.projectId) { mutableStateOf<ExportFormat?>(null) }
    val format = shareFormat(picked, export.formatChosen, export.format, prefs.format)
    // Lot F31, SEA-66: the format shown here is the Mix's too, so going from Simple to Pro keeps it (FLAC stays a Mix pick).
    LaunchedEffect(format) { if (format != ExportFormat.Flac && rhythmVm.export.value.format != format) rhythmVm.setExportFormat(format) }
    val levels = shareLevels(project, loudness, hard)
    // Lot CAPTURES-SUITE, R2: in a course (the tuto drill), the target said is the course style's, the one exported.
    val courseStyle = rhythmVm.courseStyleForTest
    val listening by rhythmVm.masterPro.live.collectAsStateWithLifecycle()
    val checks = remember(project, levels, loopBars, listening.listen) { shareChecks(project, com.pocketstudio.app.ui.mixerStrips(project), levels, loopBars, listening.listen) }
    val ui = (
        ShareSheetUi(
            name = name, seconds = shareSeconds(project, loopBars), parts = project.song.map { it.scene }.distinct().size, rows = project.song.size,
            renameProject = renameOn, checks = checks, projectName = project.name, rightsProject = project,
            format = format, playing = transport.playing, running = export.running, canLower = levels.canLower, lufs = levels.lufs,
            truePeakDb = levels.truePeakDb, lossDb = levels.lossDb, exportLufs = shareExportLufs(project, courseStyle),
            short = shareShortLine(levels.lufs, shareExportLufs(project, courseStyle), levels.lossDb, LoudnessTargets.wholeSong(project.mixer)),
            // Tour 6, seat A c (E1): the target is offered in the Mode simple too (plain words, SimpleTargetPicker), so
            // a « streaming » or a « club » file is two touches away without slipping into Pro.
            target = com.pocketstudio.app.mixer.TargetPick.of(project, courseStyle),
            loop = if (project.song.isEmpty()) LoopPick.of(export.bars, export.sceneBars, export.audioBars) else null,
            done = remember(export, project) { shareDoneLine(export, project) },
        )
    )
    val actions = (
        ShareSheetActions(
            setName = { edited = it.take(ProjectCatalog.MAX_NAME) },
            renameProject = { renameChoice = it },
            setFormat = { picked = it; prefs.choose(it) },
            share = {
                if (rhythmVm.sharingNow() || ExportRun.state.value != null) {
                    Toast.makeText(context, tr("Un partage est déjà en cours : attends qu'il finisse."), Toast.LENGTH_SHORT).show()
                } else {
                    val clean = name.trim()
                    if (renameOn && shareRenamesProject(project.name, clean)) rhythmVm.renameForSharing(clean)
                    rhythmVm.shareKept.typed = typed
                    edited = null
                    if (!page) close()
                    rhythmVm.shareSong(format, title = clean)
                    rhythmVm.shareNotStartedGivesBack()
                }
            },
            listen = { if (project.song.isNotEmpty()) rhythmVm.toggleSong() else rhythmVm.togglePlay() },
            unsolo = rhythmVm::clearSolos,
            lowerMaster = {
                rhythmVm.setMasterDb(project.mixer.masterDb - Mixer.HINT_STEP_DB)
                watch.reset()
                hard = false
            },
            toMixer = toMixer?.let { go -> { if (!page) close(); go() } },
            unmute = rhythmVm::unmuteChannels,
            unmuteStems = { stems -> stems.forEach { if (project.remix.stems.getOrNull(it)?.mute == true) rhythmVm.toggleStemMute(it) } },
            unsoloStems = { stems -> stems.forEach { if (project.remix.stems.getOrNull(it)?.solo == true) rhythmVm.toggleStemSolo(it) } },
            toStructure = { if (!page) close(); toStructure() },
            otherExports = { if (!page) close(); otherExports() },
            listenMaster = { rhythmVm.masterPro.setListen(com.pocketstudio.engine.NativeEngine.LISTEN_MASTER) },
            // V1-240: the song shared from here always has its limiter; Mix's export is the one that can do without it.
            noLimiter = {
                picked = ExportFormat.Wav
                prefs.choose(ExportFormat.Wav)
                rhythmVm.setExportFormat(ExportFormat.Wav)
                if (export.what == com.pocketstudio.app.rhythm.ExportWhat.Stems) {
                    rhythmVm.setExportWhat(if (project.song.isEmpty()) com.pocketstudio.app.rhythm.ExportWhat.Loop else com.pocketstudio.app.rhythm.ExportWhat.Song)
                }
                rhythmVm.setExportNoLimiter(true)
                if (!page) close()
                otherExports()
            },
            video = {
                val clean = name.trim()
                // T12-81: this rename is part of the sharing too, no undo step of its own.
                if (renameOn && shareRenamesProject(project.name, clean)) {
                    rhythmVm.shareKept.typedForVideo = typed
                    rhythmVm.renameForShare(clean)
                }
                // The project's own name shows by itself; one it did not take waits for the way back.
                rhythmVm.shareKept.back.value = typed?.takeIf { rhythmVm.project.value.name != clean }
                edited = null
                if (!page) close()
                video()
            },
            close = close,
            chooseTarget = { rhythmVm.chooseLoudnessTarget(it) },
            sendProject = sendProject,
            setLoopBars = rhythmVm::setExportBars,
            lengthenForRemix = rhythmVm::lengthenSongForRemix,
            cutRemix = rhythmVm::cutRemixAtSongEnd,
        )
    )
    if (page) ShareSheetContent(ui, actions, page = true, simple = simple) else ShareSheet(ui, actions, simple)
}

/**
 * The sheet's end line: what the last export made and where it is (null while none is done). Lot L19
 * (LOT-COMPO-SORTIE-3): the sound only, never the .txt report beside it, and nothing once the song changed since
 * ([ExportUi.staleFor]: those files are not what is heard any more). REV-232: the song's hash is only worked out
 * when there are files, and the caller keeps the line per (export, project).
 */
internal fun shareDoneLine(export: com.pocketstudio.app.rhythm.ExportUi, project: Project): String? {
    if (export.running || export.error != null || export.files.isEmpty()) return null
    val sounds = export.files.filterNot { it.name.endsWith(".txt", ignoreCase = true) }
    if (sounds.isEmpty() || export.staleFor(project)) return null
    return exportDoneText(sounds.map { it.name }, export.savedInMusic)
}

/**
 * The figures under « détails »: [heard] while listening with its [peak], else the volume aimed at ([lufs]).
 * T12-79: a peak not measured yet is said in words, with the button that measures it, never by a bare « — ».
 * AIDE-MESURE: [playing] already, its button reads « Arrêter »: the words say to wait instead.
 */
private fun shareLevelDetails(lufs: Double, heard: Double?, peak: Double?, playing: Boolean): String {
    val level = LoudnessTargets.format(heard ?: lufs)
    val top = peak?.let { LoudnessTargets.format(it) }
    return when {
        heard != null && top != null -> tr("Mesuré pendant l'écoute : %s LUFS · crête %s dBTP", level, top)
        heard != null -> tr("Mesuré pendant l'écoute : %s LUFS · crête pas encore mesurée", level)
        top != null -> tr("%s LUFS · crête %s dBTP", level, top)
        playing -> tr("%s LUFS · crête en cours de mesure : attends un instant", level)
        else -> tr("%s LUFS · crête : touche « Écouter » pour la mesurer", level)
    }
}
