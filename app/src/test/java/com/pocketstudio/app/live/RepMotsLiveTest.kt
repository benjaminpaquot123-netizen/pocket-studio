package com.pocketstudio.app.live

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.app.ui.splitLabels
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CMA-100 and CMA-101: « Acid 303 » in the Live's rail and the song's column title, read whole on a phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepMotsLiveTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val song = acidTechnoSong()

    private fun everyLanguage(project: Project, fontScale: Float, taille: Float, look: (Lang) -> List<String>): List<String> {
        if (fontScale != 1f) RuntimeEnvironment.setFontScale(fontScale)
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(taille) { PocketStudioTheme { LiveScreen(LiveScreenUi(project, LiveState.on(0), clock = 468, playing = true), LiveActions()) } }
                }
            }
        }
        return Lang.entries.flatMap { l ->
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            look(l).map { "${l.code}: $it" }
        }
    }

    private fun rail(fontScale: Float, taille: Float = 1f) {
        val problems = everyLanguage(song, fontScale, taille) {
            if (compose.onAllNodesWithTag("live_panel_rail").fetchSemanticsNodes().isEmpty()) {
                compose.onNodeWithTag("live_panel_fold").performClick()
                compose.waitForIdle()
            }
            val rail = compose.onNodeWithTag("live_panel_rail").getUnclippedBoundsInRoot()
            val tabs = LivePanelTab.entries.filter { it != LivePanelTab.Briques }.mapNotNull { t ->
                val b = compose.onNodeWithTag("live_rail_${t.name}").getUnclippedBoundsInRoot()
                if (b.bottom > rail.bottom + 1.dp) "${t.name} ends at ${b.bottom}, the rail at ${rail.bottom}" else null
            }
            CutWords.under(compose, "live_panel_rail").map { it.toString() } + splitLabels(compose, "live_panel_rail") + tabs
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** CMA-100: « Dans le rail du Live, je lis « Acid 303 » en entier, à 100 et à 200 %, téléphone. » */
    @Test @Config(qualifiers = "w780dp-h360dp-land-xxhdpi") fun theRailIsWhole() = rail(1f)

    @Test @Config(qualifiers = "w780dp-h360dp-land-xxhdpi") fun theRailIsWholeAt200() = rail(2f)

    @Test @Config(qualifiers = "w780dp-h360dp-land-xxhdpi") fun theRailIsWholeAtTaille130() = rail(1f, 1.3f)

    private fun songColumn(name: String, fontScale: Float) {
        val project = Project(scenes = song.scenes, remix = Remix(setId = "x", name = name)).addTrack("Basse")!!.addAudioTrack("Voix")!!
        val problems = everyLanguage(project, fontScale, 1f) {
            CutWords.under(compose, "live_screen").filter { c -> c.tags.any { it.startsWith("live_col_name_") } }.map { it.toString() }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    /** CMA-101: « Le titre de la colonne de ma chanson se lit en entier dans le Live (360 dp). » */
    @Test fun theSongsColumnIsNamedWhole() = songColumn("Les nuits d'été à Marseille", 1f)

    @Test fun theSongsColumnIsNamedWholeAt130() = songColumn("Les nuits d'été à Marseille", 1.3f)
}
