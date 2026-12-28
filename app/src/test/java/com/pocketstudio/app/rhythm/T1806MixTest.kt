package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.mixer.AutomationUi
import com.pocketstudio.app.mixer.PlayedCurves
import com.pocketstudio.app.mixer.QuickFxActions
import com.pocketstudio.app.mixer.QuickFxPanel
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.withFx
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
 * Lot T18-06, volumes and curves.
 * V2-010: « Sortie à +5, je touche « Tout remettre à la normale » : la « Sortie » revient à son volume de départ. »
 * V2-030: « Je pose une ambiance sur une piste qui a une courbe d'effet : la question dit que la courbe part aussi. »
 * V2-116: « J'enregistre un réglage sur une boucle de 8 mesures : la courbe fait 8 mesures. »
 * V1-246: « En mode Simple, chaque texte envoie vers un onglet qui existe avec ce nom à l'écran. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class T1806MixTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    /** An engine at step [at] of its transport, every track started at 0. */
    private class Clock(val at: Int, val song: Int = -1) : CommandSink {
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = 1L
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 1L
        override fun exportRender(
            target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean,
            sampleRate: Int, bits: Int,
        ): ExportResult = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun transportStep() = at
        override fun absoluteStep() = at
        override fun songStep() = song
        override fun currentStep() = at % 16
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        PlayedCurves.ui = null
        SettingsStore.update(app) { it.copy(simpleMode = false) }
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "t1806-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 20_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)); Thread.sleep(5)
        }
        return vm
    }

    // ---- V2-010

    @Test
    fun theOutputGoesBackToItsStartWithTheVolumes() {
        val vm = open(Project().let { it.copy(mixer = it.mixer.copy(masterDb = Mixer.NEW_PROJECT_DB)) })
        vm.setMasterDb(5f)
        vm.resetMixLevels()
        assertEquals(Mixer.NEW_PROJECT_DB, vm.project.value.mixer.masterDb, 1e-3f)
        assertEquals(tr("Volumes remis au départ."), vm.notice.value)
        vm.undo()
        assertEquals("« Annuler » gives it back", 5f, vm.project.value.mixer.masterDb, 1e-3f)
    }

    /** The assistant's song: its own output volume, not a blank project's. */
    @Test
    fun theAssistantsOutputGoesBackToTheAssistants() {
        val vm = open(Project().let { it.copy(mixer = it.mixer.copy(masterDb = -1f).withStartVolumes()) })
        vm.setMasterDb(5f)
        vm.resetMixLevels()
        assertEquals(-1f, vm.project.value.mixer.masterDb, 1e-3f)
    }

    @Test
    fun control_nothingMovedNothingSaid() {
        val vm = open(Project().let { it.copy(mixer = it.mixer.copy(masterDb = Mixer.NEW_PROJECT_DB)) })
        val steps = vm.project.value
        vm.resetMixLevels()
        assertEquals(steps, vm.project.value)
        assertEquals(null, vm.notice.value)
    }

    // ---- V2-030

    private val far = Channel().withFx(FxPresets.byId("far_away")!!)
    private val curve = AutomationLane(AutoTarget(AutoTarget.INSERT_PARAM, 1, 0, 0))

    /** The ambience [id]'s chip over [mine], its curves shown in Mix; true when the question came. */
    private fun touch(id: String, mine: Channel, vararg lanes: AutomationLane, apply: (Int, String) -> Unit = { _, _ -> }): Boolean {
        PlayedCurves.ui = AutomationUi(lanes = lanes.toList())
        compose.setContent {
            PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { QuickFxPanel(1, mine, QuickFxActions(applyFx = apply)) } }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("fx_preset_$id").performClick()
        compose.waitForIdle()
        return compose.onAllNodesWithTag("fx_overwrite").fetchSemanticsNodes().isNotEmpty()
    }

    /** An ambience already lit asked nothing: its effect's curve went without a word. */
    @Test
    fun anAmbienceOverAnotherSaysItsCurveGoes() {
        val applied = mutableListOf<String>()
        assertTrue("no question: $applied", touch("underwater", far, curve) { _, id -> applied += id })
        assertTrue("$applied", applied.isEmpty())
        compose.onNodeWithText("courbe", substring = true).assertExists()
        compose.onNodeWithTag("fx_overwrite_ok").performClick()
        compose.waitForIdle()
        assertEquals(listOf("underwater"), applied)
    }

    /** Effects set by hand: the question already came, it names the curve too. */
    @Test
    fun theQuestionOverMyEffectsNamesTheCurve() {
        val mine = far.copy(inserts = far.inserts.mapIndexed { i, ins -> if (i == 0) ins.copy(params = ins.params.map { 0.9f }) else ins })
        assertTrue(touch("underwater", mine, curve))
        compose.onNodeWithText("courbe", substring = true).assertExists()
    }

    /** A curve on another track, or on a volume, stays: nothing said of it, nothing asked. */
    @Test
    fun control_aCurveThatStaysIsNotNamed() {
        val applied = mutableListOf<String>()
        val stay = arrayOf(AutomationLane(AutoTarget(AutoTarget.INSERT_PARAM, 2, 0, 0)), AutomationLane(AutoTarget(AutoTarget.VOLUME, 1)))
        assertFalse(touch("underwater", far, *stay) { _, id -> applied += id })
        assertEquals(listOf("underwater"), applied)
    }

    /** Put from anywhere, the ambience says the curve left, and « Annuler » gives both back. */
    @Test
    fun theCurveGoneIsSaidAndComesBack() {
        val vm = open(Project().let { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == 1) far else c }), automation = listOf(curve)) })
        vm.applyFx(1, "underwater")
        assertTrue(vm.project.value.automation.isEmpty())
        assertTrue("said: ${vm.notice.value}", "courbe" in vm.notice.value.orEmpty())
        vm.undo()
        assertEquals(1, vm.project.value.automation.size)
    }

    // ---- V2-116

    private fun loopOf(bars: Int) = Project(synthNotes = NoteClip(steps = bars * 16, notes = listOf(Note(0, 4, 60))))

    @Test
    fun aGestureOverEightBarsMakesACurveOfEightBars() {
        val vm = open(loopOf(8))
        assertEquals("the drums' loop is shorter", 16, vm.project.value.drums.steps)
        NativeEngine.sink = Clock(100)
        val target = AutoTarget(AutoTarget.PAN, 1)
        vm.recordGesture(target, 0.7f, step = 4, songStep = -1)
        val lane = vm.project.value.automation.single { it.target == target }
        assertEquals("the curve's length", 128, lane.loopSteps)
        assertEquals(0.7f, lane.values.getOrNull(100) ?: -1f, 1e-6f)
        assertEquals("written once, not at each bar", 1, lane.values.count { it != null })
    }

    /** The song plays its second part, eight bars long, while the screen shows the first, one bar long. */
    @Test
    fun aGestureInTheSongTakesTheLengthOfThePartHeard() {
        val long = loopOf(8).synthNotes
        val vm = open(loopOf(1).copy(scenes = listOf(Scene("A", synthNotes = loopOf(1).synthNotes), Scene("B", synthNotes = long)), song = listOf(SongPart(0), SongPart(1))))
        NativeEngine.sink = Clock(50, song = 50)
        val target = AutoTarget(AutoTarget.PAN, 1)
        vm.recordGesture(target, 0.7f, step = 2, songStep = 50)
        assertEquals(128, vm.project.value.automation.single { it.target == target }.loopSteps)
    }

    @Test
    fun control_aLoopOfTheDrumsLengthKeepsTheDrumsCurve() {
        val vm = open(loopOf(1))
        NativeEngine.sink = Clock(20)
        val target = AutoTarget(AutoTarget.PAN, 1)
        vm.recordGesture(target, 0.7f, step = 4, songStep = -1)
        val lane = vm.project.value.automation.single { it.target == target }
        assertEquals(0, lane.loopSteps)
        assertEquals(0.7f, lane.values[4] ?: -1f, 1e-6f)
    }

    // ---- V1-246

    private fun emptySongError(simple: Boolean): String {
        SettingsStore.update(app) { it.copy(simpleMode = simple) }
        NativeEngine.sink = Clock(-1)
        val vm = open(loopOf(1))
        vm.setExportWhat(ExportWhat.Song)
        vm.exportWav()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)) // [RhythmViewModel.export] follows on the main looper
        return vm.export.value.error.orEmpty()
    }

    @Test
    fun anEmptySongSendsToAnAreaTheModeSimpleHas() {
        val said = emptySongError(simple = true)
        assertFalse(said, "Structure" in said)
        assertTrue(said, "Mon morceau" in said)
    }

    @Test
    fun control_theModeProStillNamesStructure() = emptySongError(simple = false).let { assertTrue(it, "Structure" in it) }
}
