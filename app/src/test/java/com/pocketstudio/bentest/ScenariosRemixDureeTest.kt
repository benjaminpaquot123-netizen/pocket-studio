package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot PETITS-V37 (BENTEST-TEXTE): the « Remix » button says how long its run lasts, and that time is the scenarios'
 * own (each [Scenarios.Scenario.estimeS] of what the button plays: [ScenariosRemix.LISTE], in the robot's « remix »
 * pack), rounded to the minute, never a figure written by hand (it said « environ 8 minutes » for about 24).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class ScenariosRemixDureeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theRemixButtonSaysTheRunsRealLength() {
        val secondes = Scenarios.liste(ScenariosRemix.PAQUET).sumOf { it.estimeS }
        val minutes = (secondes + 30) / 60
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions()) }
        compose.onNodeWithTag("bentest_remix").performScrollTo()
        compose.onNodeWithText("environ $minutes minutes", substring = true).assertExists()
    }
}
