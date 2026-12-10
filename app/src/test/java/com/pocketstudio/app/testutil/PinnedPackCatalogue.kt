package com.pocketstudio.app.testutil

import com.pocketstudio.app.human.BenchPristine
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.model.SoundPacks
import org.junit.rules.ExternalResource
import java.io.File

/**
 * The packs' catalogue without any network (lot BANC-INST-6): PackStore.fetchIndex gives the pinned index at once, as a
 * phone online would get it, so a screen that refreshes the packs leaves no PackStore work running when its test ends
 * (a slow github.com made the next test red, « the app's work running to the test after it »). After the test, the
 * last refresh is given up to [SETTLE_MS] to end, then the real fetch is back for the other tests.
 */
class PinnedPackCatalogue : ExternalResource() {
    override fun before() {
        PackStore.catalogueForTest = { INDEX }
    }

    override fun after() {
        val until = System.currentTimeMillis() + SETTLE_MS
        while (BenchPristine.appThreads().any { "PackStore" in it } && System.currentTimeMillis() < until) Thread.sleep(20)
        PackStore.catalogueForTest = null
    }

    companion object {
        private const val SETTLE_MS = 2_000L

        /** The copy of the pinned index (PackStoreTest checks it is the pinned one, byte for byte). */
        val INDEX by lazy { SoundPacks.parseIndex(File("../project-model/src/test/resources/packs-index.json").readText()) }
    }
}
