package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** C18T-AILLEURS, points 17b and 17c: the Live effects panel on a small phone, its title in German and a scroll begun on a button. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class C18tAilleursLiveFxTest {
    @get:Rule val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After fun back() { I18n.lang = Lang.FR }

    private fun open(lang: Lang = Lang.FR): RhythmViewModel {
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
        return vm
    }

    private fun top(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.y

    /** A track's page, lock on: a scroll begun on « Sans graves » leaves no effect behind it. */
    private fun trackScroll(from: String): Pair<Boolean, Boolean> {
        val vm = open()
        compose.onNodeWithTag("live_fx_${SongPart.DRUMS}").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        compose.onNodeWithTag("live_lock").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag(from).performScrollTo()
        compose.waitForIdle()
        val y = top("live_fx_box")
        val before = vm.liveFx.value
        compose.onNodeWithTag(from).performTouchInput {
            down(center)
            repeat(12) { moveBy(Offset(0f, -12f)) }
            up()
        }
        compose.waitForIdle()
        println("AIL17c $from box $y -> ${top("live_fx_box")} fx ${vm.liveFx.value}")
        return (top("live_fx_box") < y) to (vm.liveFx.value != before)
    }

    @Test
    fun scrollingATracksPageFromAKillDoesNotLeaveItOn() {
        val (scrolled, changed) = trackScroll("live_track_kill_${SongPart.DRUMS}_0")
        assertTrue("page scrolled $scrolled, effect left on $changed", !(scrolled && changed))
    }

    /** A touch, not a scroll, does leave it on: that is what the lock is for. */
    @Test
    fun controlATouchOnAKillLeavesItOn() {
        val vm = open()
        compose.onNodeWithTag("live_fx_${SongPart.DRUMS}").performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
        compose.onNodeWithTag("live_lock").performClick()
        compose.waitForIdle()
        val before = vm.liveFx.value
        compose.onNodeWithTag("live_track_kill_${SongPart.DRUMS}_0").performScrollTo().performTouchInput { down(center); up() }
        compose.waitForIdle()
        assertNotEquals(before, vm.liveFx.value)
    }

    private fun titleCut(lang: Lang): Boolean {
        open(lang)
        val node = compose.onNode(hasText(tr("L'effet"), ignoreCase = true), useUnmergedTree = true).fetchSemanticsNode()
        val r = ArrayList<TextLayoutResult>().also { node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }.first()
        println("AIL17b ${lang.code} « ${r.layoutInput.text} » lines ${r.lineCount} wants ${r.multiParagraph.maxIntrinsicWidth} has ${r.size.width}")
        return r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f || r.isLineEllipsized(r.lineCount - 1)
    }

    @Test
    @Config(qualifiers = "w360dp-h890dp-xhdpi")
    fun theEffectsTitleIsWholeInGerman() = assertTrue("title cut", !titleCut(Lang.DE))

    @Test
    @Config(qualifiers = "w360dp-h890dp-xhdpi")
    fun controlTheEffectsTitleIsWholeInFrench() = assertTrue("title cut", !titleCut(Lang.FR))
}
