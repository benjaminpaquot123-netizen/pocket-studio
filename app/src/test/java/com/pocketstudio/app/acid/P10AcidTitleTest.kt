package com.pocketstudio.app.acid

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-10, S-acid-1: « Petit écran, texte à 200 % : le titre « Ligne de basse » tient sur une ligne en français, espagnol, portugais et italien. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class P10AcidTitleTest {
    @get:Rule val compose = createComposeRule()

    @After fun reset() { I18n.lang = Lang.FR; RuntimeEnvironment.setFontScale(1f) }

    private fun problems(uiScale: Float): List<String> {
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(uiScale) {
                        PocketStudioTheme {
                            AcidScreen(AcidPattern(length = 32), playing = false, currentStep = -1, selected = 0, actions = AcidActions())
                        }
                    }
                }
            }
        }
        val out = ArrayList<String>()
        for (l in listOf(Lang.FR, Lang.ES, Lang.PT_BR, Lang.IT)) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            val title = tr("Ligne de basse · base %s", "Do").substringBefore(" ").uppercase(l.locale)
            compose.onRoot().captureRoboImage("build/p10/acid-${l.code}.png")
            val heads = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading), useUnmergedTree = true).fetchSemanticsNodes()
                .filter { n -> n.config.getOrElseNullable(SemanticsProperties.Text) { null }?.any { it.text.uppercase(l.locale).startsWith(title) } == true }
            if (heads.isEmpty()) out += "${l.code}: no « $title » title"
            heads.forEach { n ->
                val layout = ArrayList<TextLayoutResult>().also { n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(it) }.first()
                if (layout.lineCount != 1) out += "${l.code}: « ${layout.layoutInput.text} » on ${layout.lineCount} lines"
            }
        }
        return out
    }

    @Test
    @Config(qualifiers = "w320dp-h1700dp-xxhdpi", fontScale = 2f)
    fun theTitleIsOneLineOnASmallScreenAt200() {
        val p = problems(1f)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }
}
