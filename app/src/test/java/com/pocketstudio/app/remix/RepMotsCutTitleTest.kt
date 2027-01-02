package com.pocketstudio.app.remix

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.model.AutoCut
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.coroutines.EmptyCoroutineContext

/** CMA-101: the song's title is read whole on the Découpe of a 360 dp phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepMotsCutTitleTest {
    @get:Rule
    val compose = createComposeRule()

    private class Shown(private val cuts: SongCuts) : StemBoardActions by NoStemBoardActions {
        override val state = MutableStateFlow(StemBoardState())
        override fun savedCuts(setId: String, frames: Long) = cuts
    }

    private fun title(name: String, fontScale: Float) {
        val frames = 60L * BOARD_RATE
        val cuts = SongCuts("song", listOf(StemCuts(VOCALS_STEM, listOf(CutPiece(192_000L, 384_000L)), auto = AutoCut.Selection.name)))
        val ui = StemBoardUi("song", name, frames, 120.0, 0.0, StemPeakSource { StemPeaks.of(frames, 1) { _, n -> FloatArray(n) } }, peaksContext = EmptyCoroutineContext)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxSize().testTag("rep_mots")) {
                        CutScreen(ui, remember { Shown(cuts) }, onClose = {}, model = remember { CutModel("song", frames, 120.0, 0.0, cuts, mode = AutoCut.Selection) })
                    }
                }
            }
        }
        compose.waitForIdle()
        assertEquals("the title is there", 1, compose.onAllNodes(hasText(name, substring = true), useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(emptyList<String>(), CutWords.under(compose, "rep_mots").filter { name.take(8) in it.text }.map { it.toString() })
    }

    @Test fun aLongTitleIsWhole() = title("Les nuits d'été à Marseille, version longue", 1f)

    @Test fun aLongTitleIsWholeAt130() = title("Les nuits d'été à Marseille, version longue", 1.3f)
}
