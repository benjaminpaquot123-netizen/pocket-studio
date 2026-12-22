package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: « Couleur » of a voice track. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class Cherche18MorceauColorsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun discs(): List<androidx.compose.ui.semantics.SemanticsNode> {
        compose.setContent {
            PocketStudioTheme { Box(Modifier.size(360.dp, 760.dp)) { AudioTracksScreen(AudioTracksUi(listOf(AudioTrack(0, "Voix"))), AudioTracksActions()) } }
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Options de Voix").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Couleur").performClick()
        compose.waitForIdle()
        return compose.onAllNodes(hasClickAction() and hasAnyAncestor(isDialog())).fetchSemanticsNodes()
            .filter { SemanticsProperties.Text !in it.config }
    }

    /** TalkBack reads which colour it is. */
    @Test
    fun everyColourHasAName() {
        val all = discs()
        assertEquals("colours without a name", 0, all.count { SemanticsProperties.ContentDescription !in it.config })
    }
}
