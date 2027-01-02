package com.pocketstudio.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable

/**
 * A version of the song kept aside: what a Live take replaced (the song never goes without a way
 * back), or the one a restore put away. Its music: the parts, the song curves and every scene's
 * content (notes played live during a take go into the scenes), with what hangs on the scenes' places: the
 * passages of the remix, the brick of each voice, the « Pads live » heard. The sounds, the mixer and the
 * tracks stay the project's. The last five fields are null (left out) in versions saved before them.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class SongVersion(
    /** Why it was put aside: [BEFORE_TAKE] or [RESTORE] (the screen names it, with [at]'s time). */
    val kind: Int = BEFORE_TAKE,
    /** When it was put aside (ms since 1970). */
    val at: Long = 0L,
    val song: List<SongPart> = emptyList(),
    val automation: List<AutomationLane> = emptyList(),
    val scenes: List<Scene> = emptyList(),
    val scene: Int = 0,
    /** The passages of the remix song its bricks play ([Remix.cells]), of the song [passagesOf] ([Remix.setId]). */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val passages: List<RemixCell>? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER) val passagesOf: String? = null,
    /** The brick each take of the audio tracks belongs to, by [clipKey] ([EVERY_BRICK]: all of them). */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val clipBricks: Map<String, Int>? = null,
    /** The sound files of the « Pads live » heard in it ([Project.withPadsTrack]). */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val pads: Set<String>? = null,
    /** The type of the effect each knob curve of [automation] was drawn on, by [effectKey]. */
    @EncodeDefault(EncodeDefault.Mode.NEVER) val effects: Map<String, Int>? = null,
) {
    /** Its length in bars, as the project [p] would play it. */
    fun bars(p: Project): Int {
        val steps = p.copy(song = song, scenes = scenes).let { q -> song.sumOf { q.partSteps(it) } }
        return (steps + p.stepsPerBar - 1) / p.stepsPerBar.coerceAtLeast(1)
    }

    fun sanitized(): SongVersion {
        val kept = scenes.take(Scene.MAX)
        return copy(
            kind = kind.coerceIn(BEFORE_TAKE, RESTORE),
            song = song.take(SongPart.MAX_PARTS),
            automation = AutomationLane.sanitize(automation),
            scenes = kept,
            scene = scene.coerceIn(0, (kept.size - 1).coerceAtLeast(0)),
        )
    }

    /**
     * In range for project [p] (its tracks and the keys its parts can mute): every scene cleaned as
     * the project's own (a loop of 0 steps would hang [bars]), the parts on scenes it holds.
     */
    internal fun sanitized(p: Project): SongVersion {
        val base = sanitized()
        val trackIds = p.tracks.mapTo(HashSet()) { it.id }
        val cleaned = base.scenes.map { it.cleanedFor(trackIds) }
        val count = cleaned.size.coerceAtLeast(1)
        return base.copy(
            scenes = cleaned,
            song = base.song.filter { it.scene in 0 until count }.map { it.sanitized(p.partKeys, count, p.remix.setId != null) },
        )
    }

    /** Without anything of track [id], deleted from the project: put back, it gives the song without that track. */
    internal fun withoutTrack(id: Int): SongVersion {
        val ch = InstrumentTrack.mixerChannel(id)
        return copy(
            song = song.map { it.withoutTrack(id) },
            automation = automation.filterNot { it.target.kind != AutoTarget.BUS_PARAM && it.target.ch == ch },
            scenes = scenes.map { if (id == 0) it.copy(synthNotes = it.synthNotes.cleared()) else it.copy(trackNotes = it.trackNotes - id) },
        )
    }

    /** The same music as [other] (its time aside): keeping both would only take room. */
    fun sameMusicAs(other: SongVersion): Boolean =
        song == other.song && automation == other.automation && scenes == other.scenes && scene == other.scene &&
            // Saved before the versions knew them: nothing says they differ.
            (pads == null || other.pads == null || (passages == other.passages && passagesOf == other.passagesOf && pads == other.pads)) &&
            // A voice recorded since is no other song; one that changed brick is.
            clipBricks.orEmpty().all { (clip, brick) -> (other.clipBricks.orEmpty()[clip] ?: brick) == brick }

    companion object {
        /** Versions kept at most (the oldest go first). */
        const val MAX = 8
        /** The song a Live take replaced (or wrote after). */
        const val BEFORE_TAKE = 0
        /** The song a restore of another version replaced. */
        const val RESTORE = 1
        /** [clipBricks]: a clip that plays in every brick. */
        internal const val EVERY_BRICK = -1

        internal fun clipKey(track: Int, clip: AudioClip) = "$track:${clip.file}"
        internal fun effectKey(t: AutoTarget) = "${t.ch}:${t.slot}"
    }
}

/** This part with nothing said about instrument track [id]: it plays there as everywhere. */
internal fun SongPart.withoutTrack(id: Int): SongPart {
    val key = SongPart.inst(id)
    return if (key !in muted && key !in play && key !in from) this else copy(muted = muted - key, play = play - key, from = from - key)
}

/**
 * The sound files the versions kept aside name (a pad's sound in one of their scenes, a passage of the remix):
 * kept on disk and in a .zip with the project, not loaded (a restore loads them, see [restoreVersion]).
 */
val Project.versionSampleFiles: Set<String> get() =
    songVersions.flatMap { v ->
        v.scenes.flatMap { s -> s.drums.lanes.flatMap { it.sample?.files.orEmpty() } } + v.passages.orEmpty().map { it.file }
    }.toSet()

/** The song as it is now, as a version of [kind] put aside at [at]. */
fun Project.currentVersion(kind: Int, at: Long): SongVersion {
    val synced = sanitized()
    return SongVersion(
        kind, at, synced.song, synced.automation, synced.allScenes, synced.scene,
        passages = synced.remix.cells.takeIf { synced.remix.setId != null },
        passagesOf = synced.remix.setId,
        clipBricks = synced.audioTracks.flatMap { t ->
            (listOfNotNull(t.clip) + t.otherTakes).filterNot { it.song }.map { SongVersion.clipKey(t.id, it) to (it.scene ?: SongVersion.EVERY_BRICK) }
        }.toMap(),
        pads = synced.audioTracks.mapNotNull { t -> t.clip?.takeIf { it.isTakePads }?.file }.toSet(),
        effects = synced.automation.filter { it.target.kind == AutoTarget.INSERT_PARAM }
            .mapNotNull { l -> synced.mixer.insertAt(l.target.ch, l.target.slot)?.let { SongVersion.effectKey(l.target) to it.type } }.toMap(),
    )
}

/** The bounced live pads of a take, placed in the song ([Project.withPadsTrack]). */
private val AudioClip.isTakePads: Boolean get() = song && name == DefaultNames.PADS_LIVE

/**
 * The project with its song as it is now kept aside as a version ([kind], [at]), newest first,
 * [SongVersion.MAX] at most. Nothing is kept when there is no song yet (nothing to lose).
 */
fun Project.withVersionKept(kind: Int, at: Long): Project {
    if (song.isEmpty()) return this
    return copy(songVersions = songVersions.keeping(currentVersion(kind, at)))
}

/**
 * [kept] first, then these, [SongVersion.MAX] at most; not again when the newest is the same music (one saved
 * before the versions knew what hangs on their bricks learns it from [kept]).
 */
private fun List<SongVersion>.keeping(kept: SongVersion): List<SongVersion> {
    val newest = firstOrNull()
    return when {
        newest == null || !newest.sameMusicAs(kept) -> (listOf(kept) + this).take(SongVersion.MAX)
        newest.pads == null -> listOf(kept.copy(kind = newest.kind, at = newest.at)) + drop(1)
        else -> this
    }
}

/**
 * [w], a take written into this project, with this project's song kept aside as the version
 * before it: no Live take replaces the song without a way back (nor the scenes the notes played
 * live went into, even before there was a song). Nothing written: unchanged.
 */
fun Project.keepingVersion(w: TakeWritten, at: Long): TakeWritten {
    if (w.parts == 0 || (song.isEmpty() && allScenes.all { it.isEmpty })) return w
    val kept = currentVersion(SongVersion.BEFORE_TAKE, at)
    return w.copy(project = w.project.copy(songVersions = w.project.songVersions.keeping(kept)))
}

/**
 * Version [index] becomes the song (its parts, curves and scenes); the song it replaces is kept
 * aside in its place (put aside at [at]), so a second restore brings it back. The passages of the
 * remix and the voices are on their own bricks again (C18-remix-95), wherever those stood since, and
 * the « Pads live » heard are the version's own (C18-live-09). Unchanged when there is no such version.
 */
fun Project.restoreVersion(index: Int, at: Long): Project {
    // A file saved before the deletion cleaned the versions: the deleted first track stays gone all the same.
    val v = songVersions.getOrNull(index)?.let { if (firstTrackDeleted) it.withoutTrack(0) else it } ?: return this
    val now = currentVersion(SongVersion.RESTORE, at)
    val others = songVersions.filterIndexed { i, _ -> i != index }
    val scenes = v.scenes.ifEmpty { allScenes }
    val bricks = now.scenes
    // Where the brick now at place [i] stands in the version: what the version cannot say (a voice recorded since).
    fun placeOf(i: Int): Int {
        val brick = bricks.getOrNull(i) ?: return i
        fun same(s: Scene?) = s != null && s.copy(name = "") == brick.copy(name = "")
        if (same(scenes.getOrNull(i)) || (brick.isEmpty && brick.label.isBlank())) return i
        return scenes.indices.singleOrNull { same(scenes[it]) }
            ?: scenes.indices.singleOrNull { brick.label.isNotBlank() && scenes[it].label == brick.label } ?: i
    }
    val cells = v.passages?.takeIf { v.passagesOf == remix.setId } ?: remix.cells.map { it.copy(scene = placeOf(it.scene)) }.distinctBy { it.scene }
    val voices = audioTracks.map { t ->
        t.mapTakes { c ->
            if (c.song) return@mapTakes c
            val kept = v.clipBricks?.get(SongVersion.clipKey(t.id, c))
            c.copy(scene = if (kept != null) kept.takeIf { it != SongVersion.EVERY_BRICK } else c.scene?.let { placeOf(it) })
        }
    }
    val restored = copy(song = v.song, automation = withSongCurvesOf(v.automation, v.effects.orEmpty()), remix = remix.copy(cells = cells), audioTracks = voices)
        .withPadsOf(v.pads)
        .showing(scenes, v.scene.coerceIn(0, scenes.lastIndex))
    return restored.copy(songVersions = others.keeping(now)).sanitized()
}

/**
 * Only the « Pads live » of [files] are heard: the others wait in « Prises » on their track, as after a take
 * ([withPadsSetAside]), and those of [files] waiting there play again on a track with nothing else on. Null (a
 * version saved before): unchanged.
 */
private fun Project.withPadsOf(files: Set<String>?): Project = if (files == null) this else copy(audioTracks = audioTracks.map { t ->
    val clip = t.clip?.takeUnless { it.isTakePads && it.file !in files }
    val takes = if (clip == null) listOfNotNull(t.clip) + t.otherTakes else t.otherTakes
    val heard = clip ?: takes.firstOrNull { it.isTakePads && it.file in files }
    if (heard == t.clip) t else (takes - listOfNotNull(heard).toSet()).let { t.copy(clip = heard, previous = it.firstOrNull(), older = it.drop(1)) }
})

/**
 * This project's automation with the song curves of [kept] (a version's lanes): only what belongs
 * to the song (its points, jumps, a point per beat, « song only », a lane playing its song curve)
 * comes back; the loops and per-scene curves drawn since stay, a lane of a track deleted since
 * stays gone, and so does an effect's when another effect took its place ([effects]: the types the
 * curves were drawn on, by [SongVersion.effectKey]; C18-remix-117). A lane left with nothing goes.
 */
internal fun Project.withSongCurvesOf(kept: List<AutomationLane>, effects: Map<String, Int> = emptyMap()): List<AutomationLane> {
    fun exists(t: AutoTarget): Boolean {
        val drawnOn = if (t.kind == AutoTarget.INSERT_PARAM) effects[SongVersion.effectKey(t)] else null
        if (drawnOn != null && mixer.insertAt(t.ch, t.slot)?.type != drawnOn) return false
        val inst = AutoTarget.trackOfChannel(t.ch)
        val audio = AudioTrack.ofChannel(t.ch)
        return (inst == null || instrumentTracks.any { it.id == inst }) && (audio == null || audioTracks.any { it.id == audio })
    }
    val byTarget = kept.filter { exists(it.target) }.associateBy { it.target }
    fun songOf(lane: AutomationLane, from: AutomationLane?): AutomationLane = lane.copy(
        songValues = from?.songValues.orEmpty(),
        songJumps = from?.songJumps.orEmpty(),
        songPerBeat = from?.songPerBeat ?: false,
        songOnly = from?.songOnly ?: false,
        mode = when {
            from != null && (from.mode == AutomationLane.SONG || lane.mode == AutomationLane.SONG) -> from.mode
            from == null && lane.mode == AutomationLane.SONG -> AutomationLane.LOOP
            else -> lane.mode
        },
    )
    fun AutomationLane.blank(): Boolean =
        songValues.all { it == null } && values.all { it == null } && sceneValues.values.all { v -> v.all { it == null } }
    val updated = automation.map { songOf(it, byTarget[it.target]) }.filterNot { it.blank() }
    val added = byTarget.values.filter { k -> automation.none { it.target == k.target } }
        .map { k -> songOf(AutomationLane(k.target, hold = k.hold), k) }
        .filterNot { it.blank() }
    // C18-rythme-429: every lane taken, the version's curves have the room (its fade out is the song's end): the last
    // drawn of the curves it does not have leave it, no more of them than it takes.
    var over = updated.size + added.size - AutomationLane.MAX_LANES
    val room = updated.asReversed().filterNot { over > 0 && it.target !in byTarget && over-- > 0 }.asReversed()
    return room + added
}

/** Version [index] forgotten. */
fun Project.dropVersion(index: Int): Project =
    if (index !in songVersions.indices) this else copy(songVersions = songVersions.filterIndexed { i, _ -> i != index })
