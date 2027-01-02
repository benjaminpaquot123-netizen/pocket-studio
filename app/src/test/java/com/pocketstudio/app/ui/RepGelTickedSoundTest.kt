package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-n9-4: « Mon fichier « Low tom » ne coche pas la tuile « Tom grave » de l'appli. » The library opened for a pad. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xhdpi")
class RepGelTickedSoundTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After fun end() {
        h.finish()
        I18n.lang = Lang.FR
    }

    private fun there(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        h.awaitTag(tag)
        val node = compose.onNodeWithTag(tag)
        runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }

    /** In English, the low tom's pad carries [sound] (null: the kit's own); how many tiles found by « tom grave » are ticked. */
    private fun ticked(sound: String?): Int {
        h.start(lang = Lang.EN)
        compose.runOnUiThread {
            h.vm.session.edit { p ->
                p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == LOW_TOM) l.copy(sample = sound?.let { PadSample("x.wav", it) }) else l }))
            }
            h.vm.selectPad(LOW_TOM)
        }
        compose.waitForIdle()
        tap("tab_Sons")
        if (there("sons_Rythme")) tap("sons_Rythme")
        tap("open_library")
        // The kit's own sounds are filed under « Kicks », whatever the pad.
        tap("library_kind_kick")
        compose.onNodeWithTag("library_search").performTextInput("tom grave")
        compose.waitForIdle()
        assertEquals("set up: its tile is found", true, there("library_result_use_0"))
        return compose.onAllNodes(hasText(tr("✓ Sur le pad maintenant")), useUnmergedTree = true).fetchSemanticsNodes().size
    }

    @Test
    fun myFileNamedLikeTheTranslationTicksNoTile() {
        I18n.lang = Lang.EN
        assertEquals(0, ticked(tr("Tom grave")))
    }

    @Test
    fun control_theAppsSoundTicksItsTile() = assertEquals(1, ticked(DefaultNames.ofLibrary("Tom grave")))

    @Test
    fun control_theKitsOwnSoundTicksItsTile() = assertEquals(1, ticked(null))

    /** The same sound of a kit by its full name, as « Kit ▾ » saves it. */
    @Test
    fun control_aKitsSoundTicksItsTile() = assertEquals(1, ticked(DefaultNames.kitPad("Studio", LOW_TOM)))

    private companion object { const val LOW_TOM = 7 }
}
