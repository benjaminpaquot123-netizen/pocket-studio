package com.pocketstudio.app.export

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.mixer.TargetPick
import com.pocketstudio.model.TargetChoice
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

/**
 * Lot UI-RESTES, P-g15: « Je coupe le limiteur quel que soit le préréglage, Club compris. » The export page hid
 * « Désactivée » unless it already was the target, so from Club (or Streaming, Auto) the limiter could not be cut there.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.0f)
class LimiterOffFromAnyPresetTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    @Test
    fun theLimiterIsCutFromEveryPresetInSimpleAndPro() {
        I18n.lang = Lang.FR
        val simple = androidx.compose.runtime.mutableStateOf(true)
        val from = androidx.compose.runtime.mutableStateOf(TargetChoice.CLUB)
        compose.setContent {
            val ui = ShareSheetUi(name = "Club", seconds = 158, parts = 4, checks = emptyList(), projectName = "Club",
                target = TargetPick(from.value, styleLufs = -8f, styleName = "House"))
            PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions(), page = simple.value, simple = simple.value) }
        }
        val missing = mutableListOf<String>()
        for (s in listOf(true, false)) for (f in listOf(TargetChoice.CLUB, TargetChoice.STREAMING, TargetChoice.AUTO)) {
            simple.value = s
            from.value = f
            compose.waitForIdle()
            if (compose.onAllNodesWithTag("share_target_OFF").fetchSemanticsNodes().isEmpty()) missing += "$f (simple=$s)"
        }
        assertTrue("« Désactivée » must be offered from every preset, missing from $missing", missing.isEmpty())
    }

    @Test
    fun touchingDesactiveeFromClubCutsTheLimiter() {
        I18n.lang = Lang.FR
        val chosen = mutableListOf<TargetChoice>()
        val ui = ShareSheetUi(name = "Club", seconds = 158, parts = 4, checks = emptyList(), projectName = "Club",
            target = TargetPick(TargetChoice.CLUB, styleLufs = -8f, styleName = "House"))
        compose.setContent { PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions(chooseTarget = { chosen += it }), page = true, simple = true) } }
        compose.waitForIdle()
        compose.onNodeWithTag("share_target_OFF").performClick()
        compose.waitForIdle()
        assertEquals(listOf(TargetChoice.OFF), chosen)
    }
}
