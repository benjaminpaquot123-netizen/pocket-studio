package com.pocketstudio.bentest

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inspector.WindowInspector
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import com.pocketstudio.app.journey.JourneyDriver
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Where the robot reaches the app's screens from: [run] on the main thread, [pause] lets it work. */
interface MainThread {
    fun <T> run(block: () -> T): T
    fun pause(ms: Long)
}

/** The phone's: the robot on its own thread, each look and touch posted to the main thread and waited for. */
class LooperMainThread(private val timeoutMs: Long = 10_000) : MainThread {
    private val handler = Handler(Looper.getMainLooper())

    override fun <T> run(block: () -> T): T {
        if (Looper.myLooper() == Looper.getMainLooper()) return block()
        val done = CountDownLatch(1)
        var result: Result<T>? = null
        handler.post {
            result = runCatching(block)
            done.countDown()
        }
        check(done.await(timeoutMs, TimeUnit.MILLISECONDS)) { "le fil principal est occupé depuis $timeoutMs ms" }
        return result!!.getOrThrow()
    }

    override fun pause(ms: Long) = Thread.sleep(ms)
}

/**
 * BenStudio Test's [JourneyDriver] (docs/PLAN-TEST-APK.md, « Le robot est dans l'appli »): it reads
 * the screen through Compose's semantics tree, in every window of the app ([windows]: the activity,
 * its dialogs, sheets and popups), and touches it with real touch events sent to the window, as a
 * finger would (a button that only listens to the finger answers too). No test library, no
 * instrumentation: it runs inside the app on the phone.
 */
class InAppDriver(
    private val main: MainThread,
    private val windows: () -> List<View> = { WindowInspector.getGlobalWindowViews() },
) : JourneyDriver {
    /** The current step's end (BenStudio Test's [Passage]): a wait past it gives up. */
    @Volatile
    var deadlineMs: Long = Long.MAX_VALUE

    /** Waits while the app is in the background and returns how long ([Sorties.attendre]); 0 when it is in front. */
    @Volatile
    var attente: () -> Long = { 0L }

    @Volatile
    override var pauseMs: Long = 0L
        private set

    private class Found(val node: SemanticsNode, val root: ViewRootForTest)

    private fun roots(): List<ViewRootForTest> {
        val found = ArrayList<ViewRootForTest>()
        fun visit(v: View) {
            if (v is ViewRootForTest) found += v
            if (v is ViewGroup) for (i in 0 until v.childCount) visit(v.getChildAt(i))
        }
        // Only what is on the screen: a stopped activity keeps its window attached, hidden, with its last tree (v6 run,
        // 2026-11-12: the studio under BenStudio Test's screen was read and touched, five steps failed in 15 s).
        windows().filter { it.isAttachedToWindow && it.isShown }.forEach(::visit)
        return found
    }

    private fun nodes(merged: Boolean): List<Found> =
        roots().flatMap { r -> shown(r.semanticsOwner.getAllSemanticsNodes(mergingEnabled = merged)).map { Found(it, r) } }

    /**
     * [all] without what a full screen drawn in the same window covers: Pad Live is drawn over the studio, whose tags
     * stay in the tree (v19 run, 2026-12-04: « top_projects » found and touched under it, every test after it failed).
     * When one shows, only its own nodes are on screen.
     */
    private fun shown(all: List<SemanticsNode>): List<SemanticsNode> {
        val cover = all.lastOrNull { it.config.getOrNull(SemanticsProperties.TestTag) in PLEIN_ECRAN && !hidden(it) } ?: return all
        return all.filter { n ->
            var p: SemanticsNode? = n
            while (p != null && p.id != cover.id) p = p.parent
            p != null
        }
    }

    private fun tagged(tag: String, merged: Boolean) = nodes(merged).filter { f ->
        // « texte:Renommer »: an item the app gives no tag (a menu's), found by the words it shows.
        if (tag.startsWith(TEXTE)) f.node.config.getOrNull(SemanticsProperties.Text)?.any { it.text == tag.removePrefix(TEXTE) } == true
        else f.node.config.getOrNull(SemanticsProperties.TestTag) == tag
    }

    /** Types [text] in the field tagged [tag] (its whole content replaced, as the keyboard's own « coller » would). False: no such field. */
    fun saisir(tag: String, text: String): Boolean = main.run {
        val action = tagged(tag, merged = true).lastOrNull()?.node?.config?.getOrNull(SemanticsActions.SetText)?.action
        action?.invoke(androidx.compose.ui.text.AnnotatedString(text)) == true
    }.also { if (it) main.pause(FRAME_MS * 4) }

    /** Sets the slider tagged [tag] to [value] (its own accessibility action, as TalkBack does). False: no such slider. */
    fun regler(tag: String, value: Float): Boolean = main.run {
        val action = tagged(tag, merged = true).lastOrNull()?.node?.config?.getOrNull(SemanticsActions.SetProgress)?.action
        action?.invoke(value) == true
    }.also { if (it) main.pause(FRAME_MS * 4) }

    /** Every vertical list of the top window back at its top (its own accessibility action, as TalkBack's scroll). */
    /** The text of the node tagged [tag] (its words, else a field's typed text, else its description); null: no such node. */
    fun texte(tag: String): String? = main.run {
        fun read(merged: Boolean) = tagged(tag, merged).lastOrNull()?.node?.config?.let { c ->
            // A text field's value first: its merged node also carries the label and the counter as Text (lot H3).
            c.getOrNull(SemanticsProperties.EditableText)?.text
                ?: c.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
                ?: c.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")
        }
        // A tagged Text inside a clickable row (the scene chip's top_scene_text) is merged into the row: its tag
        // only shows in the unmerged tree.
        read(true) ?: read(false)
    }

    /** The font size (sp) the node tagged [tag] draws its text with; null: no such node or no text laid out. */
    fun taillePolice(tag: String): Float? = main.run {
        val f = tagged(tag, false).lastOrNull() ?: tagged(tag, true).lastOrNull() ?: return@run null
        val get = f.node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action ?: return@run null
        val out = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
        if (get(out) != true) return@run null
        out.firstOrNull()?.let(::tailleDessinee)
    }

    /**
     * The size the text is drawn with: its layout keeps the size asked for, an auto-sized text (FitText) is drawn
     * smaller; that size is the asked one times the width its lines take over the width it would take at that size.
     */
    private fun tailleDessinee(r: androidx.compose.ui.text.TextLayoutResult): Float? {
        val asked = r.layoutInput.style.fontSize.takeIf { it.isSp }?.value ?: return null
        val text = r.layoutInput.text
        if (text.isEmpty()) return asked
        val measurer = androidx.compose.ui.text.TextMeasurer(r.layoutInput.fontFamilyResolver, r.layoutInput.density, r.layoutInput.layoutDirection)
        fun natural(t: String) = measurer.measure(t, r.layoutInput.style, softWrap = false, maxLines = 1).multiParagraph.maxIntrinsicWidth
        val space = (natural("a a") - natural("aa")).coerceAtLeast(0f)
        val drawn = (0 until r.lineCount).sumOf { (r.getLineRight(it) - r.getLineLeft(it)).toDouble() }.toFloat() + space * (r.lineCount - 1)
        val whole = natural(text.text)
        if (whole <= 0f || r.isLineEllipsized(r.lineCount - 1)) return asked
        return asked * (drawn / whole).coerceAtMost(1f)
    }

    fun enHaut() {
        main.run {
            val top = roots().lastOrNull() ?: return@run
            for (n in shown(top.semanticsOwner.getAllSemanticsNodes(mergingEnabled = false))) {
                val by = n.config.getOrNull(SemanticsActions.ScrollBy)?.action ?: continue
                val range = n.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) ?: continue
                by(0f, if (range.reverseScrolling) 1e6f else -1e6f)
            }
        }
        main.pause(FRAME_MS * 4)
    }

    private fun one(tag: String): Found {
        val all = tagged(tag, merged = true)
        // Two windows can hold it while a sheet opens over the screen: the top one (the last window) is the one a finger meets.
        return all.lastOrNull() ?: error("« $tag » introuvable à l'écran")
    }

    override fun count(tag: String, merged: Boolean): Int = main.run { tagged(tag, merged).size }

    override fun bounds(tag: String): Rect = main.run { one(tag).node.boundsInWindow }

    override fun enabled(tag: String): Boolean = main.run { !one(tag).node.config.contains(SemanticsProperties.Disabled) }

    override fun tags(pattern: Regex): List<String> =
        main.run { nodes(merged = false).mapNotNull { it.node.config.getOrNull(SemanticsProperties.TestTag) }.filter { pattern.matches(it) } }

    /**
     * What is on screen for a failed step's note: the tags of the nodes that show (a size once
     * clipped), the top window's first (the last one: a dialog, a sheet), then the ones under it.
     */
    fun ecran(): List<String> = main.run {
        val out = LinkedHashSet<String>()
        for (r in roots().asReversed()) {
            for (n in shown(r.semanticsOwner.getAllSemanticsNodes(mergingEnabled = false))) {
                val tag = n.config.getOrNull(SemanticsProperties.TestTag) ?: continue
                if (hidden(n)) continue
                val b = n.boundsInWindow
                if (b.width > 0f && b.height > 0f) out += tag
            }
        }
        out.toList()
    }

    /**
     * Every text the screen shows (each node's words, else its description), top window first: what Benjamin reads,
     * tagged or not (lot H2b: the recette's checks read by the robot).
     */
    fun textes(): List<String> = main.run {
        val out = LinkedHashSet<String>()
        for (r in roots().asReversed()) {
            for (n in shown(r.semanticsOwner.getAllSemanticsNodes(mergingEnabled = false))) {
                if (hidden(n)) continue
                val b = n.boundsInWindow
                if (b.width <= 0f || b.height <= 0f) continue
                n.config.getOrNull(SemanticsProperties.Text)?.forEach { if (it.text.isNotBlank()) out += it.text }
                n.config.getOrNull(SemanticsProperties.EditableText)?.text?.takeIf { it.isNotBlank() }?.let { out += it }
                n.config.getOrNull(SemanticsProperties.ContentDescription)?.forEach { if (it.isNotBlank()) out += it }
            }
        }
        out.toList()
    }

    /** Where the node tagged [tag] is (the last one when several), null: none on screen. */
    fun bornes(tag: String): Rect? = main.run { tagged(tag, false).lastOrNull()?.node?.boundsInWindow }

    /** Whether the node tagged [tag] is checked or selected (a box, a switch, a chip); null: it says neither. */
    fun coche(tag: String): Boolean? = main.run {
        val c = (tagged(tag, true).lastOrNull() ?: tagged(tag, false).lastOrNull())?.node?.config ?: return@run null
        c.getOrNull(SemanticsProperties.ToggleableState)?.let { it == androidx.compose.ui.state.ToggleableState.On }
            ?: c.getOrNull(SemanticsProperties.Selected)
    }

    /** True when an ancestor (or [n]) clears its semantics: the app hides it (a covered screen), no one reads it. */
    private fun hidden(n: androidx.compose.ui.semantics.SemanticsNode): Boolean {
        var p: androidx.compose.ui.semantics.SemanticsNode? = n
        while (p != null) {
            if (p.config.isClearingSemantics) return true
            p = p.parent
        }
        return false
    }

    /** Hears what a finger could not have done (a touch on a node another window covers), once per tag. */
    @Volatile
    var note: (String) -> Unit = {}
    private val noted = HashSet<String>()

    /** True when a window above [view]'s covers the point ([x], [y] in [view]'s window): a finger would meet that one. */
    private fun covered(view: View, x: Float, y: Float): Boolean {
        val all = windows().filter { it.isAttachedToWindow && it.isShown && it.width > 0 && it.height > 0 }
        val at = all.indexOf(view)
        if (at < 0) return false
        val origin = IntArray(2).also { view.getLocationOnScreen(it) }
        val sx = origin[0] + x
        val sy = origin[1] + y
        return all.drop(at + 1).any { w ->
            val o = IntArray(2).also { w.getLocationOnScreen(it) }
            sx >= o[0] && sx < o[0] + w.width && sy >= o[1] && sy < o[1] + w.height
        }
    }

    /**
     * True when at least two of [tags] show and every one sits under another window (v25, R1: the tutos' chooser left
     * open over the studio, 82 tests failed under it). One covered alone is no dialog: a small window over a corner.
     */
    fun sousUneFenetre(tags: Collection<String>): Boolean = main.run {
        val found = tags.mapNotNull { tagged(it, merged = true).lastOrNull() }
        found.size >= 2 && found.all { f ->
            val c = f.node.boundsInWindow.center
            covered(f.root.view.rootView, c.x, c.y)
        }
    }

    override fun idle(ms: Long) {
        // The app went to the background (lot C2, D2): the robot pauses until it is back, and that time is not the step's.
        val waited = attente()
        if (waited > 0) {
            pauseMs += waited
            deadlineMs += waited
        }
        if (System.currentTimeMillis() > deadlineMs) throw EtapeTropLongue("l'étape a dépassé son temps")
        main.pause(ms)
    }

    /** Each list that holds [tag], from the nearest out, scrolled by what it lacks to show it whole. */
    override fun scrollTo(tag: String) {
        val moved = main.run {
            val node = one(tag).node
            // Where it is, whole: its bounds are clipped (zero) while the list hides it.
            var target = Rect(node.positionInRoot, Size(node.size.width.toFloat(), node.size.height.toFloat()))
            var parent = node.parent
            var any = false
            while (parent != null) {
                val by = parent.config.getOrNull(SemanticsActions.ScrollBy)
                if (by != null) {
                    val view = parent.boundsInRoot
                    val dx = delta(target.left, target.right, view.left, view.right)
                    val dy = delta(target.top, target.bottom, view.top, view.bottom)
                    if (dx != 0f || dy != 0f) {
                        val rx = parent.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange)?.reverseScrolling == true
                        val ry = parent.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)?.reverseScrolling == true
                        by.action?.invoke(if (rx) -dx else dx, if (ry) -dy else dy)
                        any = true
                    }
                    target = target.translate(-dx, -dy)
                }
                parent = parent.parent
            }
            any
        }
        if (moved) settle(tag)
    }

    /**
     * Waits (two seconds at most) until [tag] stops moving: a list scrolled by its semantics glides
     * there (an animation, on the phone in real time). Still for [STILL_READS] frames in a row, not
     * two: the glide's first frames move nothing, and a touch while a list still moves only stops it
     * (the phone's « Plus tard » and style cards, 2026-11-12).
     */
    private fun settle(tag: String) {
        var last: Rect? = null
        var still = 0
        repeat(120) {
            main.pause(FRAME_MS)
            val now = runCatching { bounds(tag) }.getOrNull()
            if (now != null && now == last) {
                if (++still >= STILL_READS) return
            } else {
                still = 0
            }
            last = now
        }
    }

    override fun click(tag: String) = press(tag, PRESS_MS)

    /**
     * Held near the node's start corner (16 dp in, or its middle when smaller), not its centre: on a drawn grid
     * (the timeline) that is the first item, where the centre can be empty space past the song's end (lot C2, D7).
     */
    override fun longClick(tag: String) = press(tag, LONG_PRESS_MS, corner = true)

    private fun press(tag: String, holdMs: Long, corner: Boolean = false) {
        // Never a control that opens another app: outside, the robot can neither see nor come back.
        if (Externe.lance(tag, ::ecran)) {
            if (noted.add("externe:$tag")) runCatching { note("${Externe.RAISON} : $tag") }
            throw PasseExterne(tag)
        }
        val (view, x, y) = main.run {
            val f = one(tag)
            val b = f.node.boundsInWindow
            val c = if (!corner) b.center else {
                val inset = 16f * f.root.view.resources.displayMetrics.density
                androidx.compose.ui.geometry.Offset(b.left + minOf(inset, b.width / 2), b.top + minOf(inset, b.height / 2))
            }
            val root = f.root.view.rootView
            // A finger cannot reach what another window covers: no touch, the step fails (2026-11-12: five such
            // touches were taken as done while the assistant covered the studio).
            if (covered(root, c.x, c.y)) {
                val why = "touché sous une autre fenêtre (un doigt ne l'atteindrait pas) : $tag"
                if (noted.add(tag)) runCatching { note(why) }
                throw IllegalStateException(why)
            }
            Triple(root, c.x, c.y)
        }
        val down = SystemClock.uptimeMillis()
        main.run { touch(view, down, down, MotionEvent.ACTION_DOWN, x, y) }
        main.pause(holdMs)
        main.run { touch(view, down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x, y) }
        main.pause(FRAME_MS)
    }

    private fun touch(view: View, downTime: Long, time: Long, action: Int, x: Float, y: Float) {
        val e = MotionEvent.obtain(downTime, time, action, x, y, 0)
        e.source = InputDevice.SOURCE_TOUCHSCREEN
        try {
            view.dispatchTouchEvent(e)
        } finally {
            e.recycle()
        }
    }

    companion object {
        /** The prefix of a pseudo-tag that finds a node by its words ([tagged]). */
        const val TEXTE = "texte:"

        /** Full screens drawn over the studio in its own window: while one shows, the screen under it is not read. */
        val PLEIN_ECRAN = setOf("padlive")

        /** A finger's press, well under a long press (400 ms and more). */
        const val PRESS_MS = 60L

        /** A finger held well past the long-press timeout (400 to 500 ms): a part's menu on the timeline. */
        const val LONG_PRESS_MS = 900L
        const val FRAME_MS = 17L

        /** Frames in a row at the same place before a node counts as still. */
        const val STILL_READS = 6

        /** How far a list must move for [lo]..[hi] to sit inside [viewLo]..[viewHi] (its start first when it is bigger). */
        fun delta(lo: Float, hi: Float, viewLo: Float, viewHi: Float): Float = when {
            lo < viewLo -> lo - viewLo
            hi > viewHi -> minOf(hi - viewHi, lo - viewLo)
            else -> 0f
        }
    }
}
