package com.pocketstudio.bentest

import android.content.Context
import android.content.Intent
import com.pocketstudio.app.MainActivity
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.remix.SeparationService

/**
 * REMIX-PRET (Benjamin, 2026-12-17): the two example songs are prepared once in the app's own Remix, then every Remix
 * run knows they are there. « Ready » means imported AND separated: [StemStore.list] only lists complete sets (its meta
 * is written last), read from the phone's disk, so it survives closing and reopening BenTest Studio.
 */
object ChansonsRemix {
    val ATTENDUES = listOf("remix-exemple-1", "remix-exemple-2")
    const val PRETES = "2 chansons prêtes ✓"

    /** « Remix-Exemple-1.mp3 » and « remix-exemple-1 » are the same song. */
    fun normal(nom: String) = nom.trim().lowercase().substringAfterLast('/').let { if ('.' in it) it.substringBeforeLast('.') else it }

    fun manquantes(noms: List<String>): List<String> = noms.map(::normal).toSet().let { la -> ATTENDUES.filter { it !in la } }

    fun pretes(noms: List<String>) = manquantes(noms).isEmpty()

    /** What the home's « Préparer mes 2 chansons » says under its title. */
    fun etat(noms: List<String>): String = manquantes(noms).let { m ->
        if (m.isEmpty()) PRETES else "Manque : ${m.joinToString(" et ")} (importe-la dans Remix et laisse-la séparer)"
    }

    /** The Remix button's guard for the whole list (« tous »): its Remix steps only with both songs. */
    fun garde(etapes: List<Etape>, noms: List<String>): List<Etape> =
        if (pretes(noms)) etapes else ScenariosRemix.LISTE.map { it.id }.toSet().let { remix -> etapes.filter { it.name !in remix } }

    /** The separated songs on the phone (sets still splitting or half-written are not listed). */
    fun noms(context: Context): List<String> = StemStore.list(context).map { it.name }

    /** Opens the app straight on its Remix screen, outside any run (no tour, nothing frozen). */
    fun ouvrir(context: Context) {
        context.startActivity(
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                .putExtra(SeparationService.EXTRA_OPEN, SeparationService.OPEN_REMIX),
        )
    }
}
