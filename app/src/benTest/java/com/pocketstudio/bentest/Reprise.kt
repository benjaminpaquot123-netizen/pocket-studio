package com.pocketstudio.bentest

/** v18: what a restart plays again (W5) and why a crash happened (W4). */
object Reprise {
    const val APPLI_TUEE = "appli tuée sans raison lue"

    fun causeRobot(lines: List<Carnet.Ligne>, step: String): Boolean = false

    fun aRejouer(lines: List<Carnet.Ligne>, names: Collection<String>): Set<String> = emptySet()

    fun raisonSortie(reason: Int, status: Int, description: String?): String = ""
}
