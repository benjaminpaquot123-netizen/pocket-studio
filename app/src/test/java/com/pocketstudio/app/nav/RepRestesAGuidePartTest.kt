package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.learn.SpotChecks
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuidePageText
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.songSections
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * T12-20-SUITE: « Quand le Guide m'envoie toucher une partie et que toutes sont rangées sous des lignes « Intro ×2 », c'est la
 * première ligne de partie qui s'allume, pas « Ajouter » ni une partie loin plus bas. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepRestesAGuidePartTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() {
        SpotChecks.log = null
        h.finish()
    }

    private fun made(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
    }

    /** « Le reste » › the parts' card › its button, on a [style] song: the place that lights up is [expected], whole on the screen. */
    private fun lit(style: String, simple: Boolean, expected: String) {
        val song = GuideStart.begin(made(style).copy(name = style), GuideStart.FIRST, listOf(
            GuidePageText("Un", listOf("Intro.")), GuidePageText("Deux", listOf("Drop.")), GuidePageText("Trois", listOf("Outro.")),
        ))
        h.start(simple = simple, lang = Lang.FR) { session.edit { song } }
        assertTrue("the Guide opens on its first card", shell.reached(30_000) { shell.has("guide_card_start.ready") })
        if (!shell.has("guide_stage_-1") && !shell.has("guide_item_start.arrange")) shell.tap("guide_further_toggle")
        if (!shell.has("guide_item_start.arrange")) shell.tap("guide_stage_-1")
        shell.tap("guide_item_start.arrange")
        assertTrue("the card", shell.reached(5_000) { shell.has("guide_card_start.arrange") })
        shell.idle(600)
        val log = mutableListOf<Pair<List<String>, String?>>()
        SpotChecks.log = log
        shell.tap("guide_open_parts")
        assertTrue("the bubble shows", shell.reached(5_000) { shell.has("guide_spot") })
        shell.idle(1_500)
        compose.onRoot().captureRoboImage("screenshots/rep-restes-a/part_${style}_$simple.png")
        val wanted = log.lastOrNull()?.first ?: throw AssertionError("the Guide looked for nothing")
        assertEquals("what lights up for « touche une partie »", expected, wanted.firstOrNull { shell.has(it) })
        assertEquals("it cannot be seen", null, log.last().second)
        val line = Tour6Shell.whole(shell.nodes().first { Tour6Shell.tagOf(it) == expected })
        val root = shell.nodes().first().boundsInRoot
        assertTrue("$line is off the screen $root", line.top >= root.top && line.bottom <= root.bottom)
        for (over in listOf("guide_spot", "guide_bar", "thumb_bar")) {
            shell.bounds(over)?.let { assertFalse("$over $it is over the part $line", it.overlaps(line)) }
        }
        assertTrue("no ring over the page", shell.has("mission_overlay"))
    }

    /** Detroit: every part has several pieces, all folded. */
    @Test
    fun withEveryPartFoldedTheFirstLineIsLit() {
        assertTrue(made("detroit").songSections().all { it.count() > 1 })
        lit("detroit", simple = true, expected = "song_section_open_0")
    }

    @Test
    fun inTheFullAppToo() = lit("detroit", simple = false, expected = "song_section_open_0")

    /** Techno: only the song's last two parts stand alone, far under the first. */
    @Test
    fun aPartAloneFarBelowIsNotTheOneLit() = lit("techno", simple = true, expected = "song_section_open_0")
}
