package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.analysis.TunerView
import com.pocketstudio.app.mixer.BASIC_STRIPS
import com.pocketstudio.app.mixer.Console
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.app.synth.NotesUi
import com.pocketstudio.app.synth.PianoRollActions
import com.pocketstudio.app.synth.SynthActions
import com.pocketstudio.app.synth.SynthScreen
import com.pocketstudio.model.Channel
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Tour 10, lot T10-PLACE part 2: room on tablets, the synth's Back, a Turkish word. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour10Place2Test {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @After fun french() { I18n.lang = Lang.FR }

    /** MISC-24: « En turc, "Tuner" est traduit. » (the tab and the tools' card say tr("Accordeur")). */
    @Test
    fun theTunerIsSaidInTurkish() {
        I18n.lang = Lang.TR
        assertNotEquals("Tuner", tr("Accordeur"))
    }

    /** F131: « Dans le synthé, Retour ferme d'abord la vue Notes ouverte avant de quitter l'écran. » */
    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun backClosesTheNotesViewFirst() {
        var left = 0
        compose.setContent {
            PocketStudioTheme {
                BackHandler { left++ }
                SynthScreen(
                    Project().synth, 4, SynthActions(), startWithNotes = true,
                    notes = NotesUi(NoteClip(steps = 16), emptyList(), playStep = -1, actions = PianoRollActions()),
                )
            }
        }
        compose.onNodeWithText("Notes").assertIsSelected()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertEquals("the first Back closes the Notes view, the screen stays", 0, left)
        compose.onNodeWithText("Clavier").assertIsSelected()
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertEquals("the second Back leaves the screen", 1, left)
    }

    /** T8: « Sur tablette, les tranches du mixeur occupent la largeur. » */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-xhdpi")
    fun theStripsSpanTheConsoleOnATablet() {
        compose.setContent {
            PocketStudioTheme {
                Console(BASIC_STRIPS, List(5) { Channel() }, { FloatArray(5) }, MixerActions(), emptyMap(), {}, {})
            }
        }
        val console = compose.onNodeWithTag("console").getUnclippedBoundsInRoot()
        val first = compose.onNodeWithTag("strip_0").getUnclippedBoundsInRoot()
        val last = compose.onNodeWithTag("strip_3").getUnclippedBoundsInRoot()
        val used = last.right - first.left
        val width = console.right - console.left
        assertTrue("the strips span $used of the console's $width", used > width * 0.8f)
    }

    /** T8, review: a phone keeps its strips as they were (the growth is for tablets only). */
    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun aPhoneKeepsItsStrips() {
        compose.setContent {
            PocketStudioTheme {
                Console(BASIC_STRIPS, List(5) { Channel() }, { FloatArray(5) }, MixerActions(), emptyMap(), {}, {})
            }
        }
        val s = compose.onNodeWithTag("strip_0").getUnclippedBoundsInRoot()
        // The tagged part is the strip less its inner margins: at most its own width, never grown.
        assertTrue("strip ${s.right - s.left} wide on a phone", (s.right - s.left).value <= com.pocketstudio.app.mixer.CONSOLE_STRIP_W.value)
    }

    /** F131, review: under a full-screen layer (backOn = false), Back is not taken by the hidden synth. */
    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun aCoveredSynthLeavesBackAlone() {
        var left = 0
        compose.setContent {
            PocketStudioTheme {
                BackHandler { left++ }
                SynthScreen(
                    Project().synth, 4, SynthActions(), startWithNotes = true, backOn = false,
                    notes = NotesUi(NoteClip(steps = 16), emptyList(), playStep = -1, actions = PianoRollActions()),
                )
            }
        }
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
        assertEquals(1, left)
    }

    /** T10: « En paysage sur tablette, l'accordeur occupe l'écran » (centred in the height, not one card at the top). */
    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-xhdpi")
    fun theTunerIsCentredLyingDownOnATablet() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize().testTag("page")) { TunerView(reading = null, micOk = true, englishNotes = false) }
            }
        }
        val page = compose.onNodeWithTag("page").getUnclippedBoundsInRoot()
        val title = compose.onNodeWithText("Joue ou chante une note près de l'appareil.").getUnclippedBoundsInRoot()
        assertTrue("the tuner's prompt at ${title.top} on a page ${page.bottom} high", title.top > page.bottom * 0.2f)
    }

    /**
     * mo30 (Plaits): « Le curseur Déclin de Plaits a une seule poignée. » Not in the app: the capture's own frame
     * (1500 dp high) was shorter than the panel, so the sliders below « Déclin » were squeezed onto it. Each slider
     * of the panel sits on its own line when the panel has its room (as in the app, where it scrolls).
     */
    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun eachPlaitsSliderHasItsOwnLine() {
        compose.setContent {
            PocketStudioTheme {
                androidx.compose.foundation.layout.Column(
                    Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(12.dp),
                ) {
                    com.pocketstudio.app.instruments.InstrumentPanel(
                        com.pocketstudio.app.instruments.InstrumentUi(
                            com.pocketstudio.app.rhythm.LibraryState.Missing, null,
                            synthEngine = 1, plaits = com.pocketstudio.model.PlaitsPatch(model = 2, timbre = 0.7f),
                        ),
                    )
                }
            }
        }
        val tops = com.pocketstudio.model.PlaitsPatch.PARAMS.indices.map { i ->
            compose.onNodeWithTag("plaits_param_${i + 1}", useUnmergedTree = true).getUnclippedBoundsInRoot().top
        }
        assertEquals("one line per slider: $tops", tops.size, tops.distinct().size)
        assertEquals("in order: $tops", tops.sorted(), tops)
    }
}
