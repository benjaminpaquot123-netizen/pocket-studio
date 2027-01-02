package com.pocketstudio.app

import com.pocketstudio.app.rhythm.*
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.fillAtEnd
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * C18T-77 (from the search's own tests): the bar the 303's page shows (« Suivre ») while the song plays, against the bar heard.
 *
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class C18t77HeardBarTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        NativeEngine.sink = null
        h.finish()
    }

    /** A four bar 303 line in a part played once, its last bar cut off by « Fill à la fin ». The page lit in part [index], at step [step] of it. */
    private fun pageShown(index: Int, step: Int): Int {
        h.start()
        val vm = h.vm
        NativeEngine.sink = BenchEngine()
        compose.runOnIdle {
            vm.session.edit { p -> p.copy(drums = p.drums.withSteps(64), acid = p.acid.copy(length = 64).sanitized(), song = listOf(SongPart(0, bars = 4))).fillAtEnd(0) }
        }
        val p = vm.project.value
        assertEquals("the 303 carries on at its fourth bar", listOf(0, 3), p.song.map { it.fromBars(SongPart.ACID) })
        for (tag in listOf("tab_Sons", "sons_Acide")) {
            h.awaitTag(tag)
            compose.onAllNodesWithTag(tag, useUnmergedTree = true)[0].performClick()
            compose.waitForIdle()
        }
        h.awaitTag("acid_page_3")
        compose.runOnIdle {
            vm.toggleSong()
            assertTrue("the song plays", vm.transport.value.playing)
            for (i in 0..index) {
                val start = i * 48
                vm.songPartSwappedForTest(i, IntArray(LiveSlots.COUNT * 3) { k ->
                    when (k % 3) { 0 -> LiveSlots.ROW_TAG; 1 -> LiveSlots.NO_LAUNCH; else -> start - p.song[i].fromBars(LiveSlots.key(k / 3)) * p.stepsPerBar }
                })
            }
            // What the engine reports: its absolute step is counted from the part's start (Engine.cpp, playPosition).
            val live = RhythmViewModel::class.java.getDeclaredField("_live").apply { isAccessible = true }.get(vm)
            @Suppress("UNCHECKED_CAST")
            (live as MutableStateFlow<LiveUi>).value = LiveUi(currentStep = step, absoluteStep = step, songStep = index * 48 + step)
        }
        compose.waitForIdle()
        return (0..3).single { page ->
            compose.onAllNodesWithTag("acid_page_$page", useUnmergedTree = true).fetchSemanticsNodes().any { it.config.getOrNull(SemanticsProperties.Selected) == true }
        }
    }

    @Test
    fun overTheFillThe303ShowsTheBarHeard() = assertEquals("the fourth bar is heard", 3, pageShown(index = 1, step = 2))

    @Test
    fun control_beforeTheFillThe303ShowsTheBarHeard() = assertEquals("the second bar is heard", 1, pageShown(index = 0, step = 18))
}
