package com.pocketstudio.app.licenses

/** LOT-AUDIT-0-1: the open source bricks of the app and their licences (from THIRD_PARTY.md). */
object LicensesData {
    data class Entry(val name: String, val licence: String)

    val ENTRIES: List<Entry> = emptyList()

    /** A THIRD_PARTY.md usage that keeps the brick out of the app (tests, CI, bench). */
    fun notShipped(usage: String): Boolean = false
}
