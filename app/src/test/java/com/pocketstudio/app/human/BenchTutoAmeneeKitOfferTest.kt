package com.pocketstudio.app.human

import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.tuto.TutoTestHooks
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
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
    @After
    fun noCatalogue() {
        TutoTestHooks.packs = null
    }

    @Test
    fun theChapterIsReached() {
        assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())
        val o = SeatOptions.parse(mapOf("lang" to lang, "device" to "phone360", "font" to "200", "mode" to mode, "amenee" to "tuto:techno:3")).first
        // BANC-INST-7 (I2, red then green at the selftest): the packs' catalogue is pinned, with techno's packs (as on a
        // phone online): the kit offer this test is about is there from the start. Left to the network, it came in real
        // time, now and then between the aim at « Chapitres » and the touch, and took the panel's head with that button:
        // « les chapitres n'est jamais venu » after 120 s (as RhythmHeadTutoTest, lot I).
        val s = TutoTarget.of("techno")!!.style
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        TutoTestHooks.packs = MutableStateFlow(PacksUi(IndexState.Ready(PackIndex(ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_500_000, 12) }))))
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
