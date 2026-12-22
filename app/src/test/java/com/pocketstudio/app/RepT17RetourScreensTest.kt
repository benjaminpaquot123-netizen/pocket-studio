package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-T17-RETOUR: the list of the screens, walked. One line per way: what is touched one after the other, then
 * where each Retour of the phone must lead (« la règle du retour », docs/audits/ultra/tri-tour17/TRI.md).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class RepT17RetourScreensTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun end() = h.finish()

    private fun settle() = repeat(6) { shell.idle(100) }

    /** « @tab » : that tab of the bar is the chosen one; else the tag is on the screen. */
    private fun on(tag: String) = shell.reached(3_000) {
        (if (tag.startsWith("@")) chosen(tag.drop(1)) else shell.has(tag)) && (tag == "launch" || !shell.has("launch"))
    }

    private fun chosen(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes()
        .any { it.config.getOrNull(SemanticsProperties.Selected) == true }

    /** Walks [ways], home and « Continuer » between two; every wrong Retour is told, not only the first. */
    private fun walk(ways: List<Pair<List<String>, List<String>>>) {
        val wrong = mutableListOf<String>()
        ways.forEach { (touched, back) ->
            touched.forEach { name ->
                val tag = if (name == "⋯") compose.oneMore() else name
                check(shell.reached(10_000) { shell.has(tag) }) { "mise en place : « $tag » absent sur le chemin $touched" }
                shell.tap(tag)
                settle()
            }
            for (want in back) {
                compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
                settle()
                if (!on(want)) { wrong += "$touched : le retour ne rend pas « $want »"; break }
            }
            if (!shell.has("launch")) {
                repeat(6) { if (!shell.has("launch")) { compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }; settle() } }
                check(shell.has("launch")) { "aucun retour ne mène à l'accueil après $touched" }
            }
            shell.tap("launch_continue")
            settle()
        }
        assertEquals("retours qui ne suivent pas la règle", emptyList<String>(), wrong)
    }

    private val toolPages = listOf("Aide", "Reglages", "Recette", "Midi", "Fond", "Latence", "Son")

    @Test
    fun everyScreenOfTheProGivesBackWhereItWasOpened() {
        h.start()
        walk(
            // The tabs of the bar: home at once.
            listOf("Sons", "Structure", "Mix").map { listOf("tab_$it") to listOf("launch") } +
                // Every page of Plus: Plus, then the tab before it, then home.
                toolPages.map { listOf("tab_Mix", "tab_Plus", "tool_$it") to listOf("tool_Recette", "@tab_Mix", "launch") } +
                // Réglages' own ways to the sound's pages (T17-72): Réglages, Plus.
                listOf("Midi", "Fond", "Latence", "Son").map { listOf("tab_Plus", "tool_Reglages", "settings_page_$it") to listOf("settings_page_$it", "tool_Recette") },
        )
    }

    @Test
    fun everyScreenOfTheModeSimpleGivesBackWhereItWasOpened() {
        h.start(simple = true)
        walk(
            listOf("Rythme", "Clavier", "Mix", "Envoyer").map { listOf("tab_simple_$it") to listOf("launch") } +
                listOf("Midi", "Fond", "Latence", "Son").map { listOf("⋯", "tool_Reglages", "settings_page_$it") to listOf("settings_page_$it", "tool_Recette") } +
                listOf("Aide", "Reglages", "Recette").map { listOf("tab_simple_Rythme", "⋯", "tool_$it") to listOf("tool_Recette", "@tab_simple_Rythme", "launch") } +
                listOf(
                    listOf("tab_simple_Morceau", "⋯", "plus_voice") to listOf("plus_voice", "@tab_simple_Morceau", "launch"),
                    // N7a, the owner's choice: the Remix goes back to the song.
                    listOf("⋯", "plus_remix") to listOf("@tab_simple_Morceau", "launch"),
                ),
        )
    }
}
