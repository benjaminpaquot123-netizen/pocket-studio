package com.pocketstudio.app.human

import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Tour 9 (seats t9-02, t9-04, t9-06, t9-08, t9-10, t9-12): `amenee=tuto:<style>:<chapter>` built the skipped chapters
 * into the project and left their steps to do in the tutorial (an example to hear, « C'est fait », a knob to move: only
 * what the project shows was ticked). The seat finished every step of its slice and got « Il te reste 10 étapes », never
 * the « Bravo » its oracle reads. A person who played the chapters before has them ticked: each course, each level.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class BenchTutoAnchorTicksTest(private val style: String, private val level: TutoLevel) : HumanTester("amenees-tuto", { composeRule() }) {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    @Test
    fun theSkippedChaptersAreTicked() {
        val chapters = TutoCourse.of(style)!!.chaptersFor(level)
        val name = "tuto:$style:${chapters.size}"
        begin(SeatOptions(simple = level == TutoLevel.Facile, amenee = name))
        val journal = File.createTempFile("amenee", ".txt").apply { deleteOnExit() }
        val failed = runCatching { amenee(name, journal) }.exceptionOrNull()
        val lines = journal.readLines()
        assertTrue("$name: ${failed?.message}\n${lines.joinToString("\n")}", failed == null && lines.last().startsWith("#0 AMENEE prête"))
        val progress = PrefsTutoStore(androidx.test.core.app.ApplicationProvider.getApplicationContext()).load(rhythm()!!.projectId)!!
        val left = chapters.dropLast(1).flatMap { it.steps }.map { it.id }.filter { it !in progress.done }
        assertTrue("$name: ${left.size} steps of the chapters skipped left to do: $left", left.isEmpty())
        assertTrue("$name: the tuto shown, at « ${progress.current} »", progress.active && progress.current in chapters.last().steps.map { it.id })
        assertTrue("$name: the panel is back\n" + screenLines().joinToString("\n"), centerOf("tuto_chapters") != null)
    }

    companion object {
        /**
         * The compose rule of this class (its effects' dispatcher), checked by [BenchTutoAnchorTicksThreadTest]: the v2 rule
         * (a standard test dispatcher), as [Tour3RenameIdleBase.composeRule]: a flow set on a worker resumes its collector
         * on the main thread when the test's clock runs, as on a phone. The v1 rule composed the opened project on the
         * opening's IO worker once in CI (1176, shard 2/9).
         */
        fun composeRule(): ComposeTestRule = androidx.compose.ui.test.junit4.v2.createEmptyComposeRule()

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun cases(): List<Array<Any>> = TutoCourse.STYLES.flatMap { s -> TutoLevel.values().map { arrayOf<Any>(s, it) } }
    }
}

/**
 * INSTABLES (CI 1176, shard 2/9, `theSkippedChaptersAreTicked[acid_techno Pro]`): the project's opening set its « ready »
 * on its IO worker (ProjectGate.kt:73) while the bench advanced the test's clock on the main thread, and the screen was
 * composed on that worker (« Method addObserver must be called on the main thread », KeepAppViewModels, ProjectGate.kt:142).
 * With an unconfined dispatcher for the effects, the flow's collector resumes on the emitting thread; when the main thread's
 * clock has just passed the frame's delay, the frame runs there too. The same moment, made to happen: a flow flipped on
 * another thread while the main thread advances the clock, its value composed with the observer the gate adds.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = HumanTester.PHONE)
class BenchTutoAnchorTicksThreadTest {
    @get:Rule
    val compose = BenchTutoAnchorTicksTest.composeRule()

    @Test
    fun aValueSetOnAnotherThreadIsComposedOnTheMainThread() {
        repeat(ROUNDS) { round ->
            val ready = MutableStateFlow(false)
            val offMain = java.util.concurrent.atomic.AtomicReference<String?>(null)
            val scenario = ActivityScenario.launch(ComponentActivity::class.java)
            try {
                scenario.onActivity { a ->
                    a.setContent {
                        val shown by ready.collectAsStateWithLifecycle()
                        if (Looper.myLooper() != Looper.getMainLooper()) offMain.compareAndSet(null, "composed on ${Thread.currentThread().name}")
                        if (shown) DisposableEffect(Unit) {
                            val observer = LifecycleEventObserver { _, _ -> }
                            runCatching { a.lifecycle.addObserver(observer) }.onFailure { offMain.compareAndSet(null, it.message) }
                            onDispose { runCatching { a.lifecycle.removeObserver(observer) }.onFailure { offMain.compareAndSet(null, it.message) } }
                        }
                    }
                }
                compose.waitForIdle()
                val flips = Thread { repeat(FLIPS) { if (offMain.get() == null) { ready.value = !ready.value; Thread.sleep(0, 200_000) } } }
                compose.mainClock.autoAdvance = false
                flips.start()
                while (flips.isAlive) compose.mainClock.advanceTimeBy(48)
                flips.join()
                compose.mainClock.autoAdvance = true
                compose.waitForIdle()
                assertTrue("round $round: ${offMain.get()}", offMain.get() == null)
            } finally {
                compose.mainClock.autoAdvance = true
                scenario.close()
            }
        }
    }

    private companion object {
        const val ROUNDS = 3
        const val FLIPS = 3_000
    }
}
