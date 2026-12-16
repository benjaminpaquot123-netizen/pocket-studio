package com.pocketstudio.app.human

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.testutil.PinnedPackCatalogue
import com.pocketstudio.app.testutil.SlowGithub
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * Lot BANC-PRISTINE-V36 (CI 1200, run 49856384041, shards 5 and 7): GestureFuzzTest, ViewModelFuzzTest and
 * TrackSheetTabletScreenshotTest#addLayer were red at BenchPristine.kt:173, « leaves the app's work running to the test after
 * it … PackStore.fetchCatalogue:155 / VerifiedDownload.fetch:39 »: a screen that refreshes the packs (the library, the
 * assistant) asked GitHub for the catalogue on a coroutine worker, a slow github.com held it past the 10 s an ordinary test's
 * work is given, and the same worker went on into the tests after it. An ordinary test (not the bench's, not the network
 * tests that set up their own proxy) must never reach the network for the packs' catalogue.
 *
 * In order: [a_aRefreshOnASlowGithubIsNotHeld] refreshes the packs while github.com is held [HOLD_MS] (longer than the cap);
 * [b_theTestAfterItInheritsNoPackWork] then demands that no worker is still in PackStore.
 */
@RunWith(RobolectricTestRunner::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class BenchPackCatalogueLeakTest {
    @Test
    fun a_aRefreshOnASlowGithubIsNotHeld() {
        val asked = PinnedPackCatalogue.CALLS.get()
        val held = SlowGithub.hold(HOLD_MS) { held ->
            SoundLibraryViewModel(ApplicationProvider.getApplicationContext<Application>()).refreshPacks()
            // The refresh goes to IO (installed packs), back to Main, then to IO for the catalogue.
            val until = System.currentTimeMillis() + ASK_MS
            while (System.currentTimeMillis() < until && held() == 0 && PinnedPackCatalogue.CALLS.get() == asked) {
                shadowOf(Looper.getMainLooper()).idle()
                Thread.sleep(20)
            }
            held()
        }
        assertEquals("an ordinary test asked github.com for the packs' catalogue", 0, held)
        assertTrue("the refresh never asked for the catalogue: this test checks nothing", PinnedPackCatalogue.CALLS.get() > asked)
    }

    @Test
    fun b_theTestAfterItInheritsNoPackWork() {
        assertEquals("the test before left PackStore's work running", emptyList<String>(), BenchPristine.appThreads().filter { "PackStore" in it || "VerifiedDownload" in it })
    }

    private companion object {
        /** Longer than BenchPristine.WORK_END_CAP_MS: a fetch held this long outlives the test that started it. */
        const val HOLD_MS = 15_000L
        const val ASK_MS = 5_000L
    }
}
