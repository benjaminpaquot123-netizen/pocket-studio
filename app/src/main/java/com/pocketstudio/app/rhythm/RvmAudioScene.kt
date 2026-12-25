package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.partAt
import com.pocketstudio.model.songStepOf
import kotlinx.coroutines.flow.first

// Where an audio take plays: whole song, part, start. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

internal fun RhythmViewModel.editClip(id: Int, key: String? = null, transform: (AudioClip) -> AudioClip) =
    editAudio(id, key) { t -> t.copy(clip = t.clip?.let(transform)) }

/**
 * Its start becomes a bar of the song (true: where the scene shown first plays in the song)
 * or of the scene again (false: its first bar).
 */
internal fun RhythmViewModel.setAudioSongBody(id: Int, song: Boolean) = editClip(id) { c ->
    if (c.song == song) return@editClip c
    val p = project.value
    val scene = c.scene ?: p.scene
    val first = p.song.indexOfFirst { it.scene == scene }
    val start = if (song) (if (first >= 0) p.songStepOf(first) else 0) + c.start else 0
    // Back to a scene clip: the scene of the part it started in.
    val part = if (!song) p.partAt(c.start) else -1
    c.copy(song = song, start = start, scene = if (song) null else p.song.getOrNull(part)?.scene ?: p.scene)
}

/** A scene clip plays in the parts of [scene] only (null: in every part). */
internal fun RhythmViewModel.setAudioSceneBody(id: Int, scene: Int?) = editClip(id) { c ->
    if (c.song) c.copy(song = false, start = 0, scene = scene) else c.copy(scene = scene)
}

/** « Décaler la prise » in ms (5 ms steps, ±300), sample-accurate in the engine. */
internal fun RhythmViewModel.setAudioOffsetBody(id: Int, ms: Float) = editClip(id, "audio-offset-$id") {
    it.withOffset((Math.round(ms / AudioClip.OFFSET_STEP_MS) * AudioClip.OFFSET_STEP_MS).coerceIn(-AudioClip.MAX_OFFSET_MS, AudioClip.MAX_OFFSET_MS))
}
