package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/**
 * Lot P-55, S-36-1: « Mon doigt est posé sur un pad quand le morceau change de partie : le coup va dans la partie où je
 * l'ai commencé. » On the real drum screen and the real view model.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class P55DoigtPoseTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val engine = P55Engine()
    private var opened: RhythmViewModel? = null

    @After
    fun noEngine() {
        opened?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    private fun idle(ms: Long) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms)) }

    /** Two parts of one bar, step 5 of the kick empty in both; the song plays, the first part on. */
    private fun playing(loops: Boolean = false): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        opened = vm
        idle(100)
        vm.toggleHit(0, 0)
        vm.session.edit { it.copy(drums = it.drums.copy(steps = 16)) }
        vm.duplicateScene()
        vm.session.edit { it.copy(song = listOf(SongPart(0), SongPart(1)), songLoops = loops) }
        compose.setContent {
            val p by vm.project.collectAsState()
            val t by vm.transport.collectAsState()
            PocketStudioTheme {
                RhythmScreen(project = p, transport = t, live = { LiveUi() }, canUndo = false, canRedo = false,
                    actions = RhythmActions(toggleStep = vm::toggleStep, cycleVelocity = vm::cycleVelocity, paintStep = vm::paintStep, paintEnd = vm::paintEnd))
            }
        }
        compose.onNodeWithTag("step_5").performScrollTo()
        idle(1_000)
        vm.toggleSong()
        idle(1_900)
        compose.waitForIdle()
        assertEquals("the first part is on", 0, vm.sessionUi.value.songIndex)
        assertEquals("and shown", 0, vm.project.value.scene)
        for (s in 0..1) assertEquals("control: the cell is empty", null, hit(vm, s))
        return vm
    }

    private fun hit(vm: RhythmViewModel, scene: Int) = vm.project.value.allScenes[scene].drums.lanes[0].hits[5]

    @Test
    fun aTouchBegunBeforeTheChangeGoesToItsPart() {
        val vm = playing()
        compose.onNodeWithTag("step_5").performTouchInput { down(center) }
        idle(150)
        compose.waitForIdle()
        assertEquals("the song went on to its second part", 1, vm.sessionUi.value.songIndex)
        compose.onNodeWithTag("step_5").performTouchInput { up() }
        compose.waitForIdle()
        assertTrue("the hit is in the part it was begun on", hit(vm, 0) != null)
        assertEquals("nothing in the part that came", null, hit(vm, 1))
    }

    /** A finger let go elsewhere (no hit): the screens catch up with the part heard. */
    @Test
    fun aFingerLetGoWithoutAHitTheScreensFollowAgain() {
        val vm = playing()
        compose.onNodeWithTag("step_5").performTouchInput { down(center) }
        idle(150)
        compose.onNodeWithTag("step_5").performTouchInput { cancel() }
        idle(100)
        compose.waitForIdle()
        assertEquals("the part heard", 1, vm.sessionUi.value.songIndex)
        assertEquals("is shown", 1, vm.project.value.scene)
        assertEquals(null, hit(vm, 0))
        assertEquals(null, hit(vm, 1))
    }

    /** The song starts over: the part to come is the one the finger was on, the part heard is shown all the same. */
    @Test
    fun aFingerLetGoInALoopedSongTheScreensFollowAgain() {
        val vm = playing(loops = true)
        compose.onNodeWithTag("step_5").performTouchInput { down(center) }
        idle(150)
        assertEquals("control: the first part comes next", 0, vm.sessionUi.value.pending)
        compose.onNodeWithTag("step_5").performTouchInput { cancel() }
        idle(100)
        compose.waitForIdle()
        assertEquals("the part heard", 1, vm.sessionUi.value.songIndex)
        assertEquals("is shown", 1, vm.project.value.scene)
    }

    /** The hit put loops its part (« Suivre » on): the screens stay on it, they do not go to the other part and back. */
    @Test
    fun theScreensStayOnThePartThatWillLoop() {
        val vm = playing()
        val shown = mutableListOf<Int>()
        compose.onNodeWithTag("step_5").performTouchInput { down(center) }
        idle(150)
        compose.onNodeWithTag("step_5").performTouchInput { up() }
        repeat(50) {
            shown += vm.project.value.scene
            idle(50)
            compose.waitForIdle()
        }
        assertTrue("the hit is there", hit(vm, 0) != null)
        assertTrue("its part loops", vm.loopPart.value)
        assertEquals("the parts shown since", listOf(0), shown.distinct())
        assertEquals("and the part heard in the end", 0, vm.heardScene)
    }

    /** Two fingers on two places that hold the page: the screens wait for both, and still catch up. */
    @Test
    fun withTwoFingersTheScreensCatchUpOnceBothAreUp() {
        var caughtUp = 0
        HeldCells.press()
        HeldCells.afterwards { caughtUp++ }
        HeldCells.press()
        HeldCells.letGo()
        val withOneLeft = caughtUp
        HeldCells.letGo()
        assertEquals("a finger is still there", 0, withOneLeft)
        assertEquals("both up", 1, caughtUp)
    }

    @Test
    fun control_aTouchWithinAPartGoesToIt() {
        val vm = playing()
        idle(300)
        compose.waitForIdle()
        compose.onNodeWithTag("step_5").performTouchInput { down(center); up() }
        compose.waitForIdle()
        assertTrue(hit(vm, 1) != null)
        assertEquals(null, hit(vm, 0))
    }
}
