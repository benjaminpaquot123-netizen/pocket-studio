package com.pocketstudio.app.padlive

import androidx.activity.ComponentActivity
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.espresso.Espresso
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.ui.Palettes
import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot REP-DEMO: a Live pad's choice of a sound does as the library does (V1-104, V2-070, V2-142). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepDemoPadPickTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private val pad = 1

    @After
    fun back() {
        h.finish()
        com.pocketstudio.engine.NativeEngine.sink = null
    }

    /** The chooser of pad 2, empty, open on a family's first folder. */
    private fun choose(kind: String? = null) {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        java.io.File(app.filesDir, "mysounds").deleteRecursively()
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        h.start(launchChoice = true) { session.edit { com.pocketstudio.model.PadLive.newProject() } }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        assertTrue("Pad Live opens", shell.reached(30_000) { shell.has("padlive_more") })
        assertTrue("the pads are ready", shell.reached(30_000) { !h.vm.liveStarting.value })
        compose.runOnIdle { h.vm.clearLive(pad) }
        assertTrue("the pad is empty", shell.reached(5_000) { h.vm.project.value.live.at(pad) == null })
        shell.tap("padlive_pad_$pad")
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        kind?.let { shell.tap("padlive_pick_kind_$it") }
        shell.idle(300)
    }

    /** How many folders the chooser lists. */
    private fun folders(): Int = compose.onAllNodes(
        androidx.compose.ui.test.SemanticsMatcher("a folder") { n ->
            n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag).orEmpty().startsWith("padlive_pick_folder_")
        },
        useUnmergedTree = true,
    ).fetchSemanticsNodes().size

    /** « Dans le choix d'un son pour un pad du Live, Retour remonte du dossier à la liste des dossiers. » */
    @Test
    fun backGoesUpFromTheFolderToTheFolders() {
        choose("kick")
        assertTrue("setup: a folder is open", shell.has("padlive_pick_back"))
        Espresso.pressBackUnconditionally()
        shell.idle(300)
        assertTrue("the chooser stays open", shell.has("padlive_pick"))
        assertTrue("the folders are listed", folders() > 0 && !shell.has("padlive_pick_back"))
        Espresso.pressBackUnconditionally()
        shell.idle(300)
        assertTrue("one more closes it", !shell.has("padlive_pick"))
    }

    /** « Pour le pad … » se lit en sous-titre, en couleur, comme dans la bibliothèque. */
    @Test
    fun thePadAimedAtIsAColouredSubtitle() {
        choose()
        assertTrue("« Pour le pad … » is there", shell.has("padlive_pick_target"))
        val node = compose.onNodeWithTag("padlive_pick_target", useUnmergedTree = true).fetchSemanticsNode()
        val said = shell.textOf("padlive_pick_target")
        assertTrue("it says « Pour … »: $said", said.startsWith("Pour "))
        val layouts = mutableListOf<TextLayoutResult>()
        node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
        assertEquals("in the library's colour", Palettes.Studio.accent.toArgb(), layouts.first().layoutInput.style.color.toArgb())
    }

    /** « Favoris dans d'autres familles : … » y est dit aussi. */
    @Test
    fun favouritesOfOtherFamiliesAreTold() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        // The kit's own snare: never among the basses.
        val snare = com.pocketstudio.app.library.SoundRef.Kit(StarterWizard.Role.entries.first { it.packKind == "snare" }.builtIn.first())
        val library = com.pocketstudio.app.library.SoundLibraryViewModel(app)
        val key = com.pocketstudio.app.library.keyOf(snare)!!
        if (key !in library.favorites.value) library.toggleFavorite(snare)
        assertTrue("setup: a favourite kept", key in library.favorites.value)
        choose("bass")
        if (shell.has("padlive_pick_back")) shell.tap("padlive_pick_back")
        shell.idle(300)
        assertTrue("setup: not among the basses", !shell.has("padlive_pick_favorites"))
        assertTrue("the other families are told", shell.has("padlive_pick_favorites_elsewhere"))
        assertEquals("Favoris dans d'autres familles : Caisses claires.", shell.textOf("padlive_pick_favorites_elsewhere"))
    }
}
