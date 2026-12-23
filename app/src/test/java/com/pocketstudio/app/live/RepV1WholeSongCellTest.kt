package com.pocketstudio.app.live

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * REP-V1-GRAVES, V1-003 (and V1-001) by hand on the Live grid, over the real ViewModel: passages in bricks A and B,
 * a long press on B, « Toute la chanson ici »: the cell shows the whole song and plays it, whatever A holds; ↶ puts
 * the passage back in one step; a project saved then opens the same.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class RepV1WholeSongCellTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    /** An engine stand-in: what was posted (type, a), sounds and stems as handles only. */
    private class Sink : CommandSink {
        private var next = 100L
        private val created = HashMap<Long, Long>()
        private val posts = ArrayList<Pair<Int, Int>>()
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L) posts += type to a }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = (next++).also { created[it] = (data.size / channels).toLong() }
        @Synchronized override fun sampleFrames(handle: Long): Long = created[handle] ?: 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = 48_000L * 20
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray = FloatArray((count * 2).toInt()) { 0.1f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
        override fun transportStep(): Int = 5
        override fun transportPosition(): Double = 5.0
        override fun songMarkStep(): Int = -1

        /** The remix cells the engine was told to play (command 171; -1: the whole song) since the last [clear]. */
        @Synchronized fun remixCells(): List<Int> = posts.filter { it.first == 171 }.map { it.second }
        @Synchronized fun clear() = posts.clear()
    }

    private val sink = Sink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun stemSet(): StemSet {
        val dir = StemStore.dirFor(app, "song-v1")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        return StemStore.commit(dir, "Boys", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true))
    }

    /** [bricks] bricks with drums (three by default), a separated song, a passage in A and in B; C plays the whole song. */
    private fun studio(id: String, bricks: Int = 3): RhythmViewModel {
        val drums = DrumPattern(steps = 16).toggle(0, 0)
        store.save(id, Project(name = id, tempoBpm = 120.0, drums = drums, scenes = Scene.NAMES.take(bricks).map { Scene(it, drums) }).sanitized())
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project opened") { vm.project.value.name == id }
        vm.useSong(stemSet())
        waitUntil("the stems loaded") { vm.stemOverview.value != null }
        val pcm = Pcm(FloatArray(2 * 96_000) { 0.3f }, 2, 48_000)
        var done = 0
        vm.viewModelScope.launch {
            vm.liveRemix.place(0, pcm, "Voix", 120.0, 3, 0.0)
            vm.liveRemix.place(1, pcm, "Batterie", 120.0, 0, 2.0)
            done++
        }
        waitUntil("the passages placed") { done == 1 }
        return vm
    }

    private fun grid(vm: RhythmViewModel) = compose.setContent {
        val p by vm.project.collectAsState()
        PocketStudioTheme {
            LiveScreen(LiveScreenUi(p), LiveActions(launchPad = vm::launchPad, clearRemixCell = vm.liveRemix::clear))
        }
    }

    private fun pad(scene: Int) = "live_pad_${SongPart.REMIX}_$scene"
    private fun said(scene: Int): String {
        compose.waitForIdle()
        return compose.onNodeWithTag(pad(scene), useUnmergedTree = true).fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.ContentDescription)?.joinToString().orEmpty().substringAfterLast("· ")
    }

    @Test
    fun aPassageInABrickLeavesTheSongInTheOthers() {
        val vm = studio("rep-v1-001-${System.nanoTime()}")
        grid(vm)
        assertEquals(listOf("prêt", "prêt", "prêt"), (0..2).map(::said))
        vm.togglePlay()
        sink.clear()
        compose.onNodeWithTag(pad(2)).performScrollTo().performClick()
        compose.onNodeWithTag("remix_cell_menu").assertDoesNotExist()
        assertEquals("brick C plays the whole song", listOf(-1), sink.remixCells())
        // Stopped: the next test starts with no launch still watched.
        vm.togglePlay()
    }

    @Test
    fun theWholeSongHereIsShownPlayedUndoneAndSaved() {
        val id = "rep-v1-003-${System.nanoTime()}"
        val vm = studio(id)
        grid(vm)
        val before = vm.project.value
        val depth = vm.session.undoDepth
        compose.onNodeWithTag(pad(1)).performScrollTo().performTouchInput { longClick() }
        compose.onNodeWithTag("remix_cell_clear").performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertNull(vm.project.value.remix.cell(1))
        assertNotNull("brick A keeps its passage", vm.project.value.remix.cell(0))
        assertEquals("the cell shows the whole song", "prêt", said(1))
        compose.onNodeWithTag("${pad(1)}_label", useUnmergedTree = true).assertDoesNotExist()

        // Touched, it plays the whole song, never a menu.
        vm.togglePlay()
        sink.clear()
        compose.onNodeWithTag(pad(1)).performClick()
        compose.onNodeWithTag("remix_cell_menu").assertDoesNotExist()
        assertEquals(listOf(-1), sink.remixCells())
        vm.togglePlay()

        // Saved, the file opens the same.
        var saved: Boolean? = null
        vm.viewModelScope.launch { saved = vm.flushNow() }
        waitUntil("saved") { saved != null }
        assertEquals(vm.project.value.remix.cells, store.load(id)!!.remix.cells)

        // One ↶ puts the passage back.
        assertEquals(depth + 1, vm.session.undoDepth)
        vm.undo()
        assertEquals(before.remix.cells, vm.project.value.remix.cells)
        assertEquals("prêt", said(1))
        compose.onNodeWithTag("${pad(1)}_label", useUnmergedTree = true).assertExists()
    }

    /** Brick B is there only because a passage was put in its row: the song takes its place, the brick stays. */
    @Test
    fun theWholeSongStaysInABrickThatAPassageMade() {
        val id = "rep-v1-003b-${System.nanoTime()}"
        val vm = studio(id, bricks = 1)
        grid(vm)
        val before = vm.project.value
        assertEquals("the passage made brick B", 2, before.allScenes.size)
        val depth = vm.session.undoDepth
        compose.onNodeWithTag(pad(1)).performScrollTo().performTouchInput { longClick() }
        compose.onNodeWithTag("remix_cell_clear").performScrollTo().performClick()
        compose.waitForIdle()
        assertNull(vm.project.value.remix.cell(1))
        assertEquals("the cell shows the whole song", "prêt", said(1))
        assertEquals("the brick has the song's name, not the passage's", "Boys", vm.project.value.allScenes[1].label)

        vm.togglePlay()
        sink.clear()
        compose.onNodeWithTag(pad(1)).performClick()
        compose.onNodeWithTag("remix_cell_menu").assertDoesNotExist()
        assertEquals("it plays the whole song", listOf(-1), sink.remixCells())
        vm.togglePlay()

        // Saved, the brick is still there.
        var saved: Boolean? = null
        vm.viewModelScope.launch { saved = vm.flushNow() }
        waitUntil("saved") { saved != null }
        val again = store.load(id)!!
        assertEquals(2, again.allScenes.size)
        assertNull(again.remix.cell(1))

        // One ↶ puts the passage back, and the brick's name with it.
        assertEquals(depth + 1, vm.session.undoDepth)
        vm.undo()
        assertEquals(before.remix.cells, vm.project.value.remix.cells)
        assertEquals(before.allScenes.map { it.label }, vm.project.value.allScenes.map { it.label })
    }

    /** Brick B, empty and unnamed, is being edited; a passage goes into its cell. */
    private fun passageInTheBrickBeingEdited(id: String): RhythmViewModel {
        val vm = studio(id, bricks = 1)
        vm.undo() // brick B's passage goes, and the brick with it
        assertEquals(1, vm.project.value.allScenes.size)
        vm.selectScene(1)
        val pcm = Pcm(FloatArray(2 * 96_000) { 0.3f }, 2, 48_000)
        var placed = false
        vm.viewModelScope.launch { vm.liveRemix.place(1, pcm, "Voix", 120.0, 3, 0.0); placed = true }
        waitUntil("the passage placed") { placed }
        return vm
    }

    private fun touchPlaysTheWholeSong(vm: RhythmViewModel) {
        vm.togglePlay()
        sink.clear()
        compose.onNodeWithTag(pad(1)).performScrollTo().performClick()
        compose.onNodeWithTag("remix_cell_menu").assertDoesNotExist()
        assertEquals("it plays the whole song", listOf(-1), sink.remixCells())
        vm.togglePlay()
    }

    /** The same on the brick being edited: it stays once another brick is opened. */
    @Test
    fun theWholeSongStaysInTheBrickBeingEditedOnceItIsLeft() {
        val vm = passageInTheBrickBeingEdited("rep-v1-003c-${System.nanoTime()}")
        vm.liveRemix.clear(1)
        vm.selectScene(0)
        grid(vm)
        assertEquals(0, vm.project.value.scene)
        assertEquals("prêt", said(1))
    }

    /** The brick is left while it still has its passage: the passage stays launchable, then the song takes its place. */
    @Test
    fun aPassageStaysInTheBrickBeingEditedOnceItIsLeft() {
        val vm = passageInTheBrickBeingEdited("rep-v1-003d-${System.nanoTime()}")
        vm.selectScene(0)
        grid(vm)
        assertEquals("the passage can be launched", "prêt", said(1))
        compose.onNodeWithTag(pad(1)).performScrollTo().performTouchInput { longClick() }
        compose.onNodeWithTag("remix_cell_clear").performScrollTo().performClick()
        assertEquals("the cell shows the whole song", "prêt", said(1))
        touchPlaysTheWholeSong(vm)
    }

    /** A brick there only for its passage loses its name: it stays (V1-004), and « Toute la chanson ici » plays the song in it. */
    @Test
    fun theWholeSongStaysInABrickThatLostItsName() {
        val vm = studio("rep-v1-003e-${System.nanoTime()}", bricks = 1)
        vm.session.edit { p -> p.copy(scenes = p.allScenes.map { it.copy(label = "") }) }
        assertEquals("the row keeps its brick", 2, vm.project.value.allScenes.size)
        wholeSongTakesThePassagesPlace(vm)
    }

    /** A project saved before this fix, its file with a passage in a row that had lost its brick: opened, the brick is back. */
    @Test
    fun aSavedPassageThatHadLostItsBrickOpensWithItAndGivesTheSongBack() {
        val made = studio("rep-v1-003f-${System.nanoTime()}", bricks = 1).project.value
        val id = "rep-v1-003g-${System.nanoTime()}"
        val lost = made.copy(name = id, scene = 0, scenes = emptyList())
        assertEquals("the file has one brick", 1, lost.allScenes.size)
        assertNotNull("and a passage in the second row", lost.remix.cell(1))
        store.save(id, lost)
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        waitUntil("the project opened") { vm.project.value.name == id }
        assertEquals("opened, the row has its brick back", 2, vm.project.value.allScenes.size)
        // The song's file is read at the first ▶: the cell is touched once it is there.
        vm.togglePlay()
        waitUntil("the stems loaded") { vm.stemOverview.value != null }
        vm.togglePlay()
        wholeSongTakesThePassagesPlace(vm)
    }

    /** « Toute la chanson ici » on brick B, by hand: shown, played, and one ↶ gives the passage back. */
    private fun wholeSongTakesThePassagesPlace(vm: RhythmViewModel) {
        val before = vm.project.value
        assertNotNull(before.remix.cell(1))
        val depth = vm.session.undoDepth
        grid(vm)
        compose.onNodeWithTag(pad(1)).performScrollTo().performTouchInput { longClick() }
        compose.onNodeWithTag("remix_cell_clear").performScrollTo().performClick()
        assertEquals("the cell shows the whole song", "prêt", said(1))
        touchPlaysTheWholeSong(vm)
        assertEquals(depth + 1, vm.session.undoDepth)
        vm.undo()
        assertEquals(before.remix.cells, vm.project.value.remix.cells)
    }

    /** V1-004: the last brick, unnamed, has drums and a passage; its drums emptied, the passage still plays; ↶ gives them back. */
    @Test
    fun aPassageStillPlaysOnceTheDrumsOfItsBrickAreEmptied() {
        val vm = studio("rep-v1-004-${System.nanoTime()}", bricks = 2)
        grid(vm)
        val before = vm.project.value
        assertEquals("the brick has no name", "", before.allScenes[1].label)
        val depth = vm.session.undoDepth
        vm.clearCell(SongPart.DRUMS, 1)
        assertTrue("the drums are gone", vm.project.value.allScenes.getOrNull(1)?.isEmpty != false)
        assertEquals("prêt", said(1))
        vm.togglePlay()
        sink.clear()
        compose.onNodeWithTag(pad(1)).performScrollTo().performClick()
        compose.onNodeWithTag("remix_cell_menu").assertDoesNotExist()
        assertEquals("it plays the passage", listOf(1), sink.remixCells())
        vm.togglePlay()
        assertEquals(depth + 1, vm.session.undoDepth)
        vm.undo()
        assertEquals("the drums are back", before.allScenes[1].drums, vm.project.value.allScenes[1].drums)
        assertEquals(before.remix.cells, vm.project.value.remix.cells)
    }
}
