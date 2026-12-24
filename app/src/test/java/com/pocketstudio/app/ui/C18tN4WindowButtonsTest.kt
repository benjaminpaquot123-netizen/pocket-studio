package com.pocketstudio.app.ui

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.ScaledAlertDialog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

/**
 * V1-082: « Dans une fenêtre, un bouton n'est jamais posé, invisible, par-dessus un autre : le doigt sur le bouton orange fait
 * ce que dit le bouton orange. » The window is the one that asks for the separation model, with its two buttons.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18tN4WindowButtonsTest(private val screen: String, private val font: Float, private val size: Float) {
    @get:Rule
    val compose = createComposeRule()

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} text {1} interface {2}")
        fun all(): List<Array<Any>> = listOf("w360dp-h780dp-xhdpi", "w411dp-h891dp-xhdpi", "w640dp-h360dp-land-xhdpi").flatMap { q ->
            listOf(1f, 1.3f, 2f).flatMap { f -> listOf(1f, 1.3f).map { arrayOf<Any>(q, f, it) } }
        }
    }

    private val touched = mutableListOf<String>()

    private fun window(yes: String) {
        RuntimeEnvironment.setQualifiers("+$screen")
        RuntimeEnvironment.setFontScale(font)
        compose.setContent {
            UiScaled(size) {
                PocketStudioTheme {
                    ScaledAlertDialog(
                        onDismissRequest = {},
                        modifier = Modifier.testTag("window"),
                        title = { Text("Télécharger le modèle ?") },
                        text = { Text("Une seule fois, puis l'appli sépare ta chanson sans Internet.") },
                        confirmButton = { Button({ touched += "ok" }, Modifier.testTag("ok")) { Text(yes) } },
                        dismissButton = { TextButton({ touched += "later" }, Modifier.testTag("later")) { Text("Plus tard") } },
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().touchBoundsInRoot

    @Test
    fun noButtonLiesOverAnother() {
        window("Choisir la chanson, puis télécharger le modèle")
        val ok = bounds("ok")
        val later = bounds("later")
        assertTrue("« Plus tard » $later lies over the orange button $ok", !ok.overlaps(later))
        // The foot of the orange button, where « Plus tard » begins (its round corners are not the button).
        compose.onNodeWithTag("ok").performTouchInput { click(Offset((later.left - ok.left + 8f).coerceIn(width * 0.3f, width * 0.7f), height - 6f)) }
        assertEquals(listOf("ok"), touched)
        compose.onNodeWithTag("later").performTouchInput { click() }
        assertEquals(listOf("ok", "later"), touched)
        val window = bounds("window")
        assertTrue("both buttons stay in the window $window: $ok $later", minOf(ok.top, later.top) >= window.top && maxOf(ok.bottom, later.bottom) <= window.bottom)
    }

    /** Control: two short words stay on one line, « Plus tard » on the left, as Material puts them. */
    @Test
    fun controlShortButtonsStaySideBySide() {
        window("OK")
        val ok = bounds("ok")
        val later = bounds("later")
        assertTrue("$later is left of $ok", later.right <= ok.left)
        assertTrue("on one line: $later $ok", ok.top < later.bottom && later.top < ok.bottom)
    }
}
