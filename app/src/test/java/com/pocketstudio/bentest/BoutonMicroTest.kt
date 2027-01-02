package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.journey.ComposeRuleDriver
import com.pocketstudio.app.journey.Journey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** « Écoute au micro » on BenStudio Test's screen (T1b): its button, the sentence before the microphone is asked for, the extracts said before sending. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class BoutonMicroTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** Lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un vert quand c'est fait. »): « Écoute au micro » left the home, its checks are in the packs; what is said before the microphone stays. */
    @Test
    fun theButtonSaysWhatWillHappenBeforeTheMicrophoneIsAskedFor() {
        val micro = PaquetsListe.TOUS.flatMap { it.ids }.filter { Paquets.besoin(it) == Paquets.Besoin.MICRO }
        assertTrue("the packs hold the microphone's checks", micro.isNotEmpty())
        val e = EssaiPaquets(listOf(EssaiPaquets.paquet(1, micro)))
        compose.setContent { e.Ecran() }
        val j = Journey(ComposeRuleDriver(compose))
        j.tap("bentest_paquet_1")
        j.await("bentest_micro_phrase")
        assertTrue("nothing started before « Commencer »", e.micro.isEmpty() && e.joues.isEmpty())
        compose.onNodeWithTag("bentest_micro_phrase").assertTextContains("micro", substring = true)
        compose.onNodeWithTag("bentest_micro_phrase").assertTextContains("Rien n'est enregistré", substring = true)
        compose.onNodeWithTag("bentest_micro_phrase").assertTextContains("au plus 4", substring = true)
        j.tap("bentest_lancer")
        assertEquals(listOf(micro), e.micro)
    }

    /** The extracts of the microphone are said before sending. */
    @Test
    fun theReportSaysTheMicrophonesExtractsBeforeSending() {
        compose.setContent { BenTestScreen(Robot.Etat(), emptyList(), BenTestActions(annonce = { Robot.Annonce("1 paquet vert, 50 contrôles", "50 ✅", 1) })) }
        val j = Journey(ComposeRuleDriver(compose))
        j.tap("bentest_generer_rapport")
        j.await("bentest_extraits")
        compose.onNodeWithTag("bentest_extraits").assertTextContains("2 s", substring = true)
    }
}
