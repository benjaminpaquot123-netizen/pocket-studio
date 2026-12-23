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
 * Lot F20-B, CMA-03 (tour 6 seats Ba-2 #12, B/a #21): cutting one-handed (left thumb), the whole cut screen is in reach
 * without a scroll: the tools, the handles, Debut / Fin / Ecouter, the stems, « Plus » and the overview (folded into a
 * thin line where the room is short). Same walk as [CutLeftThumbD2Test].
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
@com.pocketstudio.app.GardeTransverse
class CutF20bThumbTest : HumanTester("f20b") {
    override val remixTimeScale = 0.25
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val out = File("build/f20b").apply { mkdirs() }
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

    private val all = arrayOf("cut_stem_3", "cut_stem_0", "cut_stem_1", "cut_stem_2", "cut_wave", "cut_span_end", "cut_auto", "cut_span_play", "cut_to_pads", "cut_screen", "cut_overview", "cut_overview_fold", "cut_close", "cut_send", "cut_more", "cut_start")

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
        // BANC-INST-4 (CI 1113, as BANC-INST-3): the song's « Cortar » is aimed at only once the separation the pick
        // started has ended (a new Done, nothing busy); aimed at earlier, the page moved under the touch when it ended.
        repeat(80) {
            val now = SeparationJob.state.value
            if (now is SeparationState.Done && (!picked || now !== before)) return@repeat
            act("attends 1")
        }
        val id = StemStore.list(app).first().id
        tap("cut_song_$id")
        // The cut screen is looked at once it is really there and settled (bounded, on what is shown): its
        // instruction in, and the span's « Fin » bar drawn at the same place on two looks in a row.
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

    /** CMA-03: on arrival, with the left thumb, the tools, both handles, Début / Fin / Écouter, « Plus », the stems and the overview line are each reachable without a scroll. */
    @Test
    fun cma03_cutToolsWithinLeftThumbOnArrival() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        openCut()
        val tags = listOf("cut_auto", "cut_span_start", "cut_span_end", "cut_span_play", "cut_more", "cut_overview_fold", "cut_stem_0", "cut_stem_1", "cut_stem_2", "cut_stem_3")
        val out = tags.filter { reachPoint(it) == null }
        assertTrue("out of the left thumb on arrival: $out (${where(*all, *tags.toTypedArray())})", out.isEmpty())
    }

    /** CMA-03: a touch on « Vue d'ensemble » opens the overview right there; another folds it again. */
    @Test
    fun cma03_overviewOpensFromItsLine() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        openCut()
        assertTrue("the overview shows while folded", node("cut_overview") == null)
        tap("cut_overview_fold")
        repeat(2) { act("attends 0.5") }
        assertTrue("the overview did not open (${where(*all)})", node("cut_overview") != null && drawnEntire("cut_overview"))
        tap("cut_overview_fold")
        repeat(2) { act("attends 0.5") }
        assertTrue("the overview did not fold again", node("cut_overview") == null)
    }
}
