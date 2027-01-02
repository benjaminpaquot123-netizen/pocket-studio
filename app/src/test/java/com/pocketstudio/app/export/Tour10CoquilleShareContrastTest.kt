package com.pocketstudio.app.export

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 10, N23 (tuto series 4): « La feuille d'export se lit bien : contraste d'au moins 4,5 pour 1 (2,85 aujourd'hui) ».
 * The sheet as a phone shows it (its own window), in its usual states, read by the screens' contrast scan.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class Tour10CoquilleShareContrastTest {
    @get:Rule
    val compose = createComposeRule()

    /** How many switched-off texts [switchedOff] measured (a scan of nothing proves nothing). */
    private var measured = 0

    private fun scan(ui: ShareSheetUi, simple: Boolean = false, page: Boolean = false): List<String> {
        var density = 1f
        compose.setContent {
            density = LocalDensity.current.density
            PocketStudioTheme {
                if (page) {
                    androidx.compose.foundation.layout.Box(
                        androidx.compose.ui.Modifier.fillMaxSize().background(com.pocketstudio.ui.Neon.Background),
                    ) { ShareSheetContent(ui, ShareSheetActions(sendProject = {}), page = true, simple = simple) }
                } else {
                    ShareSheet(ui, ShareSheetActions(sendProject = {}), simple = simple)
                }
            }
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        return LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CONTRAST)).map { it.toString() } + switchedOff()
    }

    /**
     * The scan leaves out what is switched off (WCAG asks nothing of it); while the song exports, though, the whole
     * sheet is switched off for seconds and a beginner reads it then: its words are measured here the scan's way
     * (background = the commonest colour in the text's box, ink = the strongest 2 % of its pixels).
     */
    private fun switchedOff(): List<String> {
        val roots = compose.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true)
        val n = roots.fetchSemanticsNodes(atLeastOneRootRequired = false).size
        val out = mutableListOf<String>()
        for (i in 0 until n) {
            val root = roots[i]
            if (root.fetchSemanticsNode().size.let { it.width <= 0 || it.height <= 0 }) continue
            val px = root.captureToImage().toPixelMap()
            val origin = root.fetchSemanticsNode().boundsInRoot
            val texts = compose.onAllNodes(androidx.compose.ui.test.hasText("", substring = true), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false)
                .filter { top(it).id == root.fetchSemanticsNode().id && off(it) }
            for (t in texts) {
                val words = t.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.joinToString { it.text } ?: continue
                if (words.isBlank()) continue
                val b = t.boundsInRoot.translate(-origin.left, -origin.top)
                val l = b.left.toInt().coerceAtLeast(0); val r = b.right.toInt().coerceAtMost(px.width)
                val tp = b.top.toInt().coerceAtLeast(0); val bt = b.bottom.toInt().coerceAtMost(px.height)
                if (r - l < 2 || bt - tp < 2) continue
                val counts = HashMap<Int, Int>()
                val lums = ArrayList<Pair<Int, Double>>()
                for (y in tp until bt) for (x in l until r) {
                    val c = px[x, y]
                    val key = c.toArgb() and 0xFFFFFF
                    counts[key] = (counts[key] ?: 0) + 1
                    lums += key to c.luminance().toDouble()
                }
                val bgKey = counts.maxBy { it.value }.key
                val bg = lums.first { it.first == bgKey }.second
                val far = lums.map { (maxOf(it.second, bg) + 0.05) / (minOf(it.second, bg) + 0.05) }.sortedDescending()
                val ink = far[(far.size * 0.02).toInt().coerceAtMost(far.size - 1)]
                // Under 1.2:1 nothing is drawn in the text's box (the modal sheet's capture can miss it): not a reading.
                if (ink < 1.2) continue
                measured++
                if (ink < 4.45) out += "OFF « $words » %.2f:1".format(ink)
            }
        }
        return out
    }

    private fun top(n: androidx.compose.ui.semantics.SemanticsNode): androidx.compose.ui.semantics.SemanticsNode {
        var p = n
        while (p.parent != null) p = p.parent!!
        return p
    }

    private fun off(n: androidx.compose.ui.semantics.SemanticsNode): Boolean {
        var p: androidx.compose.ui.semantics.SemanticsNode? = n
        while (p != null) { if (p.config.contains(androidx.compose.ui.semantics.SemanticsProperties.Disabled)) return true; p = p.parent }
        return false
    }

    private val base = ShareSheetUi(
        "Mon tube", seconds = 180, parts = 6, checks = listOf(ShareCheck.Solo(listOf("Basse"))), format = ExportFormat.M4a,
        lufs = -14.2, truePeakDb = -1.1, projectName = "Mon projet 1", lossDb = 1.5, exportLufs = -14.0,
        target = com.pocketstudio.app.mixer.TargetPick.of(Project()),
    )

    @Test
    fun theSheetReadsWell() {
        val found = scan(base)
        println("N23 sheet: $found")
        assertEquals(emptyList<String>(), found)
    }

    @Test
    fun theSheetReadsWellWhileItExports() {
        val found = scan(base.copy(running = true))
        println("N23 running: $found ($measured switched-off texts measured)")
        assertEquals(emptyList<String>(), found)
    }

    @Test
    fun theLoopSheetReadsWellInModeSimple() {
        val found = scan(base.copy(loop = LoopPick(8, LoopPick.BARS), target = null, format = ExportFormat.Wav), simple = true)
        println("N23 loop: $found")
        assertEquals(emptyList<String>(), found)
    }

    /** The « Partager » tab (the sheet as a page, as the tuto's last chapter shows it). */
    @Test
    fun theSharePageReadsWell() {
        val found = scan(base, page = true)
        println("N23 page: $found")
        assertEquals(emptyList<String>(), found)
    }

    @Test
    fun theSharePageReadsWellWhileItExports() {
        val found = scan(base.copy(running = true), page = true)
        println("N23 page running: $found ($measured switched-off texts measured)")
        assertTrue("switched-off texts measured while it exports", measured > 0)
        assertEquals(emptyList<String>(), found)
    }

    @Test
    fun theSimpleLoopPageReadsWell() {
        val found = scan(base.copy(loop = LoopPick(8, LoopPick.BARS), target = null, checks = emptyList()), simple = true, page = true)
        println("N23 page loop: $found")
        assertEquals(emptyList<String>(), found)
    }
}
