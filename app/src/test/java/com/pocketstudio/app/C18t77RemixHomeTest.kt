package com.pocketstudio.app

import com.pocketstudio.app.remix.*
import android.app.Application
import android.os.Looper
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.remixVisit
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration
import kotlin.coroutines.EmptyCoroutineContext

/**
 * C18-rythme-322: the cut screen of ANOTHER song of the library is open, « Accueil » leaves it there; back in the
 * project, the Remix page is home again but the song apart is still the board: the project's own song cannot be opened.
 * Acceptance: back from « Accueil », « Ouvrir le tableau des pistes » opens the song of my project.
 * Frame: AppRoot's own wiring of the Remix page (board = apart or the project's song, `cutSong`, `cutClosed`, a visit
 * counted by « Accueil »), as RemixHomeOnNewVisitTest builds it, over the real view model.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t77RemixHomeTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))
    private val studio = mutableStateOf(true)
    private val visit = mutableIntStateOf(0)
    private val asked = mutableStateOf<String?>(null)
    private val shown = mutableStateOf<String?>(null)
    private val frames = 30L * BOARD_RATE
    private val peaks = StemPeakSource { StemPeaks.of(frames, 1) { _, count -> FloatArray(count) { 0.3f } } }

    /** No engine: the songs' stems cannot be read (their first automatic cuts are not made). */
    private object NoStems : com.pocketstudio.engine.CommandSink {
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: com.pocketstudio.engine.CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = com.pocketstudio.engine.ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemsLoad(paths: Array<String>): Long = 0L
        override fun stemPosition(): Long = -1L
    }

    @Before
    fun fresh() {
        com.pocketstudio.engine.NativeEngine.sink = NoStems
        CutShelfStore.forget()
        File(app.filesDir, "atelier").deleteRecursively()
    }

    @After
    fun tearDown() {
        com.pocketstudio.app.rhythm.ClosingSaves.awaitIdleBlocking(15_000)
        com.pocketstudio.engine.NativeEngine.sink = null
        CutShelfStore.forget()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun open(): RhythmViewModel {
        val id = "autre-chanson-${System.nanoTime()}"
        store.save(id, Project(tempoBpm = 120.0).sanitized().copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        return vm
    }

    private fun song(id: String, name: String): StemSet {
        val dir = StemStore.dirFor(app, id)
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, name, 30.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
    }

    private fun gone(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty()

    /** The Remix page over [vm], whose project plays song A; song B is in the library. */
    private fun studioWithTwoSongs(): RhythmViewModel {
        val vm = open()
        val a = song("libA", "Chanson A")
        val b = song("libB", "Chanson B")
        vm.useSong(a)
        compose.setContent {
            PocketStudioTheme {
                val tabStates = rememberSaveableStateHolder()
                if (studio.value) tabStates.SaveableStateProvider("Audio") {
                    val stemBoard = remember { vm.stemBoard.beforePlay {} }
                    val apart by vm.apartBoard.collectAsState()
                    val project by vm.project.collectAsState()
                    val board = apart?.let { StemBoardUi(it.setId, it.name, it.frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext) }
                        ?: StemBoardUi(project.remix.setId!!, project.remix.name, frames, 120.0, 0.0, peaks, peaksContext = EmptyCoroutineContext)
                    shown.value = board.setId
                    key(remixVisit(visit.intValue, stemBoard)) {
                        RemixScreen(
                            RemixUi(true, SeparationState.Idle, listOf(a, b), remix = project.remix, board = board),
                            RemixActions(
                                board = stemBoard,
                                cutSong = { set -> if (vm.project.value.remix.setId != set.id) vm.cutApart(set) },
                                cutClosed = vm::closeApart,
                            ),
                            cutAsked = asked.value, cutAskHandled = { asked.value = null },
                        )
                    }
                }
            }
        }
        return vm
    }

    /** « Découper « Chanson B » » touched in the library. */
    private fun cutB() {
        asked.value = "libB"
        compose.waitForIdle()
        compose.onNodeWithTag("cut_screen").assertExists()
        assertEquals("the cut screen is song B's", "libB", shown.value)
    }

    private fun homeAndBack() {
        studio.value = false
        visit.intValue++
        compose.waitForIdle()
        studio.value = true
        compose.waitForIdle()
        assertTrue("the Remix page is home again", gone("cut_screen") && gone("board"))
    }

    @Test
    fun backFromHomeTheBoardIsTheProjectsSong() {
        val vm = studioWithTwoSongs()
        cutB()
        homeAndBack()
        compose.onNodeWithTag("remix_open_board").performScrollTo().performClick()
        compose.onNodeWithTag("board").assertExists()
        assertEquals("the project's song", "libA", vm.project.value.remix.setId)
        assertEquals("the board opened is the project's song", "libA", shown.value)
    }

    @Test
    fun control_theCutClosedFirstTheBoardIsTheProjectsSong() {
        val vm = studioWithTwoSongs()
        cutB()
        compose.onNodeWithTag("cut_close").performClick()
        compose.waitForIdle()
        homeAndBack()
        compose.onNodeWithTag("remix_open_board").performScrollTo().performClick()
        compose.onNodeWithTag("board").assertExists()
        assertEquals("libA", vm.project.value.remix.setId)
        assertEquals("libA", shown.value)
    }
}
