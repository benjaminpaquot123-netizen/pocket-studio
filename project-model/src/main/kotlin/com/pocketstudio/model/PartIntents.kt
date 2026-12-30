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

    /** [d] without its kicks (a Break, a Fin); the pads of [bass] are no kick, those of [silent] go with them. */
    fun withoutKick(d: DrumPattern, bass: Set<Int> = emptySet(), silent: Set<Int> = emptySet()): DrumPattern =
        d.withoutHitsOn(KICK_LANES - bass + silent)

    /** The share of a part a recording covers at least to be its music. */
    internal const val HEARD_SHARE = 0.25

    /** The name's end of the scene « Énergie » 2 makes when the bass is on the 808's pad (« Drop 808 »): that pad alone. */
    const val BASS_808_SUFFIX = " 808"

    /** What stays of the drums in a part made without its beat, tried in this order until something is heard. */
    internal enum class LowEnd { None, Bass, Rumble, Kick }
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
internal fun Project.freeSceneSlot(after: Int = -1): Int? {
    val all = allScenes
    val takes = scenesWithTakes()
    // A passage of the song waits in its scene, written or not: that slot is taken.
    val used = song.flatMap { listOf(it.scene) + it.play.values }.toSet() + remix.cells.map { it.scene }
    val free = all.indices.filter { it != scene && all[it].isEmpty && all[it].label.isBlank() && it !in takes && it !in used }
    return free.firstOrNull { it > after } ?: all.size.takeIf { it < Scene.MAX } ?: free.firstOrNull()
}

/** Scene [from] copied into slot [to] (its per-scene automation and its effects' scenes too) under [label]; the scene shown stays. */
internal fun Project.copyScene(from: Int, to: Int, label: String): Project {
    val shown = scene
    // Named first: a copy of an empty scene would be tidied away, and the part made from it with it.
    val slots = syncScenes().let { p -> p.copy(scenes = p.allScenes + List((to + 1 - p.allScenes.size).coerceAtLeast(0)) { p.newScene() }) }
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

/** This pattern without the hits of the pads [lanes]. */
private fun DrumPattern.withoutHitsOn(lanes: Set<Int>): DrumPattern =
    copy(lanes = this.lanes.mapIndexed { i, l -> if (i in lanes) l.copy(hits = emptyMap()) else l })

/** The pads that play a voice of [kind] ([PadVoice.BASS_808], [PadVoice.RUMBLE]). */
private fun Project.padsOf(kind: Int): Set<Int> = padVoices.filterValues { it.kind == kind }.keys

/**
 * C18T-69 (C18-rythme-359, 366): [d] for a part made without its beat, [left] of its low end kept. The 808 of a
 * pad is a bass, not a kick; the rumble is the kick's tail and goes with it, but in the styles whose own Break
 * keeps it rolling (industrial techno: [StarterWizard.Style.breakWith]).
 */
private fun Project.withoutBeat(d: DrumPattern, left: PartIntents.LowEnd): DrumPattern {
    if (left == PartIntents.LowEnd.Kick) return d
    val bass = padsOf(PadVoice.BASS_808)
    val rolls = left == PartIntents.LowEnd.Rumble || style?.let { StarterWizard.style(it) }?.breakWith?.lines?.contains(StarterWizard.Role.Rumble) == true
    val silent = (if (left == PartIntents.LowEnd.None) bass else emptySet()) + if (rolls) emptySet() else padsOf(PadVoice.RUMBLE)
    return PartIntents.withoutKick(d, bass, silent)
}

/**
 * The assistant's riser track, or null. C18T-69 (C18-rythme-295): « Montée », its name in the old projects, is
 * also a name people give a melody: there, only a track holding one note a scene at most is the riser.
 */
private fun Project.assistantRiser(): Int? = instrumentTracks.firstOrNull { t ->
    TrackRoles.isRiserName(t.name) && ((DefaultNames.french(t.name) ?: t.name) != StarterWizard.OLD_RISER_TRACK || syncScenes().allScenes.none { s -> s.notesOf(t.id) > 1 })
}?.id

/** Notes track [id] has in this scene. */
private fun Scene.notesOf(id: Int): Int = (if (id == 0) synthNotes else trackNotes[id])?.notes?.size ?: 0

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

/** What a scene named [label] was named before its energy layer (« Fill + », « Fill 808 »: « Fill »). */
private fun withoutLayer(label: String): String = label.removeSuffix(Scene.ENERGY_SUFFIX).removeSuffix(PartIntents.BASS_808_SUFFIX)

/** True when [part]'s drums play a one-bar « Fill » or « Crash » scene (« Fill + » at energy 4, « Fill 808 » at 2): a piece cut from a part, not its loop. */
internal fun Project.isDrumBrick(part: SongPart): Boolean {
    val drums = part.play[SongPart.DRUMS]?.let { allScenes.getOrNull(it) }?.takeIf { it.drums.steps <= stepsPerBar } ?: return false
    return withoutLayer(drums.label).let { it == PartIntents.FILL_LABEL || it == DrumArrangement.CRASH_LABEL }
}

/**
 * True when part [index] is a fill made its own ([variationOfPart]): one bar of the section before it, whose other tracks
 * carry on from that part's last bar while its drums, written in its scene, start on their own (a part cut in two carries
 * them on too).
 */
private fun Project.isFillMadeItsOwn(index: Int): Boolean {
    val part = song.getOrNull(index) ?: return false
    val before = song.getOrNull(index - 1)?.takeIf { !isDrumBrick(it) } ?: return false
    if (SongPart.DRUMS in part.play || part.fromBars(SongPart.DRUMS) > 0 || partBars(index) != 1) return false
    if ((allScenes.getOrNull(part.scene)?.drums?.steps ?: return false) > stepsPerBar) return false
    val follows = part.from.any { (key, bars) -> key != SongPart.DRUMS && key != SongPart.REMIX && bars > 0 && bars == before.fromBars(key) + partBars(index - 1) }
    val labels = allScenes.map { it.label }
    // Scenes without a name are no section's: where its other tracks carry on tells enough.
    val sameSection = sectionScene(part.scene, labels) == sectionScene(before.scene, labels) || (sceneLabel(part.scene).isBlank() && sceneLabel(before.scene).isBlank())
    return follows && part.scene != before.scene && sameSection
}

/**
 * Part [index] as a part made from it sounds: itself, or for a fill's or a crash's bar the same with the drums
 * (silent ones too) of the part it was cut from, the nearest piece of its scene (its scene's drums when there is none).
 */
fun Project.partToFollow(index: Int): SongPart {
    val part = song[index]
    // Its fill made its own: the drums of the part it was cut from, not the roll (C18T-69).
    if (isFillMadeItsOwn(index)) return song[index - 1].let { body ->
        part.copy(
            play = part.play + (SongPart.DRUMS to body.sceneFor(SongPart.DRUMS)),
            muted = if (body.plays(SongPart.DRUMS)) part.muted - SongPart.DRUMS else part.muted + SongPart.DRUMS,
        )
    }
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

/** The pieces of its scene that part [index] was cut into, from [index] on: each carries on from the one before (a fill, « Couper la partie »). */
fun Project.partCutAt(index: Int): IntRange {
    var last = index
    while (song.getOrNull(last + 1)?.let { next -> next.scene == song[index].scene && next.from.values.any { it > 0 } } == true) last++
    return index..last
}

/** Bars of part [index] and of the pieces cut from it ([partCutAt]). */
fun Project.partCutBars(index: Int): Int = partCutAt(index).sumOf { partBars(it) }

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

/**
 * A recorded voice or the Remix's song is heard over part [index]. C18T-69: a take's tail (less than
 * [PartIntents.HEARD_SHARE] of the part) does not carry it, nor does a take muted or turned down to nothing.
 */
private fun Project.recordingHeard(index: Int): Boolean {
    val part = song[index]
    fun audible(t: AudioTrack): Boolean {
        val channel = mixer.channels.getOrNull(AudioTrack.mixerChannel(t.id))
        return (t.clip?.gain ?: 0f) > 0f && channel?.mute != true && channel?.volume != 0f
    }
    return audioTracks.any { t -> audible(t) && audioSpans(t.id)[index].sumOf { (it.endInclusive - it.start).toDouble() } >= PartIntents.HEARD_SHARE } ||
        (remix.setId != null && part.plays(SongPart.REMIX) && (passageKey(part).isNotEmpty() || remixSpans()[index].isNotEmpty()))
}

/**
 * V1-184: the song's first part made its own stays « Intro », and the scene it leaves is « Intro 2 ». Not when its name
 * has a number already, nor when a part of the song is a variation of it (that one was named after it).
 */
private fun Project.firstKeepsItsName(index: Int): Boolean {
    val label = sceneLabel(song[index].scene)
    if (index != 0 || label.isBlank() || Regex(""".+ \d+""").matches(label)) return false
    val labels = allScenes.map { it.label }
    return song.none { it.scene != song[0].scene && sectionScene(it.scene, labels) == sectionScene(song[0].scene, labels) }
}

/** Scenes [a] and [b] named one as the other; the energy layers of [a] (« Intro + ») follow its new name, which tells whose they are. */
private fun Project.withNamesSwapped(a: Int, b: Int): Project {
    val layers = listOf(Scene.ENERGY_SUFFIX, PartIntents.BASS_808_SUFFIX)
        .flatMap { suffix -> allScenes.indices.filter { layerSuffix(it) == suffix && sceneLabel(it) == layerLabel(a, suffix) }.map { it to suffix } }
    val named = renameScene(a, sceneLabel(b)).renameScene(b, sceneLabel(a))
    return layers.fold(named) { p, (at, suffix) -> p.renameScene(at, p.layerLabel(a, suffix)) }
}

/**
 * « Variation »: part [index] gets a copy of its scene, its own to change (the parts that shared
 * the scene keep it), and the copy is shown for editing. Unchanged when the 24 scenes are taken.
 */
fun Project.variationOfPart(index: Int): Project {
    val part = song.getOrNull(index) ?: return this
    // The part that keeps its name is told from its original by the order of the scenes ([variedFrom]): its copy comes after.
    val keepsName = firstKeepsItsName(index)
    val slot = freeSceneSlot(after = if (keepsName) part.scene else -1) ?: return this
    val held = heldByScene(part)
    val bars = partBars(index)
    // A fill's or a crash's bar gets its drums in its scene: played from the shared « Fill », a hit put here changed the
    // others. So does a part at energy 4 (C18T-69): played from the shared « Drop + », a hit put here was not heard.
    // At « 2 » on the 808 alone, the drums that layer was made from: « 3 » brings them back.
    val now = part.play[SongPart.DRUMS]
    val alone = now?.takeIf { layerSuffix(it) == PartIntents.BASS_808_SUFFIX }
    val from = alone?.let { energyBase(it, part.scene) }?.takeIf { it != part.scene } ?: now?.takeIf { isDrumBrick(part) || layerSuffix(it) == Scene.ENERGY_SUFFIX }
    val own = from?.let { allScenes.getOrNull(it)?.drums }
    var p = copyScene(part.scene, slot, variationLabel(sceneLabel(part.scene))).switchScene(slot)
    if (own != null) p = p.editScene(slot) { it.copy(drums = own.onPadsOf(it.drums)) }
    p = p.editPart(index) {
        val moved = it.copy(scene = slot, play = it.play.filterValues { s -> s != slot } + held)
        // The fill's bar starts on its first step; a part at energy 4 stays where it was in its loop.
        if (own == null) moved else moved.copy(play = moved.play - SongPart.DRUMS, from = if (isDrumBrick(part)) moved.from - SongPart.DRUMS else moved.from)
    }
    if (p.partBars(index) != bars) p = p.editPart(index) { it.copy(bars = bars, repeats = 1) }
    // Every brick after it taken: the copy takes the number, or it would not be known as the same part (C18T-N12).
    if (keepsName && slot > part.scene) p = p.withNamesSwapped(part.scene, slot)
    // At « 2 » on the 808 alone: a layer of its own too, or « 3 » would give it back the drums of the part it left.
    if (alone != null) {
        val (q, at) = p.with808Alone(slot) ?: (p to alone)
        p = q.editPart(index) { it.copy(play = if (at == slot) it.play - SongPart.DRUMS else it.play + (SongPart.DRUMS to at)) }
    }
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
    val fill = newScene().copy(drums = PartIntents.withFill(bar, spb, PartIntents.fillOf(family)), label = PartIntents.FILL_LABEL)
    val synced = syncScenes()
    val list = synced.allScenes + List((slot + 1 - synced.allScenes.size).coerceAtLeast(0)) { synced.newScene() }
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

/** True when [part] is the one-bar fill [fillAtEnd] writes (its drums play a « Fill » scene, « Fill + » at energy 4, « Fill 808 » at 2). */
fun Project.isFillPart(part: SongPart): Boolean =
    part.play[SongPart.DRUMS]?.let { allScenes.getOrNull(it)?.label?.let(::withoutLayer) } == PartIntents.FILL_LABEL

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
 * The song's first part made its own keeps its name and leaves the number to the older scene ([firstKeepsItsName]),
 * told by the order of the scenes: the part may have moved since.
 */
fun Project.variedFrom(scene: Int, source: Int): Boolean {
    val synced = syncScenes()
    val a = synced.allScenes.getOrNull(scene) ?: return false
    val b = synced.allScenes.getOrNull(source) ?: return false
    val labels = synced.allScenes.map { it.label }
    fun plain(s: Scene) = s.label.removeSuffix(Scene.ENERGY_SUFFIX)
    fun number(s: Scene) = SCENE_NUMBER.find(plain(s))?.groupValues?.get(1)?.toIntOrNull() ?: 1
    val sameSection = sectionScene(scene, labels) == sectionScene(source, labels) || SCENE_NUMBER.replace(plain(a), "") == SCENE_NUMBER.replace(plain(b), "")
    val keptItsName = scene > source && SCENE_NUMBER.find(plain(a)) == null
    return sameSection && (number(a) >= number(b) || keptItsName) && a.sharesWith(b)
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
 * « Break »: a new part right after part [index], [bars] bars long, playing what it plays without the kicks
 * (nor the rumble, [withoutBeat]), with the 303, the bass tracks and the 808 silent; the pads, the voices, the song's passage and the rest stay. When that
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
    fun made(muted: Set<String>, left: PartIntents.LowEnd): Project {
        val p = copied.editScene(slot) { own -> own.asPlayedBy(part, scenes).let { it.copy(drums = withoutBeat(it.drums, left)) } }
        val sceneBars = (p.sceneSteps(slot) / stepsPerBar).coerceAtLeast(1)
        val added = if (n % sceneBars == 0 && n / sceneBars <= SongPart.MAX_REPEATS) SongPart(slot, n / sceneBars, muted, held) else SongPart(slot, 1, muted, held, bars = n)
        return p.copy(song = p.song.take(index + 1) + added + p.song.drop(index + 1))
            .followArrangement(this, song.indices.toList().let { it.take(index + 1) + null + it.drop(index + 1) })
    }
    fun heard(p: Project) = p.partHeard(p.song[index + 1]) || p.recordingHeard(index + 1)
    val plain = made(part.muted + copied.bassKeys(), PartIntents.LowEnd.None)
    if (heard(plain)) return plain
    return listOf(PartIntents.LowEnd.Bass, PartIntents.LowEnd.Rumble, PartIntents.LowEnd.Kick).firstNotNullOfOrNull { left -> made(part.muted, left).takeIf(::heard) } ?: plain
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
    val riser = p.assistantRiser() ?: return p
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

/** Bars a song curve can cover: a point per beat, the finest it is drawn. */
val Project.curveBars: Int get() = AutomationLane.MAX_SONG_BEATS / beatsPerBar.coerceAtLeast(1)

/**
 * True when a fade over part [index] can be drawn to the end of it (C18T-69, C18-rythme-428): the part ends within
 * [curveBars], with the point that gives the next part its level back.
 */
fun Project.fadeReaches(index: Int): Boolean {
    if (index !in song.indices) return false
    val end = partBar(index) + partBars(index)
    return end < curveBars || end == curveBars && end >= songBars
}

private fun Project.fade(index: Int, inward: Boolean): Project {
    if (!fadeReaches(index)) return this
    val start = partBar(index)
    val end = start + partBars(index)
    return withSongLane(AutoTarget.masterVolume()) { own ->
        // One bar has one point: its fade is drawn on its beats (the rest of the curve sounds the same). So is a
        // fade past the last bar a curve with a point per bar holds.
        val lane = if (end - start == 1 || end >= AutomationLane.MAX_SONG_BARS) own.perBeat(beatsPerBar) else own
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
 * already stops on its ending ([hasEnding]), when scenes or parts are all taken, or when the fade cannot be
 * drawn (the 16 curves taken, a song past [curveBars]): an ending never stops dead (C18T-69, C18-rythme-197).
 */
fun Project.withEnding(): Project {
    val lastIndex = song.lastIndex
    if (lastIndex < 0 || song.size >= SongPart.MAX_PARTS || hasEnding() || !endingFades()) return this
    val last = partToFollow(lastIndex)
    val slot = freeSceneSlot() ?: return this
    val riser = assistantRiser()
    val scenes = allScenes
    val held = heldByScene(last)
    val copied = copyScene(last.scene, slot, PartIntents.ENDING_LABEL)
    val n = PartIntents.BARS
    val riserKey = listOfNotNull(riser?.let { SongPart.inst(it) }).toSet()
    fun made(muted: Set<String>, left: PartIntents.LowEnd): Project {
        val q = copied.editScene(slot) { own ->
            val s = own.asPlayedBy(last, scenes)
            val out = s.copy(drums = withoutBeat(s.drums, left))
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
    val withoutBasses = made(last.muted + copied.bassKeys(), PartIntents.LowEnd.None)
    val melodyLeft = withoutBasses.partView(withoutBasses.song.last()).instrumentTracks.any { it.id != riser && it.notes.notes.isNotEmpty() } ||
        withoutBasses.recordingHeard(withoutBasses.song.lastIndex)
    // The riser's one hit is not the ending's music.
    fun heard(q: Project) = q.partHeard(q.song.last().let { it.copy(muted = it.muted + riserKey) })
    var p = if (melodyLeft) withoutBasses
    else made(last.muted, PartIntents.LowEnd.Bass).let { basses ->
        if (heard(basses)) basses
        else listOf(PartIntents.LowEnd.Rumble, PartIntents.LowEnd.Kick).firstNotNullOfOrNull { left -> made(last.muted, left).takeIf(::heard) } ?: basses
    }
    val ending = p.song.lastIndex
    // The fade first: the riser's curve never takes the last of the 16 from it.
    p = p.fadeOut(ending)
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
    return p
}

/** The ending's fade has a curve to be drawn on, and room on it for the ending's bars. */
private fun Project.endingFades(): Boolean = songBars + PartIntents.BARS <= curveBars &&
    (automation.size < AutomationLane.MAX_LANES || automation.any { it.target == AutoTarget.masterVolume() })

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
 * 2 with the basses (the 808 of a pad is one: its pad alone among the drums), 3 with the drums, 4 with the
 * drums' extra layer ([withPartEnergy]).
 */
fun Project.partEnergy(index: Int): Int {
    val part = song.getOrNull(index) ?: return 3
    // The 808 alone, as « 2 » leaves it: a part whose lead still plays is a whole part without other drums.
    val bassOnly = part.plays(SongPart.DRUMS) && isOnlyThe808(part.sceneFor(SongPart.DRUMS)) &&
        (layerSuffix(part.play[SongPart.DRUMS]) == PartIntents.BASS_808_SUFFIX || leadKeys().none { part.plays(it) })
    if (bassOnly) return 2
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
 * (the DJ filter closed a little over the part); 2 the basses back, a touch darker (C18T-69, C18-rythme-357: the 808
 * of a pad too, its pad alone in a scene of its own, « Drop 808 »); 3 everything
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

/** V2-158: « 2 » would leave the 808 of part [index]'s drums alone, but the scene of its own it needs is not there: they are all taken. */
fun Project.energyLacksAScene(index: Int, level: Int): Boolean {
    val part = song.getOrNull(index) ?: return false
    val now = part.play[SongPart.DRUMS]
    val base = if (now != null && layerSuffix(now) != null) energyBase(now, part.scene) else part.sceneFor(SongPart.DRUMS)
    val lanes = allScenes.getOrNull(base)?.drums?.lanes ?: return false
    return level == 2 && padsOf(PadVoice.BASS_808).any { lanes.getOrNull(it)?.hits?.isNotEmpty() == true } && with808Alone(base) == null
}

/** The pieces of the part of the song piece [index] belongs to (« Drop », « Drop 2 », its crash bar), itself included. */
fun Project.partPieces(index: Int): IntRange = songSections().firstOrNull { index in it } ?: IntRange.EMPTY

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
    val bass = bassKeys()
    val kept = keptKeys()
    val others = leadKeys()
    // The drums it plays without a layer: its scene's, or the fill's or the crash's the layer was put on.
    val now = part.play[SongPart.DRUMS]
    val layer = now?.takeIf { layerSuffix(it) != null }
    val base = if (layer != null) energyBase(layer, part.scene) else part.sceneFor(SongPart.DRUMS)
    // « 2 »: the 808's pad stays, alone (null: no 808 in these drums, or the 24 scenes are taken).
    val only808 = if (l == 2) with808Alone(base) else null
    val silent = when (l) {
        1 -> setOf(SongPart.DRUMS) + bass + others
        2 -> if (only808 == null) setOf(SongPart.DRUMS) + others else others.toSet()
        else -> emptySet()
    }
    var keptASound = false
    var muted = silent + (part.muted intersect kept)
    // V2-158: « 1 » with a recording heard over the part: it is not silent without its drums (« 2 » still asks for a bass).
    if (muted.isNotEmpty() && partHeard(part) && !partHeard(part.copy(muted = muted)) && !(l == 1 && recordingHeard(index))) {
        // What a silent part gets back first: its voice, else its bass, else its drums.
        val back = (others + bass + SongPart.DRUMS).firstOrNull { it in muted && partHeard(part.copy(muted = muted - it)) }
        if (back != null) { muted = muted - back; keptASound = true }
    }
    var p = editPart(index) { it.copy(muted = muted) }
    fun Project.playing(drums: Int): Project = editPart(index) { it.copy(play = if (drums == part.scene) it.play - SongPart.DRUMS else it.play + (SongPart.DRUMS to drums)) }
    if (l == 4 && (layer == null || layerSuffix(layer) != Scene.ENERGY_SUFFIX)) {
        val (next, slot) = p.withLayer(base, Scene.ENERGY_SUFFIX)
        p = if (slot != null) next.playing(slot) else p.playing(base)
    } else if (only808 != null) {
        val (next, slot) = p.with808Alone(base) ?: (p to base)
        p = next.playing(slot)
    } else if (l < 4 && layer != null) {
        // Its own drums again.
        p = p.playing(base)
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

/** What a level of energy never touches: the pads, the voices, the song. */
private fun Project.keptKeys(): Set<String> =
    (padTrackIds().map { SongPart.inst(it) } + audioTracks.map { SongPart.audio(it.id) }).toSet() + SongPart.REMIX

/** What only « 3 » brings back: the leads and the other tracks (neither the drums, nor a bass, nor [keptKeys]). */
private fun Project.leadKeys(): List<String> {
    val bass = bassKeys()
    val kept = keptKeys()
    return partKeys.filter { it != SongPart.DRUMS && it !in bass && it !in kept }
}

/** What the name of energy layer [scene] ends with: « + » (level 4), « 808 » (level 2, the 808 alone); null: no layer. */
private fun Project.layerSuffix(scene: Int?): String? {
    val label = scene?.let { allScenes.getOrNull(it) }?.label ?: return null
    return when {
        label.endsWith(Scene.ENERGY_SUFFIX) -> Scene.ENERGY_SUFFIX
        label.endsWith(PartIntents.BASS_808_SUFFIX) && isOnlyThe808(scene) -> PartIntents.BASS_808_SUFFIX
        else -> null
    }
}

/** True when the drums of scene [scene] hit the pads of the 808 and no other. */
private fun Project.isOnlyThe808(scene: Int): Boolean {
    val pads = padsOf(PadVoice.BASS_808)
    val lanes = allScenes.getOrNull(scene)?.drums?.lanes ?: return false
    return pads.any { lanes.getOrNull(it)?.hits?.isNotEmpty() == true } && lanes.withIndex().none { (i, l) -> i !in pads && l.hits.isNotEmpty() }
}

/** The name of scene [base]'s energy layer (« Drop + », « Drop 808 »). */
private fun Project.layerLabel(base: Int, suffix: String): String =
    (sceneLabel(base).ifBlank { null } ?: Scene.NAMES.getOrElse(base) { "?" }).take(Scene.MAX_LABEL - suffix.length) + suffix

/** Scene drums [d] as the layer named [suffix] plays them. */
private fun Project.layered(d: DrumPattern, suffix: String): DrumPattern =
    if (suffix == Scene.ENERGY_SUFFIX) PartIntents.withExtraLayer(d, stepsPerBar) else d.withoutHitsOn(d.lanes.indices.toSet() - padsOf(PadVoice.BASS_808))

/** True when scene [layer] still plays the drums of scene [base] with the layer named [suffix]. */
private fun Project.layersDrumsOf(layer: Int, base: Int, suffix: String): Boolean {
    val made = layered(allScenes[base].drums, suffix)
    val own = allScenes[layer].drums
    return own.steps == made.steps && own.lanes.map { it.hits } == made.lanes.map { it.hits } && own.lanes.map { it.length } == made.lanes.map { it.length }
}

/** The scene playing scene [base]'s drums with the layer named [suffix]: the one the song has, else a new one (null: the 24 scenes are taken). */
private fun Project.withLayer(base: Int, suffix: String): Pair<Project, Int?> {
    if (base !in allScenes.indices) return this to null
    val label = layerLabel(base, suffix)
    val used = song.mapNotNull { it.play[SongPart.DRUMS] }.toSet()
    // One no part plays any more too (« 3 », then « 2 » again): not a new scene each time.
    (used.sorted() + (allScenes.indices - used)).firstOrNull { it != base && sceneLabel(it) == label && layersDrumsOf(it, base, suffix) }?.let { return this to it }
    val slot = freeSceneSlot() ?: return this to null
    return copyScene(base, slot, label).editScene(slot) { s -> s.copy(drums = layered(s.drums, suffix)) } to slot
}

/** The scene playing the 808 of scene [base]'s drums alone, itself when it plays nothing else; null: no 808 there, or no scene left. */
private fun Project.with808Alone(base: Int): Pair<Project, Int>? {
    val drums = allScenes.getOrNull(base)?.drums ?: return null
    if (isOnlyThe808(base)) return this to base
    if (padsOf(PadVoice.BASS_808).none { drums.lanes.getOrNull(it)?.hits?.isNotEmpty() == true }) return null
    val (p, slot) = withLayer(base, PartIntents.BASS_808_SUFFIX)
    return slot?.let { p to it }
}

/** The scene whose drums energy layer [layer] was made from, for a part playing scene [own] ([own] when none is found). */
private fun Project.energyBase(layer: Int, own: Int): Int {
    val label = sceneLabel(layer)
    val suffix = layerSuffix(layer) ?: return own
    val plain = (listOf(own) + allScenes.indices.filter { it != own }).filter { it in allScenes.indices && it != layer && layerSuffix(it) == null }
    val named = plain.filter { layerLabel(it, suffix) == label }
    // Two fills have the same name: the one it still sounds like; hits changed since, the name alone.
    return named.firstOrNull { layersDrumsOf(layer, it, suffix) }
        ?: named.firstOrNull()
        // Renamed since the layer was made: the scene whose drums it still plays.
        ?: plain.firstOrNull { layersDrumsOf(layer, it, suffix) }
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
    val next = part.lasting(bars, sceneSteps(part.scene) / stepsPerBar)
    if (next == part) return this
    return editPart(index) { next }.followArrangement(this, song.indices.toList())
}

/** This part lasting [bars] bars: whole passes of its scene ([sceneBars] bars) when they fall right. */
internal fun SongPart.lasting(bars: Int, sceneBars: Int): SongPart {
    val n = bars.coerceIn(1, SongPart.MAX_BARS)
    val pass = sceneBars.coerceAtLeast(1)
    return if (from.isEmpty() && n % pass == 0 && n / pass <= SongPart.MAX_REPEATS) copy(bars = null, repeats = n / pass) else copy(bars = n, repeats = 1)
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
