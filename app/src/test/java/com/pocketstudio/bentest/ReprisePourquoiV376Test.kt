package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot REMIX-FABLE-V376 (D4): a mark not found says why (which mark, which screen, what covers it); a tutorial back is written. */
class ReprisePourquoiV376Test {
    private fun l(kind: String, step: String, text: String = "") = Carnet.Ligne(0, kind, step, text)

    @Test
    fun aMarkNotFoundNamesTheMarkTheScreenAndThePanelOverIt() {
        val why = Reprise.pourquoi("« remix_cut_thumb » introuvable après 15000 ms", listOf("remix_project", "tuto_panel", "tuto_quit", "tab_Sons"))
        assertEquals("cible « remix_cut_thumb » pas trouvée ; écran : Remix, chanson ouverte ; par-dessus : le panneau du tuto", why)
    }

    @Test
    fun theOlderEnglishMessageIsReadToo() {
        val why = Reprise.pourquoi("nothing tagged cut_here after 15000 ms", listOf("cut_screen", "pad_pick", "pad_pick_0", "notice"))
        assertEquals("cible « cut_here » pas trouvée ; écran : la Découpe ; par-dessus : le choix du pad, une notice", why)
    }

    @Test
    fun nothingOverItIsSaid() {
        assertEquals("cible « remix_start » pas trouvée ; écran : Live ; rien par-dessus", Reprise.pourquoi("« remix_start » introuvable à l'écran", listOf("live_screen")))
        assertEquals("cible « x » pas trouvée ; écran : non reconnu ; rien par-dessus", Reprise.pourquoi("« x » est hors de l'écran", emptyList()))
    }

    @Test
    fun aFailureThatNamesNoMarkGetsNoLine() {
        assertNull(Reprise.pourquoi("le son ne sort pas", listOf("tuto_panel")))
    }

    @Test
    fun theLastFailedTestGetsTheLine() {
        val lines = listOf(l(Carnet.DEBUT, "a"), l(Carnet.REUSSI, "a"), l(Carnet.DEBUT, "b"), l(Carnet.ECHEC, "b", "« cut_count » introuvable à l'écran"))
        assertEquals("b" to "cible « cut_count » pas trouvée ; écran : la Découpe ; par-dessus : la feuille du tempo", Reprise.pourquoiDernier(lines, listOf("cut_screen", "tempo_sheet")))
        assertNull("a green test gets none", Reprise.pourquoiDernier(lines.take(2), listOf("cut_screen")))
    }

    @Test
    fun aTutorialBackAfterATestEndedIsWritten() {
        val ended = listOf(l(Carnet.DEBUT, "a"), l(Carnet.REUSSI, "a"))
        assertTrue(Reprise.tutoRevenu(ended, listOf("remix_start", "tuto_panel")))
        assertFalse("no panel, no line", Reprise.tutoRevenu(ended, listOf("remix_start")))
        assertFalse("before the first test the tutorial may be open: its scenario quits it", Reprise.tutoRevenu(listOf(l(Carnet.DEBUT, "a")), listOf("tuto_panel")))
        assertTrue(Reprise.TUTO_REVENU.startsWith("tuto revenu"))
    }
}
