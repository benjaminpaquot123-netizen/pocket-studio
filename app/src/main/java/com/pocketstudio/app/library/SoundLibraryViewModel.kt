package com.pocketstudio.app.library

import com.pocketstudio.app.audio.finishOrRelease
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount
import com.pocketstudio.app.report.forUser
import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.audio.PcmPlayer
import com.pocketstudio.app.download.VerifiedDownload
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.rhythm.DrumKitInfo
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.routesPad
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.WizardAcid
import com.pocketstudio.model.automatedAcidKnobs
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.KickChoices
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundPacks
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.StarterWizard.Role
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.takeWhole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

/** A sound of the library: a voice of the built-in kit, or a file of a downloaded pack. */
sealed interface SoundRef {
    data class Kit(val voice: Int) : SoundRef
    data class Pack(val packId: String, val sound: PackSound) : SoundRef
    /** A melodic part of the assistant played with [sound], over the beat and the parts before it. */
    data class Melodic(val part: StarterWizard.Part, val sound: StarterWizard.PartSound) : SoundRef
    /** A mood of the assistant: its four chords (bass and pad) over the style's beat. */
    data class MoodDemo(val mood: StarterWizard.Mood) : SoundRef
    /** The beat chosen so far, up to [role] played with [sound]: the line heard in its groove. */
    data class LineDemo(val role: Role, val sound: SoundOption) : SoundRef
    /**
     * Line [role]'s [sound] alone, one hit through the style's effects of that line (its pad's, the
     * drums', the master's), as the song plays it (Benjamin's list n° 7: the Acidcore kick saturated).
     */
    data class LineSound(val role: Role, val sound: SoundOption) : SoundRef
    /** A style with its advised sounds (drums, its parts, its 303), a few bars at its tempo: heard before choosing it. */
    data class StyleDemo(val styleId: String) : SoundRef
    /** The style's 303 line over the beat chosen so far, in the chosen mood. */
    data object AcidDemo : SoundRef
    /** One of the demos of « Nouveau projet » ([com.pocketstudio.model.Demos.ALL] index): its first scene, heard without opening a project. */
    data class Demo(val index: Int) : SoundRef
    /** A multizone instrument's preview (phase 38): from its pack when downloaded, else fetched from the catalogue. */
    data class Instrument(val packId: String) : SoundRef
    /** A sound of « Ma bibliothèque » ([MySoundLibrary]), by its id. */
    data class Mine(val id: String) : SoundRef
    /** A party sound shipped in the app ([com.pocketstudio.model.PartySounds]), by its id. */
    data class Party(val id: String) : SoundRef
    /** A ready-made synth sound (a set of settings, not a file): its index in the chooser's list, or in its kept ones when [saved]. */
    data class Preset(val index: Int, val saved: Boolean = false) : SoundRef
}

data class SoundOption(
    val ref: SoundRef, val name: String,
    /** A synth's or the 303's wave, drawn beside the sound (decision of 2026-11-04); null: not a wave sound. */
    val wave: com.pocketstudio.ui.WaveShape? = null,
)

/** "Kicks · House" (a pack's sounds of one kind), or the built-in kit's voices for that line. */
data class SoundCategory(val id: String, val title: String, val options: List<SoundOption>)

sealed interface IndexState {
    data object Loading : IndexState
    data object Unavailable : IndexState
    /** [offline]: the list kept on the phone, the network not having answered: it still serves, only a connection is missing. */
    data class Ready(val index: PackIndex, val offline: Boolean = false) : IndexState
    data class Failed(val message: String) : IndexState
}

data class PacksUi(
    val index: IndexState = IndexState.Loading,
    val installed: List<PackManifest> = emptyList(),
    /** Pack id → download progress 0..1. */
    val downloading: Map<String, Float> = emptyMap(),
    val message: String? = null,
    /** Remix testers: « C'est prêt » once a pack asked for is on the phone (a download used to end in silence). */
    val readyNote: String? = null,
    /** Ids of the index the user has already been offered (« Tout compléter » brings the others). */
    val seen: Set<String> = emptySet(),
    /** « Tout télécharger » / « Tout compléter » running, if any. */
    val queue: QueueUi? = null,
) {
    private val ready get() = (index as? IndexState.Ready)?.index
    /** Every pack not on the phone or older there. */
    val toDownload: List<com.pocketstudio.model.PackEntry> get() = ready?.let { com.pocketstudio.model.PackCatalog.downloadAll(it, installed) }.orEmpty()
    /** Updates and new packs: the badge's count. */
    val toComplete: List<com.pocketstudio.model.PackEntry> get() = ready?.let { com.pocketstudio.model.PackCatalog.complete(it, installed, seen) }.orEmpty()
    /** Packs whose newer version is published. */
    val outdated: Set<String> get() = ready?.let { com.pocketstudio.model.PackCatalog.outdated(it, installed) }.orEmpty().map { it.id }.toSet()
}

/** The download-all queue: [done] of [count] packs, [fraction] of all the bytes, the pack [current]ly coming. */
data class QueueUi(val done: Int, val count: Int, val current: String?, val fraction: Float, /** The packs it brings. */ val ids: Set<String> = emptySet())

/** One line of the beat in the assistant: used or not, the category shown, the chosen sound ([chosen]: by the user). */
data class WizardRow(val enabled: Boolean, val category: String, val sound: SoundOption?, val chosen: Boolean = false)

/** One melodic part in the assistant: used or not, and its sound ([chosen]: by the user). */
data class PartRow(val enabled: Boolean, val sound: StarterWizard.PartSound, val chosen: Boolean = false)

data class WizardUi(
    val open: Boolean = false,
    /** Index in [steps]. */
    val step: Int = 0,
    val styleId: String? = null,
    val rows: Map<Role, WizardRow> = emptyMap(),
    /** null: no melody, the beat only (the key stays free). */
    val mood: StarterWizard.Mood? = null,
    val parts: Map<StarterWizard.Part, PartRow> = emptyMap(),
    /** The style's 303 line is kept (acid styles; its own step). */
    val acid: Boolean = true,
    val creating: Boolean = false,
    val error: String? = null,
    /** The 303 line as written on its step (null: the style's, in the chosen mood). */
    val acidNotes: AcidPattern? = null,
    /** The 303's sound as set on its step (null: the style's). */
    val acidSound: AcidSound? = null,
    /** The quick sound picked for the 303 ([WizardAcid.SOUNDS] label), if any. */
    val acidSoundName: String? = null,
    /** The 303 knobs ([AcidSound.values] index) turned by hand on its step: the style's curves leave them to the finger. */
    val acidTurned: Set<Int> = emptySet(),
    /** How busy a generated 303 line is (0..1), as on the Acide tab. */
    val acidDensity: Float = AcidPattern().density,
    /** « Motifs de basse »: the grid the bass plays ([com.pocketstudio.model.BassPatterns] id; null: the style's own line). */
    val bassGrid: String? = null,
    /** Audit ultra round 1, n° 33: the short version (under a minute) chosen at the start instead of the whole song. */
    val short: Boolean = false,
    /** Lot UI-RESTES, CS-G1: the middle length (about 3 minutes) of a techno or bass music song. */
    val medium: Boolean = false,
) {
    /** The chosen style, its bass on the chosen grid (the previews and the song hear it), short if chosen. */
    val style: StarterWizard.Style? get() = styleId?.let(StarterWizard::style)?.let {
        com.pocketstudio.model.BassPatterns.styled(it, com.pocketstudio.model.BassPatterns.byId(bassGrid))
    }?.let { if (short) it.copy(short = true) else it }?.let { if (medium && !short) it.copy(medium = true) else it }
    /** Without a melody ([mood] null) the melodic parts' steps are left out; the mood is chosen before them, so [step] stays put. */
    val steps: List<StarterWizard.Step> get() = StarterWizard.steps(style, melody = mood != null)
    val lastStep: Int get() = steps.size - 1
    val current: StarterWizard.Step get() = steps[step.coerceIn(0, lastStep)]

    /**
     * The 303 line the song gets with [mood] (null: the style has none): the one written on its
     * step, or the style's in that mood, with the sound set there.
     */
    fun acidIn(mood: StarterWizard.Mood): AcidPattern? {
        val recipe = style?.let { WizardAcid.recipe(it, mood) } ?: return null
        return (acidNotes ?: recipe).copy(sound = acidSound ?: recipe.sound, density = acidDensity)
    }

    /** The 303 line as it is now (in the chosen mood, else the style's own). */
    val acidPattern: AcidPattern? get() = style?.let { acidIn(mood ?: it.melody.mood) }

    /** The 303 really plays in the song: a mood, the line kept, and at least one note in it. */
    val acidPlays: Boolean get() = mood != null && acid && acidPattern?.let(WizardAcid::plays) == true

    /** The song's key for the 303's notes. */
    val acidHarmony: com.pocketstudio.model.Harmony? get() = style?.let { StarterWizard.harmonyOf(it, mood ?: it.melody.mood) }

    /**
     * Which sections (Intro, Couplet, Refrain…) each chosen line and part will play in (what
     * "Créer le morceau" builds): only what really plays, a line with its sound, a part with a
     * mood, the 303 with a note.
     */
    val plan: StarterWizard.ScenePlan get() {
        val lines = style?.lines.orEmpty().map { it.role }.filter { r -> rows[r]?.let { it.enabled && it.sound != null } == true }.toSet()
        val used = if (mood == null) emptySet() else parts.filterValues { it.enabled }.keys
        return style?.let { StarterWizard.planFor(it, lines, used, acidPlays) } ?: StarterWizard.scenePlan(lines, used, acidPlays)
    }
}

/**
 * The assistant as the phone keeps it when it closes the app in the background (C18-parcours-11): [ui] without its
 * lines and parts, whose sounds are kept by name and found again among those of the phone.
 */
internal class WizardMemory(val ui: WizardUi, val rows: Map<Role, Row>, val parts: Map<StarterWizard.Part, Row>) {
    /** A line or a part: its sound by [name], at [index] of its list (two sounds may share a name). */
    class Row(val enabled: Boolean, val chosen: Boolean, val category: String, val name: String?, val index: Int) {
        fun <T> find(options: List<T>, nameOf: (T) -> String): T? =
            options.getOrNull(index)?.takeIf { nameOf(it) == name } ?: options.firstOrNull { nameOf(it) == name }
    }

    fun toBundle() = Bundle().apply {
        putInt("step", ui.step)
        putString("style", ui.styleId)
        putString("mood", ui.mood?.name)
        putBoolean("short", ui.short)
        putBoolean("medium", ui.medium)
        putBoolean("acid", ui.acid)
        putString("acidNotes", ui.acidNotes?.let { JSON.encodeToString(AcidPattern.serializer(), it) })
        putString("acidSound", ui.acidSound?.let { JSON.encodeToString(AcidSound.serializer(), it) })
        putString("acidSoundName", ui.acidSoundName)
        putIntArray("acidTurned", ui.acidTurned.toIntArray())
        putFloat("acidDensity", ui.acidDensity)
        putString("bassGrid", ui.bassGrid)
        rows.forEach { (role, row) -> putBundle("row_${role.name}", row.toBundle()) }
        parts.forEach { (part, row) -> putBundle("part_${part.name}", row.toBundle()) }
    }

    companion object {
        private val JSON = kotlinx.serialization.json.Json { ignoreUnknownKeys = true; encodeDefaults = true }

        private fun Row.toBundle() = Bundle().also {
            it.putBoolean("enabled", enabled)
            it.putBoolean("chosen", chosen)
            it.putString("category", category)
            it.putString("name", name)
            it.putInt("index", index)
        }

        private fun row(b: Bundle) = Row(b.getBoolean("enabled"), b.getBoolean("chosen"), b.getString("category").orEmpty(), b.getString("name"), b.getInt("index", -1))

        /** null: the assistant was closed. */
        fun from(b: Bundle): WizardMemory? {
            if (!b.containsKey("step")) return null
            val style = b.getString("style")?.takeIf { StarterWizard.style(it) != null }
            val ui = WizardUi(
                open = true, step = if (style == null) 0 else b.getInt("step"), styleId = style,
                mood = StarterWizard.Mood.entries.firstOrNull { it.name == b.getString("mood") },
                short = b.getBoolean("short"), medium = b.getBoolean("medium"), acid = b.getBoolean("acid", true),
                acidNotes = b.getString("acidNotes")?.let { runCatching { JSON.decodeFromString(AcidPattern.serializer(), it) }.getOrNull() },
                acidSound = b.getString("acidSound")?.let { runCatching { JSON.decodeFromString(AcidSound.serializer(), it) }.getOrNull() },
                acidSoundName = b.getString("acidSoundName"), acidTurned = b.getIntArray("acidTurned")?.toSet().orEmpty(),
                acidDensity = b.getFloat("acidDensity", AcidPattern().density), bassGrid = b.getString("bassGrid"),
            )
            return WizardMemory(
                ui,
                Role.entries.mapNotNull { r -> b.getBundle("row_${r.name}")?.let { r to row(it) } }.toMap(),
                StarterWizard.Part.entries.mapNotNull { p -> b.getBundle("part_${p.name}")?.let { p to row(it) } }.toMap(),
            )
        }
    }
}

/**
 * « Nouveau projet › Partir d'un style »: the whole song made in one touch with the assistant's
 * advised choices. [creating]: the style whose song is being prepared; [error]: what went wrong.
 */
data class QuickUi(
    val creating: String? = null, val error: String? = null,
    /** The demo (index in [com.pocketstudio.model.Demos.ALL]) playing, and the one being rendered before it plays. */
    val demoPlaying: Int? = null, val demoPreparing: Int? = null,
)

/** Fader of the sound being tried in an assistant excerpt (+3 dB) and of the song around it (−9 dB). */
private const val FOCUS_VOLUME = 0.95f
private const val BACKGROUND_VOLUME = 0.48f

const val KIT_CATEGORY = "kit"

/** The built-in kit's clap (voice 4), the starter set's clap. */
private const val STARTER_CLAP = 4
private const val PACK_PREFIX = "pack:"

/**
 * The line's sound categories: the pack the style takes this line from (a machine such as the
 * TR-909 for rave techno) when downloaded, then the style's own pack, then the built-in kit, then
 * the other packs that have that kind of sound.
 */
fun soundCategories(role: Role, styleId: String?, installed: List<PackManifest>): List<SoundCategory> =
    // Its body (lot gr-l1b): the shaker a style with [StarterWizard.Style.body] gets offers its kit voice too.
    soundCategoriesOf(role, styleId?.let(StarterWizard::style)?.let(StarterWizard::withBody), installed)

/** [soundCategories] for [style] as it plays (its body included). */
internal fun soundCategoriesOf(role: Role, style: StarterWizard.Style?, installed: List<PackManifest>): List<SoundCategory> {
    val styleId = style?.id
    val label = tr(SoundPacks.KIND_LABELS[role.packKind] ?: role.title)
    // The kit voice the style asks for this line (a shaker, a cowbell) is offered first.
    val voice = style?.lines?.firstOrNull { it.role == role }?.voice
    // Lot KICK-3 (K3-1): the 808's pad (« Kick 2 » of a style with an 808) is never offered as a kick.
    val voices = (listOfNotNull(voice) + role.builtIn).distinct().filter { role != Role.Kick || !KickChoices.kitVoiceIs808(styleId, it) }
    val kit = SoundCategory(KIT_CATEGORY, tr("Sons intégrés"), voices.map { SoundOption(SoundRef.Kit(it), DrumKitInfo.names[it]) })
    // Lot KICK-3 (K3-1, K3-2): the library keeps every pack kick, but an 808 or a kick Benjamin refused for this
    // style is never the one the style suggests: they come after the others, in their shelf and among the shelves.
    fun aside(packId: String, sound: PackSound) =
        role == Role.Kick && (KickChoices.is808(sound) || KickChoices.refused(styleId, packId, sound.file))
    fun SoundCategory.aside() = options.all { val r = it.ref; r is SoundRef.Pack && aside(r.packId, r.sound) }
    val packs = installed.mapNotNull { m ->
        val sounds = m.ofKind(role.packKind).sortedBy { aside(m.id, it) }
        if (sounds.isEmpty()) null
        else SoundCategory(PACK_PREFIX + m.id, "$label · ${packShown(m.name)}", sounds.map { SoundOption(SoundRef.Pack(m.id, it), "${it.name} · ${m.name}") })
    }
    // Lot KICK-3 (K3-3): the kick Benjamin chose for the style comes first: its studio kick (the kit), or that pack file.
    val tuto = if (role == Role.Kick && style != null) KickChoices.TUTO[style.id] else null
    val machine = style?.kit?.get(role)
    // Format v2 (a): the very file the style names for this line ("pack:sound"), first, when its pack is downloaded.
    val named = (tuto ?: style?.kitSounds?.get(role))?.let { com.pocketstudio.model.PackRefs.resolve(it, installed) }
    if (named != null) {
        // A named file of another kind (a loop named for the hat): its pack offers nothing for this line, the usual order then.
        val pack = packs.firstOrNull { it.id == PACK_PREFIX + named.packId }
        val chosen = pack?.options?.firstOrNull { (it.ref as SoundRef.Pack).sound == named.sound }
        if (pack != null && chosen != null) return (listOf(pack.copy(options = listOf(chosen) + (pack.options - chosen))) + listOf(kit) + (packs - pack)).sortedBy { it.aside() }
    }
    val first = packs.filter { it.id == PACK_PREFIX + machine }
    val own = packs.filter { it.id == PACK_PREFIX + styleId } - first.toSet()
    // A line that asks for its own kit voice (the afro house shaker, the congas) keeps it even with
    // the style's pack downloaded: the pack's hats would not be the sound the style announces.
    val ordered = if (voice != null || tuto == KickChoices.STUDIO) listOf(kit) + first + own + (packs - own.toSet() - first.toSet())
    else first + own + kit + (packs - own.toSet() - first.toSet())
    return ordered.sortedBy { it.aside() }
}

/** Every category of a kind of sound for the library: the built-in kit's voices when the kit has that kind, then each pack. */
fun libraryCategories(kind: String, installed: List<PackManifest>): List<SoundCategory> {
    val role = Role.entries.firstOrNull { it.id == kind }
    if (role != null) return soundCategories(role, null, installed)
    val label = tr(SoundPacks.KIND_LABELS[kind] ?: kind)
    return installed.mapNotNull { m ->
        val sounds = m.ofKind(kind)
        if (sounds.isEmpty()) null
        else SoundCategory(PACK_PREFIX + m.id, "$label · ${packShown(m.name)}", sounds.map { SoundOption(SoundRef.Pack(m.id, it), "${it.name} · ${m.name}") })
    }
}

/**
 * The sound library (built-in kit and downloaded packs, with previews) and the beginner's
 * assistant that builds a new song from it.
 */
/** [handle]: what the phone keeps of the assistant when it closes the app in the background (C18-parcours-11; null: tests). */
class SoundLibraryViewModel(app: Application, private val handle: SavedStateHandle?) : AndroidViewModel(app) {
    constructor(app: Application) : this(app, null)

    private val _packs = MutableStateFlow(PacksUi())
    val packs: StateFlow<PacksUi> = _packs.asStateFlow()

    private val _wizard = MutableStateFlow(WizardUi())
    val wizard: StateFlow<WizardUi> = _wizard.asStateFlow()

    private val _quick = MutableStateFlow(QuickUi())
    /** The song made in one touch from « Nouveau projet » (the assistant stays closed). */
    val quick: StateFlow<QuickUi> = _quick.asStateFlow()

    private val _playing = MutableStateFlow<SoundRef?>(null)
    /** The sound being previewed, if any. */
    val playing: StateFlow<SoundRef?> = _playing.asStateFlow()

    private val _preparing = MutableStateFlow<SoundRef?>(null)
    /** The excerpt being rendered before it plays (a second or so), if any. */
    val preparing: StateFlow<SoundRef?> = _preparing.asStateFlow()
    private var previewJob: Job? = null

    private val player = PcmPlayer { _playing.value = null }
    /** Tests (V26-15): what the phone's player is handed for a preview, in its place (true: it plays). */
    internal var playForTest: ((Pcm, Boolean) -> Boolean)? = null
    /** Kit voices already rendered (internal: tests put a sound there as if heard before). */
    internal val kitCache = HashMap<Int, Pcm>()
    private val cancelled = HashMap<String, AtomicBoolean>()

    // --- Packs ---------------------------------------------------------------------------------

    fun refreshPacks() {
        viewModelScope.launch {
            val app = getApplication<Application>()
            val idle = _packs.value.downloading.isEmpty() && _packs.value.queue == null
            if (idle) withContext(Dispatchers.IO) { PackStore.cleanLeftovers(app) }
            val installed = readInstalled()
            _packs.update { it.copy(installed = installed, seen = seenPacks() ?: it.seen) }
            // The assistant given back after the phone closed the app: its sounds, now that the packs are known.
            restoreSounds(last = true)
            // The assistant opened on a style before the packs were known: its lines move to them.
            refreshWizardDefaults()
            val known = _packs.value.index as? IndexState.Ready
            // A list already read stays in sight and serves while it is asked for again: the network may have come, or gone.
            val asked = ++listAsked
            if (known == null) _packs.update { it.copy(index = IndexState.Loading) }
            var offline = false
            val index = withContext(Dispatchers.IO) {
                runCatching { PackStore.fetchIndex(app) { offline = true } }.fold(
                    { it?.let { i -> IndexState.Ready(i, offline) } ?: IndexState.Unavailable },
                    {
                        offline = it is java.io.IOException
                        IndexState.Failed(tr("La liste des packs n'a pas pu être chargée (réseau ?)."))
                    },
                )
            }
            // Asked again meanwhile: the later answer is the right one.
            if (asked != listAsked) return@launch
            // The list read online is kept as it is; only the network's coming and going is noted.
            if (known != null && (!known.offline || index !is IndexState.Ready)) {
                if (index is IndexState.Ready || offline) listOffline(offline)
                return@launch
            }
            // The first time: what is installed counts as seen; with nothing installed, the whole
            // list does (« Tout télécharger » is there for it): only later packs are « new ».
            if (index is IndexState.Ready && seenPacks() == null) {
                val ids = if (installed.isEmpty()) index.index.packs.map { it.id } else installed.map { it.id }
                markSeen(ids)
            }
            _packs.update { it.copy(index = index) }
        }
    }

    /** How many times the list of packs was asked for (main thread). */
    private var listAsked = 0

    /** The list shown stays; the network answers, or no longer does. */
    private fun listOffline(offline: Boolean) =
        _packs.update { ui -> (ui.index as? IndexState.Ready)?.let { ui.copy(index = it.copy(offline = offline)) } ?: ui }

    private fun prefs() = getApplication<Application>().getSharedPreferences("packs", android.content.Context.MODE_PRIVATE)

    /** Bumped each time a pack came or went (main thread). */
    private var packChanges = 0

    /** R-32-16: the packs on the phone, read again when one came or went meanwhile: an old list never takes a new pack back. */
    private suspend fun readInstalled(): List<PackManifest> {
        while (true) {
            val before = packChanges
            val installed = withContext(Dispatchers.IO) { PackStore.installed(getApplication()) }
            if (before == packChanges) return installed
        }
    }

    /** R-32-16: [e] is among [installed], as new as the list has it: nothing to fetch, whatever the screen still showed. */
    private fun already(e: com.pocketstudio.model.PackEntry, installed: List<PackManifest>) = installed.any { it.id == e.id && it.version >= e.version }

    private fun seenPacks(): Set<String>? = runCatching { prefs().getStringSet("seen", null)?.toSet() }.getOrNull()

    private fun markSeen(ids: Collection<String>) {
        val all = (seenPacks().orEmpty() + ids).toSet()
        runCatching { prefs().edit().putStringSet("seen", all).apply() }
        _packs.update { it.copy(seen = all) }
    }

    private val queueStop = AtomicBoolean(false)

    /**
     * « Tout télécharger » ([complete] false: every pack missing or older) or « Tout compléter »
     * (updates and new packs only), one pack after the other, each tried again on a network error.
     * Killed half-way, it starts again from what is missing (a cut file resumes where it stopped).
     */
    fun downloadAll(complete: Boolean) {
        val ui = _packs.value
        if (ui.index !is IndexState.Ready || ui.queue != null) return
        val entries = (if (complete) ui.toComplete else ui.toDownload).filter { it.id !in ui.downloading }
        if (entries.isEmpty()) return
        val ids = entries.map { it.id }.toSet()
        queueStop.set(false)
        waiting.clear()
        // S-n10-2: only the packs asked for again lose their failure, one already seen stays said.
        failedTogether.keys -= ids
        queueFailed.keys -= ids
        saidBefore = if (queueFailed.isEmpty()) null else queueFailedAgain()
        trouble = null
        _packs.update { it.copy(queue = QueueUi(0, entries.size, entries.first().name, 0f, ids), message = said()) }
        viewModelScope.launch {
            val app = getApplication<Application>()
            val there = readInstalled()
            val queue = com.pocketstudio.model.PackQueue({ e, progress, cancelled -> if (!already(e, there)) PackStore.install(app, e, progress, cancelled) })
            val result = withContext(Dispatchers.IO + NonCancellable) {
                queue.run(entries, queueStop::get) { p ->
                    _packs.update { it.copy(queue = QueueUi(p.done, p.count, p.current?.name, p.fraction, ids)) }
                }
            }
            packChanges++
            val installed = readInstalled()
            // Only what got in: a pack that failed stays offered by « Tout compléter ».
            markSeen(installed.map { it.id })
            val names = entries.associate { it.id to packShown(it.name) }
            // A pack asked for meanwhile that the queue did not hold: its turn, as it was told.
            val next = waiting.filterKeys { id -> id !in names && installed.none { it.id == id } }
            waiting.clear()
            // A pack is still missing (stopped, failed or coming on its own): nothing says that all of them are there.
            val missing = _packs.value.copy(installed = installed).toDownload.isNotEmpty()
            saidBefore = when {
                result.failed.isNotEmpty() || queueFailed.isNotEmpty() && !result.cancelled -> {
                    queueBrought = result.installed.size
                    result.failed.keys.forEach { id -> queueFailed[id] = names[id] ?: id }
                    queueFailedWords().also { m -> AppLog.add(m) }
                }
                result.cancelled -> tr("Téléchargement arrêté : %s, le reste viendra avec « Tout compléter ».", packsInstalled(result.installed.size))
                missing -> packsInstalled(result.installed.size)
                else -> tr("%s : toute la bibliothèque est à jour.", packsInstalled(result.installed.size))
            }
            // Stopped: the packs promised their turn after the queue do not come either, and « Tout compléter » may not hold them.
            val left = (if (result.failed.isEmpty()) queueFailed.values else emptyList()) + next.values
            if (result.cancelled && left.isNotEmpty()) {
                saidBefore += "\n" + tr("Pas téléchargé : %s.", left.joinToString(com.pocketstudio.model.i18n.listComma()))
            }
            // News, even in the words of another time.
            readInWizard.keys -= saidBefore.orEmpty().lines().toSet()
            _packs.update { it.copy(installed = installed, queue = null, message = said()) }
            if (result.installed.isNotEmpty()) {
                listOffline(false)
                AppLog.add("Packs installés : ${result.installed.joinToString()}")
                refreshWizardDefaults()
            }
            if (!result.cancelled) next.keys.forEach { startPack(it, afterQueue = true) }
        }
    }

    /** Packs asked for by their own button while everything is downloading: id → name, in the order asked (main thread). */
    private val waiting = LinkedHashMap<String, String>()

    fun cancelAll() = queueStop.set(true)

    fun downloadPack(id: String) = startPack(id, afterQueue = false)

    /** [afterQueue]: « Tout télécharger » has just ended; what it said, and what failed beside it, stays said. */
    private fun startPack(id: String, afterQueue: Boolean) {
        val entry = (_packs.value.index as? IndexState.Ready)?.index?.packs?.firstOrNull { it.id == id } ?: return
        if (id in _packs.value.downloading) return
        if (_packs.value.queue != null) {
            // C18-fichiers-18: the touch is answered, the pack waits for its turn.
            waiting[id] = packShown(entry.name)
            _packs.update { it.copy(message = said()) }
            return
        }
        val stop = AtomicBoolean(false).also { cancelled[id] = it }
        markSeen(listOf(id))
        if (_packs.value.downloading.isEmpty()) {
            arrivedTogether.clear()
            if (!afterQueue && queueFailed.isEmpty()) saidBefore = null
        }
        // S-n10-2: what could not come stays said until it is asked for again (or read, [closed]).
        failedTogether.remove(id)
        if (queueFailed.remove(id) != null) saidBefore = if (queueFailed.isEmpty()) null else queueFailedAgain()
        _packs.update { it.copy(downloading = it.downloading + (id to 0f), message = said(), readyNote = null) }
        viewModelScope.launch {
            val app = getApplication<Application>()
            val error = withContext(Dispatchers.IO + NonCancellable) {
                runCatching {
                    if (!already(entry, PackStore.installed(app))) {
                        PackStore.install(app, entry, { p -> _packs.update { it.copy(downloading = it.downloading + (id to p)) } }, stop::get)
                    }
                }.exceptionOrNull()
            }
            cancelled.remove(id)
            packChanges++
            val installed = readInstalled()
            if (error == null) arrivedTogether += entry.name
            else if (error !is VerifiedDownload.CancelledException) {
                failedTogether[id] = tr("Le pack « %s » n'a pas pu être téléchargé : %s.", packShown(entry.name), error.forUser()).also { m ->
                    AppLog.add(m)
                    readInWizard.keys -= m.lines().toSet()
                }
            }
            // A pack that came: the network is back.
            if (error == null) listOffline(false)
            val ready = readyWords(arrivedTogether)
            if (error == null) unread = !_wizard.value.open
            _packs.update {
                it.copy(
                    installed = installed,
                    downloading = it.downloading - id,
                    message = said(),
                    readyNote = if (error == null) ready else it.readyNote,
                )
            }
            if (error == null) {
                AppLog.add("Pack « ${entry.name} » installé")
                refreshWizardDefaults()
            }
        }
    }

    /**
     * The packs that came while others were still downloading (main thread). Audit ultra tour 0 (seat a: « Télécharger
     * les sons du style », four packs, « C'est prêt : le pack « Roland Juno-106 » » only): one note names them all.
     */
    private val arrivedTogether = ArrayList<String>()

    /**
     * What to say of each pack that could not come while others were still downloading, by id (main thread).
     * C18-fichiers-17: the next pack to arrive wiped it out.
     */
    private val failedTogether = LinkedHashMap<String, String>()

    /** How « Tout télécharger » ended, until another download starts afresh (main thread). */
    private var saidBefore: String? = null

    /** What « Tout télécharger » could not bring and was not asked for again, id → name, and how many it brought (main thread). */
    private val queueFailed = LinkedHashMap<String, String>()
    private var queueBrought = 0

    private fun queueFailedWords(): String = tr(
        "%1\$s ; %2\$s (%3\$s) : touche « Tout compléter » pour réessayer.", packsInstalled(queueBrought),
        trCount(queueFailed.size, "1 n'a pas pu venir", "%d n'ont pas pu venir"),
        queueFailed.values.joinToString(com.pocketstudio.model.i18n.listComma()),
    )

    /** [queueFailedWords] with fewer packs: on the page of the assistant that the words it replaces were read on (C18T-N3). */
    private fun queueFailedAgain(): String {
        val before = saidBefore
        return queueFailedWords().also { now -> if (before != null && before in readInWizard) readInWizard[now] = readInWizard[before] }
    }

    /** All there is to say, each thing on its line, none wiping out another: the ▶ that failed, then the packs (main thread). */
    private fun said(): String? {
        val turn = waiting.values.takeIf { it.isNotEmpty() }
            ?.let { tr("Tout se télécharge en ce moment. Dans la file d'attente : %s.", it.joinToString(com.pocketstudio.model.i18n.listComma())) }
        val packs = packLines().filterNot { elsewhere(it) }
        return (listOfNotNull(trouble, turn) + packs).joinToString("\n").ifEmpty { null }
    }

    /** What is said of the packs that ended, line by line. */
    private fun packLines(): List<String> = saidBefore?.lines().orEmpty() + failedTogether.values.flatMap { it.lines() }

    /**
     * C18T-N3: the [packLines] already shown on a page of the assistant that was left, and that page (null: none of this
     * style's pages): said there only, again when it comes back (C18T-N10); the library still says them (main thread).
     */
    private val readInWizard = HashMap<String, StarterWizard.Step?>()

    /** [line] belongs to another page of the assistant than the one shown. */
    private fun elsewhere(line: String): Boolean =
        _wizard.value.let { it.open && line in readInWizard && readInWizard[line] != it.current }

    /** [turn] to another page of the assistant: what was said stays on the page it was said on. */
    private fun turnPage(turn: () -> Unit) {
        trouble = null
        val left = _wizard.value.current
        packLines().forEach { if (it !in readInWizard) readInWizard[it] = left }
        turn()
        _packs.update { it.copy(message = said()) }
    }

    private fun readyWords(names: List<String>): String =
        if (names.size <= 1) tr("C'est prêt : le pack « %s » est sur ton téléphone.", names.firstOrNull()?.let(::packShown).orEmpty())
        else tr("C'est prêt : ces packs sont sur ton téléphone : %s.", names.joinToString(com.pocketstudio.model.i18n.listComma()) { packShown(it) })

    fun cancelDownload(id: String) {
        cancelled[id]?.set(true)
    }

    /** Frees the space; projects keep their own copies of the sounds they use. */
    fun deletePack(id: String) {
        stopPreview()
        viewModelScope.launch {
            val app = getApplication<Application>()
            withContext(Dispatchers.IO) { PackStore.delete(app, id) }
            packChanges++
            val installed = readInstalled()
            _packs.update { it.copy(installed = installed) }
            // Lines of the assistant that pointed at the deleted pack go back to a sound that exists.
            _wizard.update { w ->
                w.copy(rows = w.rows.mapValues { (role, row) ->
                    if (row.category == PACK_PREFIX + id) defaultRow(role, w.styleId, installed).copy(enabled = row.enabled) else row
                })
            }
        }
    }

    /** True while the library shows what is said ([dismissMessage] opens it, [closed] ends it; main thread). */
    private var showing = false

    /** The library opens: answers of another time go. What could not be fetched while it was closed is still to be read (C18-fichiers-17). */
    fun dismissMessage() {
        showing = true
        // S-57-5: « Mes projets » closes its own message with this: news the library has not shown yet stays to be read.
        forgetAnswers(keepNews = unread)
    }

    /** S-57-5: « C'est prêt » came and neither the library nor the assistant has shown it yet (main thread). */
    private var unread = false

    private fun forgetAnswers(keepNews: Boolean = false) {
        trouble = null
        _packs.update { it.copy(message = said(), readyNote = if (keepNews) it.readyNote else null) }
    }

    // --- « Ma bibliothèque » ---------------------------------------------------------------------

    /** The sounds the user kept, shared by every project. */
    val mySounds: StateFlow<List<com.pocketstudio.model.MySound>> = MySoundLibrary.sounds

    fun refreshMine() {
        viewModelScope.launch { MySoundLibrary.refresh(getApplication()) }
    }

    fun renameMine(id: String, name: String) {
        viewModelScope.launch { MySoundLibrary.rename(getApplication(), id, name) }
    }

    fun setMineKind(id: String, kind: String) {
        viewModelScope.launch { MySoundLibrary.setKind(getApplication(), id, kind) }
    }

    /** Deletes the kept sound (the projects that use it keep their own copy). */
    fun deleteMine(id: String) {
        if (_playing.value == SoundRef.Mine(id) || _preparing.value == SoundRef.Mine(id)) stopPreview()
        viewModelScope.launch { MySoundLibrary.delete(getApplication(), id) }
    }

    /** A line for the library's notice spot (shown at the top of the library). */
    fun notice(text: String) = sayTrouble(text)

    // --- Previews ------------------------------------------------------------------------------

    fun preview(ref: SoundRef) {
        if (_playing.value == ref || _preparing.value == ref) {
            previewJob?.cancel()
            _preparing.value = null
            stopPreview()
            return
        }
        startPreview(ref)
    }

    /**
     * Renders [ref] and plays it, after [waitMs] (edits in a row make one render); what plays
     * goes on until the new excerpt is ready.
     */
    private fun startPreview(ref: SoundRef, waitMs: Long = 0) {
        // The last touch wins: an excerpt still rendering for another sound is dropped.
        previewJob?.cancel()
        forgetTrouble()
        // Started only once it is known as the current job: on the main thread a cached sound (a
        // kit voice already rendered) runs to its end at start(), before an assignment after
        // launch, and its finally would not see itself as the current render (a spinner forever).
        val job = viewModelScope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
            _preparing.value = ref
            if (waitMs > 0) kotlinx.coroutines.delay(waitMs)
            val pcm = try {
                previewOf(ref)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("Écoute impossible : ${e.javaClass.simpleName}")
                null
            } catch (e: OutOfMemoryError) {
                AppLog.add("Écoute impossible : mémoire pleine")
                null
            } finally {
                // Not when a newer render of the same excerpt took over (the 303 edited again).
                if (_preparing.value == ref && previewJob === coroutineContext[Job]) _preparing.value = null
            }
            if (pcm == null) {
                AppLog.add("Écoute impossible : $ref")
                // Remix testers (Sarah, style ▶ twice): a preview that cannot be made says so, not nothing at all.
                sayTrouble(tr("Cette écoute n'a pas pu être préparée : réessaie dans un instant."))
                return@launch
            }
            // A line tried with the beat (a drum line, the 303) goes round until stopped, to compare in time.
            if (playForTest?.invoke(pcm, loops(ref)) ?: player.play(pcm, loop = loops(ref))) {
                listenForUnplugging()
                _playing.value = ref
            } else {
                AppLog.add("Le téléphone a refusé de jouer l'extrait (${pcm.frames} images)")
                sayTrouble(tr("Cette écoute n'a pas pu être préparée : réessaie dans un instant."))
            }
        }
        previewJob = job
        job.start()
    }

    fun stopPreview() {
        previewJob?.cancel()
        _preparing.value = null
        player.stop()
    }

    /** V1-163: the ▶ that failed (or another touch answered by words), said on the page where it was touched and gone with that page (main thread). */
    private var trouble: String? = null

    private fun sayTrouble(text: String) {
        trouble = text
        _packs.update { it.copy(message = said()) }
    }

    private fun forgetTrouble() {
        if (trouble == null) return
        trouble = null
        _packs.update { it.copy(message = said()) }
    }

    /** C18-moteur-35: headphones unplugged (or gone): the excerpt stops rather than going on on the loudspeaker. */
    private val unplugged = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            stopPreview()
            _playing.value = null
        }
    }
    private var listening = false

    private fun listenForUnplugging() {
        if (listening) return
        listening = runCatching {
            ContextCompat.registerReceiver(
                getApplication(), unplugged, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY), ContextCompat.RECEIVER_NOT_EXPORTED,
            )
        }.isSuccess
    }

    /** The sound as audio for a pad or a track ([then] on the main thread; nothing if unreadable). */
    fun use(ref: SoundRef, then: (Pcm) -> Unit) {
        stopPreview()
        // S-57-5: a sound put in place elsewhere shows nothing of the library: its news stays until the library closes.
        forgetAnswers(keepNews = unread)
        val opened = openings
        viewModelScope.launch {
            val pcm = load(ref)
            // The library closed meanwhile (even across a rotation): the sound lands nowhere.
            if (opened != openings) return@launch
            if (pcm == null) {
                sayTrouble(tr("Ce son n'a pas pu être lu."))
                return@launch
            }
            then(pcm)
        }
    }

    /** Bumped each time the library closes: kept here, it outlives the screen's rotation. */
    private var openings = 0

    /** The library closed: a sound still loading is dropped, the preview stops. */
    fun closed() {
        openings++
        stopPreview()
        // Read by now, unless there is more to come.
        if (showing && _packs.value.queue == null && _packs.value.downloading.isEmpty()) {
            saidBefore = null
            queueFailed.clear()
            failedTogether.clear()
        }
        if (showing) unread = false
        showing = false
        trouble = null
        _packs.update { it.copy(message = said()) }
    }

    /**
     * What ▶ plays for [ref]: the sound as audio, at the one preview level (lot 1, [PreviewLevel]:
     * a held chord as loud as a bass line or a pack's sample). Only what is heard: a sound put on a
     * pad or a track keeps its own level ([use]).
     */
    private suspend fun previewOf(ref: SoundRef): Pcm? {
        val pcm = load(ref) ?: return null
        // Measured once per sound as loaded (a kit voice, an instrument's preview come from a cache: the same object).
        levelled[pcm]?.let { return it }
        // Off the main thread; a short sound (a kit voice, under 2 s: a few ms) right here, as it was
        // played at once before (a cached voice shows no spinner, WizardAcidStepTest).
        val heard = if (pcm.data.size <= SHORT_PREVIEW_SAMPLES) PreviewLevel.normalize(pcm) else withContext(Dispatchers.Default) { PreviewLevel.normalize(pcm) }
        levelled[pcm] = heard
        return heard
    }

    /** Each sound at the preview level, by the sound as loaded (identity: a sound let go is forgotten with it). */
    private val levelled = java.util.WeakHashMap<Pcm, Pcm>()

    /** Tests and the preview bench: what ▶ would play for [ref]. */
    @androidx.annotation.VisibleForTesting
    internal suspend fun previewForTest(ref: SoundRef): Pcm? = previewOf(ref)

    /** Tests and the preview bench: the sound as audio before the preview level. */
    @androidx.annotation.VisibleForTesting
    internal suspend fun loadForTest(ref: SoundRef): Pcm? = load(ref)

    /** The sound as audio: the kit voice rendered once by the engine, or the pack file decoded. */
    private suspend fun load(ref: SoundRef): Pcm? = when (ref) {
        is SoundRef.Kit -> kitVoice(ref.voice)
        // A multizone instrument (phase 38): its own preview (the downloaded pack's, else the
        // catalogue's), not the synth sound that stands in for it in a private engine.
        is SoundRef.Melodic -> previewSource(ref).let { if (it is SoundRef.Instrument) load(it) else partInContext(ref) }
        is SoundRef.MoodDemo -> moodDemo(ref.mood)
        is SoundRef.LineDemo -> lineDemo(ref)
        is SoundRef.LineSound -> lineSound(ref)
        is SoundRef.StyleDemo -> styleDemo(ref.styleId)
        SoundRef.AcidDemo -> acidDemo()
        is SoundRef.Demo -> demoPreview(ref.index)
        // A synth's settings: played by its own chooser, never loaded as a file.
        is SoundRef.Preset -> null
        is SoundRef.Instrument -> withContext(Dispatchers.IO) {
            val app = getApplication<Application>()
            val installed = _packs.value.installed.firstOrNull { it.id == ref.packId }
            val file = installed?.sounds?.firstOrNull()?.let { PackStore.file(app, installed.id, it) }
                ?: (_packs.value.index as? IndexState.Ready)?.index?.packs?.firstOrNull { it.id == ref.packId }?.let { PackStore.preview(app, it) }
            file?.let { f ->
                runCatching { AudioDecoder.decode(app, Uri.fromFile(f)) }.onFailure { AppLog.add("Aperçu illisible ${ref.packId} : ${it.message}") }.getOrNull()
            }
        }
        is SoundRef.Mine -> MySoundLibrary.load(getApplication(), ref.id)
        is SoundRef.Party -> partySound(ref.id)
        is SoundRef.Pack -> withContext(Dispatchers.IO) {
            val file = PackStore.file(getApplication(), ref.packId, ref.sound)
            runCatching { AudioDecoder.decode(getApplication(), Uri.fromFile(file)) }
                .onFailure { AppLog.add("Son de pack illisible ${ref.sound.file} : ${it.message}") }
                .getOrNull()
        }
    }

    /** A party sound of the app: its asset copied once to the cache (the decoder reads files), then decoded. */
    private suspend fun partySound(id: String): Pcm? = withContext(Dispatchers.IO) {
        val sound = com.pocketstudio.model.PartySounds.byId(id) ?: return@withContext null
        val app = getApplication<Application>()
        runCatching {
            val dir = java.io.File(app.cacheDir, "party").apply { mkdirs() }
            val file = java.io.File(dir, "${sound.id}.ogg")
            if (!file.isFile || file.length() == 0L) {
                // Written aside then renamed: a copy cut short is never read as the sound.
                val part = java.io.File(dir, "${sound.id}.part")
                app.assets.open(sound.asset).use { input -> part.outputStream().use { input.copyTo(it) } }
                if (!part.renameTo(file)) error("rename")
            }
            AudioDecoder.decode(app, Uri.fromFile(file))
        }.onFailure { AppLog.add("Son de fête illisible ${sound.id} : ${it.message}") }.getOrNull()
    }

    // --- « Récents » and « Favoris » of the sound browser ----------------------------------------

    private fun marksPrefs() = getApplication<Application>().getSharedPreferences("sound_marks", android.content.Context.MODE_PRIVATE)

    private val _recents = MutableStateFlow(runCatching { com.pocketstudio.model.SoundMarks.read(marksPrefs().getString("recents", null), com.pocketstudio.model.SoundMarks.MAX_RECENTS) }.getOrDefault(emptyList()))
    /** The sounds last put somewhere (keys, newest first), for every project. */
    val recents: StateFlow<List<String>> = _recents.asStateFlow()

    private val _favorites = MutableStateFlow(runCatching { com.pocketstudio.model.SoundMarks.read(marksPrefs().getString("favorites", null), com.pocketstudio.model.SoundMarks.MAX_KEPT) }.getOrDefault(emptyList()))
    /** The sounds starred ☆ (keys, last starred first), for every project. */
    val favorites: StateFlow<List<String>> = _favorites.asStateFlow()

    /** [ref] put in place: first of « Récents ». */
    fun markUsed(ref: SoundRef) {
        val key = keyOf(ref) ?: return
        _recents.value = com.pocketstudio.model.SoundMarks.touched(_recents.value, key)
        runCatching { marksPrefs().edit().putString("recents", com.pocketstudio.model.SoundMarks.write(_recents.value)).apply() }
    }

    /** [ref] starred, or no longer. A full list keeps its stars and says so over whichever screen the ☆ was touched on (C18-rythme-433). */
    fun toggleFavorite(ref: SoundRef) {
        val key = keyOf(ref) ?: return
        val stars = _favorites.value
        // V1-168: « Annuler », or the ☆ touched again at once: the star back where it was, even in a full list.
        unstarred?.let { (gone, at) ->
            if (gone == key && key !in stars) {
                unstarred = null
                return keepStars(stars.take(at) + key + stars.drop(at))
            }
        }
        unstarred = stars.indexOf(key).takeIf { it >= 0 }?.let { key to it }
        // The stars of a deleted pack wait for it without taking the room of the others. S-n10-4: nor do those of a sound
        // its pack no longer has, or of a sound of mine deleted.
        val packed by lazy { PackStore.installed(getApplication()).flatMap { p -> p.sounds.map { "pack:${p.id}/${it.file}" } }.toSet() }
        val kept by lazy { MySoundLibrary.store(getApplication()).list().map { "mine:${it.id}" }.toSet() }
        val here = { k: String ->
            when (k.substringBefore(':')) {
                "pack" -> k in packed
                "mine" -> k in kept
                else -> true
            }
        }
        val marks = com.pocketstudio.model.SoundMarks
        val limit = if (marks.isFull(stars, here)) marks.MAX_FAVORITES else marks.MAX_KEPT.takeIf { stars.size >= it }
        if (key !in stars && limit != null) {
            val full = tr("Tes favoris sont pleins (%d) : enlève une ☆ pour en ajouter une.", limit)
            android.widget.Toast.makeText(getApplication(), full, android.widget.Toast.LENGTH_LONG).show()
            return
        }
        keepStars(com.pocketstudio.model.SoundMarks.toggled(stars, key, here))
    }

    /** The star last taken off and its place, until another ☆ is touched (main thread). */
    private var unstarred: Pair<String, Int>? = null

    private fun keepStars(stars: List<String>) {
        _favorites.value = stars
        runCatching { marksPrefs().edit().putString("favorites", com.pocketstudio.model.SoundMarks.write(stars)).apply() }
    }

    // --- The live pads ready to play ------------------------------------------------------------

    /**
     * The sounds of [com.pocketstudio.model.LiveStarter] at [bpm] (pad index → sound and the beats
     * a loop lasts): the loops rendered offline from its style's recipe on a private engine, the
     * clap from the kit, the party hits decoded. A sound that cannot be made is left out.
     */
    suspend fun liveStarter(bpm: Double): Map<Int, Pair<Pcm, Int>> {
        val base = StarterWizard.style(com.pocketstudio.model.LiveStarter.STYLE) ?: return emptyMap()
        val style = base.copy(bpm = bpm.coerceIn(60.0, 200.0))
        val mood = style.melody.mood
        val out = LinkedHashMap<Int, Pair<Pcm, Int>>()
        com.pocketstudio.model.LiveStarter.PADS.forEachIndexed { i, pad ->
            val made: Pair<Pcm, Int>? = try {
                when (pad.source) {
                    com.pocketstudio.model.LiveStarter.Source.KickLoop -> style.lines.firstOrNull { it.role == Role.Kick }?.let { line ->
                        groove(style, listOf(line to SoundRef.Kit(line.role.lane)), emptyList(), mood, bars = 1, acid = null, loop = true, songFx = true)?.let { it to 4 }
                    }
                    com.pocketstudio.model.LiveStarter.Source.Clap -> kitVoice(STARTER_CLAP)?.let { it to 1 }
                    com.pocketstudio.model.LiveStarter.Source.AcidLoop -> WizardAcid.recipe(style, mood)?.let { line ->
                        val bars = ((line.length + AcidPattern.STEPS_PER_PAGE - 1) / AcidPattern.STEPS_PER_PAGE).coerceIn(1, 4)
                        groove(style, emptyList(), emptyList(), mood, bars = bars, acid = line, loop = true)?.let { it to bars * 4 }
                    }
                    com.pocketstudio.model.LiveStarter.Source.BassLoop -> {
                        val sound = StarterWizard.soundsFor(StarterWizard.Part.Bass, style, _packs.value.installed).first()
                        groove(style, emptyList(), listOf(StarterWizard.Part.Bass to sound), mood, bars = 2, acid = null, loop = true)?.let { it to 8 }
                    }
                    com.pocketstudio.model.LiveStarter.Source.Party -> pad.party?.let { partySound(it) }?.let { it to 1 }
                    // Audit ultra round 1, n° 5: the kit's hits fill the page's lower rows.
                    com.pocketstudio.model.LiveStarter.Source.Kit -> kitVoice(pad.kit)?.let { it to 1 }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLog.add("Pads prêts à jouer : ${pad.name} n'a pas pu être préparé (${e.message})")
                null
            }
            if (made != null) out[i] = made
        }
        return out
    }

    private suspend fun kitVoice(voice: Int): Pcm? {
        kitCache[voice]?.let { return it }
        if (!NativeEngine.isAvailable) return null
        // A private engine costs tens of milliseconds to build: not on the main thread (never lost if cancelled).
        val job = finishOrRelease(Dispatchers.Default, OfflineExport::close) { OfflineExport(preview = true) }!!
        val data = try {
            NativeEngine.captureInto(job) {
                // The kit of the assistant's songs (kit v3, each voice at kit v2's level for its role): WizardMix places these sounds by those levels.
                NativeEngine.setKitVersion(com.pocketstudio.model.Project.KIT_V3)
                NativeEngine.setTempo(120.0)
                NativeEngine.setPatternSteps(16)
                NativeEngine.setDrumHit(voice, 0, 1f)
            }
            withContext(Dispatchers.Default) { job.renderToArray(KIT_FRAMES, 0) }
        } finally {
            withContext(NonCancellable + Dispatchers.Main) { job.close() }
        }
        if (data.isEmpty()) return null
        return Pcm(trimSilence(data), 2, OfflineExport.SAMPLE_RATE).also { kitCache[voice] = it }
    }

    /**
     * A sound played across the keys for a melodic part (a pack file, or a kit voice such as the
     * 808 cowbell): decoded, with the note it was recorded at (null: not readable).
     */
    private suspend fun packPartSound(sound: StarterWizard.PartSound): Pair<Pcm, Float?>? {
        val pcm = sound.kitVoice?.let { kitVoice(it) } ?: run {
            val (packId, file) = sound.packFile ?: return null
            withContext(Dispatchers.IO) {
                val f = PackStore.file(getApplication(), packId, com.pocketstudio.model.PackSound(file, "", ""))
                runCatching { AudioDecoder.decode(getApplication(), Uri.fromFile(f)) }.getOrNull()
            }
        } ?: return null
        val root = withContext(Dispatchers.Default) {
            val ch = pcm.channels
            val mono = FloatArray(pcm.data.size / ch) { i -> (0 until ch).sumOf { c -> pcm.data[i * ch + c].toDouble() }.toFloat() / ch }
            com.pocketstudio.model.RootNote.detect(mono, pcm.sampleRate)
        }
        return pcm to root
    }

    /** The part with that sound over the beat and the parts before it, two bars in the chosen mood. */
    private suspend fun partInContext(ref: SoundRef.Melodic): Pcm? {
        val w = _wizard.value
        val style = w.style ?: return null
        val before = StarterWizard.Part.entries.takeWhile { it != ref.part }
            .mapNotNull { p -> w.parts[p]?.takeIf { it.enabled }?.let { p to it.sound } }
        val mood = w.mood ?: style.melody.mood
        return groove(style, chosenBeat(w, style), before + (ref.part to ref.sound), mood, bars = 2, acid = w.acidIn(mood)?.takeIf { w.acid }, focusPart = before.size)
    }

    /** The mood's four chords on the style's parts (its 303 line, or bass and pad), over the beat as chosen so far. */
    private suspend fun moodDemo(mood: StarterWizard.Mood): Pcm? {
        val w = _wizard.value
        val style = w.style ?: return null
        val parts = demoParts(style).map { p ->
            p to (w.parts[p]?.sound ?: StarterWizard.soundsFor(p, style, _packs.value.installed).first())
        }
        return groove(style, chosenBeat(w, style), parts, mood, bars = 4, acid = w.acidIn(mood)?.takeIf { w.acid })
    }

    /**
     * The parts that make a style heard: its own (and its signature), or bass and chords when the
     * recipe has none but no 303 either.
     */
    private fun demoParts(style: StarterWizard.Style): List<StarterWizard.Part> {
        val own = StarterWizard.Part.entries.filter { it in StarterWizard.defaultParts(style) || it == style.melody.signature }
        return own.ifEmpty { if (style.melody.acid != null) emptyList() else listOf(StarterWizard.Part.Bass, StarterWizard.Part.Pad) }
    }

    /** The style as the assistant would make it: its beat, its parts and its 303 with the advised sounds, in its mood. */
    private suspend fun styleDemo(id: String): Pcm? {
        val style = StarterWizard.style(id) ?: return null
        val installed = _packs.value.installed
        val beat = style.lines.filter { !it.off }.mapNotNull { line -> defaultRow(line.role, id, installed).sound?.let { line to it.ref } }
        val parts = demoParts(style).map { it to StarterWizard.soundsFor(it, style, installed).first() }
        return groove(style, beat, parts, style.melody.mood, bars = STYLE_DEMO_BARS, acid = WizardAcid.recipe(style, style.melody.mood))
    }

    /**
     * Describes a project to the engine under [captureInto][NativeEngine.captureInto] (main thread):
     * set by the screen that owns the open project's engine sync, so a demo can be rendered on a
     * private engine without touching the open project.
     */
    var demoSync: ((Project) -> Unit)? = null

    /** Stops the demo preview if it is the one playing or being rendered (other previews are left alone). */
    fun stopDemoPreview() {
        if (_playing.value is SoundRef.Demo || _preparing.value is SoundRef.Demo) stopPreview()
    }

    /** The first scene of a demo (drums, 303, synth) over [DEMO_BARS] bars, rendered offline: the open project is untouched. */
    private suspend fun demoPreview(index: Int): Pcm? {
        if (!NativeEngine.isAvailable) return null
        val sync = demoSync ?: return null
        val demo = com.pocketstudio.model.Demos.ALL.getOrNull(index)?.third?.invoke() ?: return null
        val job = finishOrRelease(Dispatchers.Default, OfflineExport::close) { OfflineExport(preview = true) }!!
        val data = try {
            NativeEngine.captureInto(job) {
                sync(demo)
                NativeEngine.setMetronome(false)
            }
            coroutineScope {
                // A preview dropped for another one stops rendering at once.
                var rendered = false
                val stopper = launch { try { awaitCancellation() } finally { if (!rendered) job.cancel() } }
                withContext(Dispatchers.Default) {
                    job.renderToArray(OfflineExport.framesFor(DEMO_BARS, demo.tempoBpm, demo.beatsPerBar), OfflineExport.SAMPLE_RATE / 2L)
                }.also { rendered = true; stopper.cancel() }
            }
        } finally {
            withContext(NonCancellable + Dispatchers.Main) { job.close() }
        }
        if (data.isEmpty()) return null
        return Pcm(trimSilence(data), 2, OfflineExport.SAMPLE_RATE)
    }

    /** The 303 line as written on its step, with its sound, over the beat chosen so far: one loop of it. */
    private suspend fun acidDemo(): Pcm? {
        val w = _wizard.value
        val style = w.style ?: return null
        val line = w.acidPattern ?: return null
        val bars = (line.length + AcidPattern.STEPS_PER_PAGE - 1) / AcidPattern.STEPS_PER_PAGE
        return groove(style, chosenBeat(w, style), emptyList(), w.mood ?: style.melody.mood, bars = bars.coerceAtLeast(2), acid = line, loop = true)
    }

    /** The beat up to the line, that line played with the sound being tried. */
    private suspend fun lineDemo(ref: SoundRef.LineDemo): Pcm? {
        val w = _wizard.value
        val style = w.style ?: return null
        val upTo = style.lines.indexOfFirst { it.role == ref.role }
        if (upTo < 0) return null
        val beat = style.lines.take(upTo).mapNotNull { line -> enabledSound(w, line) } + (style.lines[upTo] to ref.sound.ref)
        return groove(style, beat, emptyList(), w.mood ?: style.melody.mood, bars = 2, acid = null, focusLane = style.lines[upTo].role.lane, loop = true, songFx = true)
    }

    /** One hit of the sound being tried, through the style's effects of its line (as in the song). */
    private suspend fun lineSound(ref: SoundRef.LineSound): Pcm? {
        val style = _wizard.value.style ?: return null
        val line = style.lines.firstOrNull { it.role == ref.role } ?: return null
        return groove(style, listOf(line to ref.sound.ref), emptyList(), _wizard.value.mood ?: style.melody.mood, bars = 1, acid = null, oneHit = true)
    }

    private fun enabledSound(w: WizardUi, line: StarterWizard.Line): Pair<StarterWizard.Line, SoundRef>? =
        w.rows[line.role]?.takeIf { it.enabled }?.sound?.let { line to it.ref }

    private fun chosenBeat(w: WizardUi, style: StarterWizard.Style) = style.lines.mapNotNull { enabledSound(w, it) }

    /**
     * An excerpt of the song being built, rendered offline: the [beat] lines with their sounds
     * (pads), the [parts] on synth tracks 0, 1, 2 with their first notes in [mood], [bars] bars
     * at the style's tempo and swing. Null when a sound cannot be read or the engine is missing.
     */
    private suspend fun groove(
        style: StarterWizard.Style,
        beat: List<Pair<StarterWizard.Line, SoundRef>>,
        parts: List<Pair<StarterWizard.Part, StarterWizard.PartSound>>,
        mood: StarterWizard.Mood,
        bars: Int,
        /** The 303 line to play too (null: none, e.g. while trying a drum line alone). */
        acid: AcidPattern?,
        /** The sound being tried, in front of the rest: part [focusPart] (index in [parts]) or the pad of [focusLane]. */
        focusPart: Int? = null,
        focusLane: Int? = null,
        /** Made to go round: exactly [bars] bars, the ringing end laid over the start. */
        loop: Boolean = false,
        /** The [beat] alone (one line), one hit on its first step rather than its pattern. */
        oneHit: Boolean = false,
        /** The drums' and the master's effects too, as in the song (always with the 303). */
        songFx: Boolean = oneHit,
    ): Pcm? {
        if (!NativeEngine.isAvailable) return null
        // Audio first: the kit voice already on its pad needs nothing, the others are decoded or rendered.
        val harmonyKey = StarterWizard.harmonyOf(style, mood)
        // The studio voices the song gives its kit lines (the tuned kick, the rumble: S3), heard as they will be.
        val voices = beat.map { (line, ref) -> if (ref is SoundRef.Kit) StudioDrums.voiceFor(style, line.role, harmonyKey) else null }
        val padAudio = beat.mapIndexed { i, (line, ref) ->
            if (ref is SoundRef.Kit && ((ref.voice == line.role.lane && !StarterWizard.shapesKit(line.role)) || voices[i] != null)) null else (load(ref) ?: return null)
        }
        val partAudio = parts.map { (_, sound) -> if (sound.sampled != null) (packPartSound(sound) ?: return null) else null }
        val harmony = StarterWizard.harmonyOf(style, mood).copy(lock = false)
        val steps = StarterWizard.drumSteps(style)
        val ticks = bars * 16 * com.pocketstudio.model.NoteClip.TICKS_PER_STEP
        val natives = ArrayList<com.pocketstudio.engine.NativeSample?>()
        // A private engine costs tens of milliseconds to build: not on the main thread (never lost if cancelled).
        val job = finishOrRelease(Dispatchers.Default, OfflineExport::close) { OfflineExport(preview = true) }!!
        val data = try {
            // Resampled to 48 kHz off the main thread, and always kept so that the finally below frees them.
            withContext(Dispatchers.Default + NonCancellable) {
                padAudio.forEach { pcm -> natives += pcm?.let { com.pocketstudio.engine.NativeSample.create(it.data, it.channels, it.sampleRate) } }
                partAudio.forEach { a -> natives += a?.let { (pcm, _) -> com.pocketstudio.engine.NativeSample.create(pcm.data, pcm.channels, pcm.sampleRate) } }
            }
            NativeEngine.captureInto(job) {
                NativeEngine.setKitVersion(com.pocketstudio.model.Project.KIT_V3)  // as the song will have it
                NativeEngine.setTempo(style.bpm)
                NativeEngine.setSwing(style.swing)
                NativeEngine.setPatternSteps(steps)
                beat.forEachIndexed { i, (line, _) ->
                    val lane = line.role.lane
                    natives[i]?.let { NativeEngine.setPadSample(lane, it) }
                    voices[i]?.let { v ->
                        NativeEngine.setPadVoice(lane, v.kind)
                        v.params.toSortedMap().forEach { (param, value) -> NativeEngine.setPadVoiceParam(lane, param, value) }
                    }
                    // Heard as the song will have it: a kit voice shaped for its line (the short ride).
                    if (natives[i] != null && beat[i].second is SoundRef.Kit && StarterWizard.shapesKit(line.role)) {
                        NativeEngine.setPadParams(lane, StarterWizard.kitShaped(line.role, PadSample("", "")).engineParams())
                    }
                    (if (oneHit) mapOf(0 to com.pocketstudio.model.Hit(1f)) else StarterWizard.hits(line, steps)).forEach { (step, hit) ->
                        NativeEngine.setDrumHit(lane, step, hit.velocity, hit.repeats, hit.ramp)
                        com.pocketstudio.app.rhythm.DrumHits.sendSpread(lane, step, hit)
                    }
                }
                // The 303 line under the chords (acid house, rave techno).
                if (acid != null) {
                    val line = acid.sanitized()
                    NativeEngine.setAcidLength(line.length)
                    NativeEngine.setAcidRoot(line.root)
                    line.steps.forEachIndexed { i, s -> NativeEngine.setAcidStep(i, s.pack()) }
                    line.sound.values().forEachIndexed { i, v -> NativeEngine.setAcidParam(i, v) }
                }
                parts.forEachIndexed { track, (part, sound) ->
                    NativeEngine.setTrackOn(track, true)  // a fresh engine only plays track 0
                    // As the song will have it: a gliding bass gets its portamento.
                    val synth = if (StarterWizard.glides(part, style)) sound.synth.with(com.pocketstudio.model.SynthPatch.GLIDE, StarterWizard.BASS_GLIDE) else sound.synth
                    synth.sanitized().values.forEachIndexed { i, v -> NativeEngine.setSynthParam(i, v, track) }
                    sound.plaits?.let { p -> p.sanitized().engineValues().forEachIndexed { i, v -> NativeEngine.setPlaitsParam(i, v, track) } }
                    val sample = natives[beat.size + track]
                    if (sample != null) {
                        val heard = StarterWizard.startingNotes(part, style, mood, harmony, sound).notes
                        val patch = sound.sampled!!.copy(
                            root = com.pocketstudio.model.SampledPatch.fitRoot(partAudio[track]?.second, heard),
                            glide = if (StarterWizard.isLine(heard)) sound.sampled!!.glide else 0f,
                        )
                        patch.engineValues().forEachIndexed { i, v -> NativeEngine.setTrackSampleParam(i, v, track) }
                        NativeEngine.setTrackSample(track, sample)  // the export engine keeps its own reference
                    }
                    NativeEngine.setSynthEngine(if (sample != null) 2 else if (sound.plaits != null) 1 else 0, track)
                    val clip = StarterWizard.startingNotes(part, style, mood, harmony, sound)
                    val notes = clip.performance.expand(clip).filter { it.start < ticks }
                    NativeEngine.setSynthSteps(16 * bars, track)
                    notes.forEachIndexed { i, n -> NativeEngine.setSynthNote(i, n.start, n.length, n.pitch, n.velocity, track) }
                    NativeEngine.setSynthNoteCount(notes.size, track)
                }
                // Each line through the style's effects on its pad, as in the song (the rumble is
                // only its preset: a kick copy without it is just a second kick).
                val fx = StarterWizard.effectsMixer(style, beat.map { it.first.role }.toSet(), acid = acid != null)
                for ((line, _) in beat) {
                    val ch = com.pocketstudio.model.Mixer.padChannel(line.role.lane)
                    val strip = fx.channels[ch]
                    com.pocketstudio.app.rhythm.RhythmViewModel.insertCommands(strip.inserts, { slot, type -> NativeEngine.setInsertType(ch, slot, type) }) { slot, k, v ->
                        NativeEngine.setInsertParam(ch, slot, k, v)
                    }
                    strip.sends.forEachIndexed { bus, v -> NativeEngine.setSend(ch, bus, v) }
                    // REV-107: played through that strip, as the song routes it (else its effects are set but never heard).
                    NativeEngine.setPadStrip(line.role.lane, strip.routesPad())
                }
                // The 303 heard with the beat sounds as in the song: through the style's effects on
                // the acid line, the drums and the master (Acidcore's saturation and OTT).
                if (acid != null || songFx) {
                    for (ch in if (acid != null) listOf(0, 1) else listOf(0)) {
                        val strip = fx.channels[ch]
                        com.pocketstudio.app.rhythm.RhythmViewModel.insertCommands(strip.inserts, { slot, type -> NativeEngine.setInsertType(ch, slot, type) }) { slot, k, v ->
                            NativeEngine.setInsertParam(ch, slot, k, v)
                        }
                        strip.sends.forEachIndexed { bus, v -> NativeEngine.setSend(ch, bus, v) }
                        strip.macros.forEachIndexed { m, v -> NativeEngine.setMacro(ch, m, v) }
                    }
                    com.pocketstudio.app.rhythm.RhythmViewModel.insertCommands(fx.master, { slot, type -> NativeEngine.setInsertType(NativeEngine.MASTER, slot, type) }) { slot, k, v ->
                        NativeEngine.setInsertParam(NativeEngine.MASTER, slot, k, v)
                    }
                }
                // The sound being tried stands out (+3 dB), the song around it steps back (−9 dB):
                // it is the one to judge, the rest is only there to place it.
                if (focusPart != null) {
                    val focus = com.pocketstudio.model.InstrumentTrack.mixerChannel(focusPart)
                    for (ch in com.pocketstudio.model.Mixer.TRACK_STRIPS) {
                        if (ch != NativeEngine.MASTER) NativeEngine.setChannelVolume(ch, if (ch == focus) FOCUS_VOLUME else BACKGROUND_VOLUME)
                    }
                } else if (focusLane != null) {
                    for (lane in 0 until com.pocketstudio.model.DrumPattern.PAD_COUNT) {
                        NativeEngine.setChannelVolume(com.pocketstudio.model.Mixer.padChannel(lane), if (lane == focusLane) FOCUS_VOLUME else BACKGROUND_VOLUME)
                    }
                }
            }
            coroutineScope {
                // A preview dropped for another one stops rendering at once.
                var rendered = false
                val stopper = launch { try { awaitCancellation() } finally { if (!rendered) job.cancel() } }
                withContext(Dispatchers.Default) { job.renderToArray(OfflineExport.framesFor(bars, style.bpm), OfflineExport.SAMPLE_RATE / 2L) }
                    .also { rendered = true; stopper.cancel() }
            }
        } finally {
            withContext(NonCancellable + Dispatchers.Main) {
                job.close()
                natives.forEach { it?.close() }
            }
        }
        if (data.isEmpty()) return null
        return Pcm(if (loop) loopOf(data, OfflineExport.framesFor(bars, style.bpm)) else trimSilence(data), 2, OfflineExport.SAMPLE_RATE)
    }

    // --- The assistant -------------------------------------------------------------------------

    /** [styleId]: opened on that style's first step (« Personnaliser pas à pas »), else on the styles. */
    fun openWizard(styleId: String? = null) {
        restoring = null
        // What was said before it opened is on none of its pages.
        packLines().forEach { readInWizard[it] = null }
        turnPage { _wizard.value = WizardUi(open = true) }
        refreshPacks()
        styleId?.let(::chooseStyle)
    }

    /** Writing the new project failed: the choices are still there, to try again. */
    fun createFailed(message: String) {
        _wizard.update { it.copy(creating = false, error = message) }
    }

    /** C18-fichiers-20: the song [create] prepares, dropped when the assistant is left meanwhile. */
    private var createJob: kotlinx.coroutines.Job? = null
    private var wizardRun = 0

    /** True as long as the assistant that asked for its song is still waiting for it (false once left, even if opened again). */
    fun wizardStillWaits(): () -> Boolean = wizardRun.let { run -> { run == wizardRun && _wizard.value.creating } }

    fun closeWizard() {
        // C18-fichiers-25: a name typed for a song not made is given to no other (a song made took it already).
        com.pocketstudio.app.projects.NewProjectName.take()
        createJob?.cancel()
        createJob = null
        wizardRun++
        restoring = null
        stopPreview()
        _wizard.value = WizardUi()
        readInWizard.clear()
        trouble = null
        _packs.update { it.copy(message = said()) }
    }

    fun chooseStyle(id: String) {
        val style = StarterWizard.style(id) ?: return
        val installed = _packs.value.installed
        restoring = null
        // An excerpt of the styles' page still being prepared goes with its page: neither heard nor said on the next one.
        if (_preparing.value != null) stopPreview()
        // Another set of pages: only what was said on the styles' page keeps its own.
        packLines().forEach { if (it in readInWizard && readInWizard[it] != StarterWizard.Step.Style) readInWizard[it] = null }
        turnPage { _wizard.update { withStyle(it, style, installed) } }
    }

    /** n° 33: the song's length, chosen at the start (« Court » under a minute, « Complet » the whole song). */
    fun setShort(short: Boolean) {
        _wizard.update { it.copy(short = short, medium = false) }
    }

    /** CS-G1: « Moyen », about 3 minutes, in the families whose whole song lasts 5 to 6. */
    fun setMedium() {
        _wizard.update { it.copy(short = false, medium = true) }
    }

    /** null: the beat only, no melodic tracks. */
    fun setMood(mood: StarterWizard.Mood?) {
        _wizard.update { w ->
            // A 303 line written before (the 303 step comes after the mood's) moves into the new
            // key's scale, so that the song's 303 stays in tune with its chords.
            val style = w.style
            val notes = w.acidNotes
            val moved = if (notes != null && style != null && mood != null) WizardAcid.inScale(notes, StarterWizard.harmonyOf(style, mood)) else notes
            w.copy(mood = mood, acidNotes = moved)
        }
        val ref = mood?.let { SoundRef.MoodDemo(it) }
        if (ref == null) stopPreview() else if (_playing.value != ref && _preparing.value != ref) preview(ref)
    }

    /** Keeps the style's 303 line or leaves it out. */
    fun setAcidEnabled(enabled: Boolean) = _wizard.update { it.copy(acid = enabled) }

    /** A touch on 303 step [index]: the next note up the song's scale (a rest after the top one). */
    fun acidTapStep(index: Int) = editAcidNotes { p, h -> p.withStep(index, WizardAcid.nextNote(p.steps[index], h)) }

    /** A long touch on 303 step [index]: its accent, its slide, both, neither. */
    fun acidHoldStep(index: Int) = editAcidNotes { p, _ -> p.withStep(index, WizardAcid.nextMarks(p.steps[index])) }

    /** A new 303 line from the generator, at the density chosen, on the song's scale. */
    fun generateAcid() = editAcidNotes { p, h ->
        val feel = _wizard.value.styleId?.let { com.pocketstudio.model.AcidGenerator.Feel.forStyle(it) } ?: com.pocketstudio.model.AcidGenerator.Feel.CLASSIC
        WizardAcid.generate(p.copy(density = _wizard.value.acidDensity), h, feel = feel)
    }

    fun setAcidDensity(density: Float) = _wizard.update { it.copy(acidDensity = density.coerceIn(0f, 1f)) }

    /** The 303 line over one or two bars (a second bar starts as a copy of the first). */
    fun setAcidBars(bars: Int) = editAcidNotes { p, _ -> WizardAcid.withBars(p, bars) }

    /** Back to the style's own 303 line (the sound stays as set). */
    fun acidFromStyle() {
        _wizard.update { it.copy(acidNotes = null) }
        refreshAcidDemo()
    }

    /** One of the quick 303 sounds ([WizardAcid.SOUNDS]). */
    fun chooseAcidSound(label: String) {
        _wizard.update { w ->
            val sound = WizardAcid.sound(label, w.acidPattern?.sound ?: AcidSound()) ?: return@update w
            // A preset sets every knob again: the style's curves come back with it (review of L35).
            w.copy(acidSound = sound, acidSoundName = label, acidTurned = emptySet())
        }
        refreshAcidDemo()
    }

    /** Turns one of the 303's knobs (index as in [AcidSound.values]: 0 cutoff, 1 resonance). */
    fun setAcidKnob(index: Int, value: Float) {
        _wizard.update { w -> w.acidPattern?.let { w.copy(acidSound = it.sound.with(index, value), acidTurned = w.acidTurned + index) } ?: w }
        refreshAcidDemo()
    }

    private fun editAcidNotes(transform: (AcidPattern, com.pocketstudio.model.Harmony) -> AcidPattern) {
        _wizard.update { w ->
            val line = w.acidPattern ?: return@update w
            val harmony = w.acidHarmony ?: return@update w
            w.copy(acidNotes = transform(line, harmony).sanitized(), acid = true)
        }
        refreshAcidDemo()
    }

    /** The 303 heard with the beat (« Avec le rythme ») starts again with the change, still in a loop. */
    private fun refreshAcidDemo() {
        if (restartsOnEdit(_playing.value, _preparing.value)) startPreview(SoundRef.AcidDemo, waitMs = EDIT_SETTLE_MS)
    }

    fun setPartEnabled(part: StarterWizard.Part, enabled: Boolean) =
        _wizard.update { w -> w.parts[part]?.let { w.copy(parts = w.parts + (part to it.copy(enabled = enabled))) } ?: w }

    /** « Motifs de basse »: the bass plays [id]'s grid (null: the style's own line), heard with its sound at once. */
    fun chooseBassGrid(id: String?) {
        _wizard.update { it.copy(bassGrid = id) }
        val sound = _wizard.value.parts[StarterWizard.Part.Bass]?.sound ?: return
        val ref = gridPreview(sound)
        if (_preparing.value != ref) {
            stopPreview()
            preview(ref)
        }
    }

    /** Picks the part's sound and lets its first bar be heard. */
    fun choosePartSound(part: StarterWizard.Part, sound: StarterWizard.PartSound) {
        _wizard.update { w -> w.parts[part]?.let { w.copy(parts = w.parts + (part to it.copy(sound = sound, enabled = true, chosen = true))) } ?: w }
        val ref = SoundRef.Melodic(part, sound)
        // A second touch while it prepares waits for it; while it plays, it stops it.
        if (_preparing.value != ref) preview(ref)
    }

    fun next() {
        stopPreview()
        turnPage { _wizard.update { it.copy(step = (it.step + 1).coerceAtMost(it.lastStep)) } }
    }

    fun back() {
        stopPreview()
        turnPage { _wizard.update { it.copy(step = (it.step - 1).coerceAtLeast(0), error = null) } }
    }

    fun setRowEnabled(role: Role, enabled: Boolean) {
        editRow(role) { it.copy(enabled = enabled) }
        // The rumble rolls in the low end in the bass line's place (its tip says so): ticked, the
        // bass part goes off, or two low ends would play at once (it can be ticked back).
        if (role == Role.Rumble && enabled) setPartEnabled(StarterWizard.Part.Bass, false)
    }

    fun setCategory(role: Role, categoryId: String) {
        val category = soundCategories(role, _wizard.value.styleId, _packs.value.installed).firstOrNull { it.id == categoryId } ?: return
        editRow(role) { it.copy(category = categoryId, sound = category.options.firstOrNull(), chosen = true) }
    }

    /**
     * Picks the sound for the line and lets it be heard: alone, or, while the line is being heard
     * with the beat (« Avec le rythme »), with the beat again straight away with the new sound.
     */
    fun choose(role: Role, option: SoundOption) {
        editRow(role) { it.copy(sound = option, enabled = true, chosen = true) }
        val next = soundOnChoose(_playing.value ?: _preparing.value, role, option, _wizard.value.style)
        if (_preparing.value != next && _playing.value != next) preview(next)
    }

    private fun editRow(role: Role, transform: (WizardRow) -> WizardRow) =
        _wizard.update { w -> w.rows[role]?.let { w.copy(rows = w.rows + (role to transform(it))) } ?: w }

    // --- The assistant kept when the phone closes the app (C18-parcours-11) ----------------------

    /** The choices given back whose sounds wait for the packs to be read; null: nothing to give back. */
    private var restoring: WizardMemory? = null

    /** The rows and parts as [restoreSounds] last left them: one touched since is the user's, never overwritten. */
    private var restoredRows: Map<Role, WizardRow> = emptyMap()
    private var restoredParts: Map<StarterWizard.Part, PartRow> = emptyMap()

    private fun keepWizard(): Bundle {
        val w = _wizard.value
        if (!w.open) return Bundle()
        val installed = _packs.value.installed
        val early = restoring
        return WizardMemory(
            w,
            rows = w.rows.mapValues { (role, row) ->
                early?.rows?.get(role)?.takeIf { row == restoredRows[role] } ?: WizardMemory.Row(
                    row.enabled, row.chosen, row.category, row.sound?.name,
                    soundCategories(role, w.styleId, installed).firstOrNull { it.id == row.category }?.options?.indexOf(row.sound) ?: -1,
                )
            },
            parts = w.style?.let { style ->
                w.parts.mapValues { (part, row) ->
                    early?.parts?.get(part)?.takeIf { row == restoredParts[part] } ?: WizardMemory.Row(
                        row.enabled, row.chosen, "", row.sound.name, StarterWizard.soundsFor(part, style, installed).indexOf(row.sound),
                    )
                }
            }.orEmpty(),
        ).toBundle()
    }

    /** The assistant as it was when the phone closed the app: open on the same step, its sounds as soon as they are known. */
    private fun restoreWizard(kept: Bundle) {
        val memory = WizardMemory.from(kept) ?: return
        restoring = memory
        _wizard.value = memory.ui
        memory.ui.style?.let { style ->
            _wizard.update { w -> withStyle(w, style, emptyList()).copy(step = w.step, mood = w.mood, acid = w.acid, acidNotes = w.acidNotes, acidSound = w.acidSound,
                acidSoundName = w.acidSoundName, acidTurned = w.acidTurned, acidDensity = w.acidDensity, bassGrid = w.bassGrid) }
        }
        restoredRows = _wizard.value.rows
        restoredParts = _wizard.value.parts
        restoreSounds(last = false)
        refreshPacks()
    }

    /** Finds the kept sounds among those of the phone; [last]: the packs are read, what is still missing takes the style's own. */
    private fun restoreSounds(last: Boolean) {
        val memory = restoring ?: return
        val installed = _packs.value.installed
        _wizard.update { w ->
            val style = w.style ?: return@update w
            w.copy(
                rows = w.rows.mapValues { (role, row) ->
                    val kept = memory.rows[role]
                    if (kept == null || row != restoredRows[role]) return@mapValues row
                    val sound = soundCategories(role, w.styleId, installed).firstOrNull { it.id == kept.category }?.options?.let { kept.find(it, SoundOption::name) }
                    if (sound != null) WizardRow(kept.enabled, kept.category, sound, kept.chosen) else defaultRow(role, w.styleId, installed).copy(enabled = kept.enabled)
                },
                parts = w.parts.mapValues { (part, row) ->
                    val kept = memory.parts[part]
                    if (kept == null || row != restoredParts[part]) return@mapValues row
                    val sounds = StarterWizard.soundsFor(part, style, installed)
                    val sound = kept.find(sounds, StarterWizard.PartSound::name)
                    PartRow(kept.enabled, sound ?: sounds.first(), kept.chosen && sound != null)
                },
            )
        }
        restoredRows = _wizard.value.rows
        restoredParts = _wizard.value.parts
        if (last) restoring = null
    }

    /** After a download: lines and parts not picked by hand move to the style's sounds just downloaded. */
    private fun refreshWizardDefaults() {
        val installed = _packs.value.installed
        _wizard.update { w ->
            val style = w.style ?: return@update w
            w.copy(
                rows = w.rows.mapValues { (role, row) ->
                    val better = defaultRow(role, w.styleId, installed)
                    if (!row.chosen && better.category != row.category) better.copy(enabled = row.enabled) else row
                },
                parts = w.parts.mapValues { (part, row) ->
                    if (row.chosen) row else row.copy(sound = StarterWizard.soundsFor(part, style, installed).first())
                },
            )
        }
    }

    private fun defaultRow(role: Role, styleId: String?, installed: List<PackManifest>): WizardRow {
        val first = soundCategories(role, styleId, installed).first()
        // The built-in kit: the voice the style asks for (a shaker, a cowbell), else the one already
        // on that pad when it can play the line.
        val wanted = styleId?.let(StarterWizard::style)?.let(StarterWizard::withBody)?.lines?.firstOrNull { it.role == role }?.voice ?: role.lane
        val option = if (first.id == KIT_CATEGORY) first.options.firstOrNull { (it.ref as SoundRef.Kit).voice == wanted } ?: first.options.first()
        else first.options.first()
        return WizardRow(enabled = true, category = first.id, sound = option)
    }

    /**
     * Builds the song from the choices as they are now and hands it to [then] with its sounds
     * (file name in its folder → audio) and the guide that describes it, on the main thread; the
     * assistant stays "creating" until it is closed or [createFailed].
     */
    fun create(then: (Project, Map<String, Pcm>, List<com.pocketstudio.app.settings.GuidePage>) -> Unit) {
        val w = _wizard.value
        if (w.style == null || w.creating) return
        stopPreview()
        _wizard.update { it.copy(creating = true, error = null) }
        createJob = viewModelScope.launch {
            try {
                // Lot « tuto 5 » (Lucas, Sarah): a pack sound that cannot be read no longer blocks the
                // song: that line takes the built-in sound, and the new project says so.
                val replaced = mutableListOf<String>()
                val song = songFrom(w, replaced)
                if (song == null) {
                    _wizard.update { it.copy(creating = false, error = tr("Garde au moins une ligne pour commencer.")) }
                    return@launch
                }
                createdNotice = fallbackNotice(replaced)
                // The choices stay until the project is written (the caller closes the assistant then).
                then(song.project, song.files, song.guide)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _wizard.update { it.copy(creating = false, error = tr("Le morceau n'a pas pu être préparé (%s).", e.message ?: e.javaClass.simpleName)) }
            }
        }
    }

    /**
     * « Nouveau projet › Partir d'un style »: the whole song of [styleId] in one touch, exactly as
     * the assistant makes it with its advised choices (its lines and their sounds, its mood, its
     * parts, its 303, effects, automation and guide), without opening it. The downloaded packs are
     * read first as the assistant would see them; a pack sound that cannot be read gives way to
     * the built-in sounds. [then] as for [create]; [quick] says "creating" until [quickDone] or
     * [quickFailed].
     */
    fun quickCreate(styleId: String, then: (Project, Map<String, Pcm>, List<com.pocketstudio.app.settings.GuidePage>) -> Unit) {
        val style = StarterWizard.style(styleId) ?: return
        if (_quick.value.creating != null) return
        stopPreview()
        _quick.value = QuickUi(creating = styleId)
        viewModelScope.launch {
            try {
                val app = getApplication<Application>()
                val installed = withContext(Dispatchers.IO) { runCatching { PackStore.installed(app) }.getOrElse { _packs.value.installed } }
                _packs.update { it.copy(installed = installed) }
                val replaced = mutableListOf<String>()
                val song = try {
                    songFrom(withStyle(WizardUi(), style, installed), replaced)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (installed.isEmpty()) throw e
                    AppLog.add("Morceau en un geste : un son de pack illisible (${e.message}), sons intégrés à la place")
                    replaced.clear()
                    songFrom(withStyle(WizardUi(), style, emptyList()))
                } ?: throw IllegalStateException(tr("aucun son à jouer"))
                createdNotice = fallbackNotice(replaced)
                then(song.project, song.files, song.guide)
            } catch (e: CancellationException) {
                _quick.value = QuickUi()
                throw e
            } catch (e: Exception) {
                AppLog.add("Morceau en un geste impossible : ${e.javaClass.simpleName}")
                _quick.value = QuickUi(error = tr("Le morceau n'a pas pu être préparé (%s).", e.message ?: e.javaClass.simpleName))
            } catch (e: OutOfMemoryError) {
                AppLog.add("Morceau en un geste impossible : mémoire pleine")
                _quick.value = QuickUi(error = tr("Le morceau n'a pas pu être préparé (%s).", tr("mémoire pleine")))
            }
        }
    }

    /** The song made in one touch is written and opened. */
    fun quickDone() {
        _quick.value = QuickUi()
    }

    /** Writing the song made in one touch failed: said, to try again. */
    fun quickFailed(message: String) {
        _quick.value = QuickUi(error = message)
    }

    fun dismissQuickError() = _quick.update { it.copy(error = null) }

    /** The assistant on [style] with its advised choices: what "Choisir ce style" sets and the one-touch song uses. */
    private fun withStyle(w: WizardUi, style: StarterWizard.Style, installed: List<PackManifest>): WizardUi = w.copy(
        styleId = style.id, step = 1, rows = StarterWizard.withBody(style).lines.associate { it.role to defaultRow(it.role, style.id, installed).copy(enabled = !it.off) },
        mood = style.melody.mood,
        acidNotes = null, acidSound = null, acidSoundName = null, acidTurned = emptySet(), acidDensity = AcidPattern().density,
        // The recipe's parts on (the riddim's bass alone, no bass under the gabber's kick, the
        // acid styles' 303 alone); the others can be ticked on their step.
        parts = StarterWizard.Part.entries.associateWith { PartRow(it in StarterWizard.defaultParts(style), StarterWizard.soundsFor(it, style, installed).first()) },
        acid = true,
        error = null,
        bassGrid = null,
    )

    /** A song built by the assistant: the project, the sounds to store in its folder, its guide. */
    private class Song(val project: Project, val files: Map<String, Pcm>, val guide: List<com.pocketstudio.app.settings.GuidePage>)

    /**
     * What the new project says once open (a pack sound replaced by a built-in one), taken once by
     * the caller of [create] when it opens the song.
     */
    private var createdNotice: String? = null

    fun takeCreatedNotice(): String? = createdNotice.also { createdNotice = null }

    /** « Un son du pack « Drum & bass » n'a pas pu être lu (Kick 4)… », or null when nothing was replaced. */
    private fun fallbackNotice(replaced: List<String>): String? {
        if (replaced.isEmpty()) return null
        val packs = replaced.map { it.substringAfter(" · ", "").ifEmpty { tr("téléchargé") } }.distinct().joinToString(com.pocketstudio.model.i18n.listComma()) { packShown(it) }
        val names = replaced.map { it.substringBefore(" · ") }.distinct().joinToString(com.pocketstudio.model.i18n.listComma()) { soundShown(it) }
        return if (replaced.size == 1) tr("Un son du pack « %1\$s » n'a pas pu être lu (%2\$s) : ton morceau prend le son intégré à la place.", packs, names)
        else tr("Des sons du pack « %1\$s » n'ont pas pu être lus (%2\$s) : ton morceau prend les sons intégrés à la place.", packs, names)
    }

    /** The name of the downloaded pack [packId] (« Drum & bass »), for what is said. */
    private fun packName(packId: String): String = _packs.value.installed.firstOrNull { it.id == packId }?.name ?: packId

    /**
     * The song the choices [w] make (null: nothing would play); throws when a sound cannot be read.
     * With [replaced], a downloaded pack's sound that cannot be read (a file damaged or gone) gives
     * way to the line's built-in sound instead, and « sound · pack » is added there.
     */
    private suspend fun songFrom(w: WizardUi, replaced: MutableList<String>? = null): Song? {
        val style = w.style ?: return null
        val sounds = HashMap<Role, PadSample?>()
        val files = HashMap<String, Pcm>()
        // With its body (lot gr-l1b): the shaker it adds is a line like the others.
        for (line in StarterWizard.withBody(style).lines) {
            val row = w.rows[line.role] ?: continue
            var option = row.sound ?: continue
            if (!row.enabled) continue
            // The kit voice the pad already has needs no file (unless the line shapes it: the ride); nor does a
            // line the style gives a studio voice of the engine (its tuned kick, the rumble: S3).
            fun needsNoFile(ref: SoundRef) =
                ref is SoundRef.Kit && ((ref.voice == line.role.lane && !StarterWizard.shapesKit(line.role)) || StudioDrums.voiceFor(style, line.role, Harmony(style.melody.root)) != null)
            if (needsNoFile(option.ref)) {
                sounds[line.role] = null
                continue
            }
            var pcm = load(option.ref)
            val fromPack = (option.ref as? SoundRef.Pack)?.packId
            if (pcm == null && fromPack != null && replaced != null) {
                AppLog.add("Assistant : son de pack illisible (${option.name}), son intégré à la place")
                replaced += option.name.substringBefore(" · ") + " · " + packName(fromPack)
                option = defaultRow(line.role, style.id, emptyList()).sound ?: throw IllegalStateException(tr("un son n'a pas pu être lu, réessaie"))
                if (needsNoFile(option.ref)) {
                    sounds[line.role] = null
                    continue
                }
                pcm = load(option.ref)
            }
            val ref = option.ref
            if (pcm == null) throw IllegalStateException(tr("un son n'a pas pu être lu, réessaie"))
            val file = "${UUID.randomUUID().toString().take(12)}.wav"
            files[file] = pcm
            // V1-150: a sound of the app's is marked as the library marks it, to be said in the interface's language.
            val named = option.name.substringBefore(" · ")
            val sample = PadSample(file, if (ref is SoundRef.Mine) named.takeWhole(40) else com.pocketstudio.model.DefaultNames.ofLibrary(named.takeWhole(39)))
            sounds[line.role] = if (ref is SoundRef.Kit) StarterWizard.kitShaped(line.role, sample) else sample
        }
        if (sounds.isEmpty() && (w.mood == null || w.parts.values.none { it.enabled })) return null
        val chosen = if (w.mood == null) emptyMap() else w.parts.filterValues { it.enabled }.mapValues { it.value.sound }
        // Pack sounds and kit voices played across the keys: copied into the project, set on their own note.
        val parts = chosen.mapValues { (part, chosenSound) ->
            var sound = chosenSound
            if (sound.packFile == null && sound.kitVoice == null) return@mapValues sound
            var read = packPartSound(sound)
            val fromPack = sound.packFile?.first
            if (read == null && fromPack != null && replaced != null) {
                AppLog.add("Assistant : son de pack illisible (${sound.name}), son intégré à la place")
                // Audit ultra tour 0 (seat a): a part's sound is already named « Basse 1 · Roland Juno-106 »: the pack once.
                replaced += sound.name.substringBefore(" · ") + " · " + packName(fromPack)
                sound = StarterWizard.soundsFor(part, style, emptyList()).first()
                if (sound.packFile == null && sound.kitVoice == null) return@mapValues sound
                read = packPartSound(sound)
            }
            val (pcm, root) = read ?: throw IllegalStateException(tr("un son n'a pas pu être lu, réessaie"))
            val file = "${UUID.randomUUID().toString().take(12)}.wav"
            files[file] = pcm
            sound.copy(sampled = sound.sampled!!.copy(file = file, root = root ?: 60f))
        }
        AppLog.add("Assistant : morceau ${style.name}, ${sounds.size} lignes, ${parts.size} pistes mélodiques")
        // Its live pads are prepared once it is open and its sounds loaded (RhythmViewModel.fillLivePads).
        val extras = bodyExtras(style, sounds, files)
        val project = StarterWizard.build(songStyle(w, style), sounds, w.mood, parts, acid = w.acidPlays, chosenAcid = w.acidPattern, extras = extras).copy(livePadsPending = true)
        // The song's 303 cutoff follows a curve (acid styles): the guide says how to take it over.
        val guide = songGuide(
            style.name, w.plan, inKey = w.mood != null, song = songSummary(style, w.plan), acid = w.acidPlays,
            acidMoves = 0 in project.automatedAcidKnobs,
            sweeps = StarterWizard.hasSweeps(project),
        )
        return Song(project, files, guide)
    }

    /**
     * What a format v2 style plays besides its lines, read from the phone (lot gr-l1b): each layer's
     * sound ([StarterWizard.layerLanes]), the loop, the vocal chop and the transition's hit, their
     * audio added to [files]. What is not downloaded or cannot be read is left out: the song plays without it.
     */
    private suspend fun bodyExtras(style: StarterWizard.Style, sounds: Map<Role, PadSample?>, files: HashMap<String, Pcm>): StarterWizard.Extras {
        val installed = _packs.value.installed
        suspend fun read(source: com.pocketstudio.model.PackRefs.Source?): Pcm? = when (source) {
            is com.pocketstudio.model.PackRefs.Source.Kit -> kitVoice(source.voice)
            is com.pocketstudio.model.PackRefs.Source.Pack -> load(SoundRef.Pack(source.packId, source.sound))
            null -> null
        }
        fun keep(pcm: Pcm, name: String): PadSample {
            val file = "${UUID.randomUUID().toString().take(12)}.wav"
            files[file] = pcm
            return PadSample(file, name.takeWhole(40))
        }
        val layers = HashMap<Int, PadSample>()
        for ((role, spec, lane) in StarterWizard.layerLanes(style)) {
            if (role !in sounds) continue
            val pcm = read(com.pocketstudio.model.PackRefs.layer(spec, role, installed)) ?: continue
            // S-t17sons-3: saved in French, as every name of the app's: the pad says it in the language of the day.
            layers[lane] = keep(pcm, "${role.title.takeWhole(38)} +")
        }
        val loop = style.loop?.let { spec ->
            val found = com.pocketstudio.model.PackRefs.resolve("${spec.pack}:${spec.sound}", installed) ?: return@let null
            val pcm = load(SoundRef.Pack(found.packId, found.sound)) ?: return@let null
            val file = "${UUID.randomUUID().toString().take(12)}.wav"
            files[file] = pcm
            val bpm = installed.firstOrNull { it.id == found.packId }?.bpm ?: 0.0
            StarterWizard.LoopSound(file, found.sound.name.takeWhole(40), pcm.data.size.toDouble() / pcm.channels / pcm.sampleRate, bpm)
        }
        val vocal = style.vocalSample?.let { ref ->
            val found = com.pocketstudio.model.PackRefs.resolve(ref, installed) ?: return@let null
            val chop = StarterWizard.PartSound(found.sound.name.takeWhole(40), sampled = com.pocketstudio.model.SampledPatch(file = StarterWizard.PACK_FILE + found.packId + "/" + found.sound.file))
            val (pcm, root) = packPartSound(chop) ?: return@let null
            val file = "${UUID.randomUUID().toString().take(12)}.wav"
            files[file] = pcm
            chop.copy(sampled = chop.sampled!!.copy(file = file, name = chop.name, root = root ?: 60f))
        }
        val transition = if (!style.body && style.mix == null) null else StarterWizard.transitionLane(style)?.let {
            read(com.pocketstudio.model.PackRefs.impact(installed)) ?: partySound("impact")
        }?.let { keep(it, "Impact") }
        return StarterWizard.Extras(layers, loop, vocal, transition)
    }

    init {
        handle?.let { h ->
            h.get<Bundle>(WIZARD_KEY)?.let(::restoreWizard)
            h.setSavedStateProvider(WIZARD_KEY) { keepWizard() }
        }
    }

    override fun onCleared() {
        if (listening) runCatching { getApplication<Application>().unregisterReceiver(unplugged) }
        player.stop()
        cancelled.values.forEach { it.set(true) }
    }

    companion object {
        /** The assistant in the phone's saved state. */
        private const val WIZARD_KEY = "wizard"
        /** A preview this short (2 s of stereo) is brought to its level on the spot. */
        private const val SHORT_PREVIEW_SAMPLES = 2 * 2 * OfflineExport.SAMPLE_RATE
        private const val KIT_FRAMES = OfflineExport.SAMPLE_RATE * 3L / 2
        /** Bars of a style heard on its card (a few seconds). */
        private const val STYLE_DEMO_BARS = 4
        private const val DEMO_BARS = 8

        /** Edits of the 303 in a row (a knob turned) wait this long before the loop is rendered again. */
        private const val EDIT_SETTLE_MS = 250L

        /**
         * One loop of exactly [frames] frames from a stereo render that rings on after them: the
         * ringing end is laid over the start, as it sounds when the loop goes round.
         */
        fun loopOf(stereo: FloatArray, frames: Long): FloatArray {
            val n = (frames * 2).coerceAtMost(stereo.size.toLong()).toInt().coerceAtLeast(2)
            val out = stereo.copyOf(n)
            for (i in n until stereo.size) out[(i - n) % n] += stereo[i]
            return out
        }

        /** Drops the silent end of a render (keeps 20 ms after the last audible frame). */
        fun trimSilence(stereo: FloatArray): FloatArray {
            var last = stereo.size / 2 - 1
            while (last > 0 && abs(stereo[last * 2]) < 1e-4f && abs(stereo[last * 2 + 1]) < 1e-4f) last--
            val keep = ((last + 1 + OfflineExport.SAMPLE_RATE / 50) * 2).coerceAtMost(stereo.size).coerceAtLeast(2)
            return stereo.copyOf(keep)
        }
    }
}

/**
 * What to play when the sound [option] is picked for line [role]: the line with the beat again
 * when that is what is being heard ([current]), else the sound alone.
 */
internal fun soundOnChoose(current: SoundRef?, role: Role, option: SoundOption, style: StarterWizard.Style? = null): SoundRef = when {
    current is SoundRef.LineDemo && current.role == role -> SoundRef.LineDemo(role, option)
    // Heard as the song will play it (the Acidcore kick through its distortion), not clean.
    style != null && StarterWizard.lineHasEffects(style, role) -> SoundRef.LineSound(role, option)
    else -> option.ref
}

/** The tile of [option] on line [role] is the one heard ([playing]): alone, or through its line's effects. */
internal fun tileHeard(playing: SoundRef?, role: Role, option: SoundOption): Boolean =
    playing == option.ref || playing == SoundRef.LineSound(role, option)

/** Excerpts that go round until stopped: a drum line with the beat, the 303 with the beat. */
/**
 * What ▶ really plays for [ref]: a part of the assistant on a multizone instrument (phase 38)
 * plays that instrument's own preview (the downloaded pack's, else the catalogue's), not the synth
 * sound that stands in for it in a private engine; anything else plays itself.
 */
/**
 * What « Motifs de basse » plays when a grid is touched: the bass on its grid with the beat. A
 * multizone instrument's own preview is one sample, not a line: the grid is heard on the sound that
 * stands in for it in a private engine (its [StarterWizard.PartSound.synth]); a pack sound (sampled)
 * plays the grid itself.
 */
internal fun gridPreview(sound: StarterWizard.PartSound): SoundRef.Melodic =
    SoundRef.Melodic(StarterWizard.Part.Bass, if (sound.multi != null) sound.copy(multi = null) else sound)

internal fun previewSource(ref: SoundRef): SoundRef =
    (ref as? SoundRef.Melodic)?.sound?.multi?.pack?.let { SoundRef.Instrument(it) } ?: ref

internal fun loops(ref: SoundRef): Boolean = ref is SoundRef.LineDemo || ref == SoundRef.AcidDemo

/** An edit of the 303 restarts what is heard when it is the 303 with the beat ([playing] or being [preparing]). */
internal fun restartsOnEdit(playing: SoundRef?, preparing: SoundRef?): Boolean =
    playing == SoundRef.AcidDemo || preparing == SoundRef.AcidDemo

/** « 3 packs installés », singular for one. */
internal fun packsInstalled(n: Int): String = trCount(n, "1 pack installé", "%d packs installés")

/** The style the song is built from, as the assistant left it (REV-106). */
internal fun songStyle(w: WizardUi, style: StarterWizard.Style): StarterWizard.Style {
    val acid = style.melody.acid ?: return style
    if (w.acidTurned.isEmpty()) return style
    // A knob turned on the 303 step stays where the finger left it: its curve along the song goes.
    return style.copy(melody = style.melody.copy(acid = acid.copy(moves = acid.moves.filter { it.param !in w.acidTurned })))
}
