package com.pocketstudio.app.export.video

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot F31-B, DIALOG-104 (« create the video under a minute usually » felt slow; « 이미지와 압축 », a cut phrase): while
 * the video is made, the line says how far it is in per cent, as a whole sentence, from the start to the very end.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w320dp-h700dp-port-hdpi", fontScale = 1.3f)
class F31bVideoProgressTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private var run by mutableStateOf(VideoExportUi(running = true, stage = VideoExportUi.Stage.Sound))

    private var lang by mutableStateOf(Lang.FR)
    private var shown = false

    // Hindi's « %d secondes autour de « %s » » swaps its holes (hi/learn.json, outside this lot): a loop has no part.
    private var part: String? = "Drop"

    private fun show(lang: Lang) {
        I18n.lang = lang
        this.lang = lang
        if (!shown) {
            shown = true
            compose.setContent {
                key(this.lang) {
                    PocketStudioTheme {
                        Box(Modifier.width(320.dp)) { VideoSheetContent(VideoSheetUi(part = part, seconds = 15.0, run = run), VideoSheetActions()) }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    /** The stage line as shown, and whether its layout cut or ellipsized it. */
    private fun line(): Pair<String, Boolean> {
        val n = compose.onAllNodesWithTag("video_stage", useUnmergedTree = true).fetchSemanticsNodes().single()
        val text = n.config[SemanticsProperties.Text].joinToString { it.text }
        val layouts = mutableListOf<TextLayoutResult>()
        n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        // Wrapping text is cut by height or by an ellipsis (Robolectric's Arabic shaping misreads the width).
        val cut = layouts.any { it.didOverflowHeight || (0 until it.lineCount).any { l -> it.isLineEllipsized(l) } }
        return text to cut
    }

    private val steps = listOf(
        VideoExportUi.Stage.Sound to 0f, VideoExportUi.Stage.Sound to 0.12f, VideoExportUi.Stage.Pictures to 0.5f,
        VideoExportUi.Stage.Pictures to 0.999f, VideoExportUi.Stage.Pictures to 1f,
    )

    @Test
    fun frenchSaysThePercentInAWholeSentenceToTheEnd() {
        show(Lang.FR)
        for ((stage, p) in steps) {
            run = VideoExportUi(running = true, stage = stage, progress = p)
            compose.waitForIdle()
            val (text, cut) = line()
            val pct = kotlin.math.floor(p * 100f + 1e-3f).toInt()
            assertTrue("$stage $p: « $text » says $pct %", text.contains("$pct %") || text.contains("$pct %"))
            assertTrue("$stage $p: « $text » is a whole sentence (a verb, a full stop)", text.startsWith("Je ") && text.endsWith(".") && !text.contains("…"))
            assertEquals("$stage $p: « $text » shown whole", false, cut)
        }
    }

    @Test
    fun everyLanguageSaysThePercentWhole() {
        part = null
        for (lang in Lang.entries) {
            show(lang)
            run = VideoExportUi(running = true, stage = VideoExportUi.Stage.Pictures, progress = 0.57f)
            compose.waitForIdle()
            val (text, cut) = line()
            assertTrue("$lang: « $text » says 57 %", text.contains("57"))
            assertTrue("$lang: « $text » is no fragment cut with …", !text.contains("…"))
            assertEquals("$lang: « $text » shown whole", false, cut)
        }
    }
}
