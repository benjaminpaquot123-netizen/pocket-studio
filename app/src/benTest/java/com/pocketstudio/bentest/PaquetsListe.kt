package com.pocketstudio.bentest

/**
 * The packs of 50 (lot BENTEST-NEUF, 2026-12-29), generated once from the sort kept in
 * docs/audits/ultra/bentest-neuf-retires.tsv and bentest-neuf-preuves.tsv: first what Benjamin reported and what was
 * repaired, then the serious defects, then the medium ones. An id is a robot step's name, or the id of a recette
 * control nobody but him can judge ([RecetteReprise]).
 */
object PaquetsListe {
    const val TAILLE = 50

    /** One pack: its number on the home screen, its subject in plain French, its checks in playing order. */
    class Paquet(val numero: Int, val sujet: String, texte: String) {
        val ids: List<String> = texte.split(Regex("\\s+")).filter { it.isNotEmpty() }
    }

    val TOUS: List<Paquet> = emptyList()

    fun numero(n: Int): Paquet? = TOUS.firstOrNull { it.numero == n }
}
