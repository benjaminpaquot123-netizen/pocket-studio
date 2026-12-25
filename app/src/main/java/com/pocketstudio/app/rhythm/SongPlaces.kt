package com.pocketstudio.app.rhythm

import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.partSteps
import com.pocketstudio.model.songIndexAfterMove

/** An empty scene removed, as an undo step's tag: undoing or redoing it, what plays keeps its scene (as [com.pocketstudio.model.SceneMove]). */
internal data class EmptySceneGone(val index: Int) {
    fun forward(scene: Int) = if (scene > index) scene - 1 else scene
    fun back(scene: Int) = if (scene >= index) scene + 1 else scene
}

/**
 * Where the song parts of [before] are in [after], read from the two songs alone (Annuler and
 * Rétablir say only what the song was and is): one stretch of parts changed, the parts before it
 * and after it are the same ones; or one part was moved.
 */
internal class SongChange(private val before: List<SongPart>, private val after: List<SongPart>) {
    /** The first part that changed. */
    private val head: Int
    /** Just after the last part that changed, in each song. */
    private val beforeEnd: Int
    private val afterEnd: Int
    /** The part that was moved (from, to), when the change is that and nothing else. */
    private val move: Pair<Int, Int>?

    init {
        val min = minOf(before.size, after.size)
        var h = 0
        while (h < min && before[h] == after[h]) h++
        var t = 0
        while (t < min - h && before[before.size - 1 - t] == after[after.size - 1 - t]) t++
        head = h
        beforeEnd = before.size - t
        afterEnd = after.size - t
        val last = beforeEnd - 1
        move = if (before.size != after.size || last <= h) null
        else listOf(h to last, last to h).firstOrNull { (from, to) ->
            before.toMutableList().apply { add(to, removeAt(from)) } == after
        }
    }

    /** The place of part [index] now; the part that stands where it was when it changed; null: it is gone. */
    fun place(index: Int): Int? = when {
        index !in before.indices -> null
        index < head -> index
        index >= beforeEnd -> index + after.size - before.size
        move != null -> songIndexAfterMove(index, move.first, move.second)
        before.size == after.size -> index
        afterEnd > head -> head + (index - head).coerceAtMost(afterEnd - head - 1)
        else -> null
    }

    /** The parts « Boucle » covers now, when it covered [range]: all that became of them, null: nothing is left. */
    fun loop(range: IntRange): IntRange? {
        if (range.isEmpty() || range.first !in before.indices || range.last !in before.indices) return null
        if (move != null) return loopThrough(range, moved = move.first) { listOf(songIndexAfterMove(it, move.first, move.second)) }
        if (before.size == after.size) return range  // changed in place
        val shift = after.size - before.size
        val first = if (range.first < head) range.first else if (range.first >= beforeEnd) range.first + shift else head
        val last = if (range.last < head) range.last else if (range.last >= beforeEnd) range.last + shift else afterEnd - 1
        return (first..last).takeIf { !it.isEmpty() }
    }

    /**
     * Where the song is when it was [local] steps into part [index]: the part and the steps into
     * it. A stretch that lasts as long as before (a part cut in two, a fill, a variation) keeps
     * the song at its very step, whichever part now holds it. Null: the place it was at is gone.
     */
    fun playing(index: Int, local: Int, stepsBefore: (SongPart) -> Int, stepsAfter: (SongPart) -> Int): Pair<Int, Int>? {
        if (index !in before.indices) return null
        if (index < head || index >= beforeEnd || move != null) return place(index)?.let { it to local }
        if (afterEnd == head) {
            // Parts taken out next to the same ones (a copy undone): the ones before them may as well be those gone.
            var same = 0
            while (same < after.size && before[before.size - 1 - same] == after[after.size - 1 - same]) same++
            return (index - (before.size - after.size)).takeIf { index >= before.size - same }?.let { it to local }
        }
        val was = before.subList(head, beforeEnd)
        val now = after.subList(head, afterEnd)
        if (was.sumOf(stepsBefore) == now.sumOf(stepsAfter)) {
            var left = was.take(index - head).sumOf(stepsBefore) + local
            now.forEachIndexed { k, part ->
                val steps = stepsAfter(part)
                if (left < steps || k == now.lastIndex) return head + k to left
                left -= steps
            }
        }
        return if (before.size == after.size) index to local else null
    }
}

/**
 * One thing chosen by its place in the song, in each version of the song the edits left or made:
 * Annuler gives back exactly what it was. Chosen anew, the older versions are forgotten.
 */
internal class PlaceMemory<T> {
    private val places = object : LinkedHashMap<List<SongPart>, T>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<List<SongPart>, T>?) = size > 256
    }

    /** What [follow] answered last: another value now was chosen since. */
    private var last: Any? = this

    /**
     * [value], in [before], as it is in [after]: what it was there ([undone], a version known), else [map]. Not
     * [chosen] by a touch, a new value leaves the older versions known.
     */
    fun follow(before: List<SongPart>, after: List<SongPart>, undone: Boolean, value: T, chosen: Boolean = true, map: (T) -> T): T {
        if (chosen && value != last) places.clear()
        places[before] = value
        val now = if (undone && places.containsKey(after)) places.getValue(after) else map(value)
        places[after] = now
        last = now
        return now
    }
}

/** [SongChange.playing] between two states of the project. */
internal fun songPlaceAcross(before: Project, after: Project, index: Int, local: Int): Pair<Int, Int>? =
    SongChange(before.song, after.song).playing(index, local, before::partSteps, after::partSteps)

/**
 * The parts a loop over [range] covers once each part went where [places] says (none: removed; two:
 * cut). A part put in among them is looped too; the part [moved] out of the loop leaves it, unless
 * it was the only one.
 */
internal fun loopThrough(range: IntRange, moved: Int? = null, places: (Int) -> List<Int>): IntRange? {
    fun around(parts: List<Int>): IntRange? = if (parts.isEmpty()) null else parts.min()..parts.max()
    val all = range.flatMap(places)
    val whole = around(all) ?: return null
    if (moved !in range || whole.count() == all.size) return whole
    return around((range - moved!!).flatMap(places)) ?: whole
}
