package com.pocketstudio.app.export

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot 6, U2 (seat A c, screens 7 and 14): in the Mode simple, « Niveau : comme la musique en streaming (−14) » was the
 * meter's reading while the song played, not what the file aims at (« Auto (Trap) · −8,5 LUFS » in Pro): « mon m4a
 * n'était pas streaming ». The level said in Simple is the export's when a target is set; without one, what is heard.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class Lot6UiShareLevelTest {
    @get:Rule
    val compose = createComposeRule()

    private fun said(ui: ShareSheetUi): String {
        I18n.lang = Lang.FR
        compose.setContent { PocketStudioTheme { ShareSheetContent(ui, ShareSheetActions(), page = true, simple = true) } }
        compose.waitForIdle()
        return compose.onNodeWithTag("share_loudness").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }
    }

    private val base = ShareSheetUi(name = "Nuit trap", seconds = 150, parts = 4, checks = emptyList(), projectName = "Nuit trap")

    // Tour 6, seat A c / control Ac-2 (E1): the Mode simple says the file's level as Pro does, same words, same number.
    // Tour 9, F121: the words are the share sheet's own (shareLevelWords: « −14 LUFS, le niveau de Spotify et YouTube »).
    private fun expected(v: Double, aimed: Boolean = true): String {
        I18n.lang = Lang.FR
        // Lot P-03, V2-199 (« je vois le mot « visé », ou la valeur mesurée »): it read « Volume : … ».
        return tr(if (aimed) "Volume visé : %1\$s, %2\$s" else "Volume : %s, %s", String.format(Lang.FR.locale, "%.1f", v).replace('-', '−'), shareLevelWords(v, null))
    }

    @Test
    fun theSimpleLevelIsTheExportsTarget() {
        // Heard at −14 LUFS while the file aims at −8,5 (the Trap style's « Auto »).
        assertEquals(expected(-8.5), said(base.copy(lufs = -14.0, exportLufs = -8.5)))
    }

    @Test
    fun theSimpleLevelIsSaidBeforeAnyListen() {
        // Not played yet (no reading): the file's level is known all the same.
        assertEquals(expected(-8.5), said(base.copy(lufs = null, exportLufs = -8.5)))
    }

    @Test
    fun withoutATargetTheSimpleLevelIsWhatIsHeard() {
        assertEquals(expected(-14.0, aimed = false), said(base.copy(lufs = -14.0, exportLufs = null)))
    }

    @Test
    fun theRouteGivesTheProjectsTarget() {
        // The Route's value: the project's one target (Trap style's « Auto »); none when the target is off.
        val trap = com.pocketstudio.model.Project(style = "trap").let { it.copy(mixer = it.mixer.copy(target = com.pocketstudio.model.LoudnessTarget.AUTO)) }
        assertEquals(com.pocketstudio.model.LoudnessTargets.of(trap)?.toDouble(), shareExportLufs(trap))
        val off = trap.copy(mixer = trap.mixer.copy(target = com.pocketstudio.model.LoudnessTarget.OFF, pro = null))
        assertEquals(null, shareExportLufs(off))
    }
}
