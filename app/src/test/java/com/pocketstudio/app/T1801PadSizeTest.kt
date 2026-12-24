package com.pocketstudio.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.padlive.PadLiveActions
import com.pocketstudio.app.padlive.PadLiveScreen
import com.pocketstudio.app.padlive.PadLiveUi
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.WholeWordsAutoSize
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * T18-01, V2-084: « Texte à 130 % : les pads gardent au moins leur taille de 100 %. » and V2-126: « J'ouvre les effets de
 * Pad Live : je lis encore le nom de chaque pad. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w920dp-h1040dp-xxhdpi")
class T1801PadSizeTest {
    @get:Rule
    val compose = createComposeRule()

    private data class Phone(val width: Int, val height: Int, val text: Float, val more: Boolean)
    private class Seen(val pad: Float, val cut: List<String>, val low: Map<String, Float>)

    private val pads: LivePads = PadLive.placed(
        LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) },
    )

    private fun cut(tag: String): Boolean {
        val node = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().firstOrNull() ?: return true
        val results = ArrayList<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        val r = results.firstOrNull() ?: return true
        return !WholeWordsAutoSize.fits(r, r.layoutInput.text.text)
    }

    private fun onEach(phones: List<Phone>): Map<Phone, Seen> {
        var now by mutableStateOf(phones.first())
        compose.setContent {
            key(now) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, now.text)) {
                    PocketStudioTheme {
                        Box(Modifier.requiredSize(now.width.dp, now.height.dp)) {
                            PadLiveScreen(
                                PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 100.0, beatsPerBar = 4),
                                PadLiveActions(), clockOf = { -1 }, record = { com.pocketstudio.app.live.RecordButton(com.pocketstudio.app.live.TakeUi.Ready) {} }, still = true,
                            )
                        }
                    }
                }
            }
        }
        return phones.associateWith { p ->
            now = p
            compose.waitForIdle()
            if (p.more) {
                compose.onNodeWithTag("padlive_more").performClick()
                compose.waitForIdle()
            }
            val d = compose.density.density
            val low = listOf("padlive_fx_", "padlive_more", "padlive_rec", "padlive_stop").associateWith { 0f }
            Seen(
                compose.onNodeWithTag("padlive_pad_0").fetchSemanticsNode().size.height / d,
                LiveStarter.PADS.indices.filter { cut("padlive_name_$it") }.map { LiveStarter.PADS[it].name }, low,
            )
        }
    }

    private val sizes = listOf(360 to 592, 360 to 640, 360 to 696, 360 to 740, 384 to 800, 412 to 867)

    @Test
    fun thePadsAreNoSmallerAt130() {
        val all = sizes.flatMap { (w, h) -> listOf(1f, 1.3f).map { Phone(w, h, it, false) } }
        val seen = onEach(all)
        val lost = sizes.mapNotNull { (w, h) ->
            val small = seen.getValue(Phone(w, h, 1f, false)).pad
            val big = seen.getValue(Phone(w, h, 1.3f, false)).pad
            println("T1801 $w x $h: 100 % $small, 130 % $big")
            if (big < small - 0.5f) "$w x $h: $small dp, $big dp at 130 %" else null
        }
        assertTrue("pads smaller in a bigger text: $lost", lost.isEmpty())
    }

    @Test
    fun theNamesAreWholeWithTheEffectsOpen() {
        val all = sizes.flatMap { (w, h) -> listOf(1f, 1.3f).flatMap { t -> listOf(Phone(w, h, t, false), Phone(w, h, t, true)) } }
        val seen = onEach(all)
        seen.forEach { (p, s) -> println("T1801 $p: pad ${s.pad}, cut ${s.cut}") }
        val cut = seen.filter { it.value.cut.isNotEmpty() }.map { "${it.key}: ${it.value.cut}" }
        assertTrue("names cut: $cut", cut.isEmpty())
    }

    /** V2-126 in German, « Boucle Acid 303 » is « Acid-303-Loop »: whole at 10.5 sp, no more at 9, on the lowest pads. */
    @Test
    fun aNameWithHyphensIsWholeWithTheEffectsOpen() {
        I18n.lang = Lang.DE
        try {
            val seen = onEach(listOf(592, 640, 700, 708, 716, 740, 760).map { Phone(360, it, 1f, true) })
            seen.forEach { (p, s) -> println("T1801 $p: pad ${s.pad}, cut ${s.cut}") }
            val cut = seen.filter { it.value.cut.isNotEmpty() }.map { "${it.key}: pad ${it.value.pad}, ${it.value.cut}" }
            assertTrue("names cut: $cut", cut.isEmpty())
        } finally {
            I18n.lang = Lang.FR
        }
    }
}
