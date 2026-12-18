package com.pocketstudio.app.tuto

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Note
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * L30-TUTO-3, SEA-44 (tour 9, t9-21 #124: Italian, the piano roll in sight, « Il basso » 5/15 done): the green
 * « Bravo, capitolo finito! » box was cut at its bottom, its words hidden behind « Continua a leggere ».
 * Acceptance: « Quand je finis un chapitre, le message « Bravo » se lit en entier. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class L30Tuto3BravoItalianTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() { TutoHints.reset(); I18n.lang = Lang.FR }

    private fun nodes(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()

    @Test
    fun chapterBravoIsWholeWithTheRollInSight() {
        val level = TutoLevel.Facile
        val chapters = TutoCourse.of("dnb")!!.chaptersFor(level)
        val c = chapters.indexOfFirst { it.id == "bass" }
        val last = chapters[c].steps.lastIndex
        val ui = TutoUi(TutoProgress("dnb", level, current = chapters[c].steps[last].id, done = chapters[c].steps.map { it.id }.toSet()),
            chapters, c, last, open = true, bravo = true)
        var lang by mutableStateOf(Lang.IT)
        var scale by mutableStateOf(1f)
        var room by mutableStateOf(480.dp)
        var roll by mutableStateOf(true)
        compose.setContent {
            val d = LocalDensity.current
            key(lang, scale, room, roll) {
                I18n.lang = lang
                TutoHints.rollInSight = roll
                TutoHints.notes = if (roll) 0 to listOf(Note(start = 0, length = 96, pitch = 41)) else null
                CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                    PocketStudioTheme {
                        TutoPanel(ui, canShow = true, actions = TutoActions(), reducedMotion = true, mine = true,
                            ceiling = room - TUTO_SCREEN_LEAST * scale, room = room)
                    }
                }
            }
        }
        val faults = ArrayList<String>()
        for (l in listOf(Lang.IT, Lang.FR, Lang.DE)) for (s in listOf(1f, 1.3f)) for (r in listOf(440.dp, 520.dp, 600.dp)) for (g in listOf(true, false)) {
            lang = l; scale = s; room = r; roll = g
            compose.waitForIdle()
            val id = "${l.code} ${(s * 100).toInt()} % room ${r.value.toInt()}${if (g) " roll" else ""}"
            val banner = nodes("tuto_bravo").firstOrNull()
            if (banner == null) { faults += "$id: no « Bravo »"; continue }
            if (banner.boundsInRoot.height < banner.size.height - 1f) faults += "$id: « Bravo » seen ${banner.boundsInRoot.height.toInt()} of ${banner.size.height} px"
            if (nodes("tuto_text_more").isNotEmpty()) faults += "$id: « Lire la suite » over « Bravo »"
            if (nodes("tuto_text_cut").isNotEmpty()) faults += "$id: « … » on « Bravo »"
        }
        assertTrue("${faults.size} faults:\n" + faults.joinToString("\n"), faults.isEmpty())
    }
}
