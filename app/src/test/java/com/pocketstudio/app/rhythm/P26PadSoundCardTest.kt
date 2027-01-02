package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot P-26, C18-rythme-444: « Je tiens un pad au son importé alors qu'un autre est choisi : ses curseurs règlent bien le
 * pad tenu, et « Importer », « Micro », « .zip », « Dossier », « Découper en tranches » et « Revenir au son… »
 * n'agissent jamais sur l'autre pad. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class P26PadSoundCardTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    /** The pad chosen, as the app keeps it. */
    private var selected by mutableIntStateOf(0)

    /** What each action did, with the pad it acted on (the chosen one, as in the app). */
    private val done = mutableListOf<String>()

    private fun on(what: String): () -> Unit = { done += "$what on $selected" }

    private fun card(simple: Boolean = false) {
        val project = Project(drums = DrumPattern().withSample(0, PadSample("b.wav", "Boucle")).withSample(3, PadSample("b.wav", "Autre")))
        val info = SampleInfo(2.0, FloatArray(4096) { if (it % 2 == 0) -0.5f else 0.5f })
        compose.setContent {
            PocketStudioTheme {
                PadSoundCard(
                    project, selected, PadSoundUi(mapOf("b.wav" to info)),
                    RhythmActions(
                        selectPad = { selected = it },
                        importSample = on("import_sample"), startRecording = on("record_sample"),
                        importZip = on("import_zip"), importFolder = on("import_folder"),
                        openSlicer = on("open_slicer"), removeSample = on("remove_sample"), openLibrary = on("open_library"),
                        keepInLibrary = on("pad_keep_library"), toKeyboard = on("pad_to_keyboard"), openPadEffects = on("pad_effects"),
                        resampleSong = { bars -> done += "resample $bars on $selected" },
                        editSample = { _, _ -> done += "edit on $selected" },
                    ),
                    simple = simple,
                )
            }
        }
    }

    /** A finger down on [tag], pad 3 played by another one meanwhile, the finger lifted. */
    private fun heldThenTouched(tag: String): String {
        selected = 0
        done.clear()
        compose.waitForIdle()
        val node = compose.onNodeWithTag(tag)
        node.performTouchInput { down(center) }
        selected = 3
        compose.waitForIdle()
        node.performTouchInput { up() }
        compose.waitForIdle()
        return done.toString()
    }

    /** Every button of the card acts on the pad held. */
    @Test
    fun aButtonHeldActsOnItsOwnPad() {
        card()
        compose.onNodeWithTag("edit_sample").performClick()
        compose.waitForIdle()
        val tags = listOf("import_sample", "record_sample", "import_zip", "import_folder", "open_slicer", "open_library", "pad_keep_library",
            "pad_to_keyboard", "pad_effects")
        assertEquals(tags.map { "[$it on 0]" }, tags.map { heldThenTouched(it) })
    }

    /** « Revenir au son… » too. */
    @Test
    fun goingBackToTheKitsSoundIsForThePadHeld() {
        card(simple = true)
        assertEquals("[remove_sample on 0]", heldThenTouched("remove_sample"))
    }

    /** A slider of the sound held while another pad is played sets the pad held. */
    @Test
    fun aSliderHeldSetsItsOwnPad() {
        card()
        compose.onNodeWithTag("edit_sample").performClick()
        compose.waitForIdle()
        selected = 0
        done.clear()
        val slider = compose.onNodeWithContentDescription("Hauteur")
        slider.performTouchInput { down(center) }
        selected = 3
        compose.waitForIdle()
        done.clear()
        slider.performTouchInput { moveBy(androidx.compose.ui.geometry.Offset(width / 4f, 0f)); up() }
        compose.waitForIdle()
        assertEquals("[edit on 0]", done.distinct().toString())
    }

    /** « Capturer tout le morceau » asks first: the question is for the pad held too. */
    @Test
    fun theWholeSongIsCapturedOnThePadHeld() {
        card()
        compose.onNodeWithTag("edit_sample").performClick()
        compose.waitForIdle()
        heldThenTouched("resample_2")
        compose.onNodeWithTag("resample_confirm").performClick()
        compose.waitForIdle()
        assertEquals("[resample 2 on 0]", done.toString())
    }
}
