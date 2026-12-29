package com.pocketstudio.bentest

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.ComposeTestRule
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals

/**
 * The home of lot BENTEST-NEUF (Benjamin, 2026-12-29: « Et tu fais un uniquement des paquets de 50 à cliquet avec un
 * vert quand c'est fait. Et quand on clique en bas sur générer rapport il prend uniquement les vert. »): everything
 * that can be touched on it is a pack or « Générer le rapport », so no former menu is left.
 */
internal fun ComposeTestRule.seulementLesPaquets(paquets: List<PaquetsListe.Paquet> = PaquetsListe.TOUS) {
    waitForIdle()
    val touches = onAllNodes(hasClickAction()).fetchSemanticsNodes().map { it.config.getOrNull(SemanticsProperties.TestTag) }
    assertEquals(paquets.map { "bentest_paquet_${it.numero}" } + "bentest_generer_rapport", touches)
}

/** The screen over packs of the test's own, the answers kept as Robot does (without its files). */
internal class EssaiPaquets(
    val paquets: List<PaquetsListe.Paquet>,
    notes: Map<String, Recette.Reponse> = emptyMap(),
    aLaMain: Map<String, String> = emptyMap(),
    chansons: List<String> = emptyList(),
) {
    var etat by mutableStateOf(Robot.Etat())
    var reponses by mutableStateOf(Robot.Reponses(notes.mapValues { Recette.Note(it.value) }, aLaMain))
    var chansons by mutableStateOf(chansons)

    /** What the robot was asked to play, in order. */
    val joues = mutableListOf<Pair<Int, List<String>>>()
    val micro = mutableListOf<List<String>>()
    val refaits = mutableListOf<Int>()
    var envois = 0

    /** The report cannot be read (a disk error). */
    var panne = false

    fun note(id: String) = reponses.notes[id]

    val actions = BenTestActions(
        jouer = { n, ids -> joues += n to ids },
        jouerMicro = { _, ids -> micro += ids },
        repondre = { id, r, texte -> reponses = reponses.copy(notes = reponses.notes + (id to Recette.Note(r, texte))) },
        refaire = { refaits += it.numero },
        annonce = {
            check(!panne) { "disque" }
            val verts = Paquets.verts(reponses.notes, paquets)
            Paquets.annonce(verts)?.let { Robot.Annonce(it, Paquets.avancement(verts.flatMap { p -> p.ids }, reponses.notes).detail(), 0) }
        },
        send = { envois++ },
    )

    @Composable
    fun Ecran() = PocketStudioTheme { BenTestScreen(etat, emptyList(), actions, reponses, chansons, paquets) }

    companion object {
        /** Ids Benjamin judges himself, ids the robot plays with nothing to prepare. */
        val MAIN: List<String> by lazy { PaquetsListe.TOUS.flatMap { it.ids }.filter(Paquets::pourBenjamin) }
        val ROBOT: List<String> by lazy { PaquetsListe.TOUS.flatMap { it.ids }.filter { !Paquets.pourBenjamin(it) && Paquets.besoin(it) == null } }

        fun paquet(n: Int, ids: List<String>) = PaquetsListe.Paquet(n, "Sujet $n", ids.joinToString(" "))
        fun tout(ids: List<String>, r: Recette.Reponse = Recette.Reponse.OUI) = ids.associateWith { r }
    }
}
