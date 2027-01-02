package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.pocketstudio.ui.UiScaled
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

/**
 * P-40, S-33-7: « Dans toute fenêtre, je touche n'importe où sur un grand bouton : il agit et la fenêtre ne se ferme pas à
 * côté. » Every window of the app is a [ScaledAlertDialog]: one, two and three big buttons, a long text above, touched near
 * each edge and in the middle.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class P40WindowButtonsTest(private val screen: String, private val font: Float, private val size: Float) {
    @get:Rule
    val compose = createComposeRule()

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} text {1} interface {2}")
        fun all(): List<Array<Any>> = listOf("w360dp-h780dp-xhdpi", "w640dp-h360dp-land-xhdpi").flatMap { q ->
            listOf(1f, 2f).flatMap { f -> listOf(1f, 1.3f).map { arrayOf<Any>(q, f, it) } }
        }
    }

    private val touched = mutableListOf<String>()

    private fun touchAll(tags: List<String>, buttons: @androidx.compose.runtime.Composable () -> Unit, later: (@androidx.compose.runtime.Composable () -> Unit)?) {
        RuntimeEnvironment.setQualifiers("+$screen")
        RuntimeEnvironment.setFontScale(font)
        compose.setContent {
            UiScaled(size) {
                PocketStudioTheme {
                    ScaledAlertDialog(
                        onDismissRequest = { touched += "closed" },
                        title = { Text("Télécharger le modèle ?") },
                        text = { Text("Une seule fois, puis l'appli sépare ta chanson sans Internet. ".repeat(6)) },
                        confirmButton = buttons,
                        dismissButton = later,
                    )
                }
            }
        }
        compose.waitForIdle()
        for (tag in tags) for ((x, y) in listOf(0.5f to 0.5f, 0.5f to 0.04f, 0.5f to 0.96f, 0.04f to 0.5f, 0.96f to 0.5f)) {
            touched.clear()
            compose.onNodeWithTag(tag).performTouchInput { click(Offset(width * x, height * y)) }
            compose.waitForIdle()
            assertEquals("$tag touched at $x, $y", listOf(tag), touched.toList())
        }
    }

    @androidx.compose.runtime.Composable
    private fun Big(tag: String, text: String) = Button({ touched += tag }, Modifier.fillMaxWidth().testTag(tag)) { Text(text) }

    @Test
    fun oneBigButton() = touchAll(listOf("ok"), { Big("ok", "Choisir la chanson, puis télécharger le modèle") }, null)

    @Test
    fun aBigButtonAndTheOther() = touchAll(
        listOf("ok", "later"), { Big("ok", "Choisir la chanson, puis télécharger le modèle") },
        { TextButton({ touched += "later" }, Modifier.testTag("later")) { Text("Plus tard") } },
    )

    @Test
    fun bigButtonsOneUnderTheOther() = touchAll(
        listOf("a", "b", "later"), { Column { Big("a", "Garder les deux morceaux"); Big("b", "Remplacer") } },
        { TextButton({ touched += "later" }, Modifier.testTag("later")) { Text("Annuler") } },
    )
}
