package com.pocketstudio.model

/**
 * Unlimited undo/redo over immutable values.
 *
 * Consecutive edits with the same [coalesceKey] made within [coalesceWindowMs] merge into one
 * step, so dragging a slider is undone in one go instead of a hundred. Several keys taking turns (two
 * knobs turned together, a knob and the curve it draws) are one gesture too: two steps at most, however
 * long it lasts (lot C18T-61, C18-rythme-158 and C18-rythme-445).
 */
class History<T>(initial: T, private val coalesceWindowMs: Long = 600) {
    var current: T = initial
        private set

    // Each entry: the value on the other side of a step, and that step's tag (see [push]).
    private val undoStack = ArrayDeque<Pair<T, Any?>>()
    private val redoStack = ArrayDeque<Pair<T, Any?>>()

    /** The gesture going on: each of its keys, and when it was last pushed. */
    private val gesture = HashMap<String, Long>()

    /** The step on top is one without a key, made in the middle of the gesture (its curve's birth, a button touched). */
    private var asideOnTop = false

    /** Just above such a step, the first step of this new key (null: none). See [push]. */
    private var keyAboveAside: String? = null

    private fun endGesture() {
        gesture.clear()
        asideOnTop = false
        keyAboveAside = null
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
        val known = coalesceKey != null && canUndo && gesture[coalesceKey]?.let { nowMs - it <= coalesceWindowMs } == true
        if (known && keyAboveAside != null && keyAboveAside != coalesceKey) {
            // A knob's first move makes its curve: knob, curve (no key), first point (a new key), then the knob again.
            // The curve and all that follows are one step.
            undoStack.removeLast()
            keyAboveAside = null
        }
        // A button touched while one knob is held keeps a step of its own: the knob goes on in the next one.
        val merge = known && !asideOnTop
        if (merge && undoStack.last().first == next) {
            // The burst came back to where it started (a gesture taken back): no step left to undo.
            undoStack.removeLast()
            current = next
            redoStack.clear()
            endGesture()
            return true
        }
        if (!merge) undoStack.addLast(current to tag)
        current = next
        redoStack.clear()
        if (coalesceKey == null) {
            val during = tag == null && !asideOnTop && gesture.values.any { nowMs - it <= coalesceWindowMs }
            if (!during) endGesture()
            asideOnTop = during
            keyAboveAside = null
        } else {
            if (!merge) keyAboveAside = coalesceKey.takeIf { asideOnTop && !known }
            asideOnTop = false
            gesture[coalesceKey] = nowMs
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
