package com.pocketstudio.app.licenses

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * LOT-AUDIT-0-1: the « Licences » screen lists the open source bricks the app is made of, with their
 * licences, as written in THIRD_PARTY.md (its first table, minus the tests-, CI- and bench-only rows).
 */
class LicensesListTest {
    private fun clean(s: String) = s.replace(Regex("""\[([^\]]+)\]\([^)]*\)"""), "$1").replace("`", "").trim()

    /** (name, licence) of every brick THIRD_PARTY.md says ships in the app. */
    private fun fromThirdParty(): List<Pair<String, String>> {
        val lines = File("../THIRD_PARTY.md").readLines()
        val start = lines.indexOfFirst { it.startsWith("| Brique") }
        check(start >= 0) { "THIRD_PARTY.md has no « | Brique » table" }
        return lines.drop(start + 2).takeWhile { it.startsWith("|") }
            .map { it.trim().removePrefix("|").removeSuffix("|").split(" | ").map(String::trim) }
            .filter { c -> !LicensesData.notShipped(c[3]) }
            .map { c -> clean(c[0]) to clean(c[2]) }
    }

    @Test
    fun theScreenListsEveryShippedBrickWithItsLicence() {
        val expected = fromThirdParty()
        assertTrue("THIRD_PARTY.md lists bricks", expected.size > 20)
        assertEquals(expected, LicensesData.ENTRIES.map { it.name to it.licence })
    }

    @Test
    fun testOnlyAndBenchOnlyBricksAreLeftOut() {
        val names = LicensesData.ENTRIES.map { it.name }
        listOf("Robolectric", "Roborazzi", "JUnit 4", "SciPy").forEach { assertTrue("$it is not in the app", it !in names) }
        listOf("Oboe", "ONNX Runtime", "Jetpack Compose (BOM)").forEach { n -> assertTrue("$n is listed", names.any { it == n }) }
    }
}
