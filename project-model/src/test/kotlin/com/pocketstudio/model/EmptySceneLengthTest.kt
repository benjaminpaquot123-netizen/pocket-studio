package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** REV-74: an empty scene at the end keeps the length the user gave it; a slot only tapped leaves no trail. */
class EmptySceneLengthTest {
    private fun twoScenes(): Project {
        val a = Project().let { it.copy(drums = it.drums.toggle(0, 0)) }.sanitized()
        return a.switchScene(1)
    }

    @Test
    fun anEmptyLastSceneWithItsOwnLengthStays() {
        val b = twoScenes()
        val longer = b.copy(drums = b.drums.withSteps(32)).sanitized()
        val back = longer.switchScene(0).sanitized()
        assertEquals(2, back.allScenes.size)
        assertEquals(32, back.allScenes[1].drums.steps)
        assertEquals(32, back.switchScene(1).drums.steps)
    }

    @Test
    fun aSlotOnlyTappedStillGoes() {
        val back = twoScenes().switchScene(0).sanitized()
        assertEquals(1, back.allScenes.size)
        val far = twoScenes().switchScene(5).switchScene(0)
        assertEquals(1, far.allScenes.size)
    }
}
