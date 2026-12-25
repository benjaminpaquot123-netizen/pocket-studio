package com.pocketstudio.app.testutil

import android.os.Looper
import com.pocketstudio.app.human.BenchPristine
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.model.SoundPacks
import org.junit.rules.ExternalResource
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

/**
 * The packs' catalogue without any network (lot BANC-INST-6): PackStore.fetchIndex gives the pinned index at once, as a
 * phone online would get it, so a screen that refreshes the packs leaves no PackStore work running when its test ends
 * (a slow github.com made the next test red, « the app's work running to the test after it »). After the test, the
 * main looper is run until no PackStore work is left (a refresh goes back to Main between its two IO steps), up to
 * [SETTLE_MS]; only then is the default put back ([byDefault]).
 *
 * Lot BANC-PRISTINE-V36 (CI 1200: GestureFuzzTest, ViewModelFuzzTest, TrackSheetTabletScreenshotTest red at
 * BenchPristine.kt:173, a worker still in PackStore.fetchCatalogue): every screen that refreshes the packs did the same in
 * tests without this rule. The pinned catalogue is now every Robolectric test's default ([byDefault], called by
 * StrictTestApplication before each test); a test that measures the real fetch (BenchNetworkEndTest) sets
 * PackStore.catalogueForTest to null itself. A real seat of the bench (`-Phuman.dir`) keeps the network, as on the phone.
 */
class PinnedPackCatalogue : ExternalResource() {
    override fun before() {
        PackStore.catalogueForTest = PINNED
    }

    override fun after() {
        val main = shadowOf(Looper.getMainLooper())
        val until = System.currentTimeMillis() + SETTLE_MS
        while (System.currentTimeMillis() < until) {
            main.idle()
            if (BenchPristine.appThreads().none { "PackStore" in it }) {
                main.idle()
                if (BenchPristine.appThreads().none { "PackStore" in it }) break
            }
            Thread.sleep(20)
        }
        byDefault()
    }

    companion object {
        private const val SETTLE_MS = 2_000L

        /** How many times the pinned catalogue was given (a test can check the screen really asked for it). */
        val CALLS = AtomicInteger()

        /** The copy of the pinned index (PackStoreTest checks it is the pinned one, byte for byte). */
        private val PINNED: () -> com.pocketstudio.model.PackIndex? = { CALLS.incrementAndGet(); INDEX }

        /** Every test's catalogue: the pinned one, no network (a real seat of the bench keeps the real fetch). */
        fun byDefault() {
            PackStore.catalogueForTest = if (System.getProperty("ps.human.dir").isNullOrBlank()) PINNED else null
        }

        val INDEX by lazy { SoundPacks.parseIndex(File("../project-model/src/test/resources/packs-index.json").readText()) }
    }
}
