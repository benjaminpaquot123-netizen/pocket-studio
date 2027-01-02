package com.pocketstudio.app.acid

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot C18T-48, the Acid 303 page: V1-092, V1-026, V1-134 and C18-notes-09 to 11 (the last three copied, with their
 * witness, from the search of CHERCHE-18).
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h2400dp")
class C18t48AcidTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun closeScreens() = screens.closeAll()

    private var acid by mutableStateOf(AcidPattern())
    private var selected by mutableIntStateOf(0)

    private fun show(step: AcidStep) {
        acid = AcidPattern().withStep(0, step)
        compose.setContent {
            PocketStudioTheme {
                AcidScreen(
                    acid = acid, playing = false, currentStep = -1, selected = selected,
                    actions = AcidActions(
                        selectStep = { selected = it },
                        editStep = { t -> acid = acid.withStep(selected, t(acid.steps[selected])) },
                        shiftRoot = { acid = acid.copy(root = acid.root + it) },
                    ),
                )
            }
        }
        compose.waitForIdle()
    }

    private fun chip(words: String) = compose.onNode(hasText(words) and isSelectable())

    /** An accented note is put to silence, then its accent is taken off: it stays silent. */
    @Test
    fun takingTheAccentOffASilentStepKeepsItSilent() {
        show(AcidStep(note = 3, gate = true, accent = true))
        chip("Note").performScrollTo().performClick()
        assertFalse("witness: the step is silent", acid.steps[0].gate)
        chip("Accent").performScrollTo().performClick()
        assertFalse("witness: the accent is off", acid.steps[0].accent)
        assertFalse("the silent step plays again", acid.steps[0].gate)
    }

    @Test
    fun octaveDownIsGreyAtTheLowest() {
        show(AcidStep(note = 3, gate = true, octave = -1))
        compose.onNodeWithContentDescription("Octave plus bas").performScrollTo().assertIsNotEnabled()
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "acid-c18-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        return screens.open { RhythmViewModel(app) }
    }

    /** Witness: « Base plus aiguë » past the highest kept is held there at once, nothing changes on reopening. */
    @Test
    fun witnessTheBaseNoteIsTheSameOnceTheProjectIsReopened() {
        val vm = open(Project(name = "Acid", acid = AcidPattern(root = 58).withStep(0, AcidStep(note = 0, gate = true))).sanitized())
        assertEquals("witness: the project opened", 58, vm.project.value.acid.root)
        repeat(5) { vm.shiftAcidRoot(1) }
        val heard = vm.project.value.acid.root
        assertTrue("witness: the base went up", heard > 58)
        runBlocking { vm.flushNow() }
        val again = screens.open { RhythmViewModel(app) }
        assertEquals("the base note changed by itself on reopening", heard, again.project.value.acid.root)
    }

    /** « Note de base » at its lowest: − does nothing, so it is grey. */
    @Test
    fun theBaseNoteIsGreyAtItsLowest() {
        val vm = open(Project(name = "Acid", acid = AcidPattern(root = 24).withStep(0, AcidStep(note = 0, gate = true))).sanitized())
        vm.shiftAcidRoot(-1)
        assertEquals("witness: it goes no lower", 24, vm.project.value.acid.root)
        show(AcidStep(note = 3, gate = true))
        acid = vm.project.value.acid
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Base plus grave").performScrollTo().assertIsNotEnabled()
    }

    /** Witness: between its ends, each of the four buttons answers. */
    @Test
    fun witnessTheOctaveAndTheBaseAnswerBetweenTheirEnds() {
        show(AcidStep(note = 3, gate = true, octave = 0))
        listOf("Octave plus bas", "Octave plus haut", "Base plus grave", "Base plus aiguë").forEach {
            compose.onNodeWithContentDescription(it).performScrollTo().assertIsEnabled()
        }
    }

    /** « au plus haut, « Octave plus haut » aussi. » */
    @Test
    fun octaveUpIsGreyAtTheHighest() {
        show(AcidStep(note = 3, gate = true, octave = 2))
        compose.onNodeWithContentDescription("Octave plus haut").performScrollTo().assertIsNotEnabled()
    }

    /** « au bout, le bouton est gris. »: the highest base too. */
    @Test
    fun theBaseNoteIsGreyAtItsHighest() {
        show(AcidStep(note = 3, gate = true))
        acid = acid.copy(root = 60)
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Base plus aiguë").performScrollTo().assertIsNotEnabled()
    }

    /** « enlever l'accent ou le slide d'un pas muet le laisse muet. »: the slide. */
    @Test
    fun takingTheSlideOffASilentStepKeepsItSilent() {
        show(AcidStep(note = 3, gate = false, slide = true))
        chip("Slide").performScrollTo().performClick()
        assertFalse("witness: the slide is off", acid.steps[0].slide)
        assertFalse("the silent step plays again", acid.steps[0].gate)
    }

    /** Witness: an accent put on a silent step makes it heard, as before. */
    @Test
    fun witnessAnAccentPutOnASilentStepMakesItPlay() {
        show(AcidStep(note = 3, gate = false))
        chip("Accent").performScrollTo().performClick()
        assertTrue(acid.steps[0].accent && acid.steps[0].gate)
    }

    /** V1-026: « J'appuie longtemps sur un pas de la 303 : sa force change, sa note reste la même. » */
    @Test
    fun aLongPressChangesTheStrengthAndKeepsTheNote() {
        show(AcidStep(note = 3, gate = true, octave = 1, slide = true))
        val before = acid.steps[0]
        selected = 5
        fun press() {
            compose.onNodeWithTag("acid_step_0").performScrollTo().performTouchInput { longClick() }
            compose.waitForIdle()
        }
        press()
        assertEquals("louder, the same note", before.copy(accent = true), acid.steps[0])
        assertEquals("the step pressed is the one shown below", 0, selected)
        press()
        assertEquals("softer again, the same note", before, acid.steps[0])
    }

    /** V1-134: « Dans la grille Acid 303, chaque texte tient dans sa case, sur une seule ligne. » */
    private fun everyTextFitsItsCell() {
        // The longest marks a step can carry, on the longest note names, one accented.
        show(AcidStep(note = 1, gate = true, octave = 2, slide = true))
        var line = acid
        (0 until 16).forEach { line = line.withStep(it, AcidStep(note = 7 + it % 4, gate = true, octave = if (it % 2 == 0) 2 else -1, slide = true, accent = it % 3 == 0)) }
        acid = line.copy(locked = (0 until 16).toSet())
        compose.waitForIdle()
        shot()
        val wrong = mutableListOf<String>()
        (0 until 16).forEach { i ->
            val cell = compose.onNodeWithTag("acid_step_$i", useUnmergedTree = true).performScrollTo().fetchSemanticsNode()
            val texts = compose.onAllNodes(hasAnyAncestor(hasTestTag("acid_step_$i")) and SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            assertTrue("witness: the step $i shows its note and its marks", texts.fetchSemanticsNodes().size >= 2)
            texts.fetchSemanticsNodes().forEach { node ->
                val out = mutableListOf<TextLayoutResult>()
                node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(out)
                val laid = out.single()
                val top = node.positionInRoot.y - cell.positionInRoot.y
                val left = node.positionInRoot.x - cell.positionInRoot.x
                val fits = laid.lineCount == 1 && !laid.hasVisualOverflow && top >= -0.5f && left >= -0.5f &&
                    top + laid.size.height <= cell.size.height + 0.5f && left + laid.size.width <= cell.size.width + 0.5f
                if (!fits) wrong += "$i « ${laid.layoutInput.text} » lines=${laid.lineCount} top=$top height=${laid.size.height} of ${cell.size}"
            }
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    @Config(qualifiers = "w360dp-h2400dp")
    fun everyTextFitsItsCellOnAPhone() = everyTextFitsItsCell()

    @Test
    @Config(qualifiers = "w360dp-h2400dp", fontScale = 1.5f)
    fun everyTextFitsItsCellInBigText() = everyTextFitsItsCell()

    /** V1-092: « Génère-moi un pattern » reste visible en entier à l'écran pendant que je règle la 303. */
    private fun theGeneratorStaysInSight() {
        show(AcidStep(note = 3, gate = true))
        fun whole(where: String) {
            val n = compose.onNodeWithTag("acid_generate").fetchSemanticsNode()
            assertEquals("the whole button, $where", n.size.height.toFloat(), n.boundsInRoot.height, 1f)
            assertEquals("its whole width, $where", n.size.width.toFloat(), n.boundsInRoot.width, 1f)
        }
        whole("at the top")
        shot("top")
        compose.onNodeWithTag("acid_step_15").performScrollTo()
        whole("at the last step")
        compose.onNodeWithTag("acid_root").performScrollTo()
        whole("at the base note")
        compose.onNodeWithTag("acid").performTouchInput { repeat(4) { down(bottomCenter.copy(y = height * 0.9f)); moveBy(androidx.compose.ui.geometry.Offset(0f, -height * 0.7f), 200); up() } }
        compose.waitForIdle()
        whole("at the sound's knobs")
        shot("bottom")
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp")
    fun theGeneratorStaysInSightOnAPhone() = theGeneratorStaysInSight()

    @Test
    @Config(qualifiers = "w780dp-h330dp-land")
    fun theGeneratorStaysInSightLyingDown() = theGeneratorStaysInSight()

    @Test
    @Config(qualifiers = "w1000dp-h560dp-land")
    fun theGeneratorStaysInSightOnATablet() = theGeneratorStaysInSight()

    @get:Rule
    val named = org.junit.rules.TestName()

    /** The whole screen, kept only when C18T_48_SHOTS names a folder (to look at, never a reference). */
    private fun shot(name: String = "") {
        val dir = System.getenv("C18T_48_SHOTS") ?: return
        File(dir, "${named.methodName}-$name.png").outputStream().use { compose.onRoot().captureToImage().asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
}
