package com.pocketstudio.app.rhythm

import kotlinx.coroutines.flow.MutableStateFlow
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.editedShownScene
import com.pocketstudio.model.heardSceneSteps
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.switchScene
import kotlinx.coroutines.flow.map

// Which part is heard and which one is shown. Bodies of RhythmViewModel, moved as they were: the class keeps the state and one line per public function.

/**
 * Turns « ⟳ Partie » on or off (kept with the project, no undo step). While the music plays it
 * takes effect at once: the song part playing goes on as a loop (staying on another scene: that
 * one takes over at the next bar), or the song takes over at the next bar from the part of the
 * scene heard.
 */
internal fun RhythmViewModel.setLoopPartBody(on: Boolean) {
    if (_loopPart.value == on) return
    if (heldByVoiceTake()) return
    _loopPart.value = on
    if (!on) _loopArmedBySelf.value = false
    keepListenChoice()
    val rowLooped = !on && partLoopRow >= 0
    if (!on) partLoopRow = -1
    if (!NativeEngine.isAvailable || !_transport.value.playing) return
    // CS-9: the song row looped goes on, the song follows it at the row's end.
    if (rowLooped && songPlaying()) {
        stageSongPart()
        return
    }
    val song = project.value.song
    // CS-9: the song row playing is the part shown and lasts longer than its scene: that row loops, whole.
    val rowNow = _sessionUi.value.songIndex
    if (on && songPlaying() && _sessionUi.value.removed == null && rowNow in song.indices && song[rowNow].scene == project.value.scene &&
        project.value.partSteps(song[rowNow]) > project.value.sceneSteps(project.value.scene)
    ) {
        partLoopRow = rowNow
        _sessionUi.value = _sessionUi.value.copy(queued = -1)
        stageSongPart()
    } else if (on && songPlaying()) {
        endSongFollow()
    } else if (!on && song.isNotEmpty() && _sessionUi.value.songIndex < 0) {
        val heard = heardScene ?: project.value.scene
        playSongPart(song.indexOfFirst { it.scene == heard }.takeIf { it >= 0 } ?: playFromNow())
    }
}

/**
 * Editing must not move under the finger: the song plays, the screens follow it, and the
 * part shown just changed in content (a hit, a note, an acid step), so « ⟳ Partie » goes on
 * for that part (it loops from the next bar, the edits are heard at once). Not during a take.
 */
internal fun RhythmViewModel.loopOnEdit(now: Project) {
    val before = lastEdited
    lastEdited = now
    if (before === now || chordsMoving || _loopPart.value || !songPlaying()) return
    if (!_followSong.value && !(followOffForNewPart && openedToEdit)) return
    if (_recording.value || _audioRecording.value != null || _take.value.running) return
    // C18-rythme-389: a stroke on a « Par partie » curve is such an edit; a knob's gesture being recorded is not.
    if (!editedShownScene(before, now, curves = !gestureOn)) return
    _loopArmedBySelf.value = true
    setLoopPart(true)
}

internal fun RhythmViewModel.recordChosenPart(song: List<SongPart>, k: Int?) {
    chosenPartFor[song] = k
    chosenPartLast = song
}

/**
 * The chosen part's place in [song] (null: none). A known version: its place. Otherwise, from the last one known:
 * the same part at the same place, else the one place holding that same part, else (changed in place, as many
 * parts) the same place, else none.
 */
internal fun RhythmViewModel.chosenPartIn(song: List<SongPart>): Int? {
    if (chosenPartFor.containsKey(song)) return chosenPartFor[song]?.takeIf { it in song.indices }
    val last = chosenPartLast ?: return null
    val k = chosenPartFor[last]?.takeIf { it in last.indices } ?: return null
    val part = last[k]
    val place = when {
        song.getOrNull(k) == part -> k
        song.count { it == part } == 1 -> song.indexOf(part)
        song.size == last.size -> k
        else -> null
    }
    recordChosenPart(song, place)
    return place
}

/** A song edit ([before] → the song now, [map]: a place in [before] to its place now): the chosen part follows. */
internal fun RhythmViewModel.followChosenPart(before: List<SongPart>, map: (Int) -> Int?) {
    val k = chosenPartIn(before) ?: return
    recordChosenPart(project.value.song, map(k)?.takeIf { it in project.value.song.indices })
}

/** [playFrom] if it is still a part of the song (parts removed since: the start). */
internal fun RhythmViewModel.playFromNow(): Int = _playFrom.value.takeIf { it in project.value.song.indices } ?: 0

/** Keeps [playBar] up to date a few times a second, while the caller runs (a screen showing it). */
internal suspend fun RhythmViewModel.pollPositionBody() {
    if (!NativeEngine.isAvailable) return
    while (true) {
        val step = heardStep()
        val spb = project.value.stepsPerBar.coerceAtLeast(1)
        playedBeat.value = if (step < 0) -1 else step % spb / 4
        _playBar.value = if (step < 0) -1 else step / spb
        awaitMovingStep(every = 4)
    }
}

/** S-n7-5: the beat of [RhythmViewModel.playBar] (from 0, -1: not known), kept up to date with it. */
internal val RhythmViewModel.playedBeat: MutableStateFlow<Int>
    get() = synchronized(playedBeats) { playedBeats.getOrPut(this) { MutableStateFlow(-1) } }
private val playedBeats = java.util.WeakHashMap<RhythmViewModel, MutableStateFlow<Int>>()

internal fun RhythmViewModel.barNow(): Int = heardStep().let { if (it < 0) -1 else it / project.value.stepsPerBar.coerceAtLeast(1) }

/** The step heard now, in the song or in the part that loops; -1: stopped, or not known yet. */
private fun RhythmViewModel.heardStep(): Int {
    if (!_transport.value.playing) return -1
    val p = project.value
    if (_sessionUi.value.songIndex >= 0) return NativeEngine.songStep().coerceAtLeast(-1)
    val steps = NativeEngine.absoluteStep()
    if (steps < 0) return -1
    // Tour 6, P6: the bar in what is heard, the scene's audio bricks included ([heardSceneSteps]).
    return steps % p.heardSceneSteps(heardScene ?: p.scene).coerceAtLeast(1)
}

/**
 * The engine plays another scene than the one being edited (the song goes on, the screens
 * stay): pattern edits must not reach the playing slot. They reach the engine when their scene
 * is sent ahead of its turn ([stageSongPart], [restageIfEditingUpcoming]).
 */
/** The scene the engine plays now (another one than [p]'s while staying on a scene during the song). */
internal fun RhythmViewModel.engineScene(p: Project): Int = if (editsWait) heardScene ?: p.scene else p.scene

/**
 * S-36-1: a finger on the grid's cells. The hit is put when it lifts: until then the screens stay on the part where the touch
 * began; they catch up once it is up (every finger, when several hold the page). Main thread.
 */
internal object HeldCells {
    private var fingers = 0
    val down: Boolean get() = fingers > 0
    private var onceUp: (() -> Unit)? = null

    fun press() {
        if (fingers++ == 0) onceUp = null
    }

    fun letGo() {
        if (--fingers > 0) return
        onceUp.also { onceUp = null }?.invoke()
    }

    /** [then] runs once the finger is up (the last one asked only). */
    fun afterwards(then: () -> Unit) {
        onceUp = then
    }
}

/** The screens follow the scene the engine swaps in (always, except while staying on a scene during the song, or a finger on a cell). */
internal fun RhythmViewModel.screensFollow(ui: SessionUi): Boolean {
    val follow = _followSong.value || (ui.songIndex < 0 && ui.queued < 0)
    if (!follow || !HeldCells.down) return follow
    HeldCells.afterwards {
        val heard = heardScene
        // The hit just put loops the part shown ([loopOnEdit]): the music comes back to it, the screens stay there.
        // (In the song, pending is only the part to come.)
        val comesBack = _sessionUi.value.let { it.songIndex < 0 && it.pending == project.value.scene }
        if (_transport.value.playing && heard != null && heard != project.value.scene && !comesBack && screensFollow(_sessionUi.value)) {
            session.showQuietly { it.switchScene(heard) }
        }
    }
    return false
}

/**
 * Stopped: ▶ then plays the song from where scene [index] first plays in it (the start point the top indicator
 * says), unless the start point already is one of its parts. Tour 10, F105: every way the part shown changes
 * (a touch on it, the tuto's « Montre-moi », a new part), not only a touch on its chip.
 */
internal fun RhythmViewModel.followEditedScene(index: Int) {
    if (_transport.value.playing && NativeEngine.isAvailable) return
    val song = project.value.song
    if (song.getOrNull(playFromNow())?.scene != index) song.indexOfFirst { it.scene == index }.takeIf { it >= 0 }?.let {
        _playFrom.value = it
        playFromByEditing = true
    }
}

/** C18-remix-185, -190: while a voice is being sung the song's parts and the music stay where it will be placed: said, true. */
internal fun RhythmViewModel.heldByVoiceTake(): Boolean {
    if (_audioRecording.value == null) return false
    _notice.value = tr("Arrête d'abord l'enregistrement pour toucher aux parties.")
    return true
}

/** Another scene picked would change the music (not when it is only shown while the song plays on). */
internal fun RhythmViewModel.pickChangesMusic(): Boolean = _followSong.value || !songPlaying()
