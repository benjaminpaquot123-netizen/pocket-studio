package com.pocketstudio.app.mixer

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import com.pocketstudio.app.WhatPlaysTest
import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.allScenes
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * DIALOG-111: « Ce qui joue » tells a muted track (or one silenced by another's solo) does not
 * sound here, and a curve on an effect that plays only in another part does not play here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp-xxhdpi")
class Divers1WhatPlaysSilentTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(p: Project, scene: Int?) {
        val groups = whatPlaysGroups(p, scene, mixerStrips(p))
        compose.setContent { PocketStudioTheme { WhatPlaysContent(groups, scene, null, emptyList(), {}, {}, {}) } }
    }

    private fun withChannel(p: Project, ch: Int, f: (com.pocketstudio.model.Channel) -> com.pocketstudio.model.Channel): Project =
        p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.toMutableList().also { it[ch] = f(it[ch]) }))

    @Test
    fun aMutedTrackIsToldSilent() {
        val p0 = WhatPlaysTest.wizard("jump_up")
        val ch = whatPlaysGroups(p0, null, mixerStrips(p0)).first { it.ch in 0 until Mixer.FIRST_PAD && it.ch != Mixer.MASTER }.ch
        show(withChannel(p0, ch) { it.copy(mute = true) }, null)
        compose.onNodeWithTag("what_plays_silent_$ch").assertIsDisplayed()
    }

    @Test
    fun anotherTracksSoloSilencesThisOne() {
        val p0 = WhatPlaysTest.wizard("jump_up")
        val chans = whatPlaysGroups(p0, null, mixerStrips(p0)).map { it.ch }.filter { it in 0 until Mixer.FIRST_PAD && it != Mixer.MASTER }
        assertTrue(chans.size >= 2)
        val solo = chans.last()
        val other = chans.first()
        show(withChannel(p0, solo) { it.copy(solo = true) }, null)
        compose.onNodeWithTag("what_plays_silent_$other").assertIsDisplayed()
        assertTrue(compose.onAllNodes(androidx.compose.ui.test.hasTestTag("what_plays_silent_$solo")).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun aCurveOnAnEffectOfAnotherPartIsToldNotPlayingHere() {
        val p0 = WhatPlaysTest.wizard("jump_up")
        val scenes = p0.allScenes.indices.toList()
        // A lane on a track effect that shows in some part.
        var found: Pair<Int, Int>? = null
        loop@ for (s in scenes) for (g in whatPlaysGroups(p0, s, mixerStrips(p0))) for (r in g.rows) {
            val w = r.where as? Where.Lane ?: continue
            val t = p0.automation[w.lane].target
            if (t.kind == AutoTarget.INSERT_PARAM && t.ch != Mixer.MASTER) { found = s to w.lane; break@loop }
        }
        assertNotNull("no effect curve in the assistant's song", found)
        val (s, lane) = found!!
        val t = p0.automation[lane].target
        val other = scenes.first { it != s }
        val p = withChannel(p0, t.ch) { c -> c.copy(inserts = c.inserts.toMutableList().also { it[t.slot] = it[t.slot].copy(scenes = setOf(other)) }) }
        val row = whatPlaysGroups(p, s, mixerStrips(p)).flatMap { it.rows }.single { it.where == Where.Lane(lane) }
        assertTrue(row.detail, row.detail.contains("Ne joue pas dans cette partie"))
        // Where it plays, nothing is added.
        val row2 = whatPlaysGroups(p, other, mixerStrips(p)).flatMap { it.rows }.firstOrNull { it.where == Where.Lane(lane) }
        if (row2 != null) assertFalse(row2.detail, row2.detail.contains("Ne joue pas dans cette partie"))
    }

    @Test
    fun aPadUnderMutedDrumsIsToldSilent() {
        val p0 = WhatPlaysTest.wizard("jump_up")
        // A pad with something acting on it (an effect or a curve); without one, give pad 0 a muted drums check on its own.
        val pad = whatPlaysGroups(p0, null, mixerStrips(p0)).map { it.ch }.firstOrNull { it in Mixer.FIRST_PAD until Mixer.FIRST_PAD + 16 }
        val p = withChannel(p0, 0) { it.copy(mute = true) }
        if (pad != null) {
            show(p, null)
            compose.onNodeWithTag("what_plays_silent_$pad").assertExists()
        }
        val why = silentWhy(p.mixer.channels, pad ?: Mixer.FIRST_PAD)
        assertTrue(why.orEmpty(), why.orEmpty().contains("batterie est coupée"))
    }
}
