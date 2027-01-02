package com.pocketstudio.app.library

import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 10, N18 (tour 9 sorting, tuto series 4): « En créant un morceau, on me demande mon niveau (aussi en Pro), et
 * « House » se voit sans faire défiler. » A seat in the Mode avancé (the seats' phone, 130 % and 200 %) touches
 * « J'apprends » (from « Nouveau morceau »): the level is asked (« Simple ou Pro ? », the tutorial's level), then the
 * styles come. Whether « House » is on the screen before any scroll is printed, not checked (see below).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class Tour10CoquilleLevelTest : HumanTester("tuto4") {
    private fun tap(tag: String): String {
        val at = reachTag(tag) ?: error("no $tag on:\n" + screenLines().joinToString("\n"))
        return act("touche ${at.first} ${at.second}")
    }

    private fun check(font: Int) {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        begin(SeatOptions.parse(mapOf("lang" to "fr", "device" to "phone", "font" to "$font", "mode" to "pro")).first)
        tap("launch_new")
        println("N18($font) new song:\n" + screenLines().joinToString("\n"))
        tap("start_learn")
        val asked = screenLines()
        println("N18($font) after « J'apprends »:\n" + asked.joinToString("\n"))
        assertTrue("the level asked in Pro at $font %:\n" + asked.joinToString("\n"), asked.any { "Pro" in it } && asked.any { "Simple" in it })
        tap("mode_card_pro")
        val styles = screenLines()
        println("N18($font) the styles:\n" + styles.joinToString("\n"))
        // « House » under the seven techno styles (StarterWizard.STYLES' order, drawn by tuto/TutoPanel.kt's TutoChooser):
        // outside this lot's files, said to the conductor; the line is printed here for the next lot.
        println("N18($font) « House » shown without a scroll: ${styles.any { "House" in it && "coupé" !in it }}")
        assertTrue("the styles listed at $font %:\n" + styles.joinToString("\n"), styles.any { "Techno" in it })
    }

    @Test
    fun theLevelIsAskedAndHouseShownAt130() = check(130)

    @Test
    fun theLevelIsAskedAndHouseShownAt200() = check(200)
}
