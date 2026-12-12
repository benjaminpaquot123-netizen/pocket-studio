package com.pocketstudio.app.synth

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** DIALOG-19 (poignée): « TalkBack dit le nom de la poignée du panneau. » The floating keyboard's handle. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Dialog19HandleNameTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun talkBackNamesTheHandleAndItFolds() {
        I18n.lang = Lang.FR
        var folded = false
        compose.setContent {
            PocketStudioTheme {
                FloatingKeyboard(
                    visible = true, folded = false, onFold = { folded = it }, octave = 4, octaves = 2, keysHeight = 120.dp,
                    actions = SynthActions(), harmony = Harmony(), chordPads = false, keyOn = { _, _ -> }, keyOff = {},
                )
            }
        }
        val node = compose.onNodeWithTag("float_keyboard_handle").fetchSemanticsNode()
        val heard = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString()
        assertTrue("TalkBack hears « $heard »", heard.startsWith("Poignée"))
        val click = node.config.getOrNull(SemanticsActions.OnClick)
        assertNotNull("a double tap folds the keyboard", click)
        compose.runOnIdle { click!!.action!!.invoke() }
        assertTrue("folded", folded)
    }
}
