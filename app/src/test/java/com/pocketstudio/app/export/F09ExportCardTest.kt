package com.pocketstudio.app.export

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.mixer.ExportCard
import com.pocketstudio.app.mixer.MixerActions
import com.pocketstudio.app.rhythm.ExportFade
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot F09 (EXPORT 1): Mix's export card, seen from the user. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h2400dp")
class F09ExportCardTest {
    @get:Rule
    val compose = createComposeRule()

    /** CMA-65 (tour 3, seat A d #21): « Quand j'exporte tout le morceau, mon fondu « Aucun » est gardé. » */
    @Test
    fun theWholeSongKeepsTheFadeNone() {
        val calls = mutableListOf<String>()
        val actions = MixerActions(
            setExportWhat = { calls += "what:${it.name}" },
            setExportFade = { calls += "fade:${it.name}" },
        )
        compose.setContent { PocketStudioTheme { ExportCard(ExportUi(what = ExportWhat.Loop, fade = ExportFade.None), actions, hasSong = true) } }
        compose.onNodeWithTag("export_what_Song").performClick()
        assertEquals(listOf("fade:None", "what:Song"), calls)
    }
}
