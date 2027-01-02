package com.pocketstudio.app.report

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.file.Files

/** REV-17: the app's log is written to its file on a thread of its own, never on the screen's thread. */
@RunWith(RobolectricTestRunner::class)
class AppLogOffMainThreadTest {
    @Test
    fun theLogFileIsWrittenOnItsOwnThread() {
        val dir = Files.createTempDirectory("applog").toFile()
        AppLog.persistTo(dir)
        val file = File(dir, "applog.txt")
        AppLog.add("REV-17 line")
        // The writing is handed over: the « applog » thread exists as soon as add() returns.
        assertTrue("a thread named applog writes the file", Thread.getAllStackTraces().keys.any { it.name == "applog" })
        val until = System.currentTimeMillis() + 5_000
        while (!(file.exists() && file.readText().contains("REV-17 line"))) {
            check(System.currentTimeMillis() < until) { "the line never reached the file" }
            Thread.sleep(2)
        }
        assertEquals(1, file.readLines().count { it.endsWith("REV-17 line") })
        dir.deleteRecursively()
    }
}
