package com.pocketstudio.app.studio

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.engine.StreamInfo
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** P-40, the test sound's page and the texts nothing shows any more. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class P40StudioWordsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    /** S-t17mots-5: « Son de test : TalkBack dit la fréquence et la mémoire tampon dans ma langue. » */
    @Test
    fun theFrequencyAndTheBufferAreInTheAppsLanguage() {
        I18n.lang = Lang.KO
        compose.setContent { PocketStudioTheme { StudioScreen(StudioUiState(), StreamInfo(), true, {}, {}, {}) } }
        compose.onAllNodes(hasContentDescription("Fréquence", substring = true), useUnmergedTree = true).assertCountEquals(0)
        compose.onAllNodes(hasContentDescription("주파수"), useUnmergedTree = true).assertCountEquals(1)
        compose.onAllNodes(hasText("Buffer"), useUnmergedTree = true).assertCountEquals(0)
        compose.onAllNodes(hasText("버퍼"), useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun inFrenchTheBufferIsNotAnEnglishWord() {
        compose.setContent { PocketStudioTheme { StudioScreen(StudioUiState(), StreamInfo(), true, {}, {}, {}) } }
        compose.onAllNodes(hasText("Buffer"), useUnmergedTree = true).assertCountEquals(0)
        compose.onAllNodes(hasText("Mémoire tampon"), useUnmergedTree = true).assertCountEquals(1)
    }

    /** S-barres-5: « Rien à l'écran : les textes de licences que plus rien n'affiche sont retirés. » */
    @Test
    fun noLicenceTextIsKeptForNoScreen() {
        val kept = listOf("values", "values-en", "values-nl").flatMap { dir ->
            Regex("name=\"(licenses_\\w+)\"").findAll(File("src/main/res/$dir/strings.xml").readText()).map { "$dir: ${it.groupValues[1]}" }
        }
        assertEquals(emptyList<String>(), kept)
    }
}
