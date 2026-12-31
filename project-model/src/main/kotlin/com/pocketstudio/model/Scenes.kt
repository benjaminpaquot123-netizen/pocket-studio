package com.pocketstudio.model

import com.pocketstudio.model.i18n.tr
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * One scene of the session: the drum pattern, the acid line's notes and the piano roll.
 * Pad sounds and the acid sound and root stay global (the same kit and 303 play every scene).
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class Scene(
    val name: String = "A",
    val drums: DrumPattern = DrumPattern(),
    val acid: AcidPattern = AcidPattern(),
    val synthNotes: NoteClip = NoteClip(),
    /** The notes of the added instrument tracks in this scene, by track id. */
    val trackNotes: Map<Int, NoteClip> = emptyMap(),
    /** The song section this scene stands for, named by the user ("Refrain"); empty: just its letter. */
    val label: String = "",
    /**
     * Phase 37, « Accords du morceau »: the scene's chords, one per bar, as degrees (0 = I .. 6 =
     * VII) of the project's key ([Project.harmony], [ChordTrack]). Empty: none written (they are
     * guessed from the notes when shown). Left out of the file when empty.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val chords: List<Int> = emptyList(),
    /**
     * The notes (and their chords) the changes of [chords] started from, by track id ([ChordTrack.ACID], [ChordTrack.PAD_808]
     * too): each change is made from there, so the first chords again give the first notes again (C18-rythme-411). Only a
     * memory: one that no longer gives the notes of its track (written over since) counts for nothing. Left out when empty.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val chordStarts: Map<Int, ChordStart> = emptyMap(),
    /**
     * In a one-bar « Fill » or « Crash » copy: the steps, by pad, where the part it was made from has just come to what the
     * copy holds of its own (the snare a fill leaves out, then removed from the part too). They agree without the copy
     * following: the part's next edit there leaves it alone (C18-rythme-409, [withEditsInBarCopies]). Left out when empty.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val ownHits: Map<Int, List<Int>> = emptyMap(),
) {
    /** Steps the scene lasts before it loops in 4/4: its longest part, rounded up to whole bars. */
    val steps: Int get() = stepsFor(16)

    /** The same with bars of [stepsPerBar] sixteenths (time signature). */
    fun stepsFor(stepsPerBar: Int): Int = (longest + stepsPerBar - 1) / stepsPerBar * stepsPerBar

    /** Steps of its longest part. */
    private val longest: Int get() = maxOf(drums.steps, acid.length, synthNotes.steps, trackNotes.values.maxOfOrNull { it.steps } ?: 0)

    /** The loop of a track without notes here, [steps] long elsewhere: never longer than the scene, which it would lengthen (C18-rythme-139). */
    internal fun emptyClip(steps: Int): NoteClip = NoteClip(steps = NoteClip.loopSteps(minOf(steps, longest)))

    val isEmpty: Boolean get() = drums.lanes.all { lane -> lane.hits.keys.none { it < drums.steps } } &&
        acid.steps.take(acid.length.coerceAtLeast(0)).none { it.gate } && synthNotes.notes.isEmpty() && trackNotes.values.all { it.notes.isEmpty() } &&
        chords.isEmpty()

    companion object {
        const val MAX = 24
        val NAMES = List(MAX) { ('A' + it).toString() }

        /** How many scene slots the session grid can show. */
        val GRID_SIZES = listOf(8, 16, 24)

        /** Section names offered when naming a scene. */
        val SECTIONS = listOf("Intro", "Couplet", "Pré-refrain", "Refrain", "Post-refrain", "Pont", "Groove", "Montée", "Faux drop", "Break", "Drop", "Fin", "Fill")

        /** Names the assistant gives its one-bar drum scenes besides « Fill » (translated, not offered as sections). */
        val DRUM_LABELS = listOf("Crash")

        /** The suffix of a scene the part sheet's « Énergie 4 » makes: the part's drums with an extra layer ("Drop +"). */
        const val ENERGY_SUFFIX = " +"

        /**
         * A scene label as shown: a section name ("Refrain", or a copy's "Refrain 2", or the fuller
         * "Refrain +" of Énergie 4, a course's "Drop B") in the interface's language; any other name the user typed
         * stays as it is. The label is saved in French so a project reads the same in every language.
         */
        fun shownLabel(label: String): String {
            if (label in SECTIONS || label in DRUM_LABELS) return sectionName(label)
            if (label.endsWith(ENERGY_SUFFIX)) return shownLabel(label.removeSuffix(ENERGY_SUFFIX)) + ENERGY_SUFFIX
            // « Énergie » 2's « Drop 808 », « Drop 2 808 », « Crash 808 »: the part's name in the language, 808 as it is.
            val under808 = label.removeSuffix(PartIntents.BASS_808_SUFFIX)
            if (under808 != label && !under808.endsWith(PartIntents.BASS_808_SUFFIX)) return shownLabel(under808) + PartIntents.BASS_808_SUFFIX
            // « Refrain 2 », and a course's « Drop B » (tour 9, F074: the Korean consigne says « 드롭 B »).
            val numbered = Regex("""^(.+) (\d+|[A-Z])$""").matchEntire(label) ?: return label
            val (section, n) = numbered.destructured
            return if (section in SECTIONS) "${sectionName(section)} $n" else label
        }

        /**
         * A section's name in the interface's language. « Fin » the part has a word of its own
         * (Japanese エンディング, as « Ajouter une fin » says), « Fin » the end of a sound or a take
         * keeps its own (終了); French says « Fin » for both.
         */
        fun sectionName(section: String): String =
            if (section == "Fin") tr("Fin (partie)").takeUnless { it == "Fin (partie)" } ?: section else tr(section)

        const val MAX_LABEL = 20
    }
}

/** The section name of scene [index] ("Refrain"), or "" when it has none. */
fun Project.sceneLabel(index: Int): String = allScenes.getOrNull(index)?.label.orEmpty()

/** How a scene is shown: "A · Refrain", or just "A" without a section name. */
fun Project.sceneTitle(index: Int): String {
    val letter = Scene.NAMES.getOrElse(index) { "?" }
    return sceneLabel(index).takeIf { it.isNotBlank() }?.let { "$letter · ${Scene.shownLabel(it)}" } ?: letter
}

/** Names scene [index] after a song section (blank: back to its letter alone). */
fun Project.renameScene(index: Int, label: String): Project {
    val synced = syncScenes()
    val all = synced.allScenes
    if (index !in all.indices) return synced
    val clean = label.replace(Regex("\\s+"), " ").trim().take(Scene.MAX_LABEL)
    return synced.copy(scenes = all.mapIndexed { i, s -> if (i == index) s.copy(label = clean) else s }).syncScenes()
}

/**
 * One line of the song: play [scene] [repeats] times. [muted]: tracks silent in this part (the
 * timeline): "drums", "acid", "inst:<id>" (instrument track), "audio:<id>" (audio track).
 *
 * A part written from the live grid (« Enregistrer la performance ») can mix scenes: [play] gives
 * the tracks that play another scene than [scene] (track key to scene), [from] the bars each
 * track had already played of its part when this one begins (it carries on rather than starting
 * over), and [bars] the part's own length (then [repeats] is 1). All three are left out of the
 * file when unused: songs made by hand are saved as before.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class SongPart(
    val scene: Int = 0,
    val repeats: Int = 1,
    val muted: Set<String> = emptySet(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val play: Map<String, Int> = emptyMap(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val from: Map<String, Int> = emptyMap(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val bars: Int? = null,
) {
    fun plays(key: String) = key !in muted

    /** Whether line [key] of the song's drawing is lit here: a stem of the remix goes dark with the remix's own column. */
    fun shows(key: String): Boolean = plays(key) && (Remix.stemOfKey(key) == null || plays(REMIX))

    /** The scene track [key] plays in this part. */
    fun sceneFor(key: String): Int = play[key] ?: scene

    /** Bars track [key] had already played of its part when this one begins (0: from its start). */
    fun fromBars(key: String): Int = from[key] ?: 0

    /** Some track plays another scene, or carries on (« mélange » on the timeline). */
    val mixed: Boolean get() = play.isNotEmpty() || from.isNotEmpty()

    /** Track [copy] playing here as track [model] does: silent or not, its scene, its first bar (C18-rythme-97). */
    internal fun withTrackCopied(model: Int, copy: Int): SongPart {
        val from = inst(model)
        val to = inst(copy)
        return copy(
            muted = if (from in muted) muted + to else muted - to,
            play = play[from]?.let { play + (to to it) } ?: (play - to),
            from = this.from[from]?.let { this.from + (to to it) } ?: (this.from - to),
        )
    }

    /** In range for a song of [scenes] scenes whose parts can mute [keys] (and the remix, when [remix] is loaded). */
    internal fun sanitized(keys: List<String>, scenes: Int, remix: Boolean = false): SongPart {
        val length = bars?.coerceIn(1, MAX_BARS)
        return copy(
            repeats = if (length != null) 1 else repeats.coerceIn(1, MAX_REPEATS),
            muted = muted.filter { it in keys || (remix && it == REMIX) }.toSet(),
            // Lot D2: the remix too (a passage of the song in a brick's remix cell, from a take).
            play = play.filter { (k, s) -> (k in keys || (remix && k == REMIX)) && s in 0 until scenes && s != scene },
            from = from.filter { (k, b) -> (k in keys || (remix && k == REMIX)) && b > 0 }.mapValues { it.value.coerceAtMost(MAX_FROM) },
            bars = length,
        )
    }

    companion object {
        const val DRUMS = "drums"
        const val ACID = "acid"
        /** The remix (a separated song played along): a column of the live grid. */
        const val REMIX = "remix"
        fun inst(id: Int) = "inst:$id"
        fun audio(id: Int) = "audio:$id"

        const val MAX_REPEATS = 16
        const val MAX_PARTS = 128
        /** The longest part with its own length, in bars. */
        const val MAX_BARS = 256
        /** Bars a track can have played already (whole loops are taken off before: it stays small). */
        const val MAX_FROM = 1024
    }
}

/** The scene being edited and played is mirrored in the project's own drums / acid / notes. */
fun Project.currentSceneContent(): Scene =
    Scene(Scene.NAMES.getOrElse(scene) { "?" }, drums, acid, synthNotes, tracks.associate { it.id to it.notes }, chords = ChordTrack.clean(scenes.getOrNull(scene)?.chords.orEmpty()),
        chordStarts = ChordTrack.startsOf(scenes.getOrNull(scene)?.chordStarts.orEmpty(), tracks.mapTo(HashSet()) { it.id }),
        ownHits = cleanOwnHits(scenes.getOrNull(scene)?.ownHits.orEmpty()))

/** [Scene.ownHits] with only pads and steps that exist; itself when nothing needed it. */
private fun cleanOwnHits(own: Map<Int, List<Int>>): Map<Int, List<Int>> {
    val steps = 0 until DrumPattern.MAX_STEPS
    if (own.all { (pad, at) -> pad in 0 until DrumPattern.PAD_COUNT && at.isNotEmpty() && at.all { it in steps } }) return own
    return own.filterKeys { it in 0 until DrumPattern.PAD_COUNT }.mapValues { (_, at) -> at.filter { it in steps } }.filterValues { it.isNotEmpty() }
}

/**
 * An empty scene added to this project: one bar of its time signature in every loop. Every scene made from nothing is this
 * one: a plain [Scene] is 16 steps long, two bars in 3/4 (C18-rythme-174).
 */
fun Project.newScene(): Scene = stepsPerBar.let { bar ->
    Scene(drums = DrumPattern(steps = bar), acid = AcidPattern(length = bar), synthNotes = NoteClip(steps = bar))
}

/** All scenes, the current one included (a project that never used scenes has just one). */
val Project.allScenes: List<Scene> get() = scenes.ifEmpty { listOf(currentSceneContent()) }

/**
 * Keeps [Project.scenes] in step with the current content (called by [Project.sanitized]).
 * A project with a single scene keeps an empty list: older files stay byte-for-byte the same.
 * A Remix passage always has its scene (V1-004): one tidied away (empty, unnamed) while its passage
 * moved with it, or in a file saved so, comes back; without it the cell read « vide » and did not play.
 */
internal fun Project.syncScenes(): Project {
    val held = remix.cells.filter { it.scene < Scene.MAX }.maxOfOrNull { it.scene + 1 } ?: 0
    if (scenes.isEmpty() && held <= 1) return copy(scene = 0, song = song.filter { it.scene == 0 }.take(SongPart.MAX_PARTS).map { it.sanitized(partKeys, 1, remix.setId != null) })
    val base = allScenes
    val index = scene.coerceIn(0, base.size.coerceAtMost(Scene.MAX) - 1)
    // Every other scene is cleaned too (a damaged or hand-edited file: a loop of 0 steps would hang
    // the MIDI export, an acid length of -1 crash the live grid). The current one is mirrored below.
    val trackIds = tracks.mapTo(HashSet()) { it.id }
    val all = base.take(Scene.MAX).mapIndexed { i, s -> if (i == index) s else s.cleaned(trackIds) } +
        List((held - base.size).coerceAtLeast(0)) { newScene() }
    // Empty scenes at the end go when nothing uses them (a tap on a far slot leaves no trail of them).
    val used = scenesInUse()
    var size = all.size
    // A slot only tapped has the lengths a fresh one gets (switchScene); one whose length the user changed stays.
    fun tappedAs(fresh: Scene, s: Scene) = s.drums.steps == fresh.drums.steps && s.acid.length == fresh.acid.length &&
        s.synthNotes.steps == fresh.synthNotes.steps &&
        s.trackNotes.all { (id, clip) -> clip.steps == fresh.synthNotes.steps || clip.steps == tracks.firstOrNull { it.id == id }?.notes?.steps }
    // An older version made it 16 steps in every time signature.
    fun tapped(s: Scene) = tappedAs(newScene(), s) || (16 % stepsPerBar != 0 && tappedAs(Scene(), s))
    while (size - 1 > index && all[size - 1].isEmpty && all[size - 1].label.isBlank() && size - 1 !in used && tapped(all[size - 1])) size--
    val list = if (index == scene) withEditsInBarCopies(all.take(size), index, base[index].drums, drums) else all.take(size)
    return copy(
        scene = index,
        scenes = list.mapIndexed { i, s ->
            if (i == index) currentSceneContent().copy(name = Scene.NAMES[i], label = s.label)
            else if (s.name == Scene.NAMES[i]) s else s.copy(name = Scene.NAMES[i])
        },
        song = song.filter { it.scene in list.indices }.take(SongPart.MAX_PARTS).map { it.sanitized(partKeys, list.size, remix.setId != null) },
    )
}

/**
 * The hits just written in scene [index] ([before] → [after], its drums) also go to the one-bar
 * « Crash » and « Fill » scenes the song plays for one of its bars ([DrumArrangement], [fillAtEnd]):
 * those are copies of that bar made when the song was built, and a pad put in the Drop afterwards
 * (a phrase of a song's voice) was heard in the Drop looped but not on the Drop's first and last
 * bars of the song, nor in its export (remix lot 1, Mehdi). A step changes in a copy only where
 * the copy still agrees with what the scene had there: its crash and its fill stay theirs. Agreeing
 * because the scene came to what the copy holds of its own is not that ([Scene.ownHits]).
 * [scenes] itself when nothing changes.
 */
private fun Project.withEditsInBarCopies(scenes: List<Scene>, index: Int, before: DrumPattern, after: DrumPattern): List<Scene> {
    if (before === after || before.steps != after.steps || song.isEmpty()) return scenes
    val changed = after.lanes.indices.filter { i ->
        val b = before.lanes.getOrNull(i)
        val a = after.lanes[i]
        // A pad with its own loop (a polyrhythm) has no bar of the scene's loop to follow.
        b != null && b.hits != a.hits && b.length == 0 && a.length == 0
    }.toSet()
    if (changed.isEmpty()) return scenes
    val spb = stepsPerBar
    val loopBars = (after.steps / spb).coerceAtLeast(1)
    // Each copy and the bar of the scene's loop it stands for (the other tracks carry on from there).
    val copies = song.mapNotNull { part ->
        val copy = part.play[SongPart.DRUMS]?.takeIf { part.scene == index && it != index } ?: return@mapNotNull null
        val s = scenes.getOrNull(copy) ?: return@mapNotNull null
        if ((s.label != DrumArrangement.CRASH_LABEL && s.label != PartIntents.FILL_LABEL) || s.drums.steps != spb) return@mapNotNull null
        val bar = (part.from.filterKeys { it != SongPart.DRUMS }.values.maxOrNull() ?: 0) % loopBars
        copy to bar
    }.distinct()
    if (copies.isEmpty()) return scenes
    val out = scenes.toMutableList()
    for ((copy, bar) in copies) {
        val drums = out[copy].drums
        val first = bar * spb
        val own = out[copy].ownHits.toMutableMap()
        val lanes = drums.lanes.mapIndexed { i, lane ->
            if (i !in changed) return@mapIndexed lane
            val mine = own[i].orEmpty().toSortedSet()
            val was = before.lanes[i].hits
            val now = after.lanes[i].hits
            var hits = lane.hits
            for (step in first until first + spb) {
                val old = was[step]
                val new = now[step]
                val at = step - first
                if (old == new) continue
                val held = lane.hits[at]
                if (held == old && at !in mine) hits = if (new == null) hits - at else hits + (at to new)
                else if (held == new) mine += at
                else mine -= at
            }
            if (mine.isEmpty()) own -= i else own[i] = mine.toList()
            if (hits == lane.hits) lane else lane.copy(hits = hits)
        }
        if (lanes != drums.lanes || own != out[copy].ownHits) out[copy] = out[copy].copy(drums = drums.copy(lanes = lanes), ownHits = own)
    }
    return out
}

/**
 * This scene (not the current one) with its loops in range and only the notes of tracks [trackIds];
 * itself when nothing needed it (each clean part returns itself: an edit stays cheap).
 */
private fun Scene.cleaned(trackIds: Set<Int>): Scene {
    return cleanedFor(trackIds)
}

/** [cleaned], for a song version's scenes ([SongVersion.sanitized]). */
internal fun Scene.cleanedFor(trackIds: Set<Int>): Scene {
    val d = drums.sanitized()
    val a = acid.sanitized()
    val n = synthNotes.sanitized()
    val t = if (trackNotes.all { (id, clip) -> id in trackIds && clip.sanitized() === clip }) trackNotes
    else trackNotes.filterKeys { it in trackIds }.mapValues { it.value.sanitized() }
    val c = ChordTrack.clean(chords)
    val m = ChordTrack.startsOf(chordStarts, trackIds)
    val o = cleanOwnHits(ownHits)
    return if (d === drums && a === acid && n === synthNotes && t === trackNotes && c === chords && m === chordStarts && o === ownHits) this
    else copy(drums = d, acid = a, synthNotes = n, trackNotes = t, chords = c, chordStarts = m, ownHits = o)
}

/** Makes [index] the current scene (adding empty scenes up to it if needed). */
fun Project.switchScene(index: Int): Project {
    val synced = syncScenes()
    if (index !in 0 until Scene.MAX) return synced
    val existing = synced.allScenes
    return synced.showing(existing + List((index + 1 - existing.size).coerceAtLeast(0)) { newScene() }, index)
}

/**
 * The project with the scenes [list] (already in step: no current content to save first),
 * scene [index] shown and mirrored in drums / acid / notes.
 */
internal fun Project.showing(list: List<Scene>, index: Int): Project {
    val target = list[index]
    return copy(
        scenes = list,
        scene = index,
        // Pad sounds and the 303's sound and root are shared by all scenes: only the notes change.
        drums = target.drums.copy(lanes = target.drums.lanes.mapIndexed { i, l -> l.copy(sample = drums.lanes.getOrNull(i)?.sample, pan = drums.lanes.getOrNull(i)?.pan ?: 0f) }),
        acid = acid.copy(length = target.acid.length, steps = target.acid.steps, locked = target.acid.locked),
        synthNotes = target.synthNotes,
        tracks = tracks.map { t -> t.copy(notes = target.trackNotes[t.id] ?: target.emptyClip(t.notes.steps)) },
    ).syncScenes()
}

/**
 * Where scene [index] is once scene [from] was dropped on slot [to]: [from] goes to [to]; with
 * [replace] the scene at [to] is overwritten (what pointed at [to] stays there and now plays the
 * scene moved), else the two swap places (dropping on an empty slot is a swap with nothing).
 */
fun sceneIndexAfterMove(index: Int, from: Int, to: Int, replace: Boolean): Int = when (index) {
    from -> to
    to -> if (replace) to else from
    else -> index
}

/**
 * The way back of [sceneIndexAfterMove] (undoing the move): what is at [index] after the move came
 * from there. A swap is its own way back; after a replace, slot [to] holds the scene from [from].
 */
fun sceneIndexBeforeMove(index: Int, from: Int, to: Int, replace: Boolean): Int = when (index) {
    to -> from
    from -> if (replace) from else to
    else -> index
}

/** A scene move, as an undo step's tag: undoing or redoing it, what plays follows its scene. */
data class SceneMove(val from: Int, val to: Int, val replace: Boolean) {
    fun forward(index: Int) = sceneIndexAfterMove(index, from, to, replace)
    fun back(index: Int) = sceneIndexBeforeMove(index, from, to, replace)
}

/**
 * Scene [from] dragged onto slot [to] (one edit, see [sceneIndexAfterMove]). Everything that
 * names a scene by its place follows: the song's parts (the song sounds the same after a swap),
 * per-scene automation, scene audio clips, the effects that play in some scenes only, and the
 * scene shown (it follows its content). With [replace], the scene at [to] and what was its own
 * are gone: its automation and its audio takes (they would otherwise play over the scene moved
 * there); Annuler brings them back.
 */
fun Project.moveScene(from: Int, to: Int, replace: Boolean = false): Project {
    if (from == to || from !in 0 until Scene.MAX || to !in 0 until Scene.MAX) return this
    val synced = syncScenes()
    val existing = synced.allScenes
    if (from !in existing.indices) return synced
    val list = (existing + List((to + 1 - existing.size).coerceAtLeast(0)) { newScene() }).toMutableList()
    val moving = list[from]
    list[from] = if (replace) newScene() else list[to]
    list[to] = moving
    val map = { i: Int -> sceneIndexAfterMove(i, from, to, replace) }
    fun AudioClip.moved() = copy(scene = scene?.let(map))
    // With replace, the takes of the scene replaced go with it.
    fun AudioClip?.kept() = this?.takeIf { !(replace && it.scene == to) }?.moved()
    return synced.copy(
        song = synced.song.map { part -> part.copy(scene = map(part.scene), play = part.play.mapValues { map(it.value) }) },
        automation = synced.automation.map { lane ->
            lane.copy(sceneValues = lane.sceneValues.filterKeys { !(replace && it == to) }.mapKeys { map(it.key) })
        },
        audioTracks = synced.audioTracks.map { t -> t.copy(clip = t.clip.kept(), previous = t.previous.kept(), older = t.older.mapNotNull { it.kept() }) },
        // With replace, slot [to] now is scene [from]: an effect plays there exactly when it played in
        // [from]. One that played only in the scene replaced plays nowhere (kept, and the box says so).
        mixer = synced.mixer.mapInserts { ins ->
            ins.scenes?.let { set -> ins.copy(scenes = set.filter { !(replace && it == to) }.map(map).sorted().toSet()) } ?: ins
        },
        metreBefore = synced.metreBefore.movedBy { i -> map(i).takeIf { !(replace && i == to) } },
    ).showing(list, map(synced.scene))
}

/**
 * Empty scene [index] taken out (REV-73): the scenes after it close up and everything that names
 * them follows. Null when it is not empty, is the only one, or something still uses it.
 */
fun Project.removeEmptyScene(index: Int): Project? {
    val synced = syncScenes()
    val count = synced.allScenes.size
    if (count < 2 || index !in 0 until count || !synced.allScenes[index].isEmpty || index in synced.scenesInUse()) return null
    // One swap at a time carries it to the end: each swap renames what names the scenes it passes.
    // The scene shown stays shown; if it is the one going, the one before it takes its place.
    val shown = synced.scene.let { if (it < index) it else (it - 1).coerceAtLeast(0) }
    var p = synced
    for (i in index until count - 1) p = p.moveScene(i, i + 1)
    // A swap's own tidy-up may already have dropped it (empty, unnamed, last): never take a full scene instead.
    val list = p.allScenes.let { if (it.size == count) it.dropLast(1) else it }
    return p.showing(list, shown.coerceAtMost(list.size - 1)).syncScenes()
}

/** The scenes something names: the song's parts, per-scene curves, audio takes, effects played in some scenes only and Remix passages (V1-004). */
internal fun Project.scenesInUse(): Set<Int> =
    song.flatMap { listOf(it.scene) + it.play.values }.toSet() +
        automation.flatMap { lane -> lane.sceneValues.filterValues { v -> v.any { it != null } }.keys } +
        scenesWithTakes() + mixer.insertScenes + remix.cells.map { it.scene }

/**
 * Copies the current scene into [index] (to start a variation from it), its per-scene automation
 * too, the passage of the song it plays (C18-live-20), and the effects that play in some scenes only play in the
 * copy as in the scene copied. Not its audio takes: see [copySceneWithVoicesTo].
 */
fun Project.copySceneTo(index: Int): Project {
    if (index !in 0 until Scene.MAX) return this
    val synced = syncScenes()
    val existing = synced.allScenes
    val list = (existing + List((index + 1 - existing.size).coerceAtLeast(0)) { newScene() }).toMutableList()
    // A named slot keeps its name (copying the Couplet onto « Couplet 2 »).
    list[index] = synced.currentSceneContent().copy(label = list[index].label)
    val automation = synced.automation.map { lane ->
        val own = lane.sceneValues[synced.scene]
        lane.copy(sceneValues = if (own != null) lane.sceneValues + (index to own) else lane.sceneValues - index)
    }
    val mixer = synced.mixer.mapInserts { ins ->
        ins.scenes?.let { set -> ins.copy(scenes = (if (synced.scene in set) set + index else set - index).sorted().toSet()) } ?: ins
    }
    val remix = synced.remix.withCell(index, synced.remix.cell(synced.scene))
    return synced.copy(scenes = list, automation = automation, mixer = mixer, remix = remix, metreBefore = synced.metreBefore.copied(synced.scene, index)).syncScenes()
}

/**
 * [copySceneTo] with the voice recorded in the scene too, each on a track of its own (AIL-13): a brick duplicated as a
 * whole. Never for a part made from another, which already plays the take by its own scene (it was heard twice).
 */
fun Project.copySceneWithVoicesTo(index: Int): Project =
    if (index !in 0 until Scene.MAX) this else copySceneTo(index).copySceneVoices(scene, index)

/** The audio clips of scene [from] in scene [to] too: a track holds one clip, so each copy has its own (none left: no copy). */
private fun Project.copySceneVoices(from: Int, to: Int): Project {
    if (from == to) return this
    val here = audioTracks.mapNotNull { t -> t.clip?.takeIf { !it.song && it.scene == to }?.file }.toSet()
    val voices = audioTracks.filter { t -> t.frozenFrom == null && t.clip?.let { !it.song && it.scene == from && it.file !in here } == true }
    return voices.fold(this) { p, t ->
        val names = p.audioTracks.map { it.name }.toSet()
        val base = t.name.replace(Regex(" \\d+$"), "")
        val more = p.addAudioTrack(generateSequence(2) { it + 1 }.map { "$base $it" }.first { it !in names }) ?: return p
        val id = more.audioTracks.first { n -> p.audioTracks.none { it.id == n.id } }.id
        val strip = p.mixer.channels[AudioTrack.mixerChannel(t.id)]
        more.withAudioTrack(more.audioTracks.first { it.id == id }.copy(clip = t.clip!!.copy(scene = to)))
            .let { q -> q.copy(mixer = q.mixer.copy(channels = q.mixer.channels.mapIndexed { i, c -> if (i == AudioTrack.mixerChannel(id)) strip else c })) }
    }
}

/**
 * Empties the scene shown (its drum hits, its acid line, the notes of every instrument track, its chords
 * and its own automation values); sounds, loop lengths and the other scenes stay. A pad's own loop
 * (a polyrhythm, [DrumLane.length]) goes back to the pattern's: an empty scene starts square.
 */
fun Project.clearCurrentScene(): Project = copy(
    drums = drums.copy(lanes = drums.lanes.map { it.copy(hits = emptyMap(), length = 0) }, metreBefore = null),
    acid = acid.copy(steps = acid.steps.map { it.copy(gate = false) }),
    synthNotes = synthNotes.cleared(),
    tracks = tracks.map { it.copy(notes = it.notes.cleared()) },
    automation = automation.map { it.copy(sceneValues = it.sceneValues - scene) },
    // C18-live-101: with its chords left, the brick emptied still counted as filled.
    scenes = scenes.mapIndexed { i, s -> if (i == scene) s.copy(chords = emptyList(), chordStarts = emptyMap()) else s },
).syncScenes()

/**
 * The first scene before scene [index] that holds exactly what it holds (it was copied and not changed yet), or null.
 * T17-132: only one before it, as a copy goes to a later place: the origin is not the copy of its copy.
 */
fun Project.copyOf(index: Int): Int? {
    val all = allScenes
    val s = all.getOrNull(index)?.takeUnless { it.isEmpty } ?: return null
    fun content(scene: Scene) = scene.copy(name = "", label = "", chordStarts = emptyMap(), ownHits = emptyMap(), drums = scene.drums.copy(metreBefore = null))
    return (0 until index).firstOrNull { content(all[it]) == content(s) }
}

/**
 * The first empty scene slot other than the one shown (a new scene to fill), or null when all 24
 * are taken. A scene holding an audio take or a passage of the song (C18-live-19), or already played by the
 * song, even by one track of a part (C18-live-102), is not empty (relecture tour 1, M5: a new part of the song
 * took one, the song then played the same scene twice).
 */
fun Project.firstEmptyScene(): Int? {
    val all = allScenes
    val held = scenesWithTakes() + song.flatMap { it.play.values + it.scene } + remix.cells.map { it.scene }
    return all.indices.firstOrNull { it != scene && all[it].isEmpty && it !in held } ?: (all.size until Scene.MAX).firstOrNull { it !in held }
}

/** Scenes an audio take belongs to (its clip, or the previous take kept to bring back). */
internal fun Project.scenesWithTakes(): Set<Int> =
    audioTracks.flatMap { t -> listOfNotNull(t.clip) + t.otherTakes }.filter { !it.song }.mapNotNull { it.scene }.toSet()

/** A project shaped as if [index] were current, for sending a scene to the engine ahead of time. */
fun Project.sceneView(index: Int): Project = if (index == scene) this else switchScene(index)

/**
 * [clipPreview] with a piano roll's notes in steps (T17-97): they are stored in ticks, so drawn as they are only the
 * very first one showed, over the whole clip. Drums and the 303 are in steps already.
 */
fun Project.clipPreviewInSteps(sceneIndex: Int, key: String): ClipPreview {
    val id = key.takeIf { it.startsWith("inst:") }?.removePrefix("inst:")?.toIntOrNull() ?: return clipPreview(sceneIndex, key)
    val s = (if (sceneIndex == scene) currentSceneContent() else allScenes.getOrNull(sceneIndex)) ?: return ClipPreview.EMPTY
    if (instrumentTracks.none { it.id == id }) return ClipPreview.EMPTY
    val clip = if (id == 0) s.synthNotes else s.trackNotes[id] ?: NoteClip()
    val tick = NoteClip.TICKS_PER_STEP
    return notesPreview(clip.copy(notes = clip.notes.map { it.copy(start = it.start / tick, length = ((it.length + tick - 1) / tick).coerceAtLeast(1)) }))
}

/** Steps scene [index] lasts in this project's time signature. */
fun Project.sceneSteps(index: Int): Int = allScenes.getOrNull(index)?.stepsFor(stepsPerBar) ?: stepsPerBar

/**
 * The song's sections: runs of song parts that are one part of the song for the listener, the
 * variations of a part (« Drop 2 » after « Drop ») and the pieces of the same scene side by side.
 * Two parts of their own (another name, or a blank one on another scene) stay apart.
 */
fun Project.songSections(): List<IntRange> = songSections(song, allScenes.map { it.label })

private val SECTION_STEM = Regex("""^(.+) \d+$""")

/** The scene whose section scene [scene] (named among [labels]) belongs to: « Groove 2 » and « Drop + » to « Groove » and « Drop ». */
fun sectionScene(scene: Int, labels: List<String>): Int {
    val label = labels.getOrNull(scene)?.takeIf { it.isNotBlank() } ?: return scene
    // C4: « Drop + » (the energy 4 piece) belongs to its Drop too.
    val plain = label.removeSuffix(Scene.ENERGY_SUFFIX)
    val base = SECTION_STEM.matchEntire(plain)?.groupValues?.get(1) ?: plain.takeIf { it != label } ?: return scene
    val exact = labels.indexOf(base).takeIf { it >= 0 }
    // A long name was shortened to hold its number: « Refrain avec cuivr 2 » belongs to « Refrain avec cuivres ».
        ?: labels.indexOfFirst { label.length >= Scene.MAX_LABEL - 1 && it.length > base.length && it.startsWith(base) }
    return exact.takeIf { it in labels.indices && it != scene } ?: scene
}

/** [song]'s sections, its scenes named [labels] (see [Project.songSections]). */
fun songSections(song: List<SongPart>, labels: List<String>): List<IntRange> {
    fun key(scene: Int) = sectionScene(scene, labels)
    val out = ArrayList<IntRange>()
    var start = 0
    for (j in song.indices) {
        if (j > 0 && key(song[j].scene) != key(song[j - 1].scene)) { out += start until j; start = j }
    }
    if (song.isNotEmpty()) out += start until song.size
    return out
}

/** Every track key a song part can mute, in timeline order. */
val Project.partKeys: List<String> get() =
    listOf(SongPart.DRUMS, SongPart.ACID) + instrumentTracks.map { SongPart.inst(it.id) } + audioTracks.map { SongPart.audio(it.id) }

/**
 * Song part [part] as played: its scene, each track that plays another scene ([SongPart.play])
 * with that scene's notes, and the muted tracks emptied (audio tracks: see [SongPart.plays]).
 */
fun Project.partView(part: SongPart): Project {
    var v = sceneView(part.scene)
    if (part.play.isNotEmpty()) {
        val scenes = allScenes
        fun sceneOf(key: String): Scene? = part.play[key]?.let { scenes.getOrNull(it) }
        sceneOf(SongPart.DRUMS)?.let { s ->
            // Pad sounds stay the project's (as when a scene is shown): only the hits and the loop change.
            v = v.copy(drums = s.drums.copy(lanes = s.drums.lanes.mapIndexed { i, l -> l.copy(sample = v.drums.lanes.getOrNull(i)?.sample, pan = v.drums.lanes.getOrNull(i)?.pan ?: 0f) }))
        }
        sceneOf(SongPart.ACID)?.let { s -> v = v.copy(acid = v.acid.copy(length = s.acid.length, steps = s.acid.steps, locked = s.acid.locked)) }
        v.instrumentTracks.forEach { t ->
            val s = sceneOf(SongPart.inst(t.id)) ?: return@forEach
            val notes = if (t.id == 0) s.synthNotes else s.trackNotes[t.id] ?: s.emptyClip(t.notes.steps)
            v = v.withTrack(t.copy(notes = notes))
        }
    }
    if (part.muted.isEmpty()) return v
    if (!part.plays(SongPart.DRUMS)) v = v.copy(drums = v.drums.copy(lanes = v.drums.lanes.map { it.copy(hits = emptyMap()) }))
    if (!part.plays(SongPart.ACID)) v = v.copy(acid = v.acid.copy(steps = v.acid.steps.map { it.copy(gate = false) }))
    v.instrumentTracks.filterNot { part.plays(SongPart.inst(it.id)) }.forEach { t -> v = v.withTrack(t.copy(notes = t.notes.copy(notes = emptyList()))) }
    return v
}

/** Steps song part [part] lasts: its own length when it has one, else its scene's length times its repeats. */
fun Project.partSteps(part: SongPart): Int = part.bars?.let { it * stepsPerBar } ?: (sceneSteps(part.scene) * part.repeats)

/** This part with track [key] playing [scene] from its start. */
fun SongPart.withScene(key: String, scene: Int): SongPart =
    copy(play = if (scene == this.scene) play - key else play + (key to scene), from = from - key)

/** Switches [key] on or off in song part [index]. */
fun Project.togglePartTrack(index: Int, key: String): Project = copy(
    song = song.mapIndexed { i, p -> if (i != index) p else p.copy(muted = if (key in p.muted) p.muted - key else p.muted + key) },
)

/**
 * Time signature [beats]/4 for the whole project: every scene's drum loop keeps its number of
 * bars, so its grid stays whole bars ([DrumPattern.inMetre]). Only the loop's length changes: hits
 * past its new end stay (unheard), so trying 3/4 and going back to 4/4 gives the beat back. An
 * audio clip keeps its bar and its number of bars, a curve over the whole part its number of bars.
 */
fun Project.withBeatsPerBar(beats: Int): Project {
    val from = stepsPerBar
    val to = beats.coerceIn(Project.MIN_BEATS, Project.MAX_BEATS) * 4
    // Each length, curve and take is converted from what it was before the first signature tried, as long as it is still
    // what that signature made of it: back there, everything is as it was (C18-rythme-143, 337, 111).
    val memory = metreBefore
    val lengths = mutableListOf<MetreBefore.Loop>()
    fun length(scene: Int, track: Int, now: Int, max: Int): Int {
        val m = memory.lengths.firstOrNull { it.scene == scene && it.track == track && it.now == now && it.beats * 4 != from }
        val bar = m?.let { it.beats * 4 } ?: from
        val before = m?.before ?: now
        if (bar == to) return before
        val n = barsInMetre(before, bar, to, max)
        if (barsInMetre(n, to, bar, max) != before) lengths += MetreBefore.Loop(scene, track, bar / 4, before, n)
        return n
    }
    // Notes and the 303 keep their number of bars too (REV-98: a one-bar loop in 3/4 stayed 16
    // steps, so the scene lasted two bars). Notes past a shorter end stay hidden and come back.
    fun convert(c: NoteClip, scene: Int, track: Int): NoteClip = c.copy(steps = length(scene, track, c.steps, NoteClip.MAX_STEPS))
    fun convert(a: AcidPattern, scene: Int): AcidPattern = a.copy(length = length(scene, MetreBefore.ACID, a.length, AcidPattern.MAX_STEPS))
    // A curve over the whole part lasts as long as it does; one on the drums' loop (0) follows them by itself.
    val curves = mutableListOf<MetreBefore.Curve>()
    fun convert(lane: AutomationLane): AutomationLane {
        if (lane.loopSteps == 0) return lane
        val m = memory.curves.firstOrNull { it.target == lane.target && it.now == lane.loopSteps && it.beats * 4 != from }
        val bar = m?.let { it.beats * 4 } ?: from
        val before = m?.before ?: lane.loopSteps
        if (bar == to) return lane.copy(loopSteps = before)
        val n = barsInMetre(before, bar, to, AutomationLane.STEPS)
        if (barsInMetre(n, to, bar, AutomationLane.STEPS) != before) curves += MetreBefore.Curve(lane.target, bar / 4, before, n)
        return lane.copy(loopSteps = n)
    }
    // Two takes alike have each their own entry: one read is taken out.
    val waiting = memory.clips.toMutableList()
    val clips = mutableListOf<MetreBefore.Clip>()
    fun convert(c: AudioClip, track: Int): AudioClip {
        val m = waiting.firstOrNull { it.isOf(c, track) && it.nowStart == c.start && it.nowLoop == c.loopSteps && it.beats * 4 != from }?.also { waiting.remove(it) }
        val bar = m?.let { it.beats * 4 } ?: from
        val home = if (m == null) c else c.copy(start = m.start, loopSteps = m.loop)
        if (bar == to) return home
        val n = home.inMetre(bar, to)
        if (n.inMetre(to, bar) != home) clips += MetreBefore.Clip(track, c.file, c.scene, c.song, bar / 4, home.start, home.loopSteps, n.start, n.loopSteps)
        return n
    }
    // A drum loop grown while a signature was tried: read again from the loop grown, itself kept as it was.
    val grown = mutableListOf<MetreBefore.Grown>()
    fun convert(d: DrumPattern, scene: Int): DrumPattern {
        val g = memory.grown.firstOrNull { it.scene == scene && it.beats * 4 != from && it.tried(from).hits == d.playedHits() && it.tried(from).steps == d.steps }
            ?: d.metreBefore?.takeIf { it.under.isNotEmpty() && it.steps > it.now && it.beats * 4 != from }?.let { MetreBefore.Grown(scene, from / 4, d.steps, d.playedHits(), it) }
            ?: return d.inMetre(from, to)
        if (g.beats * 4 == to) return d.copy(steps = g.steps, lanes = d.withPlayed(g.hits), metreBefore = g.metre)
        // The scene shown is met twice: kept once.
        if (grown.none { it.scene == scene }) grown += g
        return g.tried(to).let { t -> d.copy(steps = t.steps, lanes = d.withPlayed(t.hits), metreBefore = t.metre) }
    }
    // The bricks of a version kept aside are not the project's: only the count of their bars is theirs to keep.
    fun kept(c: NoteClip): NoteClip = c.copy(steps = barsInMetre(c.steps, from, to, NoteClip.MAX_STEPS))
    fun kept(s: Scene): Scene = s.copy(
        drums = s.drums.inMetre(from, to), acid = s.acid.copy(length = barsInMetre(s.acid.length, from, to, AcidPattern.MAX_STEPS)),
        synthNotes = kept(s.synthNotes), trackNotes = s.trackNotes.mapValues { (_, c) -> kept(c) },
    )
    if (from == to) return sanitized()
    val shown = if (scenes.isEmpty()) 0 else scene.coerceIn(scenes.indices)
    val converted = copy(
        beatsPerBar = to / 4,
        drums = convert(drums, shown),
        acid = convert(acid, shown),
        synthNotes = convert(synthNotes, shown, 0),
        tracks = tracks.map { t -> t.copy(notes = convert(t.notes, shown, t.id)) },
        // The scene shown is mirrored above ([syncScenes]): its lengths are kept once.
        scenes = scenes.mapIndexed { i, s ->
            val d = convert(s.drums, i)
            if (i == shown) s.copy(drums = d)
            else s.copy(drums = d, acid = convert(s.acid, i), synthNotes = convert(s.synthNotes, i, 0), trackNotes = s.trackNotes.mapValues { (id, c) -> convert(c, i, id) })
        },
        automation = automation.map(::convert),
        audioTracks = audioTracks.map { t -> t.mapTakes { convert(it, t.id) } },
        // C18-remix-116: the versions kept aside keep their count of bars too.
        songVersions = songVersions.map { v -> v.copy(scenes = v.scenes.map { kept(it) }) },
    )
    return converted.copy(metreBefore = MetreBefore(lengths, curves, clips, grown)).sanitized()
}

/** A loop of [steps] with bars of [to] sixteenths instead of [from]: as many bars, up to the whole bars [max] holds. */
private fun barsInMetre(steps: Int, from: Int, to: Int, max: Int): Int =
    (((steps + from - 1) / from).coerceAtLeast(1) * to).coerceAtMost(max / to * to)

private fun DrumPattern.playedHits(): List<Map<Int, Hit>> = lanes.map { it.hits }

private fun DrumPattern.withPlayed(hits: List<Map<Int, Hit>>): List<DrumLane> = lanes.mapIndexed { i, l -> l.copy(hits = hits.getOrElse(i) { l.hits }) }

/** This take on the same bar with bars of [to] sixteenths instead of [from]; later in it than the new bar lasts, on its last step. */
private fun AudioClip.inMetre(from: Int, to: Int): AudioClip = copy(
    start = (start / from * to + (start % from).coerceAtMost(to - 1)).coerceAtMost((if (song) AudioClip.MAX_SONG_START else AudioClip.MAX_START) / to * to),
    loopSteps = barsInMetre(loopSteps, from, to, AudioClip.MAX_LOOP),
)

/**
 * What a time signature tried could not keep ([withBeatsPerBar]): the lengths, curves and takes that would not come back by
 * the count of their bars alone, as they were ([Loop.before]…) in [Loop.beats]/4 and as they are now. One changed since by
 * hand is no longer what the signature made of it: its entry counts for nothing. The drums keep their own
 * ([DrumPattern.metreBefore]), but for a loop made longer meanwhile ([Grown]).
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class MetreBefore(
    @EncodeDefault(EncodeDefault.Mode.NEVER) val lengths: List<Loop> = emptyList(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val curves: List<Curve> = emptyList(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val clips: List<Clip> = emptyList(),
    @EncodeDefault(EncodeDefault.Mode.NEVER) val grown: List<Grown> = emptyList(),
) {
    /** The loop of [track] (an instrument track's id, or [ACID]) in scene [scene]. */
    @Serializable
    data class Loop(val scene: Int, val track: Int, val beats: Int, val before: Int, val now: Int)

    /** The [AutomationLane.loopSteps] of the curve on [target]. */
    @Serializable
    data class Curve(val target: AutoTarget, val beats: Int, val before: Int, val now: Int)

    /** The place and the loop of a take of audio track [track]. */
    @Serializable
    data class Clip(
        val track: Int, val file: String, val scene: Int? = null, val song: Boolean = false,
        val beats: Int, val start: Int, val loop: Int, val nowStart: Int, val nowLoop: Int,
    ) {
        internal fun isOf(c: AudioClip, id: Int) = track == id && file == c.file && scene == c.scene && song == c.song
    }

    /**
     * The drums of scene [scene], grown to [steps] in [beats]/4 while that signature was tried: every hit they had then
     * ([hits], one map per pad), and what the signature had left out ([metre], its [DrumMetre.under]).
     */
    @Serializable
    data class Grown(val scene: Int, val beats: Int, val steps: Int, val hits: List<Map<Int, Hit>>, val metre: DrumMetre) {
        internal class Tried(val steps: Int, val hits: List<Map<Int, Hit>>, val metre: DrumMetre?)

        /**
         * This loop with bars of [to] sixteenths: each time it goes round the loop of before the try, what the signature
         * left out of it is put back at its end (C18T-N12: a hit on the fourth beat was lost, 3/4 tried and the loop doubled).
         */
        internal fun tried(to: Int): Tried {
            val home = metre.beats * 4
            val bars = (steps + beats * 4 - 1) / (beats * 4)
            val whole = bars * home
            val most = DrumPattern.MAX_STEPS / home * home
            val worked = hits.map { pad -> pad.filterKeys { it in metre.past } } != metre.over
            val now = DrumPattern(steps = steps, lanes = hits.map { DrumLane(hits = it) })
            // Too long for the bars of before, and written by hand: left where it is, or its last bars would go.
            if (whole > most && worked) return now.inMetre(beats * 4, to).tried()
            val n = whole.coerceAtMost(most)
            // Shortened under the loop first tried: its hidden bars are read as when it was whole.
            val short = steps < metre.now
            val end = if (short) metre.steps else n
            val lanes = hits.mapIndexed { i, pad ->
                val put = HashMap<Int, Hit>()
                for (round in 0..(end - 1) / metre.steps) for ((at, hit) in metre.under[i]) if (at < metre.steps && round * metre.steps + at < end) put[round * metre.steps + at] = hit
                // Past the loop's end, kept unheard: still past it.
                for ((at, hit) in pad) put[if (short || at < steps) at / metre.now * metre.steps + at % metre.now else at + n - steps] = hit
                DrumLane(hits = DrumLane.uncovered(put.filterKeys { it in 0 until DrumPattern.MAX_STEPS }))
            }
            return DrumPattern(steps = n, lanes = lanes).inMetre(home, to).tried()
        }

        private fun DrumPattern.tried() = Tried(steps, playedHits(), metreBefore)

        internal val isClean: Boolean get() = beats in Project.MIN_BEATS..Project.MAX_BEATS && metre.isClean && metre.beats != beats &&
            metre.under.isNotEmpty() && metre.steps > metre.now && steps % 4 == 0 && steps in DrumPattern.MIN_STEPS..DrumPattern.MAX_STEPS &&
            hits.size == DrumPattern.PAD_COUNT && hits.all { pad -> pad.all { (at, hit) -> at in 0 until DrumPattern.MAX_STEPS && hit == hit.sanitized() } }
    }

    internal val isEmpty: Boolean get() = lengths.isEmpty() && curves.isEmpty() && clips.isEmpty() && grown.isEmpty()

    /** The scenes changed places: [to] gives where each one is now, null for one that is gone. */
    internal fun movedBy(to: (Int) -> Int?): MetreBefore = if (isEmpty) this else copy(
        lengths = lengths.mapNotNull { l -> to(l.scene)?.let { l.copy(scene = it) } },
        clips = clips.mapNotNull { c -> if (c.scene == null) c else to(c.scene)?.let { c.copy(scene = it) } },
        grown = grown.mapNotNull { g -> to(g.scene)?.let { g.copy(scene = it) } },
    )

    /** Scene [from] copied onto [to] (its takes are not). */
    internal fun copied(from: Int, to: Int): MetreBefore = if (from == to || (lengths.isEmpty() && grown.isEmpty())) this else copy(
        lengths = lengths.filter { it.scene != to }.let { kept -> kept + kept.filter { it.scene == from }.map { it.copy(scene = to) } },
        grown = grown.filter { it.scene != to }.let { kept -> kept + kept.filter { it.scene == from }.map { it.copy(scene = to) } },
    )

    companion object {
        const val ACID = -1
    }
}

/** [Project.metreBefore] without what names a scene, a track or a curve that is gone, nor a value no signature gives (a damaged file). */
internal fun Project.withMetreMemoryFitted(): Project {
    val m = metreBefore
    if (m.isEmpty) return this
    val scenes = allScenes.indices
    val ids = tracks.mapTo(hashSetOf(MetreBefore.ACID, 0)) { it.id }
    val targets = automation.mapTo(HashSet()) { it.target }
    val audio = audioTracks.mapTo(HashSet()) { it.id }
    val metres = Project.MIN_BEATS..Project.MAX_BEATS
    val fitted = MetreBefore(
        m.lengths.filter { it.scene in scenes && it.track in ids && it.beats in metres && it.before in 1..(if (it.track == MetreBefore.ACID) AcidPattern.MAX_STEPS else NoteClip.MAX_STEPS) },
        m.curves.filter { it.target in targets && it.beats in metres && it.before in 1..AutomationLane.STEPS },
        m.clips.filter { it.track in audio && it.beats in metres && it.start in 0..(if (it.song) AudioClip.MAX_SONG_START else AudioClip.MAX_START) && it.loop in 1..AudioClip.MAX_LOOP },
        m.grown.filter { it.scene in scenes && it.isClean },
    )
    return if (fitted == m) this else copy(metreBefore = fitted)
}

/**
 * Song playback: the index that leads to the right next part once part [removed] is taken out
 * while part [playing] plays (the song now has [sizeAfter] parts). A part before the playing one
 * shifts it down; the playing part itself leaves the part before it (wrapping round), so the
 * one that followed it still comes next.
 */
fun songIndexAfterRemoval(playing: Int, removed: Int, sizeAfter: Int): Int = when {
    sizeAfter <= 0 -> -1
    removed < playing -> playing - 1
    removed == playing -> Math.floorMod(playing - 1, sizeAfter)
    else -> playing.coerceAtMost(sizeAfter - 1)
}

/**
 * Song playback after the song changed under it (undo, redo): part [index] if it still plays
 * [scene], else the first part from it on (wrapping round) that does, else -1 (no part plays the
 * scene heard now: the song stops following, the scene goes on as a loop).
 */
fun followSongIndex(song: List<SongPart>, index: Int, scene: Int): Int {
    if (song.isEmpty()) return -1
    val start = index.coerceIn(0, song.size - 1)
    return (song.indices).map { (start + it) % song.size }.firstOrNull { song[it].scene == scene } ?: -1
}

/** A song part playing scene [scene] once is added at [at] (0 = first, the song's size = last). */
fun Project.insertSongPart(at: Int, scene: Int): Project {
    if (song.size >= SongPart.MAX_PARTS || scene !in allScenes.indices) return this
    val i = at.coerceIn(0, song.size)
    return copy(song = song.take(i) + SongPart(scene, 1) + song.drop(i))
        .followArrangement(this, song.indices.toList().let { it.take(i) + null + it.drop(i) })
}

/**
 * V2-055: song part [source] put again at place [at] of the song, as it is set (its length, its energy: silenced tracks,
 * own choices). [length] false: one pass of its scene only. It never carries on a voice begun in another part.
 * After [source] it takes its curves too; before it, they (and the takes placed there) stay with the first one: [followArrangement].
 * [source] cut in pieces (its crash's bar, its fill's) comes back whole, in one piece on its own drums: [partCutAt].
 */
fun Project.insertSongPartLike(at: Int, source: Int, length: Boolean = true): Project {
    if (source !in song.indices || song.size >= SongPart.MAX_PARTS) return this
    val i = at.coerceIn(0, song.size)
    val cut = partCutAt(source)
    val body = cut.firstOrNull { !isDrumBrick(song[it]) } ?: source
    // Only a crash or a fill gives its drums back: a fill made a part of its own keeps those written in it.
    val whole = (if (isDrumBrick(song[body])) partToFollow(body) else song[body]).copy(from = emptyMap())
    val part = when {
        !length -> whole.copy(repeats = 1, bars = null)
        cut.count() == 1 -> whole
        else -> whole.lasting(partCutBars(source), sceneSteps(whole.scene) / stepsPerBar)
    }
    return copy(song = song.take(i) + part + song.drop(i))
        .followArrangement(this, song.indices.toList().let { it.take(i) + body.takeIf { s -> i > s } + it.drop(i) })
}

/** V2-033: song parts [range] (the pieces of one part) played again together, right after the last one; all of them or none. */
fun Project.duplicateSongParts(range: IntRange): Project {
    if (range.isEmpty() || range.first !in song.indices || range.last !in song.indices) return this
    if (song.size + range.count() > SongPart.MAX_PARTS) return this
    val at = range.last + 1
    return copy(song = song.take(at) + song.slice(range) + song.drop(at))
        .followArrangement(this, song.indices.toList().let { it.take(at) + range.toList() + it.drop(at) })
}

/** Song part [index] played again right after itself (same scene, repeats and silenced tracks). */
fun Project.duplicateSongPart(index: Int): Project {
    if (song.size >= SongPart.MAX_PARTS || index !in song.indices) return this
    return copy(song = song.take(index + 1) + song[index] + song.drop(index + 1))
        .followArrangement(this, song.indices.toList().let { it.take(index + 1) + index + it.drop(index + 1) })
}

/** Song part [from] moved to place [to] (the others close up around it). */
fun Project.moveSongPart(from: Int, to: Int): Project {
    if (from !in song.indices || to !in song.indices || from == to) return this
    val list = song.toMutableList()
    list.add(to, list.removeAt(from))
    val origin = song.indices.toMutableList<Int?>()
    origin.add(to, origin.removeAt(from))
    return copy(song = list).followArrangement(this, origin)
}

/** Song part [index] taken out of the song. */
fun Project.removeSongPart(index: Int): Project =
    if (index !in song.indices) this
    else copy(song = song.filterIndexed { i, _ -> i != index }).followArrangement(this, song.indices.filter { it != index })

/** Song part [index] plays its scene [repeats] times (1..[SongPart.MAX_REPEATS]); what is placed after it follows. */
fun Project.withSongRepeats(index: Int, repeats: Int): Project {
    if (index !in song.indices) return this
    val n = repeats.coerceIn(1, SongPart.MAX_REPEATS)
    if (song[index].repeats == n) return this
    return copy(song = song.mapIndexed { i, part -> if (i == index) part.copy(repeats = n) else part })
        .followArrangement(this, song.indices.toList())
}

/** Where song part [index] is once part [from] moved to [to]. */
fun songIndexAfterMove(index: Int, from: Int, to: Int): Int = when {
    index == from -> to
    from < index && index <= to -> index - 1
    to <= index && index < from -> index + 1
    else -> index
}

/**
 * Where song part [index] is once a part was inserted at [at]. [explicit] (a part placed by its
 * own index): one inserted at its place pushes it on; otherwise (the part playing, followed) only
 * one inserted before it does, so a part inserted right after the part on now comes next.
 */
fun songIndexAfterInsert(index: Int, at: Int, explicit: Boolean = true): Int =
    if (if (explicit) at <= index else at < index) index + 1 else index

/**
 * Where part [index] of song [before] is in song [after] (Annuler, Rétablir), when [after] differs
 * from [before] by parts added, removed or changed in one place: the parts before and after that
 * place keep their part; -1 when part [index] is in the place that changed (or is not there).
 */
fun songIndexAcross(before: List<SongPart>, after: List<SongPart>, index: Int): Int {
    if (index !in before.indices) return -1
    val min = minOf(before.size, after.size)
    var head = 0
    while (head < min && before[head] == after[head]) head++
    var tail = 0
    while (tail < min - head && before[before.size - 1 - tail] == after[after.size - 1 - tail]) tail++
    return when {
        index < head -> index
        index >= before.size - tail -> index + after.size - before.size
        else -> -1
    }
}

/**
 * Song playback: the part that follows part [playing] when [queued] (a part chosen to come next,
 * or -1 for none) is taken into account, or -1 when the song ends there ([loops] false) — the
 * song then wraps round to its first part when it [loops]. [size]: parts in the song.
 */
fun songNextIndex(playing: Int, queued: Int, size: Int, loops: Boolean): Int {
    if (size <= 0) return -1
    val next = if (queued >= 0) queued else playing + 1
    return when {
        next < size -> next
        loops -> 0
        else -> -1
    }
}

/** Bars the whole song lasts (each part's scene times its repeats, or its own length). */
val Project.songBars: Int get() = (song.sumOf { partSteps(it) } + stepsPerBar - 1) / stepsPerBar

/** The song step part [index] starts on: its place in the song (each part as long as [partSteps]). */
fun Project.songStepOf(index: Int): Int = song.take(index.coerceIn(0, song.size)).sumOf { partSteps(it) }

/** Song part [index]'s track [key] plays scene [scene] (the timeline's long press); one undo step. */
fun Project.withPartScene(index: Int, key: String, scene: Int): Project {
    if (index !in song.indices || key !in partKeys || scene !in allScenes.indices) return this
    val before = song[index]
    val after = before.withScene(key, scene)
    if (after == before) return this
    return copy(song = song.mapIndexed { i, p -> if (i == index) after else p }).followArrangement(this, song.indices.toList())
}

/**
 * True when the scene shown in [after] (the same one as in [before]) changed in content between
 * the two: a hit, an acid step, a note of any track. Showing another scene, renaming one, or a
 * change to anything else (mixer, song, tempo) is not an edit of the shown scene. (Editing must
 * not move under the finger: while the song plays, such an edit makes the part shown loop.)
 * [curves]: a point drawn on one of its « Par partie » curves counts too (C18-rythme-389).
 */
fun editedShownScene(before: Project, after: Project, curves: Boolean = true): Boolean {
    if (before.scene != after.scene) return false
    return before.patternShown() != after.patternShown() || (curves && partCurveDrawn(before, after))
}

/** A « Par partie » curve that was already there got other values in the scene shown (not one added, removed or changed of kind). */
private fun partCurveDrawn(before: Project, after: Project): Boolean {
    if (before.automation === after.automation) return false
    fun Project.partCurves() = automation.filter { it.mode == AutomationLane.PER_SCENE }.associate { it.target to it.valuesFor(scene) }
    val old = before.partCurves()
    return after.partCurves().any { (target, values) -> target in old && old[target] != values }
}

/**
 * What the editors write into the scene shown, and nothing shared by every scene (pad sounds and
 * pans, the 303's sound and root, a part's name): the drum hits and their rolls, the loop length, a pad's own,
 * the acid steps, the notes of every instrument track.
 */
private fun Project.patternShown(): List<Any> = listOf(
    drums.steps, drums.lanes.map { it.hits to it.length },
    acid.length, acid.steps, acid.locked,
    synthNotes, tracks.map { it.id to it.notes },
)
