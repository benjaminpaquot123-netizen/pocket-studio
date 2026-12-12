package com.pocketstudio.app.synth

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.library.WizardActions
import com.pocketstudio.app.library.WizardScreen
import com.pocketstudio.app.library.WizardUi
import com.pocketstudio.app.sounds.SoundBrowserUi
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * RESTES-3, DIALOG-19 (the rest, after Barre5TalkBackNamesTest): « Quand j'utilise TalkBack au début, j'entends
 * « Retour », « Fermer », « Écouter ce style » et le nom de la poignée du panneau. » The styles' ▶ says which style
 * it plays (never a bare « Écouter » for every card), and the following keyboard's handle has a name.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class Restes3TalkBackNamesTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun idle() = repeat(6) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(60)); compose.waitForIdle() }

    private fun heard(tag: String): String =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString(" ")

    @Test
    fun theStylesListenButtonSaysTheStyle() {
        compose.setContent { PocketStudioTheme { WizardScreen(WizardUi(open = true, styleId = "techno"), PacksUi(IndexState.Unavailable), null, WizardActions()) } }
        idle()
        val tags = compose.onAllNodesWithTag("wizard_style_listen_techno").fetchSemanticsNodes()
        assertTrue("the techno card's ▶ is there", tags.isNotEmpty())
        val said = heard("wizard_style_listen_techno")
        assertTrue("« $said »", said.startsWith("Écouter") && said.contains("Techno", ignoreCase = true))
    }

    @Test
    fun theFollowingKeyboardsHandleHasAName() {
        compose.setContent {
            PocketStudioTheme {
                SynthScreen(
                    Project().synth, 4, SynthActions(),
                    browser = SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), current = SoundLibrary.SYNTH[1].name),
                )
            }
        }
        idle()
        repeat(2) { compose.onNodeWithTag("sounds_save").performScrollTo(); idle() }
        assertTrue("the keyboard that follows", compose.onAllNodesWithTag("float_keyboard_handle").fetchSemanticsNodes().isNotEmpty())
        val said = heard("float_keyboard_handle")
        assertTrue("« $said »", said.isNotBlank())
    }
}
