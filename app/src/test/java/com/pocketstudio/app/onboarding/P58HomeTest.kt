package com.pocketstudio.app.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.lang.reflect.Modifier

/**
 * S-accueil-2: « Je reviens à l'accueil après un arrêt de l'appli ou un changement de projet dans Pad Live : la page est à
 * la même hauteur. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class P58HomeTest {
    @get:Rule
    val compose = createComposeRule()

    private var gate by mutableStateOf(LaunchGate(open = true))

    /** What a new process knows of the home's height: nothing. */
    private fun newProcess() = HomeHeight::class.java.declaredFields.filterNot { Modifier.isFinal(it.modifiers) }.forEach { f ->
        f.isAccessible = true
        when (f.type) {
            Int::class.javaPrimitiveType -> f.setInt(null, 0)
            Boolean::class.javaPrimitiveType -> f.setBoolean(null, false)
            else -> f.set(null, null)
        }
    }

    @Before fun fresh() = newProcess()

    @After fun clean() = newProcess()

    private fun height() = compose.onNodeWithTag("launch").fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()

    /** The home on screen, scrolled; its height. */
    private fun scrolled(): Float {
        compose.setContent { PocketStudioTheme { if (gate.open) LaunchScreen(LaunchUi(name = "Ma chanson"), LaunchActions(voice = {}, learn = {})) } }
        compose.waitForIdle()
        compose.onNodeWithTag("launch").performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 300f) }
        compose.waitForIdle()
        return height().also { assertTrue("the home did not scroll", it > 100f) }
    }

    /** Pad Live opens a project of its own: « Retour » asks for the home again. */
    @Test
    fun backFromPadLiveTheHomeIsWhereItWasLeft() {
        val left = scrolled()
        compose.runOnIdle { gate.choose(comeBack = true); gate.settled() }
        compose.waitForIdle()
        compose.runOnIdle { gate.ask() }
        compose.waitForIdle()
        assertEquals(left, height(), 1f)
        // Once: a song opened then left for the home shows its top.
        compose.runOnIdle { gate.choose() }
        compose.waitForIdle()
        compose.runOnIdle { gate.ask() }
        compose.waitForIdle()
        assertEquals(0f, height(), 1f)
    }

    /** Android ended the app behind the page opened: its « Retour » comes back at the same height. */
    @Test
    fun backAfterTheAppWasEndedTheHomeIsWhereItWasLeft() {
        val left = scrolled()
        compose.runOnIdle { gate.choose(comeBack = true) }
        compose.waitForIdle()
        newProcess()
        compose.runOnIdle { gate = LaunchGate(open = false, back = true) }
        compose.waitForIdle()
        compose.runOnIdle { assertTrue(gate.returned()) }
        compose.waitForIdle()
        assertEquals(left, height(), 1f)
    }

    /** « Mes projets », then a song: the home left for good. The app ended there, the home asked for again is at its top. */
    @Test
    fun aSongOpenedFromMyProjectsLeavesNoHeight() {
        scrolled()
        compose.runOnIdle { gate.choose(comeBack = true) }
        compose.waitForIdle()
        compose.runOnIdle { gate.settled() }
        newProcess()
        compose.runOnIdle { gate = LaunchGate(open = false) }
        compose.waitForIdle()
        compose.runOnIdle { gate.ask() }
        compose.waitForIdle()
        assertEquals(0f, height(), 1f)
    }

    /** A song opened from the home, the app ended there: nothing to come back to, the top. */
    @Test
    fun control_aSongOpenedLeavesNoHeight() {
        scrolled()
        compose.runOnIdle { gate.choose() }
        compose.waitForIdle()
        newProcess()
        compose.runOnIdle { gate = LaunchGate(open = false) }
        compose.waitForIdle()
        compose.runOnIdle { gate.ask() }
        compose.waitForIdle()
        assertEquals(0f, height(), 1f)
    }
}
