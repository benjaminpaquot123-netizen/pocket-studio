package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.audioPlays
import com.pocketstudio.model.partAt
import com.pocketstudio.model.songStepOf
import kotlinx.coroutines.flow.first

// Where an audio take plays: whole song, part, start. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.editClip(id: Int, key: String? = null, transform: (AudioClip) -> AudioClip) =
    editAudio(id, key) { t -> t.copy(clip = t.clip?.let(transform)) }

/**
 * Its start becomes a bar of the song (true: where the clip is first heard in the song)
 * or of the scene again (false: its first bar).
 */
internal fun RhythmViewModel.setAudioSongBody(id: Int, song: Boolean) = editClip(id) { c ->
    if (c.song == song) return@editClip c
    val p = project.value
    val scene = c.scene ?: p.scene
    val first = p.firstPartHeard(id, scene) { it.scene == scene }
    // Back to a scene clip: the scene of the part it started in, as far into it (C18-morceau-33).
    val part = if (!song) p.partAt(c.start) else -1
    val start = if (song) (if (first >= 0) p.songStepOf(first) else 0) + c.start else p.stepsInto(part, c.start)
    c.copy(song = song, start = start, scene = if (song) null else p.song.getOrNull(part)?.scene ?: p.scene)
}

/**
 * The first song part where the clip of track [id] is heard ([scene]: while its track plays that scene), the track's
 * own cuts and scenes counted (C18-rythme-213). Heard nowhere: the first part that [holds] it.
 */
internal fun Project.firstPartHeard(id: Int, scene: Int? = null, holds: (SongPart) -> Boolean): Int {
    val heard = song.indexOfFirst { audioPlays(id, it) && (scene == null || it.sceneFor(SongPart.audio(id)) == scene) }
    return if (heard >= 0) heard else song.indexOfFirst(holds)
}

/** A scene clip plays in the parts of [scene] only (null: in every part). */
internal fun RhythmViewModel.setAudioSceneBody(id: Int, scene: Int?) = editClip(id) { c ->
    if (!c.song) return@editClip c.copy(scene = scene)
    val p = project.value
    val part = p.partAt(c.start)
    // The part it started in plays [scene]: as far into it as it was. Another scene: from its first step.
    val same = scene == null || p.song.getOrNull(part)?.scene == scene
    c.copy(song = false, start = if (same) p.stepsInto(part, c.start) else 0, scene = scene)
}

/** How far into song part [part] the song's step [step] is (0 when no part plays there). */
private fun Project.stepsInto(part: Int, step: Int): Int = if (part >= 0) (step - songStepOf(part)).coerceAtLeast(0) else 0

/** « Décaler la prise » in ms (5 ms steps, ±300), sample-accurate in the engine. */
internal fun RhythmViewModel.setAudioOffsetBody(id: Int, ms: Float) = editClip(id, "audio-offset-$id") {
    it.withOffset((Math.round(ms / AudioClip.OFFSET_STEP_MS) * AudioClip.OFFSET_STEP_MS).coerceIn(-AudioClip.MAX_OFFSET_MS, AudioClip.MAX_OFFSET_MS))
}
