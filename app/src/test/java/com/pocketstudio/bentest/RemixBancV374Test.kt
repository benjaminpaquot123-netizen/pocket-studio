package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot REMIX-BANC-V374 (Benjamin's Remix run on BenStudio Test v37.3, 12 tries of 31, none passed): the robot's own faults.
 * A tutorial panel left open, a notice or the cut screen left from an earlier step, a song measured before its stems were
 * in memory, a pad that waits for the transport: each scenario must start clean and listen only when it can hear.
 */
@com.pocketstudio.app.GardeTransverse
class RemixBancV374Test {
    private fun ops(s: Scenarios.Scenario) = s.geste.orEmpty().removePrefix(ScenariosRemix.PREFIXE).split(';').filter { it.isNotBlank() }

    private val own get() = ScenariosRemix.LISTE - ScenariosRemixMp3.LISTE.toSet()

    /** D1: « Quand je lance les essais Remix, aucune fenêtre de tuto n'est ouverte à l'écran. » */
    @Test
    fun everyRemixScenarioQuitsAnOpenTutorialBeforeItsFirstTab() {
        for (s in own) {
            val o = ops(s)
            val firstTab = o.indexOfFirst { it.startsWith("tap=tab_") }
            assertTrue("${s.id}: $o", firstTab > 0)
            val chapters = o.indexOf("tapsi=tuto_chapters")
            val quit = o.indexOf("tapsi=tuto_quit")
            assertTrue("${s.id}: le tuto ouvert n'est pas quitté : $o", chapters in 0 until quit && quit < firstTab)
            assertEquals("${s.id}: le tuto doit avoir disparu : $o", "pasvu=tuto_panel@3000", o.getOrNull(quit + 1))
        }
    }

    /** Fiche rewrite: the MP3 series leaves an open tutorial the same way (« aucune fenêtre de tuto n'est ouverte »). */
    @Test
    fun everyRemixMp3ScenarioQuitsAnOpenTutorialBeforeItsFirstTab() {
        for (s in ScenariosRemixMp3.LISTE) {
            val o = ops(s)
            val quit = o.indexOf("tapsi=tuto_quit")
            assertTrue("${s.id}: le tuto ouvert n'est pas quitté : $o", o.indexOf("tapsi=tuto_chapters") in 0 until quit && quit < o.indexOfFirst { it.startsWith("tap=") })
            assertEquals("${s.id}: le tuto doit avoir disparu : $o", "pasvu=tuto_panel@3000", o.getOrNull(quit + 1))
        }
    }

    /** D2: « Chaque essai Remix part de l'accueil du Remix, sans message ni découpe restés ouverts. » */
    @Test
    fun theRemixIsReachedWithNoNoticeNorCutScreenLeftOpen() {
        var seen = 0
        for (s in own) {
            val o = ops(s)
            val start = o.indexOf("vu=remix_start@8000")
            if (start < 0) continue
            seen++
            val remix = o.indexOf("tap=sons_Remix")
            // REMIX-FABLE-V376: the same tidying also runs before « studio »; the one that counts here follows the Remix tab.
            val notice = remix + o.drop(remix).indexOf("tapsi=notice_close")
            val cut = notice + o.drop(notice).indexOf("tapsi=cut_close")
            assertTrue("${s.id}: $o", remix in 0 until notice && notice < cut && cut < start)
        }
        assertTrue("des scénarios ouvrent le Remix : $seen", seen >= 10)
    }

    /** D3: « Le robot n'écoute qu'une fois la chanson chargée ; une chanson qui joue n'est jamais notée "pas de son". » */
    @Test
    fun theSongIsListenedToOnlyOnceItsStemsAreLoaded() {
        val o = ops(ScenariosRemix.LISTE.first { it.id == "remix_chansons" })
        val play = o.indexOf("tap=remix_play")
        assertTrue(o.toString(), play > 0 && o.getOrNull(play + 1) == "sonne")
        val loaded = o.indexOf("paslit=Chargement des pistes")
        assertTrue("la chanson n'est pas attendue : $o", loaded in 0 until play)
        val wait = o.getOrNull(loaded - 1)?.takeIf { it.startsWith("pause=") }?.substringAfter('=')?.toLongOrNull() ?: 0L
        assertTrue("attente bornée trop courte : $wait ms", wait >= 5_000L)
    }

    /** D4: « Dans les pads plein écran, toucher un pad fait du son dans la seconde, même morceau arrêté. » */
    @Test
    fun thePadsTouchAOneShotPadAndListenWithoutTheTransport() {
        val clap = com.pocketstudio.model.LiveStarter.PADS.indexOfFirst { it.name == "Clap" }
        assertTrue(com.pocketstudio.model.LiveStarter.PADS[clap].oneShot)
        for (id in listOf("remix_pads_carte", "remix_pads_plein_ecran")) {
            val o = ops(ScenariosRemix.LISTE.first { it.id == id })
            val pad = o.indexOfFirst { it.startsWith("tap=live_full_pad_") }
            assertEquals(o.toString(), "tap=live_full_pad_$clap", o[pad])
            assertEquals("$id: la crête lue avant le toucher : $o", "tampon0", o.getOrNull(pad - 1))
            assertEquals("$id écoute sans lancer le morceau : $o", "crete", o.getOrNull(pad + 1))
        }
    }
}
