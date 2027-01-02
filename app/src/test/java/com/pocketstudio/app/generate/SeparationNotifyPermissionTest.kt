package com.pocketstudio.app.generate

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * LOT-AUDIT-0-7: the separation service (which also downloads the generation model) checks the
 * notification permission in the very function that posts, so Android lint finds no MissingPermission.
 */
class SeparationNotifyPermissionTest {
    private val source = File("src/main/java/com/pocketstudio/app/remix/SeparationService.kt").readText()

    /** Each `fun` body of the file, by name (a body ends where the next fun starts: good enough here). */
    private fun bodies(): Map<String, String> {
        val starts = Regex("""\bfun\s+(\w+)""").findAll(source).toList()
        return starts.mapIndexed { i, m ->
            val end = starts.getOrNull(i + 1)?.range?.first ?: source.length
            m.groupValues[1] to source.substring(m.range.first, end)
        }.toMap()
    }

    @Test
    fun everyNotificationPostChecksThePermissionInPlace() {
        val posting = bodies().filterValues { it.contains(".notify(") }
        assertTrue("the service posts notifications", posting.isNotEmpty())
        posting.forEach { (name, body) ->
            assertTrue("$name posts a notification without checkSelfPermission(POST_NOTIFICATIONS) in place",
                body.contains("checkSelfPermission") && body.contains("POST_NOTIFICATIONS"))
        }
    }
}
