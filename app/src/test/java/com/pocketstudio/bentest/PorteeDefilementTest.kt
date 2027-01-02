package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.journey.ComposeRuleDriver
import com.pocketstudio.app.journey.Journey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot REMIX-FABLE-V376 (D4/D5): the robot's finger ([Portee]) on the Découpe's shape on a short phone: a page that
 * scrolls in a window of 22 dp, holding lower down a list of pieces that scrolls too. The finger brings each piece
 * under it and its touch counts; what no finger could reach is refused, in words the report keeps.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class PorteeDefilementTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val here = object : MainThread {
        override fun <T> run(block: () -> T): T = block()
        override fun pause(ms: Long) = ComposeRuleDriver(compose).idle(ms)
    }
    private val driver = InAppDriver(here)
    private val finger = Portee(driver, here)
    private val touched = ArrayList<Int>()

    /** The Découpe's page as measured at 360x780: a 22 dp window, the tools 220 dp down, then the pieces' own list. */
    private fun page(window: Int = 22) = compose.setContent {
        Column {
            Box(Modifier.fillMaxWidth().height(288.dp))
            Column(Modifier.fillMaxWidth().height(window.dp).testTag("page").verticalScroll(rememberScrollState())) {
                Spacer(Modifier.fillMaxWidth().height(220.dp))
                Box(Modifier.fillMaxWidth().height(48.dp).testTag("tool").pointerInput(Unit) { detectTapGestures { touched += -1 } })
                Column(Modifier.fillMaxWidth().heightIn(max = 240.dp).verticalScroll(rememberScrollState())) {
                    repeat(5) { i ->
                        Box(Modifier.fillMaxWidth().height(87.dp).testTag("piece_$i").pointerInput(Unit) { detectTapGestures { touched += i } })
                    }
                }
            }
        }
    }

    @Test
    fun aPieceOfTheInnerListComesUnderTheFingerAndItsTouchCounts() {
        page()
        val j = Journey(finger)
        for (i in listOf(0, 4, 2)) {
            j.tap("piece_$i")
            compose.waitForIdle()
            val b = driver.bornes("piece_$i")
            assertTrue("piece_$i is still clipped to nothing after the scroll: $b", b != null && b.height > 0f && b.width > 0f)
        }
        assertEquals("each touch reached its own piece", listOf(0, 4, 2), touched)
    }

    @Test
    fun aToolAboveComesBackAfterThePieces() {
        page()
        val j = Journey(finger)
        j.tap("piece_4")
        j.tap("tool")
        compose.waitForIdle()
        assertEquals(listOf(4, -1), touched)
    }

    @Test
    fun whatNoFingerCouldReachIsRefusedInWords() {
        page(window = 0)
        val why = runCatching { Journey(finger).tap("piece_0") }.exceptionOrNull()
        assertTrue("a touch on a control clipped to nothing went through: $touched", touched.isEmpty())
        assertTrue("the refusal names the control and says it is off screen: ${why?.message}", why?.message.orEmpty().let { "piece_0" in it && "est hors de l'écran" in it })
        assertTrue("the robot could not check it: not the app's fault", Reprise.fauteRobot(why?.message.orEmpty()))
    }
}
