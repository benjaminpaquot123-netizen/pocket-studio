package com.pocketstudio.model

/**
 * The part sheet (« Variation », « Fill à la fin », « Break », « Montée avant », « Fondu
 * d'entrée / de sortie », « Fin », « Énergie », length): each is one edit of the project (one
 * undo step), written with the project's ordinary scenes, song parts and song curves, so the
 * Mixeur, the scene grid and the timeline show what each button wrote and can change it. When
 * there is no room (24 scenes, 128 parts, 16 curves) the project comes back as it is.
 */
object PartIntents {
    const val BREAK_LABEL = "Break"
    const val FILL_LABEL = "Fill"
    const val ENDING_LABEL = "Fin"
    /** The label of the part [withCouplet] adds. */
    const val COUPLET_LABEL = "Couplet"

    /** Bars a Montée rises over, a Fin lasts, a Break lasts unless asked longer. */
    const val BARS = 4
    const val LONG_BARS = 8

    /** The kick pads (the kit's two kicks), taken out by a Break and a Fin. */
    val KICK_LANES = setOf(0, 1)

    /** Where the DJ filter rests (open) and how far Énergie 1 and 2 close it (a low-pass: darker). */
    const val FILTER_OPEN = 0.5f
    const val ENERGY_1_FILTER = 0.3f
    const val ENERGY_2_FILTER = 0.4f

    /** The build-up (« Montée ») just before the part it leads to. */
    const val BUILD_UP_TOP = 0.85f

    /** Where a fade-out lands on its last bar (−40 dB on the master's square law; the engine holds the last point). */
    const val FADE_FLOOR = 0.08f

    /** Fills by style family: a snare roll, a run down the toms, or hats that climb (see [fillOf]). */
    enum class Fill { Snare, Toms, Hats }

    /** The fill the style family of [family] calls for (none: the toms, the plainest). */
    fun fillOf(family: String?): Fill = when (family) {
        "Techno", "House" -> Fill.Snare
        "Bass music", "Hip-hop" -> Fill.Hats
        else -> Fill.Toms
    }

    private const val SNARE = 2
    private const val CLAP = 4
    private const val HAT = 5
    private const val TOM_LOW = 7
    // Pad 9 is the Snap's (format v2): a fill never writes it, the toms run on pads 8 and 7.
    private const val TOM_HIGH = 8

    /**
     * The last bar of a part's drums ([bar], [stepsPerBar] steps) with [fill] written over its
     * second half: the kick and the rest stay, the fill's own lanes are replaced there.
     */
    fun withFill(bar: DrumPattern, stepsPerBar: Int, fill: Fill): DrumPattern {
        val spb = stepsPerBar.coerceAtLeast(8)
        val half = spb / 2
        val lanes = bar.lanes.toMutableList()
        fun clear(lane: Int) { lanes[lane] = lanes[lane].copy(hits = lanes[lane].hits.filterKeys { it < half }) }
        fun put(lane: Int, step: Int, velocity: Float, repeats: Int = 1, ramp: Int = 0) {
            if (step !in 0 until spb) return
            lanes[lane] = lanes[lane].copy(hits = lanes[lane].hits + (step to Hit(velocity.coerceIn(0.2f, 1f), repeats, ramp = ramp)))
        }
        val n = spb - half
        when (fill) {
            Fill.Snare -> {
                clear(SNARE)
                // Eighths, then sixteenths climbing, the last two doubled.
                for (i in 0 until n) {
                    val step = half + i
                    val late = i >= n / 2
                    if (!late && i % 2 != 0) continue
                    put(SNARE, step, 0.5f + 0.5f * i / (n - 1), if (i >= n - 2) 2 else 1, if (i >= n - 2) 1 else 0)
                }
            }
            Fill.Hats -> {
                clear(HAT)
                // Sixteenths climbing, 32nds on the last beat, a doubled snare on the very end.
                for (i in 0 until n) put(HAT, half + i, 0.4f + 0.6f * i / (n - 1), if (i >= n - 4) 2 else 1, if (i >= n - 4) 1 else 0)
                put(SNARE, spb - 1, 1f, 2, 1)
            }
            Fill.Toms -> {
                listOf(TOM_HIGH, TOM_LOW, SNARE).forEach(::clear)
                // Down the toms in eighths, two doubled snares to end.
                val order = listOf(TOM_HIGH, TOM_HIGH, TOM_HIGH, TOM_LOW, TOM_LOW, TOM_LOW, SNARE, SNARE)
                for (i in 0 until n) {
                    val lane = order[(i * order.size / n).coerceIn(0, order.size - 1)]
                    if (lane != SNARE && i % 2 != 0) continue
                    put(lane, half + i, 0.75f + 0.25f * i / (n - 1), if (lane == SNARE) 2 else 1, if (lane == SNARE) 1 else 0)
                }
            }
        }
        return bar.copy(lanes = lanes)
    }

    /** [d] with Énergie 4's extra layer: hats on the off-eighths and claps on the even beats, where the loop has none. */
    fun withExtraLayer(d: DrumPattern, stepsPerBar: Int): DrumPattern {
        val spb = stepsPerBar.coerceAtLeast(8)
        val lanes = d.lanes.toMutableList()
        val hats = (0 until d.steps).filter { it % 4 == 2 && it !in lanes[HAT].hits }.associateWith { Hit(0.55f) }
        val claps = (0 until d.steps).filter { (it % spb) % 4 == 0 && ((it % spb) / 4) % 2 == 1 && it !in lanes[CLAP].hits }.associateWith { Hit(0.8f) }
        lanes[HAT] = lanes[HAT].copy(hits = lanes[HAT].hits + hats)
        lanes[CLAP] = lanes[CLAP].copy(hits = lanes[CLAP].hits + claps)
        return d.copy(lanes = lanes)
    }

    /** [d] without its kicks (a Break, a Fin). */
    fun withoutKick(d: DrumPattern): DrumPattern = d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i in KICK_LANES) l.copy(hits = emptyMap()) else l })
}

/** The style family the song was made in (« Techno », « House », …), null for a project made by hand. */
val Project.styleFamily: String? get() = style?.let { StarterWizard.style(it)?.family }

/** How many parts of the song play the scene of part [index] (this one included; 0: no such part). */
fun Project.partPlayedTimes(index: Int): Int {
    val s = song.getOrNull(index)?.scene ?: return 0
    // A voice or a passage of the song kept from the scene is not changed by editing it.
    return song.count { part -> part.scene == s || part.play.any { (key, at) -> at == s && key != SongPart.REMIX && !key.startsWith("audio:") } }
}

/** The first slot free for a new scene (empty, unnamed, not shown, no take, not in the song), or null when all are taken. */
internal fun Project.freeSceneSlot(): Int? {
    val all = allScenes
    val takes = scenesWithTakes()
    // A passage of the song waits in its scene, written or not: that slot is taken.
    val used = song.flatMap { listOf(it.scene) + it.play.values }.toSet() + remix.cells.map { it.scene }
    return all.indices.firstOrNull { it != scene && all[it].isEmpty && all[it].label.isBlank() && it !in takes && it !in used }
        ?: all.size.takeIf { it < Scene.MAX }
}

/** Scene [from] copied into slot [to] (its per-scene automation and its effects' scenes too) under [label]; the scene shown stays. */
internal fun Project.copyScene(from: Int, to: Int, label: String): Project {
    val shown = scene
    // Named first: a copy of an empty scene would be tidied away, and the part made from it with it.
    val slots = syncScenes().let { p -> p.copy(scenes = p.allScenes + List((to + 1 - p.allScenes.size).coerceAtLeast(0)) { Scene() }) }
    val named = slots.copy(scenes = slots.scenes.mapIndexed { i, s -> if (i == to) s.copy(label = label) else s })
    return named.switchScene(from).copySceneTo(to).renameScene(to, label).switchScene(shown)
}

/** Scene [index] changed by [transform] (the scene shown included: its content follows). */
internal fun Project.editScene(index: Int, transform: (Scene) -> Scene): Project {
    val synced = syncScenes()
    val all = synced.allScenes
    if (index !in all.indices) return synced
    val list = all.mapIndexed { i, s -> if (i == index) transform(s) else s }
    return if (index == synced.scene) synced.showing(list, index) else synced.copy(scenes = list).syncScenes()
}

/** The label of a variation of a scene labelled [label]: "Drop 2", then "Drop 3" (a free number); blank stays blank. */
internal fun Project.variationLabel(label: String): String {
    if (label.isBlank()) return ""
    val numbered = Regex("""^(.+) (\d+)$""").matchEntire(label)
    val base = numbered?.groupValues?.get(1) ?: label
    val taken = allScenes.map { it.label }.toSet()
    var n = (numbered?.groupValues?.get(2)?.toIntOrNull() ?: 1) + 1
    // A long name gives up its end, never its number: a variation is told by it.
    fun numbered(k: Int) = " $k".let { base.take(Scene.MAX_LABEL - it.length).trimEnd() + it }
    while (numbered(n) in taken) n++
    return numbered(n)
}

/** Part [index] with [edit]. */
private fun Project.editPart(index: Int, edit: (SongPart) -> SongPart): Project =
    copy(song = song.mapIndexed { i, p -> if (i == index) edit(p) else p })

/** The song curve on [target] changed by [transform] (a new song curve when none; null when the 16 lanes are taken). */
internal fun Project.withSongLane(target: AutoTarget, songOnly: Boolean = false, transform: (AutomationLane) -> AutomationLane): Project? {
    val i = automation.indexOfFirst { it.target == target }
    if (i >= 0) {
        val lane = automation[i]
        // A loop or per-scene lane on this setting: its song curve is written beside its steps (the song mode wins while the song plays).
        val song = if (lane.mode == AutomationLane.SONG) lane else lane.copy(mode = AutomationLane.SONG)
        return copy(automation = automation.mapIndexed { k, l -> if (k == i) transform(song).sanitized() else l })
    }
    if (automation.size >= AutomationLane.MAX_LANES) return null
    val lane = AutomationLane(target, mode = AutomationLane.SONG, songOnly = songOnly)
    return copy(automation = automation + transform(lane).sanitized())
}

/** The song curve without its points (and jumps) from point [from] to point [to] (bars, or beats: see [AutomationLane.pointsPerBar]). */
internal fun AutomationLane.clearSongRange(from: Int, to: Int): AutomationLane {
    if (to < from) return this
    val values = songValues.mapIndexed { i, v -> if (i in from..to) null else v }
    return copy(songValues = values.dropLastWhile { it == null }, songJumps = songJumps.filter { it !in from..to })
}

/** The song curve's value on its point [point] (a bar, or a beat) as it is now (its setting when it has no points). */
private fun Project.songValueAt(lane: AutomationLane, point: Int): Float =
    if (lane.hasPoints) lane.songCurve(maxOf(songBars * lane.pointsPerBar(beatsPerBar), point + 1).coerceAtMost(lane.maxSongPoints)).getOrNull(point) ?: settingOf(lane.target)
    else settingOf(lane.target)

/** The bar song part [index] starts on. */
fun Project.partBar(index: Int): Int = songStepOf(index) / stepsPerBar

/** Bars song part [index] lasts. */
fun Project.partBars(index: Int): Int = (partSteps(song[index]) / stepsPerBar).coerceAtLeast(1)

/** True when [part]'s drums play a one-bar « Fill » or « Crash » scene (at energy 4 « Fill + »): a piece cut from a part, not its loop. */
private fun Project.isDrumBrick(part: SongPart): Boolean {
    val drums = part.play[SongPart.DRUMS]?.let { allScenes.getOrNull(it) }?.takeIf { it.drums.steps <= stepsPerBar } ?: return false
    return drums.label.removeSuffix(Scene.ENERGY_SUFFIX).let { it == PartIntents.FILL_LABEL || it == DrumArrangement.CRASH_LABEL }
}

/**
 * Part [index] as a part made from it sounds: itself, or for a fill's or a crash's bar the same with the drums
 * (silent ones too) of the part it was cut from, the nearest piece of its scene (its scene's drums when there is none).
 */
fun Project.partToFollow(index: Int): SongPart {
    val part = song[index]
    if (!isDrumBrick(part)) return part
    val around = song.take(index).asReversed().takeWhile { it.scene == part.scene } + song.drop(index + 1).takeWhile { it.scene == part.scene }
    // The part before made its own since: the fill is still its own ([endsOnFill]).
    val before = song.getOrNull(index - 1)?.takeIf { !isDrumBrick(it) && endsOnFill(index - 1) }
    val body = around.firstOrNull { !isDrumBrick(it) } ?: before ?: return part.copy(play = part.play - SongPart.DRUMS, from = part.from - SongPart.DRUMS)
    val drums = body.play[SongPart.DRUMS]
    return part.copy(
        play = if (drums == null) part.play - SongPart.DRUMS else part.play + (SongPart.DRUMS to drums),
        from = part.from - SongPart.DRUMS,
        muted = if (body.plays(SongPart.DRUMS)) part.muted - SongPart.DRUMS else part.muted + SongPart.DRUMS,
    )
}

/** What [part] plays that belongs to a scene and is not copied with it: its takes and its passage of the song, each with its scene. */
private fun Project.heldByScene(part: SongPart): Map<String, Int> {
    val takes = audioTracks.filter { t -> t.clip?.let { !it.song && it.scene != null && it.belongsTo(part.sceneFor(SongPart.audio(t.id))) } == true }
    return (takes.map { SongPart.audio(it.id) } + passageKey(part)).associateWith { part.sceneFor(it) }
}

/** This pattern's hits and loops on the pads of [pads] (their sounds stay). */
private fun DrumPattern.onPadsOf(pads: DrumPattern): DrumPattern =
    copy(lanes = lanes.mapIndexed { i, l -> l.copy(sample = pads.lanes.getOrNull(i)?.sample, pan = pads.lanes.getOrNull(i)?.pan ?: 0f) })

/** This scene with, on each track of [part] that plays another of [scenes], what it plays there. */
private fun Scene.asPlayedBy(part: SongPart, scenes: List<Scene>): Scene {
    var out = this
    for ((key, at) in part.play) {
        val s = scenes.getOrNull(at) ?: continue
        val id = key.takeIf { it.startsWith("inst:") }?.removePrefix("inst:")?.toIntOrNull()
        out = when {
            key == SongPart.DRUMS -> out.copy(drums = s.drums.onPadsOf(out.drums))
            key == SongPart.ACID -> out.copy(acid = out.acid.copy(length = s.acid.length, steps = s.acid.steps, locked = s.acid.locked))
            id == 0 -> out.copy(synthNotes = s.synthNotes)
            id != null -> out.copy(trackNotes = s.trackNotes[id]?.let { out.trackNotes + (id to it) } ?: (out.trackNotes - id))
            else -> out
        }
    }
    return out
}

/** A recorded voice or the Remix's song is heard over part [index]. */
private fun Project.recordingHeard(index: Int): Boolean {
    val part = song[index]
    return audioTracks.any { audioSpans(it.id)[index].isNotEmpty() } ||
        (remix.setId != null && part.plays(SongPart.REMIX) && (passageKey(part).isNotEmpty() || remixSpans()[index].isNotEmpty()))
}

/**
 * « Variation »: part [index] gets a copy of its scene, its own to change (the parts that shared
 * the scene keep it), and the copy is shown for editing. Unchanged when the 24 scenes are taken.
 */
fun Project.variationOfPart(index: Int): Project {
    val part = song.getOrNull(index) ?: return this
    val slot = freeSceneSlot() ?: return this
    val held = heldByScene(part)
    val bars = partBars(index)
    // A fill's or a crash's bar gets its drums in its scene: played from the shared « Fill », a hit put here changed the others.
    val own = part.play[SongPart.DRUMS]?.takeIf { isDrumBrick(part) }?.let { allScenes.getOrNull(it)?.drums }
    var p = copyScene(part.scene, slot, variationLabel(allScenes.getOrNull(part.scene)?.label.orEmpty())).switchScene(slot)
    if (own != null) p = p.editScene(slot) { it.copy(drums = own.onPadsOf(it.drums)) }
    p = p.editPart(index) {
        val moved = it.copy(scene = slot, play = it.play.filterValues { s -> s != slot } + held)
        if (own == null) moved else moved.copy(play = moved.play - SongPart.DRUMS, from = moved.from - SongPart.DRUMS)
    }
    if (p.partBars(index) != bars) p = p.editPart(index) { it.copy(bars = bars, repeats = 1) }
    return p.syncScenes()
}

/**
 * « Fill à la fin »: the last bar of part [index] plays a one-bar « Fill » scene on the drums
 * only (its last bar with the style family's fill, [PartIntents.withFill]); the other tracks
 * carry on as before. The part is cut in two for it (the rest of the song keeps its place).
 * On a part whose drums are silent the fill alone is heard, without the beat under it.
 * Unchanged when it already ends on a fill ([endsOnFill]), or when scenes or parts are all taken.
 */
fun Project.fillAtEnd(index: Int, family: String? = styleFamily): Project {
    val part = song.getOrNull(index) ?: return this
    if (endsOnFill(index)) return this
    val total = partBars(index)
    if (total < 1 || (total > 1 && song.size >= SongPart.MAX_PARTS)) return this
    val slot = freeSceneSlot() ?: return this
    val spb = stepsPerBar
    // The drums heard on the part's last bar: the loop's bar that falls there.
    val drums = allScenes.getOrNull(part.sceneFor(SongPart.DRUMS))?.drums ?: DrumPattern()
    val loopBars = (drums.steps / spb).coerceAtLeast(1)
    val played = part.fromBars(SongPart.DRUMS) + total - 1
    val lastBar = played % loopBars
    val bar = DrumPattern(
        steps = spb,
        lanes = drums.lanes.map { lane ->
            // A pad's own loop (a polyrhythm) would cut the fill's bar: the hits it plays on that bar are written out.
            val loop = lane.loopSteps(drums.steps).coerceAtLeast(1)
            val hits = when {
                !part.plays(SongPart.DRUMS) -> emptyMap()
                lane.length == 0 -> lane.hits.filterKeys { it in lastBar * spb until (lastBar + 1) * spb }.mapKeys { it.key - lastBar * spb }
                else -> (0 until spb).mapNotNull { k -> ((played * spb + k) % loop).let { at -> lane.hits[at]?.let { k to it.within(at, loop) } } }.toMap()
            }
            lane.copy(hits = hits, sample = null, pan = 0f, length = 0)
        },
    )
    val fill = Scene(drums = PartIntents.withFill(bar, spb, PartIntents.fillOf(family)), label = PartIntents.FILL_LABEL)
    val synced = syncScenes()
    val list = synced.allScenes + List((slot + 1 - synced.allScenes.size).coerceAtLeast(0)) { Scene() }
    var p = synced.copy(scenes = list.mapIndexed { i, s -> if (i == slot) fill else s }).syncScenes()
    val keys = p.partKeys + p.passageKey(part)
    val last = part.copy(
        bars = 1, repeats = 1,
        from = keys.filter { it != SongPart.DRUMS }.associateWith { (part.fromBars(it) + total - 1).coerceAtMost(SongPart.MAX_FROM) },
        play = part.play + (SongPart.DRUMS to slot),
        muted = part.muted - SongPart.DRUMS,
    )
    if (total == 1) return p.editPart(index) { last.copy(bars = part.bars, repeats = part.repeats, from = part.from - SongPart.DRUMS) }
    val sceneBars = (p.sceneSteps(part.scene) / spb).coerceAtLeast(1)
    val first = if (part.bars == null && (total - 1) % sceneBars == 0) part.copy(repeats = (total - 1) / sceneBars) else part.copy(bars = total - 1, repeats = 1)
    // A cut, as « Couper la partie » makes one: the song lasts as long, its curves and clips stay put.
    return p.copy(song = p.song.take(index) + first + last + p.song.drop(index + 1))
}

/** True when [part] is the one-bar fill [fillAtEnd] writes (its drums play a « Fill » scene, at energy 4 « Fill + »). */
fun Project.isFillPart(part: SongPart): Boolean =
    part.play[SongPart.DRUMS]?.let { allScenes.getOrNull(it)?.label?.removeSuffix(Scene.ENERGY_SUFFIX) } == PartIntents.FILL_LABEL

/** True when part [index] ends on a fill: it is the fill, or its own fill comes right after it: the same scene (or the one it was varied from), carried on from inside it, as [fillAtEnd] cut it. */
fun Project.endsOnFill(index: Int): Boolean {
    val part = song.getOrNull(index) ?: return false
    if (isFillPart(part)) return true
    val next = song.getOrNull(index + 1) ?: return false
    if (!isFillPart(next) || partBars(index + 1) != 1) return false
    // C18T-N3: the next part's fill, when that whole part is one, starts where that part does: it carries nothing on.
    // C18T-N6: any track says so, the 303 may have changed scene since.
    val carriesOn = (partKeys + SongPart.REMIX).any { it != SongPart.DRUMS && next.fromBars(it) > part.fromBars(it) }
    return carriesOn && (next.scene == part.scene || variedFrom(part.scene, next.scene))
}

/**
 * True when scene [scene] looks like a variation of scene [source] ([variationOfPart]): the same section, a number at least
 * as high (a variation always takes a higher one: « Drop 2 » is never what « Drop 1 » came from), and something of it left.
 */
fun Project.variedFrom(scene: Int, source: Int): Boolean {
    val synced = syncScenes()
    val a = synced.allScenes.getOrNull(scene) ?: return false
    val b = synced.allScenes.getOrNull(source) ?: return false
    val labels = synced.allScenes.map { it.label }
    fun plain(s: Scene) = s.label.removeSuffix(Scene.ENERGY_SUFFIX)
    fun number(s: Scene) = SCENE_NUMBER.find(plain(s))?.groupValues?.get(1)?.toIntOrNull() ?: 1
    val sameSection = sectionScene(scene, labels) == sectionScene(source, labels) || SCENE_NUMBER.replace(plain(a), "") == SCENE_NUMBER.replace(plain(b), "")
    return sameSection && number(a) >= number(b) && a.sharesWith(b)
}

private val SCENE_NUMBER = Regex(""" (\d+)$""")

/** One pad, the 303 or one instrument plays the same in both scenes (two empty ones share their emptiness). */
private fun Scene.sharesWith(other: Scene): Boolean {
    if (isEmpty || other.isEmpty) return isEmpty && other.isEmpty
    fun same(a: NoteClip?, b: NoteClip?) = a != null && a.notes.isNotEmpty() && a.notes == b?.notes
    return drums.lanes.zip(other.drums.lanes).any { (a, b) -> a.hits.isNotEmpty() && a.hits == b.hits } ||
        (acid.steps.any { it.gate } && acid.steps == other.acid.steps) ||
        same(synthNotes, other.synthNotes) || trackNotes.any { (id, clip) -> same(clip, other.trackNotes[id]) }
}

/** The remix's key while [part] plays a passage of the song (a loop, like a track's), else none. */
internal fun Project.passageKey(part: SongPart): List<String> =
    if (remixCellOf(part.sceneFor(SongPart.REMIX)) >= 0) listOf(SongPart.REMIX) else emptyList()

/**
 * « Break »: a new part right after part [index], [bars] bars long, playing what it plays without the kicks,
 * with the 303 and the bass tracks silent; the pads, the voices, the song's passage and the rest stay. When that
 * leaves nothing to hear, the basses stay, and the kick when there is nothing else. Unchanged when scenes or parts are all taken.
 */
fun Project.breakAfter(index: Int, bars: Int = PartIntents.BARS): Project {
    if (index !in song.indices || song.size >= SongPart.MAX_PARTS) return this
    val part = partToFollow(index)
    val slot = freeSceneSlot() ?: return this
    val scenes = allScenes
    val held = heldByScene(part)
    val n = bars.coerceIn(1, SongPart.MAX_BARS)
    val copied = copyScene(part.scene, slot, PartIntents.BREAK_LABEL)
    fun made(muted: Set<String>, kick: Boolean): Project {
        val p = copied.editScene(slot) { own -> own.asPlayedBy(part, scenes).let { if (kick) it else it.copy(drums = PartIntents.withoutKick(it.drums)) } }
        val sceneBars = (p.sceneSteps(slot) / stepsPerBar).coerceAtLeast(1)
        val added = if (n % sceneBars == 0 && n / sceneBars <= SongPart.MAX_REPEATS) SongPart(slot, n / sceneBars, muted, held) else SongPart(slot, 1, muted, held, bars = n)
        return p.copy(song = p.song.take(index + 1) + added + p.song.drop(index + 1))
            .followArrangement(this, song.indices.toList().let { it.take(index + 1) + null + it.drop(index + 1) })
    }
    fun heard(p: Project) = p.partHeard(p.song[index + 1]) || p.recordingHeard(index + 1)
    val plain = made(part.muted + copied.bassKeys(), kick = false)
    if (heard(plain)) return plain
    return made(part.muted, kick = false).takeIf(::heard) ?: made(part.muted, kick = true).takeIf(::heard) ?: plain
}

/**
 * « Montée avant »: over the [bars] bars before part [index], the whole mix's build-up (the
 * Live page's « Montée »: a filter that climbs, then stutters) rises from nothing to
 * [PartIntents.BUILD_UP_TOP] and drops back on the part's first bar; the assistant's riser
 * track, when the part before holds its note, opens with it and hits on the part's first beat.
 * Song curves only: a part looped on its own stays quiet. Unchanged for the first part, or
 * with the 16 curves taken.
 */
fun Project.buildUpBefore(index: Int, bars: Int = PartIntents.BARS): Project {
    if (index !in song.indices) return this
    val start = partBar(index)
    val rise = minOf(bars, start)
    if (rise <= 0 || start >= AutomationLane.MAX_SONG_BARS - 1) return this
    val from = start - rise
    // A curve counts bars or beats: its points are counted its own way. One bar alone climbs over its beats.
    fun fine(lane: AutomationLane) = if (rise == 1) lane.perBeat(beatsPerBar) else lane
    var p = withSongLane(AutoTarget.live(AutoTarget.LIVE_BUILD_UP), songOnly = true) { l ->
        val lane = fine(l)
        val u = lane.pointsPerBar(beatsPerBar)
        lane.clearSongRange(from * u, start * u)
            .withSongPoint(from * u, 0f).withSongPoint(lastPoint(from, start, u), PartIntents.BUILD_UP_TOP)
            .withSongPoint(start * u, 0f).withSongJump(start * u, true)
    } ?: return this
    // The riser: its filter opens over the Montée and its impact lands on the first beat.
    val riser = p.riserTrackId() ?: return p
    val ch = InstrumentTrack.mixerChannel(riser)
    if (p.mixer.insertAt(ch, 0)?.effect != EffectType.FILTER) return p
    val key = SongPart.inst(riser)
    val before = p.song[index - 1]
    val held = p.allScenes.getOrNull(before.sceneFor(key))?.let { s -> if (riser == 0) s.synthNotes else s.trackNotes[riser] }?.notes?.isNotEmpty() == true
    if (!held) return p
    p = p.withSongLane(AutoTarget(AutoTarget.INSERT_PARAM, ch, 0, 0), songOnly = true) { own ->
        val lane = fine(own)
        val u = lane.pointsPerBar(beatsPerBar)
        var l = lane.clearSongRange(from * u, (start + 1) * u)
        if (from > 0) l = l.withSongPoint(from * u - 1, 0f)
        l.withSongPoint(from * u, 0.3f).withSongPoint(lastPoint(from, start, u), 0.9f)
            .withSongPoint(start * u, 1f).withSongJump(start * u, true).withSongPoint((start + 1) * u, 0f)
    } ?: p
    return p
}

/**
 * The point a slope over bars [start] until [end] arrives on, [u] points a bar: its last bar, or its
 * last beat when it has one bar only.
 */
private fun lastPoint(start: Int, end: Int, u: Int): Int = if (end - start > 1) (end - 1) * u else maxOf(start * u, end * u - 1)

/** « Fondu d'entrée »: the whole mix rises from silence over part [index] (a song curve on [AutoTarget.masterVolume]). */
fun Project.fadeIn(index: Int): Project = fade(index, inward = true)

/** « Fondu de sortie »: the whole mix dies away over part [index]; the next part, if any, plays at its level again. */
fun Project.fadeOut(index: Int): Project = fade(index, inward = false)

private fun Project.fade(index: Int, inward: Boolean): Project {
    if (index !in song.indices) return this
    val start = partBar(index)
    val last = AutomationLane.MAX_SONG_BARS - 1
    if (start >= last) return this
    val end = minOf(start + partBars(index), last)
    return withSongLane(AutoTarget.masterVolume()) { own ->
        // One bar has one point: its fade is drawn on its beats (the rest of the curve sounds the same).
        val lane = if (end - start == 1) own.perBeat(beatsPerBar) else own
        val u = lane.pointsPerBar(beatsPerBar)
        val first = start * u
        val final = lastPoint(start, end, u)
        val next = end * u
        val total = songBars * u
        val before = if (first > 0) songValueAt(lane, first - 1) else null
        val after = songValueAt(lane, next)
        var l = lane.clearSongRange(first, next)
        if (inward) {
            if (before != null) l = l.withSongPoint(first - 1, before)
            l = l.withSongPoint(first, 0f).withSongJump(first, first > 0).withSongPoint(final, 1f)
            if (next < total) l = l.withSongPoint(next, after)
        } else {
            l = l.withSongPoint(first, 1f).withSongPoint(final, PartIntents.FADE_FLOOR)
            if (next < total) l = l.withSongPoint(next, after).withSongJump(next, true)
        }
        l
    } ?: this
}

/**
 * « Fin »: a real ending after the last part: a copy of it without the kicks and the basses (the basses stay
 * when nothing else would play a note, no voice nor song: kick and bass only; the kick when it is alone),
 * [PartIntents.BARS] bars long, the riser's impact on its first beat when the project has that
 * track, the whole mix fading out over it, and the song stops there. Unchanged when the song
 * already stops on its ending ([hasEnding]), or when scenes or parts are all taken.
 */
fun Project.withEnding(): Project {
    val lastIndex = song.lastIndex
    if (lastIndex < 0 || song.size >= SongPart.MAX_PARTS || hasEnding()) return this
    val last = partToFollow(lastIndex)
    val slot = freeSceneSlot() ?: return this
    val riser = riserTrackId()
    val scenes = allScenes
    val held = heldByScene(last)
    val copied = copyScene(last.scene, slot, PartIntents.ENDING_LABEL)
    val n = PartIntents.BARS
    val riserKey = listOfNotNull(riser?.let { SongPart.inst(it) }).toSet()
    fun made(muted: Set<String>, kick: Boolean): Project {
        val q = copied.editScene(slot) { own ->
            val s = own.asPlayedBy(last, scenes)
            val out = if (kick) s else s.copy(drums = PartIntents.withoutKick(s.drums))
            if (riser == null) return@editScene out
            val hit = NoteClip(steps = s.stepsFor(stepsPerBar).coerceIn(NoteClip.MIN_STEPS, NoteClip.MAX_STEPS), notes = listOf(Note(0, 2 * NoteClip.TICKS_PER_STEP, StarterWizard.RISER_PITCH, 1f)))
            if (riser == 0) out.copy(synthNotes = hit) else out.copy(trackNotes = out.trackNotes + (riser to hit))
        }
        val sceneBars = (q.sceneSteps(slot) / stepsPerBar).coerceAtLeast(1)
        val added = if (n % sceneBars == 0) SongPart(slot, n / sceneBars, muted - riserKey, held) else SongPart(slot, 1, muted - riserKey, held, bars = n)
        return q.copy(song = q.song + added, songLoops = false).followArrangement(this, song.indices.toList() + null)
    }
    // Acidcore grave 1: the basses go only when a melody, a pad, a voice or the song still plays over the fade; a part
    // of kick and bass alone keeps its basses, or the « Fin » would fade out over silence.
    val withoutBasses = made(last.muted + copied.bassKeys(), kick = false)
    val melodyLeft = withoutBasses.partView(withoutBasses.song.last()).instrumentTracks.any { it.id != riser && it.notes.notes.isNotEmpty() } ||
        withoutBasses.recordingHeard(withoutBasses.song.lastIndex)
    // The riser's one hit is not the ending's music.
    fun heard(q: Project) = q.partHeard(q.song.last().let { it.copy(muted = it.muted + riserKey) })
    var p = if (melodyLeft) withoutBasses
    else made(last.muted, kick = false).let { basses -> if (heard(basses)) basses else made(last.muted, kick = true).takeIf(::heard) ?: basses }
    val ending = p.song.lastIndex
    if (riser != null) {
        val ch = InstrumentTrack.mixerChannel(riser)
        val start = p.partBar(ending)
        if (p.mixer.insertAt(ch, 0)?.effect == EffectType.FILTER && start < AutomationLane.MAX_SONG_BARS - 1) {
            p = p.withSongLane(AutoTarget(AutoTarget.INSERT_PARAM, ch, 0, 0), songOnly = true) { lane ->
                val u = lane.pointsPerBar(beatsPerBar)
                var l = lane.clearSongRange(start * u, (start + 1) * u)
                if (start > 0) l = l.withSongPoint(start * u - 1, 0f)
                l.withSongPoint(start * u, 1f).withSongJump(start * u, true).withSongPoint((start + 1) * u, 0f)
            } ?: p
        }
    }
    return p.fadeOut(ending)
}

/** True when the song stops on its « Fin » ([withEnding]), or on a variation of it (« Fin 2 »). */
fun Project.hasEnding(): Boolean = song.lastOrNull()?.let { ENDING.matches(sceneLabel(it.scene)) } == true

private val ENDING = Regex("""${PartIntents.ENDING_LABEL}( \d+)?""")

/**
 * Tour 11, G4 (seat Ad): where a part added « at the end » goes: before the song's last part when that part is its
 * « Fin » ([withEnding]: the song stops there, the mix fades out over it), else after the last part. The ending stays
 * last, and the new part plays at the mix's level (the fade moves along with the ending).
 */
fun Project.songEndPlace(): Int = if (song.size > 1 && hasEnding()) song.lastIndex else song.size

/**
 * The energy of part [index], 1 to 4, read from what plays in it: 1 pads (and voices) only,
 * 2 with the basses, 3 with the drums, 4 with the drums' extra layer ([withPartEnergy]).
 */
fun Project.partEnergy(index: Int): Int {
    val part = song.getOrNull(index) ?: return 3
    val drumsOn = part.plays(SongPart.DRUMS)
    val layer = part.play[SongPart.DRUMS]?.let { allScenes.getOrNull(it)?.label?.endsWith(Scene.ENERGY_SUFFIX) } == true
    val bassOn = bassKeys().any { part.plays(it) }
    return when {
        drumsOn && layer -> 4
        drumsOn -> 3
        bassOn -> 2
        else -> 1
    }
}

/**
 * « Énergie » [level] (1..4) for part [index]: 1 the pads and the voices alone, the mix darkened
 * (the DJ filter closed a little over the part); 2 the basses back, a touch darker; 3 everything
 * as the scene plays it, the filter open; 4 the drums with an extra layer (hats on the
 * off-beats, claps on the even beats) in a scene of their own (« Drop + ») for this part. The
 * pads and the voices keep what they had. The filter's curve is only written when the level
 * asks for it or a curve already moves it.
 */
fun Project.withPartEnergy(index: Int, level: Int): Project = partEnergyOf(index, level).first

/**
 * True when « Énergie » [level] on part [index] would have left it silent: a sound
 * is kept there instead (the voice first, else the bass, else the drums) and the sheet says so.
 */
fun Project.energyKeepsASound(index: Int, level: Int): Boolean = partEnergyOf(index, level).second

/** The pieces of the part of the song piece [index] belongs to (« Drop », « Drop 2 », its crash bar), itself included. */
fun Project.partPieces(index: Int): IntRange = songSections().firstOrNull { index in it } ?: IntRange.EMPTY

/** « Énergie » [level] on every piece of the part that piece [index] belongs to ([partPieces]). */
fun Project.withWholePartEnergy(index: Int, level: Int): Project = partPieces(index).fold(this) { p, i -> p.withPartEnergy(i, level) }

/** Something sounds in [part]: a drum hit, a 303 note or a track's note (audio tracks aside). */
fun Project.partHeard(part: SongPart): Boolean {
    val v = partView(part)
    return v.drums.lanes.any { it.hits.isNotEmpty() } || v.acid.steps.any { it.gate } || v.instrumentTracks.any { it.notes.notes.isNotEmpty() }
}

/**
 * The level goes to part [index] alone (C18T-25, V1-058): the pieces beside it (its variations, its
 * fill) are parts of their own on screen and keep their level. C1: a part the level would silence keeps one sound.
 */
private fun Project.partEnergyOf(index: Int, level: Int): Pair<Project, Boolean> {
    val part = song.getOrNull(index) ?: return this to false
    val l = level.coerceIn(1, 4)
    val keys = partKeys
    val bass = bassKeys()
    val kept = (padTrackIds().map { SongPart.inst(it) } + audioTracks.map { SongPart.audio(it.id) }).toSet() + SongPart.REMIX
    val others = keys.filter { it != SongPart.DRUMS && it !in bass && it !in kept }
    val silent = when (l) {
        1 -> setOf(SongPart.DRUMS) + bass + others
        2 -> setOf(SongPart.DRUMS) + others
        else -> emptySet()
    }
    var keptASound = false
    var muted = silent + (part.muted intersect kept)
    if (muted.isNotEmpty() && partHeard(part) && !partHeard(part.copy(muted = muted))) {
        // What a silent part gets back first: its voice, else its bass, else its drums.
        val back = (others + bass + SongPart.DRUMS).firstOrNull { it in muted && partHeard(part.copy(muted = muted - it)) }
        if (back != null) { muted = muted - back; keptASound = true }
    }
    var p = editPart(index) { it.copy(muted = muted) }
    val layer = part.play[SongPart.DRUMS]?.takeIf { isEnergyLayer(it) }
    if (l == 4 && layer == null) {
        val (next, slot) = p.withEnergyLayer(part.sceneFor(SongPart.DRUMS))
        if (slot != null) p = next.editPart(index) { it.copy(play = it.play + (SongPart.DRUMS to slot)) }
    } else if (l < 4 && layer != null) {
        // Its own drums again: its scene's, or the fill's or the crash's the layer was put on.
        val base = energyBase(layer, part.scene)
        p = p.editPart(index) { it.copy(play = if (base == part.scene) it.play - SongPart.DRUMS else it.play + (SongPart.DRUMS to base)) }
    }
    // The filter: closed a little for 1 and 2, open for 3 and 4 (only when a curve already moves it), over the part.
    val target = AutoTarget.live(AutoTarget.LIVE_FILTER)
    val value = when (l) { 1 -> PartIntents.ENERGY_1_FILTER; 2 -> PartIntents.ENERGY_2_FILTER; else -> PartIntents.FILTER_OPEN }
    if (l <= 2 || p.automation.any { it.target == target }) {
        val start = p.partBar(index)
        val end = start + p.partBars(index)
        if (end <= AutomationLane.MAX_SONG_BARS) {
            p = p.withSongLane(target, songOnly = true) {
                val u = it.pointsPerBar(beatsPerBar)
                it.withSongZone(start * u, end * u - 1, value, PartIntents.FILTER_OPEN, p.songBars * u)
            } ?: p
        }
    }
    return p to keptASound
}

private fun Project.isEnergyLayer(scene: Int): Boolean = allScenes.getOrNull(scene)?.label?.endsWith(Scene.ENERGY_SUFFIX) == true

/** The name of scene [base]'s energy layer (« Drop + »). */
private fun Project.energyLabel(base: Int): String =
    (sceneLabel(base).ifBlank { null } ?: Scene.NAMES.getOrElse(base) { "?" }).take(Scene.MAX_LABEL - Scene.ENERGY_SUFFIX.length) + Scene.ENERGY_SUFFIX

/** True when scene [layer] still plays the drums of scene [base] with the extra layer. */
private fun Project.layersDrumsOf(layer: Int, base: Int): Boolean {
    val made = PartIntents.withExtraLayer(allScenes[base].drums, stepsPerBar)
    val own = allScenes[layer].drums
    return own.steps == made.steps && own.lanes.map { it.hits } == made.lanes.map { it.hits } && own.lanes.map { it.length } == made.lanes.map { it.length }
}

/** The scene playing scene [base]'s drums with the extra layer: the one the song has, else a new one (null: the 24 scenes are taken). */
private fun Project.withEnergyLayer(base: Int): Pair<Project, Int?> {
    if (base !in allScenes.indices) return this to null
    val label = energyLabel(base)
    val used = song.mapNotNull { it.play[SongPart.DRUMS] }.toSet()
    used.sorted().firstOrNull { it != base && sceneLabel(it) == label && layersDrumsOf(it, base) }?.let { return this to it }
    val slot = freeSceneSlot() ?: return this to null
    return copyScene(base, slot, label).editScene(slot) { s -> s.copy(drums = PartIntents.withExtraLayer(s.drums, stepsPerBar)) } to slot
}

/** The scene whose drums energy layer [layer] was made from, for a part playing scene [own] ([own] when none is found). */
private fun Project.energyBase(layer: Int, own: Int): Int {
    val label = sceneLabel(layer)
    val named = (listOf(own) + allScenes.indices.filter { it != own }).filter { it in allScenes.indices && it != layer && !isEnergyLayer(it) && energyLabel(it) == label }
    // Two fills have the same name: the one it still sounds like; hits changed since, the name alone.
    return named.firstOrNull { layersDrumsOf(layer, it) }
        ?: named.firstOrNull()
        // Renamed since the layer was made: the scene whose drums it still plays.
        ?: (listOf(own) + allScenes.indices).firstOrNull { it in allScenes.indices && it != layer && !isEnergyLayer(it) && layersDrumsOf(layer, it) }
        ?: own
}

/** Bars song part [index] lasts (0 when there is none). */
fun Project.partBarCount(index: Int): Int = if (song.getOrNull(index) == null) 0 else partBars(index)

/** C5 « + » / « − »: part [index] [by] bars longer (or shorter), one bar at least. */
fun Project.addPartBars(index: Int, by: Int): Project =
    if (song.getOrNull(index) == null) this else withPartBars(index, (partBars(index) + by).coerceIn(1, SongPart.MAX_BARS))

/** C5 « ×2 »: part [index] twice as long. */
fun Project.doublePart(index: Int): Project =
    if (song.getOrNull(index) == null) this else withPartBars(index, (partBars(index) * 2).coerceAtMost(SongPart.MAX_BARS))

/**
 * Part [index] [bars] bars long: whole passes of its scene when they fit (its repeats), else a
 * length of its own. What is placed after it follows. Unchanged when it already lasts that long.
 */
fun Project.withPartBars(index: Int, bars: Int): Project {
    val part = song.getOrNull(index) ?: return this
    val n = bars.coerceIn(1, SongPart.MAX_BARS)
    val sceneBars = (sceneSteps(part.scene) / stepsPerBar).coerceAtLeast(1)
    val next = if (part.from.isEmpty() && n % sceneBars == 0 && n / sceneBars <= SongPart.MAX_REPEATS) part.copy(bars = null, repeats = n / sceneBars)
    else part.copy(bars = n, repeats = 1)
    if (next == part) return this
    return editPart(index) { next }.followArrangement(this, song.indices.toList())
}

/** « Allonger » / « Raccourcir »: part [index] one pass of its scene longer ([by] = 1) or shorter (-1). */
fun Project.lengthenPart(index: Int, by: Int): Project {
    val part = song.getOrNull(index) ?: return this
    if (part.bars == null) return withSongRepeats(index, part.repeats + by)
    val sceneBars = (sceneSteps(part.scene) / stepsPerBar).coerceAtLeast(1)
    return withPartBars(index, part.bars + by * sceneBars)
}

/**
 * C6 (« Je peux ajouter une partie Couplet à mon morceau Dubstep ») : a « Couplet » part added at
 * the song's end in one gesture. The scene labelled so when there is one; else a new scene made
 * from the song's main section (its Drop or its Refrain, else its most played scene) keeping its
 * drums and its basses only (all of it when that would leave nothing to hear). Unchanged when the
 * song is full or no scene slot is free.
 */
fun Project.withCouplet(): Project {
    if (song.isEmpty() || song.size >= SongPart.MAX_PARTS) return this
    val labels = allScenes.map { it.label }
    labels.indexOf(PartIntents.COUPLET_LABEL).takeIf { it >= 0 }?.let { return insertSongPart(songEndPlace(), it) }
    val inSong = song.map { it.scene }.toSet()
    val main = listOf("Drop", "Refrain").firstNotNullOfOrNull { l -> labels.indexOf(l).takeIf { it in inSong } }
        ?: song.groupingBy { it.scene }.eachCount().maxByOrNull { it.value }!!.key
    val slot = freeSceneSlot() ?: return this
    val basses = bassTrackIds().toSet()
    val copied = copyScene(main, slot, PartIntents.COUPLET_LABEL)
    // Its drums and its basses: the other tracks and the 303 line (LOT-COMPO-MODELE-4) stay in the Drop.
    val thinned = copied.editScene(slot) { s ->
        s.copy(
            synthNotes = if (0 in basses) s.synthNotes else s.synthNotes.copy(notes = emptyList()),
            trackNotes = s.trackNotes.mapValues { (id, clip) -> if (id in basses) clip else clip.copy(notes = emptyList()) },
            acid = s.acid.copy(steps = s.acid.steps.map { it.copy(gate = false) }),
        )
    }
    val made = thinned.takeIf { it.partHeard(SongPart(slot)) } ?: copied
    val done = made.insertSongPart(made.songEndPlace(), slot)
    return if (done.song.size == song.size) this else done
}
