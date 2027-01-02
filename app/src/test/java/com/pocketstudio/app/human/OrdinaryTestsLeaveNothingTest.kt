package com.pocketstudio.app.human

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.onboarding.LaunchRule
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.i18n.I18n
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import org.robolectric.RobolectricTestRunner

/**
 * The full suite (CI, 2026-11-10: three bench tests red at BenchPristine.kt:54, each the first of the bench run after the
 * app's ordinary tests). A test that does not carry [BenchPristineRule] leaves what the app's tests leave (59 classes of
 * them, seen in a full run): the ViewModel factory that keeps its Application (any screen opened), a save still closing
 * (a project's screen closed), settings changed, the launch rule off. The test after it must start on a pristine process.
 *
 * On purpose without the rule: this class is the ordinary test. Its tests run in the order of their names.
 */
@RunWith(RobolectricTestRunner::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class OrdinaryTestsLeaveNothingTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @Test
    fun a_anOrdinaryTestLeavesWhatTheAppsTestsLeave() {
        ViewModelProvider.AndroidViewModelFactory.getInstance(app)  // as any screen with a ViewModel (603 times in a full run)
        ClosingSaves.launch { delay(400) }  // as a project's screen closed with edits to write (GuideAloneTest, SimpleMixTest...)
        SettingsStore.update(app) { it.copy(simpleMode = false, guideSeen = true) }  // as ShellFixesTest, OnboardingUiTest
        I18n.everyday = true  // as OnboardingUiTest
        LaunchRule.askAtStartForTest = false  // as SpacesRestoreTest
        // Tour 6, lot « stable » (shuffled suite, seed 5: Tour6TutoLineGoTest red, « hints=5/5 »): the tutorial's hints of a
        // class run earlier (a step that asked five times to bring a note into view) stayed for the next roll drawn.
        com.pocketstudio.app.tuto.TutoHints.focus = 5
        com.pocketstudio.app.tuto.TutoHints.banner = "Mesure 2 →"
        val left = BenchPristine.leaks().joinToString("; ")
        for (what in listOf("AndroidViewModelFactory._instance", "ClosingSaves busy", "SettingsStore.state", "I18n.everyday", "LaunchRule.askAtStartForTest", "TutoHints")) {
            assertTrue("this test must leave $what for the next one to be a proof: $left", what in left)
        }
    }

    @Test
    fun b_theTestAfterAnOrdinaryTestStartsPristine() {
        assertEquals("left by the ordinary test before", emptyList<String>(), BenchPristine.leaks())
    }

    /**
     * Tour 6, lot « stable » (the conductor's request b): the one thing restore() cannot put back is the app's work still
     * running on the coroutine workers; the next class inherits it, whatever it is. An ordinary test that leaves such work
     * past the time it is given is red itself, by name (StrictTestApplication.afterTest, every Robolectric test).
     */
    @Test
    fun c_anOrdinaryTestThatLeavesTheAppsWorkRunningIsRedItself() = leavesTheAppsWorkRunning("c_anOrdinaryTestThatLeavesTheAppsWorkRunningIsRedItself")

    /**
     * Tour 8, lot « stable8 » (c_ red under load, « red itself, by name: null »): on a loaded machine the worker that runs
     * the work left starts late; afterTest, called at once, saw no worker in the app's code and said nothing.
     * Tour 9, L9: the work is now truly late when the check is asked (before, the test waited for it to run first: the same
     * case as above). Every worker of Dispatchers.Default is held 300 ms by work that is not the app's (a loaded machine,
     * without the load), so the app's work waits in the dispatcher's queue while afterTest looks: it must be caught.
     */
    @Test
    fun c_anOrdinaryTestThatLeavesTheAppsWorkStartedLateIsRedItself() {
        val name = "c_anOrdinaryTestThatLeavesTheAppsWorkStartedLateIsRedItself"
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)
        val held = java.util.concurrent.CountDownLatch(cores)
        val release = java.util.concurrent.CountDownLatch(1)
        // Not the app's work: no frame of com.pocketstudio on the held workers (a JDK object and its method, no lambda of ours).
        val hold = benchhold.HeldWorker(held, release)
        repeat(cores) { kotlinx.coroutines.Dispatchers.Default.dispatch(kotlin.coroutines.EmptyCoroutineContext, hold) }
        val releaser = Thread { Thread.sleep(300); release.countDown() }.apply { start() }
        val stop = java.util.concurrent.atomic.AtomicBoolean(false)
        var job: kotlinx.coroutines.Job? = null
        try {
            assertTrue("every worker held", held.await(30, java.util.concurrent.TimeUnit.SECONDS))
            @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
            job = kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Default) { while (!stop.get()) Thread.sleep(20) }
            assertTrue("the app's work waits in the queue when the check is asked", BenchPristine.appThreads().isEmpty())
            // The scheduler's queues read (another kotlinx-coroutines would make them 0: the check blind again).
            assertTrue("the queued work is seen", BenchPristine.queuedWork() > 0)
            val m = javaClass.getMethod(name)
            val e = runCatching { (app as com.pocketstudio.app.StrictTestApplication).afterTest(m) }.exceptionOrNull()
            assertTrue("red itself, by name: $e", e is AssertionError && name in e.message.orEmpty())
            assertTrue("naming the work: ${e?.message}", "OrdinaryTestsLeaveNothingTest" in e?.message.orEmpty() && "worker" in e?.message.orEmpty())
        } finally {
            stop.set(true)
            release.countDown()
            releaser.join(5_000)
            kotlinx.coroutines.runBlocking { job?.join() }
        }
    }

    /**
     * L01, REV-260 (CI 936, line 91 of the case above: « red itself, by name: null »): when the held workers let go, one
     * takes the app's work from the queue; for a moment the queue is empty and no worker is in the app's code yet, and the
     * check, seeing nothing, said the work had ended. That moment is made 40 ms long here (a worker preempted on a loaded
     * machine): the work taken must still be caught once it reaches the app's code.
     */
    @Test
    fun c_anOrdinaryTestWhoseWorkIsTakenButNotYetRunIsRedItself() {
        val name = "c_anOrdinaryTestWhoseWorkIsTakenButNotYetRunIsRedItself"
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)
        val held = java.util.concurrent.CountDownLatch(cores)
        val release = java.util.concurrent.CountDownLatch(1)
        val hold = benchhold.HeldWorker(held, release)
        repeat(cores) { kotlinx.coroutines.Dispatchers.Default.dispatch(kotlin.coroutines.EmptyCoroutineContext, hold) }
        val releaser = Thread { Thread.sleep(300); release.countDown() }.apply { start() }
        val stop = java.util.concurrent.atomic.AtomicBoolean(false)
        val ran = java.util.concurrent.CountDownLatch(1)
        // The app's work (this class's code), reached only after the worker's gap in code that is not the app's.
        val late = benchhold.LateHand(release, 40) { ran.countDown(); while (!stop.get()) Thread.sleep(20) }
        try {
            assertTrue("every worker held", held.await(30, java.util.concurrent.TimeUnit.SECONDS))
            kotlinx.coroutines.Dispatchers.Default.dispatch(kotlin.coroutines.EmptyCoroutineContext, late)
            assertTrue("the work waits in the queue when the check is asked", BenchPristine.queuedWork() > 0)
            val m = javaClass.getMethod(name)
            val e = runCatching { (app as com.pocketstudio.app.StrictTestApplication).afterTest(m) }.exceptionOrNull()
            assertTrue("red itself, by name: $e", e is AssertionError && name in e.message.orEmpty())
            assertTrue("naming the work: ${e?.message}", "OrdinaryTestsLeaveNothingTest" in e?.message.orEmpty() && "worker" in e?.message.orEmpty())
            assertTrue("the app's work did run", ran.count == 0L)
        } finally {
            stop.set(true)
            release.countDown()
            releaser.join(5_000)
        }
    }

    private fun leavesTheAppsWorkRunning(name: String) {
        val stop = java.util.concurrent.atomic.AtomicBoolean(false)
        val running = java.util.concurrent.CountDownLatch(1)
        // A worker kept in this package's code (com.pocketstudio…) far past the time given, as a render or a fetch left on.
        @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
        val job = kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Default) { running.countDown(); while (!stop.get()) Thread.sleep(20) }
        try {
            assertTrue("the work left started on a worker", running.await(60, java.util.concurrent.TimeUnit.SECONDS))
            val m = javaClass.getMethod(name)
            val e = runCatching { (app as com.pocketstudio.app.StrictTestApplication).afterTest(m) }.exceptionOrNull()
            assertTrue("red itself, by name: $e", e is AssertionError && name in e.message.orEmpty())
            assertTrue("naming the work: ${e?.message}", "OrdinaryTestsLeaveNothingTest" in e?.message.orEmpty() && "worker" in e?.message.orEmpty())
        } finally {
            stop.set(true)
            kotlinx.coroutines.runBlocking { job.join() }
        }
    }

    /**
     * Tour 6, lot « stable », follow-up (CI 43531021739: LibraryRound2Zone1Test red with UncaughtExceptionsBeforeTest, an
     * UnsatisfiedLinkError thrown by a RhythmViewModel's live-gain estimate that a class run before had left waiting on the
     * main looper). Work of the app left suspended on the main thread (a delay, a dispatch) holds no coroutine worker: the
     * check did not see it. The test that leaves it is red itself, by name, and the work is stopped.
     */
    @Test
    fun d_anOrdinaryTestThatLeavesTheAppsWorkOnTheMainLooperIsRedItself() {
        // A coroutine of this package (com.pocketstudio…) waiting on the main looper far past the time given, as an estimate
        // whose sounds never come.
        @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
        val job = kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) { while (true) delay(50) }
        try {
            val m = javaClass.getMethod("d_anOrdinaryTestThatLeavesTheAppsWorkOnTheMainLooperIsRedItself")
            val e = runCatching { (app as com.pocketstudio.app.StrictTestApplication).afterTest(m) }.exceptionOrNull()
            assertTrue("red itself, by name: $e", e is AssertionError && "d_anOrdinaryTestThatLeavesTheAppsWorkOnTheMainLooperIsRedItself" in e.message.orEmpty())
            assertTrue("naming the work on the main looper: ${e?.message}", "main" in e?.message.orEmpty() && "OrdinaryTestsLeaveNothingTest" in e?.message.orEmpty())
            assertTrue("the work left is stopped (the next class does not inherit it)", job.isCancelled)
        } finally {
            job.cancel()
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        }
    }

    /**
     * Same CI: the exception of work an ordinary test left was reported by the next test that runs coroutines' test scope
     * (« There were uncaught exceptions before the test started »), a neighbour. An uncaught exception of the app's
     * coroutines makes red the test during which it is thrown, by name.
     */
    @Test
    fun e_anUncaughtExceptionOfTheAppsWorkMakesItsOwnTestRed() {
        @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
        val job = kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Default) { throw IllegalStateException("left by e_") }
        try {
            kotlinx.coroutines.runBlocking { job.join() }
            val m = javaClass.getMethod("e_anUncaughtExceptionOfTheAppsWorkMakesItsOwnTestRed")
            val e = runCatching { (app as com.pocketstudio.app.StrictTestApplication).afterTest(m) }.exceptionOrNull()
            assertTrue("red itself, by name: $e", e is AssertionError && "e_anUncaughtExceptionOfTheAppsWorkMakesItsOwnTestRed" in e.message.orEmpty())
            assertTrue("naming the exception: ${e?.message}", "IllegalStateException" in e?.message.orEmpty() && "left by e_" in e?.message.orEmpty())
        } finally {
            // Before the repair the exception waits for the next coroutines' test scope (a neighbour): not left to it.
            BenchPristine.forgetUncaughtForTests()
        }
    }
}
