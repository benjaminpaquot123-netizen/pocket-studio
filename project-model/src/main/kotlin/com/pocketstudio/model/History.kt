package com.pocketstudio.model

/**
 * Unlimited undo/redo over immutable values.
 *
 * Consecutive edits with the same [coalesceKey] made within [coalesceWindowMs] merge into one
 * step, so dragging a slider is undone in one go instead of a hundred. Several keys taking turns (two
 * knobs turned together, a knob and the curve it draws) are one gesture too: two steps, however long it
 * lasts, as soon as its first knob moves again (lot C18T-61, C18-rythme-158 and C18-rythme-445).
 */
class History<T>(initial: T, private val coalesceWindowMs: Long = 600) {
    var current: T = initial
        private set

    // Each entry: the value on the other side of a step, and that step's tag (see [push]).
    private val undoStack = ArrayDeque<Pair<T, Any?>>()
    private val redoStack = ArrayDeque<Pair<T, Any?>>()

    /** The gesture going on: each of its keys, when it was last pushed and the depth of the step it went into. */
    private val gesture = HashMap<String, Pair<Long, Int>>()

    /** The step on top is one without a key, made in the middle of the gesture (its curve's birth, a button touched). */
    private var asideOnTop = false

    /** The gesture never folds the steps up to this depth: its first one, or a button touched since. */
    private var floor = 0

    private fun endGesture() {
        gesture.clear()
        asideOnTop = false
        floor = 0
    }

    /** The tag of the step the last [undo] or [redo] went through (null: none, or untagged). */
    var lastTag: Any? = null
        private set

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()
    val undoDepth: Int get() = undoStack.size

    /**
     * Remix code 1215, R2: the step [undo] would take back, as an identity (null: none). A merge keeps it; any other
     * step, an undo, a redo or a [rebase] gives another one, so a caller can tell « still the step I made ».
     */
    val top: Any? get() = undoStack.lastOrNull()

    /**
     * Records [next] as the new value. Returns false (and records nothing) if nothing changed.
     * [tag]: what the step was, handed back as [lastTag] when it is undone or redone (a merged
     * step keeps its first tag).
     */
    fun push(next: T, coalesceKey: String? = null, nowMs: Long = System.currentTimeMillis(), tag: Any? = null): Boolean {
        if (next == current) return false
        fun live(at: Long) = nowMs - at <= coalesceWindowMs
        val mine = coalesceKey?.let { gesture[it] }?.takeIf { canUndo && live(it.first) }
        // A button touched while a knob is held keeps a step of its own: the knob goes on in the next one.
        val merge = mine != null && !asideOnTop
        if (merge) {
            // The knob goes on after steps of other keys (a second knob, its curve and that curve's birth): all of them
            // are one gesture with it, one step above the gesture's first.
            val depth = maxOf(floor + 1, mine!!.second)
            if (undoStack.size > depth) {
                while (undoStack.size > depth) undoStack.removeLast()
                gesture.entries.forEach { it.setValue(it.value.first to minOf(it.value.second, depth)) }
            }
        }
        if (merge && undoStack.last().first == next) {
            // The burst came back to where it started (a gesture taken back): no step left to undo.
            undoStack.removeLast()
            current = next
            redoStack.clear()
            endGesture()
            return true
        }
        val going = gesture.values.any { live(it.first) }
        if (coalesceKey == null) {
            val during = tag == null && !asideOnTop && going
            if (!during) endGesture()
            asideOnTop = during
        } else {
            if (!going) endGesture()
            // The knob's next step after a button: that button's step, below, stays.
            if (asideOnTop && mine != null) floor = undoStack.size
            asideOnTop = false
        }
        if (!merge) undoStack.addLast(current to tag)
        current = next
        redoStack.clear()
        if (coalesceKey != null) {
            // The gesture's first step stays; so does a tagged one, and what is below it.
            if (gesture.isEmpty()) floor = undoStack.size
            else if (!merge && tag != null) floor = undoStack.size - 1
            gesture[coalesceKey] = nowMs to undoStack.size
        }
        return true
    }

    /**
     * Changes the current value without an undo step (e.g. following the playing scene). The redo
     * steps stay: following the song only changes the scene shown, and a live take (the other
     * quiet change) clears them when it is committed ([commitFrom]).
     */
    fun replace(next: T) {
        current = next
        endGesture()
    }

    /**
     * [transform] on the current value and on every step's value, undo and redo (relecture tour 1,
     * M3): something the app adds on its own, as if it had always been there, so that undoing an
     * older step never takes it away. [transform] leaves a value it does not apply to as it is.
     */
    fun rebase(transform: (T) -> T) {
        current = transform(current)
        for (stack in listOf(undoStack, redoStack)) {
            for (i in stack.indices) stack[i] = stack[i].let { (v, tag) -> transform(v) to tag }
        }
        endGesture()
    }

    /**
     * After quiet changes ([replace]) made since [before] (a live recording), makes the whole
     * change one undo step back to [before]. [depth]: [undoDepth] when the take started; the
     * steps recorded since (an edit made during the take) are folded into it, or undoing them
     * later would bring back half of the take.
     */
    fun commitFrom(before: T, depth: Int = undoStack.size) {
        if (current == before) return
        while (undoStack.size > depth.coerceAtLeast(0)) undoStack.removeLast()
        undoStack.addLast(before to null)
        redoStack.clear()
        endGesture()
    }

    fun undo(): T? {
        val (previous, tag) = undoStack.removeLastOrNull() ?: return null
        redoStack.addLast(current to tag)
        current = previous
        endGesture()
        lastTag = tag
        return current
    }

    fun redo(): T? {
        val (next, tag) = redoStack.removeLastOrNull() ?: return null
        undoStack.addLast(current to tag)
        current = next
        endGesture()
        lastTag = tag
        return current
    }
}
