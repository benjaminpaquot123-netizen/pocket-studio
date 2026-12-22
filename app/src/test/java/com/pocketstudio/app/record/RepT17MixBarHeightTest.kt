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
        val pages = listOf("Enregistrer ma mélodie" to false, "Enregistrer ma mélodie" to true, "Enregistrer les boutons" to false, "Enregistrer mes pads" to true)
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

    /** Fresh review, n° 5: « ● Enregistrer » touched, the count-in and the take keep the bar's height: the keys do not rise. */
    @Test
    fun theCountInKeepsTheBarsHeight() {
        var width by mutableStateOf(336)
        var take by mutableStateOf<NoteTakeUi?>(null)
        compose.setContent {
            PocketStudioTheme {
                key(width) {
                    Column(Modifier.width(width.dp).testTag("bar_box")) {
                        RecordBar(RecordBarUi(take, tr("Enregistrer ma mélodie")), RecordBarActions())
                    }
                }
            }
        }
        fun tall() = compose.onNodeWithTag("bar_box").getUnclippedBoundsInRoot().let { it.bottom - it.top }
        for (w in listOf(336, 387, 411)) {
            take = null
            width = w
            compose.waitForIdle()
            val idle = tall()
            for (t in listOf(NoteTakeUi(TakeSource.entries.first(), TakePhase.COUNT_IN, beatsLeft = 4), NoteTakeUi(TakeSource.entries.first(), TakePhase.RECORDING), NoteTakeUi(TakeSource.entries.first(), TakePhase.RECORDING, notes = 1))) {
                take = t
                compose.waitForIdle()
                assertEquals("${w} dp, $t", idle, tall())
            }
        }
    }
}
