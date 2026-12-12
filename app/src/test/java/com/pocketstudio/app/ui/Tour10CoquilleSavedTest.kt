package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 10, F107 (tour 9 sorting): « Le nom du projet et « Enregistré » tiennent dans la barre. » The studio in the Mode
 * avancé, 8 parts, the project saved, 360 dp at 130 % and 200 %: the project's name is drawn whole (not « Mon … ») and
 * the word « Sauvegardé » is there with it, whole too.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class Tour10CoquilleSavedTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun RhythmViewModel.eightParts() {
        songWithTracks()
        for (i in 3 until 8) {
            selectScene(i - 1)
            duplicateScene()
            renameScene(i, "Partie $i")
            addSongPart(i)
        }
        selectScene(0)
    }

    /** Text nodes of the top bar (its rows and the name's own line), with their layout. */
    private fun shown(): List<Pair<String, TextLayoutResult?>> = listOf("top_projects", "top_project_line").flatMap { tag ->
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().flatMap { root ->
            fun walk(n: androidx.compose.ui.semantics.SemanticsNode): List<androidx.compose.ui.semantics.SemanticsNode> = listOf(n) + n.children.flatMap(::walk)
            walk(root).mapNotNull { n ->
                val text = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: return@mapNotNull null
                val layouts = mutableListOf<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
                text to layouts.firstOrNull()
            }
        }
    }

    private fun check(scale: Float, shot: String) {
        h.start(simple = false, scale = scale, build = { eightParts() })
        kotlinx.coroutines.runBlocking { h.vm.flushNow() }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/tour10-L4/$shot.png")
        val texts = shown()
        val name = com.pocketstudio.model.DefaultNames.shown(h.vm.project.value.name)
        println("F107($shot): name « $name », bar ${texts.map { (t, l) -> "$t${if (l?.hasVisualOverflow == true) " (cut)" else ""}" }}")
        val n = texts.firstOrNull { it.first == name }
        assertTrue("the name « $name » in the bar: $texts", n != null)
        assertTrue("the name drawn whole: « $name »", n!!.second?.hasVisualOverflow == false)
        val s = texts.firstOrNull { it.first == "Sauvegardé" }
        assertTrue("« Sauvegardé » said with it: ${texts.map { it.first }}", s != null)
        assertTrue("« Sauvegardé » drawn whole", s!!.second?.hasVisualOverflow == false)
    }

    @Test
    fun nameAndSavedFitAt130() = check(1.3f, "f107_saved_130")

    @Test
    fun nameAndSavedFitAt200() = check(2f, "f107_saved_200")
}
