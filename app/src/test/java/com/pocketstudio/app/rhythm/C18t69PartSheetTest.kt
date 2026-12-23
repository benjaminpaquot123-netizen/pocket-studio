package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inspector.WindowInspector
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.app.session.PartSheet
import com.pocketstudio.app.session.applyTo
import com.pocketstudio.app.session.partSheetUi
import com.pocketstudio.app.session.refusal
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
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
import com.pocketstudio.model.songBars
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import java.time.Duration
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

/** C18T-69: what the part sheet and its notice say, against what the touch did (C18-rythme-197, 280, 282, 428). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t69PartSheetTest {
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

    private fun all(v: View): List<View> = listOf(v) + if (v is ViewGroup) (0 until v.childCount).flatMap { all(v.getChildAt(it)) } else emptyList()

    /** The notice after ✓ on the keyboard, [typed] in the length's field first (null: nothing typed). */
    private fun noticeAfterTheTick(typed: String?): Pair<Int, String?> {
        val vm = open(song())
        sheet(vm, 1)
        // On the number, left of the field's « clear » cross.
        compose.onNodeWithTag("part_bars_field").performScrollTo().performTouchInput { click(centerLeft + Offset(40f, 0f)) }
        if (typed != null) compose.onNodeWithTag("part_bars_field").performTextReplacement(typed)
        else compose.onNodeWithTag("part_bars_field").assert(androidx.compose.ui.test.hasText("4"))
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

    private fun longSong(parts: Int) = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized()
        .let { p -> p.copy(song = List(parts) { SongPart(0, bars = 100) }).sanitized() }

    private fun said(vm: RhythmViewModel) = listOfNotNull(vm.notice.value, vm.done.value).joinToString(" | ")

    private fun faded(parts: Int): Pair<Int, String> {
        val vm = open(longSong(parts))
        vm.partIntent(parts - 1, PartIntent.FadeOut)
        return vm.project.value.automation.size to said(vm)
    }

    @Test
    fun control_aFadeInAShortSongIsMade() = faded(2).let { (curves, said) -> assertTrue("$curves: $said", curves == 1 && "16 courbes" !in said) }

    @Test
    fun aFadePastBar256DoesNotSayTheSixteenCurvesAreTaken() =
        faded(4).let { (curves, said) -> assertFalse("$curves curves: $said", "16 courbes" in said) }

    /** A fade past what one curve can hold (4096 beats): nothing is made, and the line says why. */
    @Test
    fun aFadePastTheLastBeatOfACurveSaysSo() {
        val p = Project(drums = DrumPattern().toggle(0, 0)).sanitized()
            .let { it.copy(song = List(12) { SongPart(0, bars = 100) }).sanitized() }
        assertEquals(1200, p.songBars)
        assertEquals(p, PartIntent.FadeOut.applyTo(p, 11))
        val said = PartIntent.FadeOut.refusal(p, 11)
        assertTrue(said, "1024" in said && "16 courbes" !in said)
    }

    /** « Ajouter une fin » with the sixteen curves taken: nothing changes, and both lines say it is the curves. */
    @Test
    fun anEndingWithSixteenCurvesSaysTheCurvesAreTaken() {
        val lanes = (0 until 16).map { AutomationLane(AutoTarget(AutoTarget.SEND, it % 8, it / 8), mode = AutomationLane.SONG).withSongPoint(0, 0.2f) }
        val vm = open(song().copy(automation = lanes).sanitized())
        val before = vm.project.value
        assertEquals(16, before.automation.size)
        sheet(vm, 1)
        touch("part_ending")
        assertEquals(before.song, vm.project.value.song)
        assertTrue(line(), "16" in line())
        assertTrue(vm.notice.value.orEmpty(), "16" in vm.notice.value.orEmpty())
    }
}
