package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** C18T-51: the title of the effects is read whole. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class C18t51TitleTest {
    @get:Rule val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After fun back() { I18n.lang = Lang.FR }

    private fun open(lang: Lang = Lang.FR){
        I18n.lang = lang
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.toggleHit(0, 0) }
        compose.setContent {
            val p by vm.project.collectAsState()
            val fx by vm.liveFx.collectAsState()
            val chops by vm.liveChops.collectAsState()
            PocketStudioTheme {
                LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 5, playing = true, chops = chops, fx = fx), liveActionsOf(vm), initialTab = LivePanelTab.Effets)
            }
        }
        compose.waitForIdle()
    }

    private var seen = ""

    private fun titleCut(lang: Lang): Boolean {
        open(lang)
        val node = compose.onNode(hasText(tr("L'effet"), ignoreCase = true), useUnmergedTree = true).fetchSemanticsNode()
        val r = ArrayList<TextLayoutResult>().also { node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }.first()
        seen = "« ${r.layoutInput.text} » wants ${r.multiParagraph.maxIntrinsicWidth} px, has ${r.size.width}, on ${r.lineCount} lines"
        return r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f || r.isLineEllipsized(r.lineCount - 1)
    }

    @Test
    @Config(qualifiers = "w360dp-h890dp-xhdpi")
    fun theEffectsTitleIsWholeInGerman() { val cut = titleCut(Lang.DE); assertTrue(seen, !cut) }

    @Test
    @Config(qualifiers = "w360dp-h890dp-xhdpi")
    fun controlTheEffectsTitleIsWholeInFrench() { val cut = titleCut(Lang.FR); assertTrue(seen, !cut) }
}
