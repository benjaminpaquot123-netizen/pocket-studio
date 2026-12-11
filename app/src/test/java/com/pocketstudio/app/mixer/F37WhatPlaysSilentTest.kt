package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.WhatPlaysTest
import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Scene
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import com.pocketstudio.model.Mixer
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot MIXEUR-1, DIALOG-111 (seat: « what_plays_scene_0 | incompris »): in « Ce qui joue », a muted track and a curve
 * drawn for another part were shown as if they played here (or, the curve, not at all). Both are now said not to play here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h2400dp-xxhdpi")
class F37WhatPlaysSilentTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aMutedTrackAndAnotherPartsCurveAreSaidNotToPlayHere() {
        val base = WhatPlaysTest.wizard("jump_up")
        val ch = 0
        val channels = base.mixer.channels.mapIndexed { i, c ->
            if (i == ch) c.copy(mute = true, sends = c.sends.mapIndexed { b, v -> if (b == 0) 0.3f else v }) else c
        }
        // A per-part curve on the drums drawn in part 3 only.
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, ch), mode = AutomationLane.PER_SCENE,
            sceneValues = mapOf(3 to List(16) { it / 15f }))
        val p = base.copy(mixer = base.mixer.copy(channels = channels), automation = base.automation + lane)
        val index = p.automation.size - 1
        val groups = whatPlaysGroups(p, 0, mixerStrips(p))
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { WhatPlaysContent(groups, 0, null, emptyList(), {}, {}, {}) } } }
        compose.onNodeWithTag("what_plays_muted_$ch").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("act_lane_$index").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(tr("Joue seulement dans : %s.", Scene.NAMES[3]), substring = true).performScrollTo().assertIsDisplayed()
    }

    /** The engine's solo rule: a soloed pad keeps the drums heard; the master is never « muted ». */
    @Test
    fun aSoloedPadLeavesTheDrumsAndTheMasterHeard() {
        val base = WhatPlaysTest.wizard("jump_up")
        val pad = Mixer.padChannel(0)
        val channels = base.mixer.channels.mapIndexed { i, c -> if (i == pad) c.copy(solo = true) else c }
        val p = base.copy(mixer = base.mixer.copy(channels = channels))
        val groups = whatPlaysGroups(p, 0, mixerStrips(p))
        assertTrue(groups.any { it.ch == 0 })
        assertFalse(groups.single { it.ch == 0 }.muted)
        groups.firstOrNull { it.ch == Mixer.MASTER }?.let { assertFalse(it.muted) }
        // In part 3, where it plays, the curve is not listed as playing elsewhere.
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.PER_SCENE,
            sceneValues = mapOf(3 to List(16) { it / 15f }))
        val q = base.copy(automation = base.automation + lane)
        assertTrue(whatPlaysGroups(q, 3, mixerStrips(q)).flatMap { it.rows }.none { it.elsewhere })
    }
}
