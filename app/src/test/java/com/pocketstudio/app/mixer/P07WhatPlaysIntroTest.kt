package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.pocketstudio.app.WhatPlaysTest
import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-07, V2-256: « Ce qui joue » promises « Modifier » only where every row has its button. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h2400dp-xxhdpi")
class P07WhatPlaysIntroTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(canGo: (Where) -> Boolean): List<ActGroup> {
        val p = WhatPlaysTest.wizard("jump_up")
        val groups = whatPlaysGroups(p, null, mixerStrips(p))
        compose.setContent { PocketStudioTheme { Column(Modifier.verticalScroll(rememberScrollState())) { WhatPlaysContent(groups, null, null, emptyList(), {}, {}, {}, canGo = canGo) } } }
        return groups
    }

    /** As the Mode simple opens it: effects and the master only. */
    @Test
    fun rowsWithoutTheirButtonAreNotPromisedOne() {
        val can = { w: Where -> w is Where.Effects || w is Where.Master }
        assertTrue("some rows have no button", show(can).flatMap { it.rows }.any { !can(it.where) })
        compose.onAllNodesWithText("« Modifier »", substring = true).assertCountEquals(0)
        compose.onAllNodesWithText("Tout ce qui agit sur le son", substring = true).assertCountEquals(1)
    }

    @Test
    fun everyRowWithItsButtonKeepsThePromise() {
        show { true }
        compose.onAllNodesWithText("« Modifier »", substring = true).assertCountEquals(1)
    }
}
