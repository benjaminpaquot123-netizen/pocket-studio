package com.pocketstudio.app.human

import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * REV-266: the bench's aiming helpers gave up in silence outside a seat (no journal): a shape it could not read was dropped,
 * a target cut by an edge in no scrolling list was touched blind at its hidden middle, and « Mes projets » still loading
 * was only flagged in a seat's journal. Each of these now leaves a « BANC » line, journal or not.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = HumanTester.PHONE)
class HumanTesterSaysWhatItSkipsTest : HumanTester("says") {
    @Before
    fun notOnTheBench() = assumeTrue("not while the bench runs seats", System.getProperty("ps.human.dir").isNullOrBlank())

    @Test
    fun anUnreadableShapeIsSaid() {
        begin()
        assertNull(aim("rev266_no_such_tag"))
        assertTrue("the bench says it could not read the shape: $benchSaid", benchSaid.any { "rev266_no_such_tag" in it && "illisible" in it })
    }

    @Test
    fun aBlindTouchIsSaid() {
        begin()
        val at = 12f to 34f
        assertTrue(touchedBlind("rev266_cut", at) == at)
        assertTrue("the bench says it touched blind: $benchSaid", benchSaid.any { "rev266_cut" in it && "aveugle" in it })
    }

    @Test
    fun aListStillLoadingIsSaid() {
        begin()
        listStillLoading("rev266_row", 3)
        assertTrue("the bench says the list never came: $benchSaid", benchSaid.any { "rev266_row" in it && "projects_loading" in it })
    }
}
