package com.pocketstudio.app.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, mo9-Solo: « "Solo on Batterie" est traduit (plus d'anglais dans la bande). » The banner names the app's own
 * tracks in the interface's language, whatever list it is handed.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp")
class Tour11SoloWordsTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR }

    @Test
    fun theBannerSaysDrumsInEnglish() {
        I18n.lang = Lang.EN
        compose.setContent { PocketStudioTheme { SoloBanner(listOf("Batterie")) {} } }
        compose.waitForIdle()
        val said = compose.onNodeWithTag("solo_banner", useUnmergedTree = true).fetchSemanticsNode().let { n ->
            n.children.flatMap { c -> listOf(c) + c.children }.mapNotNull { it.config.getOrNull(SemanticsProperties.Text) }.flatten().joinToString(" ") { it.text }
        }
        assertFalse("« $said » keeps the French track name", "Batterie" in said)
        assertTrue("« $said » does not name the drums", "Drums" in said)
    }
}
