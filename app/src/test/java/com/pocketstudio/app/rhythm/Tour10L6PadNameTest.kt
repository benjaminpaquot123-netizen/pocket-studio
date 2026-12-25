package com.pocketstudio.app.rhythm

import com.pocketstudio.model.PadVoice
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Tour 10, lot L6 (chef's addition): « Sur la grille rythmique, la ligne du kick porte un nom, jamais une case vide. »
 * A studio voice the pad screen has no word for (a kind with no name, such as a sampled kick) left the kick's row
 * nameless: the name now falls back to the pad's standard kit name.
 */
class Tour10L6PadNameTest {
    @Test fun kickWithUnnamedVoiceKeepsItsKitName() {
        val project = Project().copy(padVoices = mapOf(0 to PadVoice(kind = 99)))
        assertEquals(DrumKitInfo.names[0], padName(project, 0))
    }
}
