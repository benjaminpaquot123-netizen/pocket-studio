package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.settings.KeyLayout
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuidePageText
import com.pocketstudio.model.guide.GuideStart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** T18-16, V2-114: the keyboard opened from the Guide's card is set to the song's key. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class T1816ClavierGammeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }

    private fun openKeys(make: (Project) -> Project = { it }): Project {
        val made = GuideStart.begin(make(song("house").copy(name = "House du soir")), GuideStart.FIRST, listOf(GuidePageText("Ton morceau House est prêt", listOf("Intro, Groove, Drop."))))
        h.start(simple = true) { session.edit { made } }
        await("the Guide opens on its first card") { shown("guide_card_start.ready") }
        if (!shown("guide_stage_-1") && !shown("guide_item_start.melody")) tap("guide_further_toggle")
        if (!shown("guide_item_start.melody")) tap("guide_stage_-1")
        tap("guide_item_start.melody")
        await("the card « Enregistre une mélodie »") { shown("guide_open_keys") }
        tap("guide_open_keys")
        await("the keyboard") { shown("keyboard") || shown("scale_keys") }
        return made
    }

    private fun layout() = SettingsStore.state.value.keyLayout

    @Test
    fun theKeyboardIsInTheSongsKey() {
        assertEquals("the keyboard starts as a full piano", KeyLayout.TwoOctaves, layout())
        val made = openKeys()
        assertNotEquals("the song has a key", Scale.Off, made.harmony.scale)
        assertEquals("the keyboard opened from the card is not in the song's key", KeyLayout.Scale, layout())
        assertEquals("the key itself moved", made.harmony, h.vm.project.value.harmony)
    }

    /** No key known: the keyboard stays as the user has it. */
    @Test
    fun aSongWithoutAKeyLeavesTheKeyboardAsItIs() {
        openKeys { it.copy(harmony = Harmony()) }
        assertEquals(KeyLayout.TwoOctaves, layout())
    }
}
