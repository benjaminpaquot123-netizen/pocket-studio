package com.pocketstudio.app.remix

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.ShelfPiece
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import kotlin.math.roundToInt

/** X1: how long a lifted piece hovers over « Sur un pad » or « Dans le morceau » before its pads or parts open. */
internal const val WORKSHOP_SPRING_MS = 600L

/**
 * Remix audit 1215, X1: a piece lifted from the shelf by a long press and carried under the finger. Each target of the
 * dock says where it is and what a drop on it does ([rememberDropTarget]); the one under the finger is [hover] (it
 * lights); the drop does what a touch on that target does. Dropped where no target is, the piece goes back, nothing put.
 */
@Stable
internal class WorkshopDrag {
    /** The piece lifted (its id); null when none. */
    var piece by mutableStateOf<String?>(null)
        private set

    /** The finger, in the root's coordinates. */
    var finger by mutableStateOf(Offset.Zero)
        private set

    /** The target under the finger (its key); null when none. */
    var hover by mutableStateOf<String?>(null)
        private set

    /** Where the workshop is, in the root's coordinates (the lifted piece is drawn in it). */
    var origin = Offset.Zero

    /** A drop target: where it is (once laid out) and what a drop on it does. */
    class Target(val onDrop: () -> Unit) {
        var at: LayoutCoordinates? = null
    }

    private val targets = LinkedHashMap<String, Target>()

    fun lift(id: String, at: Offset) {
        piece = id
        move(at)
    }

    fun move(to: Offset) {
        finger = to
        // A target gone (its panel closed) or scrolled out of sight takes nothing.
        hover = targets.entries.firstOrNull { (_, t) -> t.at?.takeIf { it.isAttached }?.boundsInRoot()?.contains(to) == true }?.key
    }

    fun drop() {
        val on = hover?.takeIf { piece != null }?.let { targets[it] }
        cancel()
        on?.onDrop?.invoke()
    }

    fun cancel() {
        piece = null
        hover = null
    }

    fun add(key: String, t: Target) {
        targets[key] = t
    }

    fun remove(key: String, t: Target) {
        if (targets[key] === t) targets.remove(key)
    }
}

/** Whether the lifted piece is over the target [key] (it lights). */
internal fun WorkshopDrag?.lit(key: String): Boolean = this != null && hover == key

/** Makes what it is put on the drop target [key] of [drag]: a drop there does [onDrop]; [DropHover] says it is lit. */
@Composable
internal fun rememberDropTarget(drag: WorkshopDrag?, key: String, onDrop: () -> Unit): Modifier {
    if (drag == null) return Modifier
    val act by rememberUpdatedState(onDrop)
    val target = remember(drag, key) { WorkshopDrag.Target { act() } }
    DisposableEffect(drag, key) {
        drag.add(key, target)
        onDispose { drag.remove(key, target) }
    }
    val lit = drag.hover == key
    return Modifier.onGloballyPositioned { target.at = it }.semantics { dropHover = lit }
}

/** The lifted piece, its colour and its name, held a little above the finger (the finger never hides it). */
@Composable
internal fun WorkshopLifted(p: ShelfPiece, drag: WorkshopDrag) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .offset {
                val at = drag.finger - drag.origin
                IntOffset((at.x - 80.dp.toPx()).roundToInt(), (at.y - 72.dp.toPx()).roundToInt())
            }
            .width(160.dp).shadow(8.dp, shape).clip(shape).background(Neon.SurfaceHigh).border(2.dp, Neon.Acid, shape)
            .testTag("workshop_lifted"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(6.dp).height(44.dp).background(pieceColor(p.color)))
        Text(
            p.name.ifBlank { tr("Bout") }, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
    }
}
