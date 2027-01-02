package com.pocketstudio.app.ui

import android.app.Application
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.settings.guidePages
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.switchScene
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot P-58: what the bars and the Guide write is where the touch leads. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp")
class P58WordsTest {
    @get:Rule
    val compose = createComposeRule()

    @Before @After
    fun french() { I18n.lang = Lang.FR; I18n.everyday = false }

    /** S-retour-1: « Le bouton « ← » dit où il me ramène vraiment (Mix, Rythme, Synthé, Envoyer, Timeline). » */
    @Test
    fun theWayBackNamesItsScreen() {
        assertEquals("Mix", Place(AppTab.Mixeur).label)
        assertEquals("Rythme", Place(AppTab.Rythme).label)
        assertEquals("Synthé", Place(AppTab.Synthe).label)
        assertEquals("Partager", Place(AppTab.Envoyer).label)
        assertEquals("Ligne du temps", Place(AppTab.Morceau, timeline = true).label)
        assertEquals("Clavier", Place(AppTab.Synthe, simple = true).label)
        assertEquals("Mix", Place(AppTab.Mixeur, simple = true).label)
        assertEquals("Mon morceau", Place(AppTab.Morceau).label)
    }

    /** S-planche-1 (T12-86): « Le Guide écrit le vrai chemin des sons du mode où je suis. » */
    @Test
    fun theGuideWritesThePathOfTheMode() {
        for (l in Lang.entries) {
            I18n.lang = l
            val drums = "${Space.Sons.label} › ${tr("Batterie")}"
            fun says(simple: Boolean) = guidePages(simple).any { p -> p.lines.any { drums in it } }
            assertTrue("${l.code}, full mode: « $drums » is not written", says(simple = false))
            assertFalse("${l.code}, simple mode: « $drums » is no path there", says(simple = true))
            val rhythm = SimpleTab.Rythme.label
            assertTrue("${l.code}, simple mode: « $rhythm » is not written", guidePages(true).last().lines.first().contains(rhythm))
        }
    }

    private fun strip(playsScene: Boolean): List<String> {
        val app: Application = ApplicationProvider.getApplicationContext()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit {
            it.copy(
                scenes = listOf(Scene("A", DrumPattern(), label = "Intro"), Scene("B", DrumPattern(), label = "Refrain")),
                song = listOf(SongPart(0), SongPart(1)),
            ).sanitized().switchScene(1)
        }
        compose.setContent { PocketStudioTheme { PositionStrip(vm, tempoOpen = false, setTempoOpen = {}, showTempo = false, playsScene = playsScene) } }
        compose.waitForIdle()
        return compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { n -> n.config[SemanticsProperties.Text].map { it.text } }
    }

    /** N-tuto4-2: « Page Live, musique arrêtée : « départ » nomme la partie que ▶ de cette page va jouer. » */
    @Test
    fun theLivePageNamesThePartItsButtonPlays() {
        val said = strip(playsScene = true)
        assertTrue("$said", said.any { "Refrain" in it })
        assertFalse("$said", said.any { "Intro" in it })
    }

    @Test
    fun control_elsewhereTheSongsStartIsNamed() {
        val said = strip(playsScene = false)
        assertTrue("$said", said.any { "Intro" in it })
    }
}
