package com.pocketstudio.app.human

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * LOT-SESSION-SYNTH-2 (P-g6): the piano roll's grid is a canvas whose notes are drawn, with no node each. The seat's screen
 * in text wrote it « dessin » alone: four notes written by four touches were invisible to the seat. A drawing whose
 * description counts what it draws (« Grille des notes : 4 notes ») shows that count, as a person sees the notes; an
 * icon's TalkBack name stays unsaid (R1).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class HumanTesterSeesDrawnNotesTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theSeatSeesHowManyNotesTheGridDraws() {
        compose.setContent {
            Column {
                Text("Synthé")
                Canvas(Modifier.size(200.dp, 120.dp).testTag("piano_roll").semantics { contentDescription = "Grille des notes : 4 notes" }) {
                    repeat(4) { i -> drawRect(Color.Green, topLeft = androidx.compose.ui.geometry.Offset(i * 40f, i * 20f), size = androidx.compose.ui.geometry.Size(30f, 10f)) }
                }
                Canvas(Modifier.size(24.dp).semantics { contentDescription = "Plus de choix" }) { drawCircle(Color.Gray, 4f) }
            }
        }
        compose.waitForIdle()
        val screen = ApplicationProvider.getApplicationContext<android.app.Application>().resources.displayMetrics
        val lines = ScreenText(compose, screen, reads = true, rtl = false).read().lines
        assertTrue("the grid's drawn notes, counted:\n" + lines.joinToString("\n"), lines.any { it.startsWith("dessin") && "4 notes" in it })
        assertFalse("a drawing's TalkBack name with no count stays unsaid:\n" + lines.joinToString("\n"), lines.any { "Plus de choix" in it })
    }
}
