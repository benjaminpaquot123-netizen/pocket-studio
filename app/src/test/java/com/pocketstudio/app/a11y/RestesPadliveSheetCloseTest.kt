package com.pocketstudio.app.a11y

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.ScaledBottomSheet
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot RESTES-PADLIVE, LP-50: in Portuguese, TalkBack says « Fechar painel » on what closes a panel (the shade
 * around a sheet), never Material's own « Dispensar página inferior », and the sheet's own words stay its own.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class RestesPadliveSheetCloseTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private fun names(): List<String> {
        compose.waitForIdle()
        return compose.onAllNodes(SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
            .mapNotNull { it.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() }
    }

    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    @Test
    fun lp50ThePanelClosesWithFecharPainel() {
        I18n.lang = Lang.PT_BR
        compose.setContent { PocketStudioTheme { ScaledBottomSheet(onDismissRequest = {}) { Text("Som de: Melodia") } } }
        val all = names()
        assertTrue("TalkBack's names: $all", all.any { it == "Fechar painel" })
        assertTrue("TalkBack's names: $all", all.none { it.contains("Dispensar") })
    }
}
