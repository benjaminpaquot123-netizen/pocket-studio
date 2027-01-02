package com.pocketstudio.app.record

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Help
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-T17-MIX, T17-24: the record bar is as tall before my first note as once there is something to keep, on every
 * page that has it, at each width and text size: what lies under it never goes down under the finger.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w480dp-h900dp-xhdpi")
class RepT17MixBarHeightTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun back() { I18n.lang = Lang.FR }

    private data class Case(val label: String, val compact: Boolean, val width: Int, val scale: Float, val help: Boolean, val lang: Lang)

    @Test
    fun theBarIsAsTallOnceThereIsSomethingToKeep() {
        // The 303's button was renamed (REP-T17-ANNULER) and the old words leave the catalogues: the ones translated now, or
        // German and English would be measured in French.
        val turns = listOf("Enregistrer les mouvements de réglage", "Enregistrer les boutons").first { it in I18n.table(Lang.DE) }
        val pages = listOf("Enregistrer ma mélodie" to false, "Enregistrer ma mélodie" to true, turns to false, "Enregistrer mes pads" to true)
        for (lang in listOf(Lang.DE, Lang.EN)) assertEquals("not translated in $lang", emptyList<String>(), pages.map { it.first }.filter { it !in I18n.table(lang) })
        val cases = listOf(Lang.FR, Lang.DE, Lang.EN).flatMap { lang ->
            pages.flatMap { (label, compact) ->
                listOf(320, 336, 387, 411).flatMap { w -> listOf(1f, 1.3f, 2f).flatMap { s -> listOf(true, false).map { Case(label, compact, w, s, it, lang) } } }
            }
        }
        var case by mutableStateOf(cases[0])
        var keep by mutableStateOf(false)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, case.scale)) {
                PocketStudioTheme {
                    key(case) {
                        Column(Modifier.width(case.width.dp).testTag("bar_box")) {
                            RecordBar(RecordBarUi(null, tr(case.label), canKeepPlayed = keep, help = if (case.help) Help("?", "?") else null), RecordBarActions(), compact = case.compact)
                        }
                    }
                }
            }
        }
        val grew = ArrayList<String>()
        for (c in cases) {
            I18n.lang = c.lang
            keep = false
            case = c
            compose.waitForIdle()
            fun tall() = compose.onNodeWithTag("bar_box").getUnclippedBoundsInRoot().let { (it.bottom - it.top).value }
            val before = tall()
            val start = compose.onNodeWithTag("record_start").getUnclippedBoundsInRoot()
            keep = true
            compose.waitForIdle()
            if (kotlin.math.abs(tall() - before) > 0.5f || start != compose.onNodeWithTag("record_start").getUnclippedBoundsInRoot()) grew += "$c: $before -> ${tall()}"
        }

        assertEquals("${grew.size} of ${cases.size} move: ${grew.take(5)}", 0, grew.size)
    }

    /**
     * Fresh review, n° 5: « ● Enregistrer » touched, the keys never rise (the bar is not shorter than it was), and from the
     * count-in to my first note of the take the bar keeps one height.
     */
    @Test
    fun theTakeKeepsTheBarsHeightFromTheCountInToMyFirstNote() {
        var width by mutableStateOf(336)
        var scale by mutableStateOf(1f)
        var take by mutableStateOf<NoteTakeUi?>(null)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, scale)) {
                PocketStudioTheme {
                    key(width, scale) {
                        Column(Modifier.width(width.dp).testTag("bar_box")) {
                            RecordBar(RecordBarUi(take, tr("Enregistrer ma mélodie"), counter = { "Couplet · mes. 5/16" }), RecordBarActions())
                        }
                    }
                }
            }
        }
        fun tall() = compose.onNodeWithTag("bar_box").getUnclippedBoundsInRoot().let { it.bottom - it.top }
        val moved = ArrayList<String>()
        for (w in listOf(336, 387, 411)) for (s in listOf(1f, 1.3f)) {
            take = null
            width = w
            scale = s
            compose.waitForIdle()
            val idle = tall()
            take = NoteTakeUi(TakeSource.entries.first(), TakePhase.COUNT_IN, beatsLeft = 4)
            compose.waitForIdle()
            val count = tall()
            take = NoteTakeUi(TakeSource.entries.first(), TakePhase.RECORDING)
            compose.waitForIdle()
            val empty = tall()
            take = NoteTakeUi(TakeSource.entries.first(), TakePhase.RECORDING, notes = 1)
            compose.waitForIdle()
            val note = tall()
            if (count < idle || count != empty || empty != note) moved += "$w dp × $s: idle $idle, count-in $count, take $empty, first note $note"
        }
        assertEquals(emptyList<String>(), moved)
    }

    /** Second reading, n° 9: the phone turned during a take, the bar is not left as tall as the upright one was. */
    @Test
    fun thePhoneTurnedTheBarTakesItsOwnHeight() {
        var wide by mutableStateOf(true)
        var fresh by mutableStateOf(0)
        var take by mutableStateOf<NoteTakeUi?>(NoteTakeUi(TakeSource.entries.first(), TakePhase.RECORDING))
        compose.setContent {
            val turned = android.content.res.Configuration(androidx.compose.ui.platform.LocalConfiguration.current).apply { screenWidthDp = if (wide) 890 else 360 }
            CompositionLocalProvider(androidx.compose.ui.platform.LocalConfiguration provides turned) {
                PocketStudioTheme {
                    key(fresh) {
                        Column(Modifier.width(if (wide) 470.dp else 336.dp).testTag("bar_box")) {
                            RecordBar(RecordBarUi(take, tr("Enregistrer ma mélodie")), RecordBarActions())
                        }
                    }
                }
            }
        }
        fun tall() = compose.onNodeWithTag("bar_box").getUnclippedBoundsInRoot().let { it.bottom - it.top }
        compose.waitForIdle()
        val own = tall()
        val recording = take
        take = null
        wide = false
        fresh = 1
        compose.waitForIdle()
        take = recording
        compose.waitForIdle()
        wide = true
        compose.waitForIdle()
        assertEquals(own, tall())
    }

    /**
     * BenchTour1Test (a phone of 392 x 852): the place of « Garder ce que je viens de jouer », always kept, pushed the notes
     * of « Clavier » down under the tabs. On that phone the bar keeps its one line, before and after my first note.
     */
    @Test
    @Config(qualifiers = "w392dp-h852dp-hdpi")
    fun onATallPhoneTheBarTakesOneLineFromTheNotes() {
        var played by mutableStateOf(false)
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.width(360.dp).testTag("bar_box")) {
                    RecordBar(RecordBarUi(null, tr("Enregistrer ma mélodie"), canKeepPlayed = played, help = com.pocketstudio.ui.Help("?", "?")), RecordBarActions())
                }
            }
        }
        for (now in listOf(false, true)) {
            played = now
            compose.waitForIdle()
            val tall = compose.onNodeWithTag("bar_box").getUnclippedBoundsInRoot().let { (it.bottom - it.top).value }
            assertTrue("something to keep: $now, the bar is $tall dp tall", tall < 2 * 48f)
        }
    }

    /**
     * Third reading, n° 10, 12, 13: in the row, « Garder ce que je viens de jouer » is an icon and its word, and an empty
     * take says so in a word too (or the whole sentence reads). One line up to 130 %; at 200 % the longest words need two.
     */
    @Test
    @Config(qualifiers = "w392dp-h852dp-hdpi")
    fun theSquareInTheRowSaysItsWord() {
        var case by mutableStateOf(Case("Enregistrer ma mélodie", false, 336, 1f, true, Lang.FR))
        var empty by mutableStateOf(false)
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, case.scale)) {
                PocketStudioTheme {
                    key(case) {
                        Column(Modifier.width(case.width.dp).testTag("bar_box")) {
                            RecordBar(RecordBarUi(null, tr(case.label), canKeepPlayed = true, empty = empty, help = if (case.help) Help("?", "?") else null), RecordBarActions(), compact = case.compact)
                        }
                    }
                }
            }
        }
        val mute = ArrayList<String>()
        for (lang in listOf(Lang.FR, Lang.DE, Lang.EN)) for (w in listOf(336, 360)) for (s in listOf(1f, 1.3f, 2f)) for (compact in listOf(false, true)) {
            if (compact && s == 2f) continue // lying down or Rythme in huge text: the words on their own line (RECBAR-48)
            I18n.lang = lang
            empty = false
            case = Case(if (compact) "Enregistrer mes pads" else "Enregistrer ma mélodie", compact, w, s, !compact, lang)
            compose.waitForIdle()
            val row = compose.onNodeWithTag("record_bar").getUnclippedBoundsInRoot()
            val box = compose.onNodeWithTag("bar_box").getUnclippedBoundsInRoot()
            if (s < 2f && box.bottom - box.top > row.bottom - row.top + 1.dp) mute += "$case: a second line, ${box.bottom - box.top}"
            for ((now, tag) in listOf(false to "keep_word", true to "empty_word")) {
                empty = now
                compose.waitForIdle()
                val word = compose.onAllNodes(androidx.compose.ui.test.hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()
                val whole = compose.onAllNodes(androidx.compose.ui.test.hasText(tr(if (now) "Rien n'a été joué pendant la prise." else "Garder ce que je viens de jouer"), substring = true), useUnmergedTree = true).fetchSemanticsNodes()
                if (word.isEmpty() && whole.isEmpty()) mute += "$case: no $tag"
                if (word.isNotEmpty() && word[0].boundsInRoot.let { it.width < 1f || it.height < 1f }) mute += "$case: $tag has no room"
            }
        }
        assertEquals("${mute.size}: ${mute.joinToString("\n")}", 0, mute.size)
    }
}
