package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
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

/** REP-RESTES-C, REGLAGE-MOT: a curve's button says « Ouvrir l'écran du réglage », the Guide's words, whole on a small phone at 200 %. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class RepRestesCCurveWordsTest {
    @get:Rule
    val compose = createComposeRule()

    private val before = I18n.lang
    private var lang by mutableStateOf(Lang.FR)

    @After
    fun back() { I18n.lang = before }

    private fun show() {
        I18n.lang = Lang.FR
        compose.setContent {
            key(lang) {
                PocketStudioTheme {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        AutomationCard(
                            AutomationUi(listOf(AutomationLane(AutoTarget(AutoTarget.SEND, 1))), 16), List(16) { Channel() }, emptyList(),
                            AutomationActions(showControl = {}),
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun theButtonSaysWhatTheGuideSays() {
        show()
        compose.onNodeWithTag("auto_show_0").performScrollTo().assertTextContains("Ouvrir l'écran du réglage", substring = true)
    }

    @Test
    @Config(fontScale = 2.0f)
    fun itsWordsAreWholeInEveryLanguageAt200() {
        show()
        for (l in Lang.entries) {
            I18n.lang = l
            lang = l
            compose.waitForIdle()
            val words = tr("Ouvrir l'écran du réglage")
            compose.onNodeWithTag("auto_show_0").performScrollTo().assertTextContains(words, substring = true)
            val cut = LayoutScan.scan(compose, compose.density.density, setOf(LayoutScan.Kind.CUT)).filter { words in it.what }
            assertTrue("${l.code}: " + cut.joinToString(), cut.isEmpty())
        }
    }
}
