package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.instrumentTracks
import org.junit.After
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** T18-16, V2-119: « Retirer » in « Voilà ce que j'ai mis » leaves the list of the same track open. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class T1816RetirerTest {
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

    @Test
    fun retirerStaysInTheTracksEffects() {
        h.start { session.edit { song("jump_up") } }
        await("first analysis") { !h.vm.guide.ui.value.loading && h.vm.guide.ui.value.next != null }
        // Opened from the list of the stages, while the Guide's next card is another one.
        tap("guide_bar")
        tap("guide_stage_3")
        tap("guide_item_fx.review")
        compose.onNodeWithTag("guide_card_fx.review").assertExists()
        assertNotEquals("the next card is another one", "fx.review", h.vm.guide.ui.value.next?.id)
        val p = h.vm.project.value
        val bass = p.instrumentTracks.first { it.name == "Basse" }.id
        fun insert(slot: Int) = h.vm.project.value.mixer.channels[InstrumentTrack.mixerChannel(bass)].inserts[slot]
        val slot = (0 until p.mixer.channels[InstrumentTrack.mixerChannel(bass)].inserts.size).first { insert(it).effect != EffectType.NONE }
        tap("guide_fx_track_inst:$bass")
        tap("guide_fx_toggle_" + GuideActions.effectOff("inst:$bass", slot))
        await("retired") { insert(slot).bypass }
        val back = GuideActions.effectOn("inst:$bass", slot)
        await("read again") { h.vm.guide.ui.value.cards["fx.review"]?.effects.orEmpty().any { it.option == back } }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        compose.waitForIdle()
        assertTrue("« Retirer » left the list of the effects", shown("guide_card_fx.review"))
        assertTrue("the track's effects folded", shown("guide_fx_toggle_$back"))
        tap("guide_fx_toggle_$back")
        await("back") { !insert(slot).bypass }
        assertTrue("« Le remettre » left the list", shown("guide_card_fx.review"))
    }
}
