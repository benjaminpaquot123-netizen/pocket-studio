package com.pocketstudio.app

import com.pocketstudio.app.audit.ScreenScanTest
import com.pocketstudio.app.human.BenchPristine
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.testutil.SlowGithub
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class PackStoreTest {
    @Test
    fun thePinnedIndexIsTheOneTheModelTestsRead() {
        // The copy of the published index.json that SoundPacksTest parses must be the pinned one.
        val copy = File("../project-model/src/test/resources/packs-index.json").readBytes()
        val pin = PackStore.INDEX!!
        assertEquals(pin.sizeBytes, copy.size.toLong())
        val sha = MessageDigest.getInstance("SHA-256").digest(copy).joinToString("") { "%02x".format(it) }
        assertEquals(pin.sha256, sha)
        assertEquals(true, pin.url.contains(PackStore.RELEASE))
    }

    /**
     * BANC-INST-6 (garde-transverse of ACID-ASSIST-1): census[AcidScreenshotTest.modeSimpleClavier] was red, « the app's
     * work running to the test after it », a PackStore coroutine still fetching the packs' catalogue from GitHub when the
     * screen closed (10 s given). Here GitHub is slow on purpose (held 12 s): once the census is over, no worker may still
     * be in PackStore.
     */
    @Test
    fun theAcidClavierCensusLeavesNoCatalogueFetchOnASlowNetwork() {
        SlowGithub.hold(HOLD_MS) {
            ScreenScanTest("AcidScreenshotTest.modeSimpleClavier").census()
            val until = System.currentTimeMillis() + GRACE_MS
            while (packWork().isNotEmpty() && System.currentTimeMillis() < until) Thread.sleep(50)
            assertEquals("PackStore's work still running after the census", emptyList<String>(), packWork())
        }
    }

    private fun packWork() = BenchPristine.appThreads().filter { "PackStore" in it }

    private companion object {
        /** Longer than the leak detector's cap (BenchPristine.WORK_END_CAP_MS, 10 s). */
        const val HOLD_MS = 12_000L
        const val GRACE_MS = 2_000L
    }
}
