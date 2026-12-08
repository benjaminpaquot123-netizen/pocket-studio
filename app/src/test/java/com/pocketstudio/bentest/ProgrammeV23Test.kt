package com.pocketstudio.bentest

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot C2 (D1, Benjamin's v23 report, 0.22.23): « tous les bons tests réussis, ils retirent du programme ». The 74
 * scenarios v23 passed leave every program the menu offers; the 4 it failed stay, « Refaire les ratés » holds only them.
 * Replaces ScenariosTest.theRedoPackHoldsTheFailedScenariosOnlyAndAllExist (78 ids, the v22 failures).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class ProgrammeV23Test {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application get() = ApplicationProvider.getApplicationContext()

    private val reussisV23 = setOf(
        "annuler_retablir", "pads_live", "arriere_plan", "lecture_longue", "style_techno", "style_detroit", "style_acid_techno", "style_hard_techno",
        "style_industrial_techno", "style_retro_techno", "style_acidcore", "style_deep_house", "style_tech_house", "style_acid_house", "style_uk_garage",
        "style_jump_up", "style_minimal", "style_gabber", "style_afro_house", "style_speed_garage", "style_amapiano", "style_disco", "style_liquid_dnb",
        "style_neurofunk", "style_jungle", "style_riddim", "style_trap", "style_drill", "style_phonk", "style_boom_bap", "style_grime", "style_jersey_club",
        "style_lofi", "style_reggaeton", "style_afrobeats", "style_synthwave", "style_pop", "effet_compressor", "effet_saturation", "effet_chorus",
        "effet_filter", "effet_pump", "effet_flanger", "effet_phaser", "effet_gate", "effet_tremolo", "effet_bitcrusher", "effet_param_eq", "effet_robot",
        "effet_wah", "effet_vinyl", "effet_chopper", "effet_distortion", "effet_echo", "effet_ping_pong", "effet_reverb", "effet_auto_pan", "effet_ott",
        "effet_freq_shift", "effet_tape_stop", "effet_wobble", "effet_clipper", "effet_bass_exciter", "tempo_bas", "partie_retirer", "partie_dupliquer",
        "partie_montee", "pad_2", "pad_3", "pad_4", "pad_5", "pad_6", "pad_7", "pad_8",
    )
    private val ratesV23 = setOf("effet_widener", "effet_radio", "latence", "images")

    @Before
    fun clean() {
        listOf("carnet.tsv", "passage.txt", "paquet.txt", "retest.txt", "derniere.tsv").forEach { File(Robot.dir(app), it).delete() }
    }

    @Test
    fun theRedoPackHoldsTheFourV23FailuresOnly() {
        assertEquals(74, reussisV23.size)
        assertEquals(ratesV23, Scenarios.RATES_IDS)
        assertEquals(ratesV23, Scenarios.liste(Scenarios.RATES).map { it.id }.toSet())
    }

    @Test
    fun noProgramOffersAScenarioV23Passed() {
        val offerts = Robot.candidats(app).map { it.id }
        assertTrue("checklist: ${offerts.filter { it in reussisV23 }}", offerts.none { it in reussisV23 })
        assertTrue("the failures stay offered: $offerts", ratesV23.all { it in offerts })
        Robot.dir(app).mkdirs()
        for (passage in listOf(Robot.TOUT, Robot.ECLAIR, Robot.SCENARIOS, Robot.GUIDES)) {
            for (paquet in Scenarios.PAQUETS) {
                File(Robot.dir(app), "passage.txt").writeText(passage)
                File(Robot.dir(app), "paquet.txt").writeText(paquet)
                val ids = Robot.etapes(app, passage).map { it.name }
                assertTrue("$passage/$paquet: ${ids.filter { it in reussisV23 }}", ids.none { it in reussisV23 })
            }
        }
        // « Contrôler puis découvrir » picks among the checklist's ids: none of the 74 either.
        assertTrue(Retest.controlerPuisDecouvrir(offerts, emptyMap()).none { it in reussisV23 })
    }

    @Test
    fun theHomeCountsFourToRedo() {
        compose.setContent { BenTestScreen(Robot.Etat(joues = 3), emptyList(), BenTestActions()) }
        compose.onNodeWithTag("bentest_rates").performScrollTo().assertTextContains("(4)", substring = true)
    }
}
