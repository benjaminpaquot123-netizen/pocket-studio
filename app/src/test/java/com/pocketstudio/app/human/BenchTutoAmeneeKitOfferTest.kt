package com.pocketstudio.app.human

import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tour 11, TUTO-BANC (tour 10's tuto sweep: 7 of 26 amenées missed, techno ch. 3, phone360, 200 %): the kit offer
 * under the words takes the panel's head (« Chapitres » with it) on a narrow phone at 200 %. The bench now does as one
 * would: « Plus tard », then « Chapitres ». Each case reaches its chapter.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class BenchTutoAmeneeKitOfferTest(private val lang: String, private val mode: String) : HumanTester("tutokitoffer") {
    @Test
    fun theChapterIsReached() {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        val o = SeatOptions.parse(mapOf("lang" to lang, "device" to "phone360", "font" to "200", "mode" to mode, "amenee" to "tuto:techno:3")).first
        begin(o)
        val journal = File.createTempFile("tutokitoffer", ".txt").apply { deleteOnExit() }
        val r = runCatching { amenee("tuto:techno:3", journal) }
        assertTrue("$lang $mode: ${r.exceptionOrNull()?.message}\n${journal.readText().lines().filter { "AMENEE >" !in it }.joinToString("\n")}", r.isSuccess)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun cases(): List<Array<String>> = listOf(arrayOf("fr", "pro"), arrayOf("ja", "simple"))
    }
}
