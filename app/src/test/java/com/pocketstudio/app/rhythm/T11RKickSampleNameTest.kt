package com.pocketstudio.app.rhythm

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot R, KICK-NOM (« Le pad du kick échantillonné (KICK_SAMPLE) porte un nom à l'écran »): a free recorded
 * kick on the kick's pad shows the kit's name for that pad, never an empty pad.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RKickSampleNameTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() { I18n.lang = Lang.FR }

    private val project = Project(padVoices = mapOf(0 to StudioDrums.freeKick(StudioDrums.FreeKick(0, 55f, 1f), 0)))

    @Test
    fun theFreeKickPadIsNamed() {
        assertTrue(project.padVoices[0]?.kind == PadVoice.KICK_SAMPLE)
        for (lang in listOf(Lang.FR, Lang.NL, Lang.EN)) {
            I18n.lang = lang
            assertTrue("${lang.code}: « ${padName(project, 0)} »", padName(project, 0).isNotBlank() && padName(project, 0) == DrumKitInfo.names[0])
        }
        I18n.lang = Lang.FR
        compose.setContent {
            PocketStudioTheme { RhythmScreen(project, TransportUi(selectedPad = 0), { LiveUi() }, canUndo = false, canRedo = false, actions = RhythmActions()) }
        }
        compose.waitForIdle()
        val shown = compose.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult) and hasAnyAncestor(hasTestTag("pad_0")),
            useUnmergedTree = true,
        ).fetchSemanticsNodes().mapNotNull { n ->
            val l = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(l)
            l.firstOrNull()?.layoutInput?.text?.text
        }
        assertTrue("the kick's pad shows « ${DrumKitInfo.names[0]} »: $shown", shown.any { it == DrumKitInfo.names[0] })
    }
}
