package com.pocketstudio.app.remix

import android.app.Application
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchWindows
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tour 7, lot 2 D2 (seat lotB c, #15 #20 #33): « en es, main gauche, phone à 100 %, Mode Simple, depuis la découpe, je
 * touche les puces « Frases » et la poignée « Fin » sans quitter la zone du pouce gauche ». Walked as the seat did.
 * Tour 7 D3, its Remix part (same seat, #9 #16): the cut screen's instruction « Coloca Inicio y Fin… » whole above the
 * Guía bar, and the « En los pads… » buttons kept in view when the message after a send comes.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
@com.pocketstudio.app.GardeTransverse
class CutLeftThumbD2Test : HumanTester("decoupe2") {
    override val remixTimeScale = 0.25
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val out = File("build/decoupe2").apply { mkdirs() }
    private val LEFT = SeatOptions.Hand.LEFT

    private fun node(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().firstOrNull()

    /** Where the left thumb touches the node tagged [tag] as it is now (no scroll, no grip change), or null. */
    private fun reachPoint(tag: String): Pair<Float, Float>? {
        val n = node(tag) ?: return null
        val m = app.resources.displayMetrics
        val p = BenchWindows.drawnPosition(n, m)
        val b = BenchWindows.drawnBounds(n, m)
        val mid = p.x + n.size.width / 2f to p.y + n.size.height / 2f
        return SeatOptions.nearestReachable(
            LEFT, SeatOptions.Box(p.x, p.y, p.x + n.size.width, p.y + n.size.height),
            SeatOptions.Box(b.left, b.top, b.right, b.bottom), mid, m.widthPixels, m.heightPixels, m.density,
        )
    }

    /** Where each tag is drawn, in dp, for the failure messages. */
    private fun where(vararg tags: String): String {
        val m = app.resources.displayMetrics
        return tags.joinToString("; ") { t ->
            val n = node(t) ?: return@joinToString "$t: none"
            val b = BenchWindows.drawnBounds(n, m)
            "$t: ${(b.left / m.density).toInt()},${(b.top / m.density).toInt()}-${(b.right / m.density).toInt()},${(b.bottom / m.density).toInt()}"
        }
    }

    /** The node tagged [tag] is drawn with nothing of it cut (the bench's [shownWhole] lets 10 % go: a line of text is less). */
    private fun drawnEntire(tag: String): Boolean {
        val n = node(tag) ?: return false
        val m = app.resources.displayMetrics
        val b = BenchWindows.drawnBounds(n, m)
        return shownWhole(n) && b.height >= n.size.height - 1f && b.width >= n.size.width - 1f
    }

    private val all = arrayOf("cut_stem_3", "cut_stem_0", "cut_stem_1", "cut_stem_2", "cut_wave", "cut_span_end", "cut_auto", "cut_span_play", "cut_to_pads", "cut_screen", "cut_overview", "cut_close", "cut_send", "cut_more", "cut_start")

    private fun tap(tag: String): String {
        val at = reachTag(tag) ?: error("no $tag on:\n" + screenLines().joinToString("\n"))
        return act("touche ${at.first} ${at.second}")
    }

    private fun seat(): SeatOptions =
        SeatOptions.parse(mapOf("lang" to "es", "device" to "phone", "font" to "100", "mode" to "simple", "main" to "gauche")).first

    private fun openCut() {
        begin(seat())
        amenee("remix", File(out, "journal.txt"))
        tap("remix_download_thumb")
        runCatching { tap("remix_model_ask_ok") }
        repeat(80) { if (SeparationJob.state.value is SeparationState.Done) return@repeat; act("attends 1") }
        val before = SeparationJob.state.value
        val picked = runCatching { tap("remix_pick_thumb") }.isSuccess
        // BANC-INST-3 (CI 1109): the song's « Cortar » is aimed at only once the separation the pick started has
        // ended (a new Done, nothing busy); aimed at earlier, the page moved under the touch when it ended.
        repeat(80) {
            val now = SeparationJob.state.value
            if (now is SeparationState.Done && (!picked || now !== before)) return@repeat
            act("attends 1")
        }
        val id = StemStore.list(app).first().id
        tap("cut_song_$id")
        // The cut screen is looked at once it is really there and settled (bounded, on what is shown): its
        // instruction in, and the span's « Fin » bar drawn at the same place on two looks in a row (its arrival
        // effects, the first cuts and the view, have placed it).
        var last: String? = null
        repeat(40) {
            val now = cutPlace()
            if (now != null && now == last) return@repeat
            last = now
            act("attends 1")
        }
        assertTrue("the cut screen did not open and settle from cut_song_$id:\n" + screenLines().joinToString("\n"),
            cutPlace() != null && cutPlace() == last)
    }

    /** Where the span's « Fin » bar is drawn while the cut screen shows its instruction, else null. */
    private fun cutPlace(): String? {
        if (node("cut_screen") == null) return null
        if (compose.onAllNodes(androidx.compose.ui.test.hasText("Coloca Inicio y Fin", substring = true)).fetchSemanticsNodes().isEmpty()) return null
        return BenchWindows.drawnBounds(node("cut_span_end") ?: return null, app.resources.displayMetrics).toString()
    }

    /** #20: in « Frases », Voz / Batería / Bajo / Resto each within the left thumb where they are. */
    @Test
    fun d2a_phraseChipsWithinLeftThumb() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        openCut()
        tap("cut_auto")
        tap("cut_auto_1")
        repeat(10) { act("attends 1") }
        for (stem in listOf(3, 0, 1, 2)) assertTrue("cut_stem_$stem out of the left thumb in Frases (${where(*all)})", reachPoint("cut_stem_$stem") != null)
    }

    /** #33: in « Un trozo », the « Fin » bar grabbed within the left thumb and dragged moves. */
    @Test
    fun d2b_endBarGrabbedWithLeftThumb() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        openCut()
        val m = app.resources.displayMetrics
        val at = reachPoint("cut_span_end")
        assertTrue("the « Fin » bar is out of the left thumb (${where(*all)})", at != null)
        val before = BenchWindows.drawnBounds(node("cut_span_end")!!, m).left
        // To the left: the thumb's side, so the end stays in the curve whatever the span.
        act("glisse ${at!!.first} ${at.second} ${at.first - 80 * m.density} ${at.second}")
        repeat(3) { act("attends 1") }
        val after = BenchWindows.drawnBounds(node("cut_span_end")!!, m).left
        assertTrue("the « Fin » bar did not move ($before -> $after; ${where(*all)})", after < before - 20 * m.density)
    }

    /** D3, #9: on arrival (« Un trozo »), « Coloca Inicio y Fin, y luego pon este trozo en un pad o una pista. » whole. */
    @Test
    fun d3a_spanInstructionWholeOnArrival() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        openCut()
        val hint = compose.onAllNodes(androidx.compose.ui.test.hasText("Coloca Inicio y Fin", substring = true)).fetchSemanticsNodes().firstOrNull()
        assertTrue("no « Coloca Inicio y Fin » on:\n" + screenLines().joinToString("\n"), hint != null)
        val m = app.resources.displayMetrics
        val b = BenchWindows.drawnBounds(hint!!, m)
        assertTrue("« Coloca Inicio y Fin » cut (${where(*all)}; hint ${b.top / m.density}-${b.bottom / m.density} of ${hint.size.height / m.density} dp)",
            shownWhole(hint) && b.height >= hint.size.height - 1f)
    }

    /** D3, #16: after « En los pads », the message does not push the four buttons out of view. */
    @Test
    fun d3b_sendButtonsStayAfterMessage() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        openCut()
        // The seat scrolls the column up (from the chips, under the curve) to the buttons, as the fade at the bottom says.
        val d = app.resources.displayMetrics.density
        act("glisse ${196 * d} ${600 * d} ${196 * d} ${300 * d}")
        act("attends 1")
        assertTrue("« En los pads » not whole after the scroll (${where(*all)})", drawnEntire("cut_to_pads"))
        val did = tap("cut_to_pads")
        // F20-B, CMA-05: the message leaves alone after about four seconds; it is looked at as soon as the work is done.
        repeat(40) { if (node("cut_message_ok") == null) act("attends 0.5") }
        assertTrue("no message after « En los pads » ($did; ${where(*all, "cut_message")}):\n" + screenLines().joinToString("\n"),
            node("cut_message_ok") != null)
        for (t in listOf("cut_message", "cut_to_pads", "cut_to_track", "cut_to_live"))
            assertTrue("$t cut after the message (${where(*all, "cut_message", "cut_to_live")})", drawnEntire(t))
        // V1-120 (its acceptance sentence wins over « after about four seconds »: « Je pose la voix sur un pad puis je touche
        // « Voir » : ce pad apparaît, choisi. »): with « Voir », the message stays as long as any other with a button, then leaves alone.
        repeat((MESSAGE_WITH_ACTION_MS / 1000).toInt() + 1) { act("attends 1") }
        assertTrue("the message did not leave alone (${where(*all, "cut_message")})", node("cut_message") == null)
        for (t in listOf("cut_to_pads", "cut_to_track", "cut_to_live"))
            assertTrue("$t cut once the message left (${where(*all, "cut_to_live")})", drawnEntire(t))
    }
}
