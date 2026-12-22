package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inspector.WindowInspector
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.app.session.PartSheet
import com.pocketstudio.app.session.applyTo
import com.pocketstudio.app.session.partSheetUi
import com.pocketstudio.app.session.saidIn
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.partBarCount
import com.pocketstudio.model.partEnergy
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** CHERCHE-18, « rythme »: what the part sheet and its notice say, against what the touch did. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Cherche18RythmeFicheDePartieTest {
    @get:Rule val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"))

    @After
    fun tearDown() = com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)

    /** Intro 4 / Drop 4 / Intro 2, a bass on track 1 and a lead on track 2. */
    private fun song(): Project {
        var p = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized().addTrack("Basse")!!.addTrack("Lead")!!
        p = p.withTrack(p.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 4, 36)))))
        p = p.withTrack(p.track(2).copy(notes = NoteClip(notes = listOf(Note(0, 4, 72)))))
        p = p.sanitized().renameScene(0, "Intro").copySceneTo(1).renameScene(1, "Drop")
        return p.copy(song = listOf(SongPart(0, 4), SongPart(1, 4), SongPart(0, 2))).sanitized()
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "part-sheet-${System.nanoTime()}"
        store.save(id, p.copy(name = id))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (vm.project.value.name != id) {
            assertTrue("the project opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        vm.dismissNotice()
        return vm
    }

    private fun sheet(vm: RhythmViewModel, index: Int) = compose.setContent {
        val p by vm.project.collectAsState()
        PocketStudioTheme { partSheetUi(p, index)?.let { PartSheet(it, onIntent = { i -> vm.partIntent(index, i) }, close = {}, project = p) } }
    }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** The sheet's own line (« »: none). */
    private fun line(): String = compose.onAllNodesWithTag("part_sheet_done").fetchSemanticsNodes().firstOrNull()
        ?.config?.getOrElse(SemanticsProperties.Text) { emptyList() }?.joinToString(" ") { it.text } ?: ""

    /** The sheet's line and the notice after [tag] touched twice, one curve only in the project. */
    private fun saidTheSecondTime(tag: String): String {
        val vm = open(song())
        sheet(vm, 1)
        touch(tag)
        assertTrue(line(), line().startsWith("Fait"))
        assertEquals(1, vm.project.value.automation.size)
        touch(tag)
        assertEquals(1, vm.project.value.automation.size)
        return line() + " / " + vm.notice.value
    }

    @Test
    fun aFadeOutAskedTwiceDoesNotSayTheCurvesAreAllTaken() = saidTheSecondTime("part_fade_out").let { assertFalse(it, "16 courbes" in it) }

    @Test
    fun aFadeInAskedTwiceDoesNotSayTheCurvesAreAllTaken() = saidTheSecondTime("part_fade_in").let { assertFalse(it, "16 courbes" in it) }

    private fun all(v: View): List<View> = listOf(v) + if (v is ViewGroup) (0 until v.childCount).flatMap { all(v.getChildAt(it)) } else emptyList()

    /** The notice after ✓ on the keyboard, [typed] in the length's field first (null: nothing typed). */
    private fun noticeAfterTheTick(typed: String?): Pair<Int, String?> {
        val vm = open(song())
        sheet(vm, 1)
        compose.onNodeWithTag("part_bars_field").performScrollTo().performClick()
        if (typed != null) compose.onNodeWithTag("part_bars_field").performTextReplacement(typed)
        // ✓ as the phone's keyboard sends it, through the field's own input connection.
        compose.waitForIdle()
        compose.runOnIdle {
            val roots = WindowInspector.getGlobalWindowViews()
            val ic = roots.flatMap { all(it) }.firstNotNullOf { v -> if (v.onCheckIsTextEditor()) v.onCreateInputConnection(EditorInfo()) else null }
            assertTrue(ic.performEditorAction(EditorInfo.IME_ACTION_DONE))
        }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300))
        compose.waitForIdle()
        return vm.project.value.partBarCount(1) to vm.notice.value
    }

    @Test
    fun theKeyboardsTickOnTheSameLengthDoesNotSayTheSongIsFull() = assertEquals(4 to null, noticeAfterTheTick(null))

    @Test
    fun control_theKeyboardsTickOnAnotherLengthChangesIt() = assertEquals(6 to null, noticeAfterTheTick("6"))

    @Test
    fun control_oneBarMoreSaysNoRefusal() {
        val vm = open(song())
        sheet(vm, 1)
        touch("part_longer")
        assertEquals(5, vm.project.value.partBarCount(1))
        assertEquals(null, vm.notice.value)
        assertTrue(line(), line().startsWith("Fait"))
    }

    /** « Fondu de sortie » while a take of the pads runs: what the sheet says, and whether the song changed. */
    private fun fadeOut(recording: Boolean): Pair<Boolean, Boolean> {
        val vm = open(song())
        sheet(vm, 1)
        if (recording) { vm.toggleRecord(); compose.waitForIdle(); assertTrue(vm.recording.value) }
        val before = vm.project.value
        touch("part_fade_out")
        val said = line().startsWith("Fait")
        val changed = vm.project.value != before
        if (recording) { vm.toggleRecord(); compose.waitForIdle() }
        return said to changed
    }

    @Test
    fun theSheetDoesNotSayDoneWhileARecordingRefusesTheChange() = assertEquals(false to false, fadeOut(recording = true))

    @Test
    fun control_theSheetSaysDoneWhenItIs() = assertEquals(true to true, fadeOut(recording = false))

    /** The build-up put before part 1, the part before it playing without what [muted] names. */
    private fun buildUpAfter(muted: Set<String>): SongPart {
        val p = song().let { it.copy(song = it.song.mapIndexed { i, s -> if (i == 0) s.copy(muted = muted) else s }) }.sanitized()
        val after = PartIntent.BuildUp(4).applyTo(p, 1)
        assertEquals(p.song.size + 1, after.song.size)
        return after.song[1]
    }

    @Test
    fun aBuildUpAfterAPartWithoutDrumsHasNoDrums() = assertFalse(buildUpAfter(setOf(SongPart.DRUMS)).plays(SongPart.DRUMS))

    @Test
    fun control_aBuildUpAfterAWholePartPlaysItsDrums() = assertTrue(buildUpAfter(emptySet()).plays(SongPart.DRUMS))

    /** The chip « 3 » lit, a lead cut in the part: what is said and whether the project changed. */
    @Test
    fun anEnergyAlreadyThereIsNotSaidDone() {
        val p = song().let { it.copy(song = it.song.mapIndexed { i, s -> if (i == 1) s.copy(muted = setOf(SongPart.inst(2))) else s }) }.sanitized()
        assertEquals(3, p.partEnergy(1))
        val vm = open(p)
        sheet(vm, 1)
        val before = vm.project.value
        touch("part_energy_3")
        assertEquals("said done / done", vm.project.value != before, line().startsWith("Fait"))
    }

    @Test
    fun control_anotherEnergyIsSaidDone() {
        val vm = open(song())
        sheet(vm, 1)
        val before = vm.project.value
        touch("part_energy_2")
        assertNotEquals(before, vm.project.value)
        assertTrue(line(), line().startsWith("Fait"))
    }
}
