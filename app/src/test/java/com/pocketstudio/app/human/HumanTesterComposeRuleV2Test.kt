package com.pocketstudio.app.human

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * HUMANTESTER-V2 (INSTABLES: LiveSongRecorder BenchPristine.kt:240, Coquille3SeatTest « the song's file never made »,
 * BenchTutoAnchorTicksTest; docs/lots/FABLE-INSTABLES.md, I1): every seat of the bench runs by default under the v2 compose
 * rule (androidx.compose.ui.test.junit4.v2), whose effects run on a standard test dispatcher (on the main thread, when the
 * test's clock runs), never on the v1 rule's unconfined one (a flow set on a worker resumed its collector, and a frame,
 * on that worker).
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = HumanTester.PHONE)
class HumanTesterComposeRuleV2Test {
    @Test
    fun aSeatTakesTheV2RuleByDefault() {
        val seat = object : HumanTester("compose-rule-v2") {}
        assertEquals("the effects' dispatcher of a seat's default compose rule", "StandardTestDispatcherImpl", effectsDispatcher(seat.compose))
    }

    @Test
    fun theProbeTellsTheV1RuleApart() {
        // The probe itself, checked on the v1 rule: it must not read every rule as v2.
        assertEquals("UnconfinedTestDispatcherImpl", effectsDispatcher(androidx.compose.ui.test.junit4.createEmptyComposeRule()))
        assertEquals("StandardTestDispatcherImpl", effectsDispatcher(androidx.compose.ui.test.junit4.v2.createEmptyComposeRule()))
    }

    /** The class name of the test dispatcher the rule's environment holds (the environment made, not applied). */
    private fun effectsDispatcher(rule: ComposeTestRule): String {
        val factory = rule.javaClass.getDeclaredField("environmentFactory").apply { isAccessible = true }.get(rule) as () -> Any
        val env = factory()
        val seen = HashSet<Any>()
        fun find(o: Any?, depth: Int): String? {
            if (o == null || depth > 4 || !seen.add(o)) return null
            val c = o.javaClass
            if (c.name.startsWith("kotlinx.coroutines.test.") && c.simpleName.endsWith("TestDispatcherImpl")) return c.simpleName
            if (c.isPrimitive || c.name.startsWith("java.") || c.isArray) return null
            return generateSequence<Class<*>>(c) { it.superclass }.flatMap { it.declaredFields.asSequence() }
                .filter { !java.lang.reflect.Modifier.isStatic(it.modifiers) && !it.type.isPrimitive }
                .firstNotNullOfOrNull { f -> runCatching { f.isAccessible = true; find(f.get(o), depth + 1) }.getOrNull() }
        }
        return find(env, 0) ?: "none found in ${env.javaClass.name}"
    }
}
