package com.pocketstudio.app.human

import com.pocketstudio.app.export.ExportRun
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot PETITS-V37 (BANC-EXPORTRUN): [ExportRun] is one per process, and a class before this one in the same JVM (a CI
 * shard) may leave it on an export whose test ended mid-way; a seat then opened on « Un partage est déjà en cours »
 * with « Partager » off. Every seat starts as a person opens the app: no export running.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class BenchExportRunAtRestTest : HumanTester("export-run-rest") {
    @After
    fun noExportLeft() = ExportRun.end(null)

    @Test
    fun aSeatStartsWithNoExportRunning() {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        ExportRun.begin(androidx.test.core.app.ApplicationProvider.getApplicationContext(), "left by an earlier class") {}
        begin()
        assertNull("the seat opened on an export still running", ExportRun.state.value)
    }
}
