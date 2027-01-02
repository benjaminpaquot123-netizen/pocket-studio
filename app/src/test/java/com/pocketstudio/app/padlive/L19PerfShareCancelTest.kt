package com.pocketstudio.app.padlive

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot L19, LOT-FIX-3-1: « Annuler » on « Pistes séparées » keeps the job until it has ended. Letting it go at
 * once let a new share start while the cancelled one was still writing, and the old one's `finally`
 * (ExportRun.end) then closed the new one's notification.
 */
@RunWith(RobolectricTestRunner::class)
class L19PerfShareCancelTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun aCancelledShareStillEndingRefusesANewOne() {
        File(app.filesDir, "projects").deleteRecursively()
        val perf = PerfShare(RhythmViewModel(app))
        // A share cancelled but still ending (its cleanup runs): cancelling, not completed.
        val scope = CoroutineScope(Dispatchers.Default)
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val ending: Job = scope.launch {
            try {
                started.complete(Unit)
                awaitCancellation()
            } finally {
                withContext(NonCancellable) { gate.await() }
            }
        }
        runBlocking { started.await() }
        PerfShare::class.java.getDeclaredField("job").apply { isAccessible = true }.set(perf, ending)
        perf.cancel()
        assertFalse("still ending", ending.isCompleted)
        // A new « Pistes séparées » now: refused while the old one ends (no take either, which would say so).
        perf.shareStems(app)
        // C18T-21: refused out loud (it used to do nothing, without a word).
        // S-21-7 (lot P-34) : « Un partage est en cours : tous les écrans me le disent avec les mêmes mots. »
        assertEquals("nothing new starts while the cancelled one ends", PerfStemsUi.Failed("Un partage est déjà en cours : attends qu'il finisse."), perf.stems.value)
        gate.complete(Unit)
        runBlocking { ending.join() }
        // Once it has ended, a new one is taken again (here: no take, so it says how to make one).
        perf.shareStems(app)
        assert(perf.stems.value is PerfStemsUi.Failed) { "a new share once the old one ended: ${perf.stems.value}" }
        scope.cancel()
    }
}
