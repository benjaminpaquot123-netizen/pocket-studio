package com.pocketstudio.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * INST-ProjectGate (CI 1222, « Method addObserver must be called on the main thread »): the emulator's tests kept Compose's
 * v1 test rule, whose unconfined dispatcher recomposes on the worker that sets a flow (ProjectOpeningViewModel.ready), so a
 * DisposableEffect ran off the main thread. The v2 rule runs the effects on the main thread, when the test's clock moves:
 * the waits must then move it. The androidTest classes are not on this classpath: their sources are read.
 */
class RepTestsEmulatorRuleTest {
    private val sources = listOf("SmokeTest", "JourneyTest", "EnduranceTest", "ClosingWhilePlayingTest").associateWith { name ->
        listOf("src/androidTest", "app/src/androidTest").map { File("$it/java/com/pocketstudio/app/$name.kt") }.first { it.exists() }.readText()
    }

    @Test
    fun theEmulatorTestsUseTheRuleThatRecomposesOnTheMainThread() {
        val made = Regex("""import androidx\.compose\.ui\.test\.junit4\.(v2\.)?create\w*ComposeRule""")
        val v1 = sources.filterValues { text ->
            val rules = made.findAll(text).toList()
            assertTrue("a compose rule imported", rules.isNotEmpty())
            rules.any { it.groupValues[1].isEmpty() } || "androidx.compose.ui.test.junit4.create" in text.lineSequence().filterNot { it.startsWith("import ") }.joinToString("\n")
        }
        assertEquals("tests on the v1 rule (recomposes on the worker that sets a flow)", emptySet<String>(), v1.keys)
    }

    /**
     * Every wait of the shared helper moves the test's clock (its frame passed as the tick; imported bare, a call can forget
     * it): without it no screen recomposes while it polls.
     */
    @Test
    fun theWaitsOfTheEmulatorTestsMoveTheClock() {
        val still = sources.flatMap { (name, text) ->
            text.lines().withIndex().filter { (_, line) -> ("RealUse.waitFor(" in line && !line.contains("frame", ignoreCase = true)) || line.trim() == "import com.pocketstudio.app.RealUse.waitFor" }.map { "$name:${it.index + 1}: ${it.value.trim()}" }
        }
        assertEquals("waits that never move the clock", emptyList<String>(), still)
    }
}
