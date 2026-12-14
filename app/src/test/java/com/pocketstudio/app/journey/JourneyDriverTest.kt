package com.pocketstudio.app.journey

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** [Journey] only uses its driver's six moves: a touch waits for a single, still node, brings it into view, then touches it. */
class JourneyDriverTest {
    private class Fake : JourneyDriver {
        val moves = ArrayList<String>()
        var copies = 2
        override fun count(tag: String, merged: Boolean): Int = if (tag == "intro") 0 else if (merged) copies else 1
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) { moves += "scroll $tag" }
        override fun click(tag: String) { moves += "click $tag" }
        override fun idle(ms: Long) { copies = 1; moves += "idle" }
        override fun tags(pattern: Regex) = listOf("key_60", "key_61").filter(pattern::matches)
    }

    @Test
    fun aTapWaitsForOneCopyThenScrollsAndTouches() {
        val d = Fake()
        Journey(d).tap("go")
        assertEquals(listOf("scroll go", "click go"), d.moves.filter { it != "idle" })
        assertEquals("idle", d.moves.first())
        assertEquals(listOf("key_60", "key_61"), Journey(d).tagsMatching(Journey.KEY))
    }

    /**
     * The assistant's style card as on the phone (report 0.22.1-3, Lo-fi): a toggle whose « Choisir ce style » shows
     * [openMs] after the touch that opened it, and that loses its first [lost] touches.
     */
    private class Wizard(private val openMs: Long, private var lost: Int = 0) : JourneyDriver {
        val moves = ArrayList<String>()
        private var openAt = -1L
        private var chosen = false
        private fun shown(tag: String) = when (tag) {
            "wizard", "wizard_style_lofi" -> true
            "wizard_style_choose_lofi" -> openAt >= 0 && System.currentTimeMillis() >= openAt
            "wizard_create_now" -> chosen
            else -> false
        }
        override fun count(tag: String, merged: Boolean) = if (shown(tag)) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) {}
        override fun click(tag: String) {
            moves += tag
            when (tag) {
                "wizard_style_lofi" -> if (lost > 0) lost-- else openAt = if (openAt >= 0) -1L else System.currentTimeMillis() + openMs
                "wizard_style_choose_lofi" -> chosen = true
            }
        }
        override fun idle(ms: Long) = Thread.sleep(minOf(ms, 20))
        override fun tags(pattern: Regex) = emptyList<String>()
    }

    @Test
    fun aStyleCardSlowToOpenIsNotFoldedByASecondTouchAndALostTouchIsTriedAgain() {
        val slow = Wizard(openMs = 5_500)
        Journey(slow).chooseStyle("lofi", "chill")
        assertEquals(listOf("wizard_style_lofi", "wizard_style_choose_lofi"), slow.moves)
        val lost = Wizard(openMs = 0, lost = 1)
        Journey(lost).chooseStyle("lofi", "chill")
        assertTrue(lost.moves.toString(), lost.moves.takeLast(1) == listOf("wizard_style_choose_lofi"))
        assertEquals(2, lost.moves.count { it == "wizard_style_lofi" })
    }
}
