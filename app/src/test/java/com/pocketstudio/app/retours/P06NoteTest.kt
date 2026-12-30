package com.pocketstudio.app.retours

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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

/** Lot P-06, V1-203: « Appli en arabe : le nom de l'écran en tête de la note s'écrit en arabe. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P06NoteTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun end() {
        I18n.lang = Lang.FR
        Retours.screen("")
        simple(false)
    }

    private fun simple(on: Boolean) = com.pocketstudio.app.settings.SettingsStore.update(androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()) { it.copy(simpleMode = on) }

    /** V1-203 in the Mode simple: the tab's own word there (« Clavier », « Mix »), not the Mode pro's (« Synthé », « Mixeur »). */
    @Test
    fun inTheSimpleModeTheNoteSaysTheTabsWord() {
        simple(true)
        compose.setContent { PocketStudioTheme { key(lang) { RetoursNoteSheet("", {}, {}, {}) } } }
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for (tab in com.pocketstudio.app.ui.SimpleTab.entries) {
            I18n.lang = l
            Retours.screen(tab.tab.name)
            lang = if (l == Lang.FR) Lang.EN else Lang.FR
            compose.waitForIdle()
            lang = l
            compose.waitForIdle()
            if (compose.onAllNodesWithText(tab.label, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) wrong += "$l: « ${tab.label} » is not there for ${tab.name}"
        }
        assertTrue("${wrong.size}:\n${wrong.take(20).joinToString("\n")}", wrong.isEmpty())
    }

    private var lang by mutableStateOf(Lang.FR)

    @Test
    fun theNoteNamesItsScreenInTheLanguage() {
        simple(false)
        compose.setContent { PocketStudioTheme { key(lang) { RetoursNoteSheet("", {}, {}, {}) } } }
        val wrong = ArrayList<String>()
        for (l in Lang.entries) for (tab in com.pocketstudio.app.ui.AppTab.entries) {
            I18n.lang = l
            Retours.screen(tab.name)
            lang = if (l == Lang.FR) Lang.EN else Lang.FR
            compose.waitForIdle()
            lang = l
            compose.waitForIdle()
            if (compose.onAllNodesWithText(tab.label, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) wrong += "$l: « ${tab.label} » is not there for ${tab.name}"
        }
        I18n.lang = Lang.AR
        Retours.screen("Outils › Reglages")
        lang = Lang.EN
        compose.waitForIdle()
        lang = Lang.AR
        compose.waitForIdle()
        val both = com.pocketstudio.app.ui.AppTab.Outils.label + " › " + tr("Réglages")
        if (compose.onAllNodesWithText(both, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) wrong += "AR: « $both » is not there"
        assertTrue("${wrong.size}:\n${wrong.take(20).joinToString("\n")}", wrong.isEmpty())
    }
}
