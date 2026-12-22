package com.pocketstudio.app.human

import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.WavExporter
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tour 18, wave 1 (« partage muet », seats Ae, Gd, Jd): Android's FileProvider keeps the folders of the first app that
 * shared, for the whole process. A phone has one app per process; the bench opens one per seat in the same JVM: the
 * second seat's file was outside the folders kept, the share threw, no menu opened. Two seats share here one after the
 * other, whichever runs first, and nothing in this class empties FileProvider itself: that is the bench's work.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class BenchTwoSeatsShareTest : HumanTester("twoshares") {
    @Test
    fun oneTesterShares() = share()

    @Test
    fun theOtherTesterSharesInTheSameProcess() = share()

    private fun share() {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        begin()
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val file = File(context.cacheDir, "exports").apply { mkdirs() }.resolve("essai.m4a").apply { writeBytes(ByteArray(64)) }
        assertTrue("the share menu does not open for this tester", WavExporter.share(context, file))
        act("attends 0.5")
        assertTrue("the menu is not in sight\n" + screenLines().joinToString("\n"), screenLines().any { "« WhatsApp »" in it })
    }
}
