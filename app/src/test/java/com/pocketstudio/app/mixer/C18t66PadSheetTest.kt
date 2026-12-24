package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-66 (V1-150): « Effets du pad » in Korean, the clap put on pad 5: « 클랩 », its number said once. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class C18t66PadSheetTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    private fun text(tag: String) =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString(" ") { it.text }

    /** The chip and the title of pad 5, the sound [saved] on it. */
    private fun padFive(lang: Lang, saved: String): Pair<String, String> {
        I18n.lang = lang
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    Console(
                        BASIC_STRIPS, Project().mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(), emptyMap(), {}, {},
                        padNames = { DefaultNames.shownPad(it, saved.takeIf { _ -> it == 4 }, null) },
                    )
                }
            }
        }
        compose.onNodeWithTag("console_pads").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("pad_fx_4").performClick()
        compose.waitForIdle()
        return text("pad_fx_4") to text("pad_sheet_title")
    }

    private fun onceInKorean(saved: String) {
        val (chip, title) = padFive(Lang.KO, saved)
        assertEquals("패드 5 · 클랩", chip)
        assertEquals(tr("Effets · %s", "패드 5 (클랩)"), title)
        assertFalse(title, Regex("[a-z]{3}").containsMatchIn(title))
    }

    @Test
    fun v1_150_inKoreanTheClapOfPadFiveIsNamedOnceInKorean() = onceInKorean("Clap (pad 5)")

    @Test
    fun controlV1_150_theKoreanNameOfAnUntouchedPadIsRight() = onceInKorean("Clap")

    @Test
    fun v1_150_inFrenchTheNumberIsSaidOnceToo() = assertEquals("Pad 5 · Clap", padFive(Lang.FR, "Clap (pad 5)").first)

    /** Another pad's number, in the name of a sound of mine, is not this pad's: the name stays whole. */
    @Test
    fun control_aNameOfMineStaysWhole() = assertEquals("패드 5 · Mon truc (pad 9)", padFive(Lang.KO, "Mon truc (pad 9)").first)
}
