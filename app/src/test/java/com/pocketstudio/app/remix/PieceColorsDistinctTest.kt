package com.pocketstudio.app.remix

import androidx.compose.ui.graphics.Color
import com.pocketstudio.separation.Demucs
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

/**
 * Lot REMIX-RETOUCHES, R4 (audit remix 12-15, § 6.1): « Aucun bout n'a la couleur d'une puce de piste, et deux bouts
 * voisins n'ont jamais la même. » Neighbours: side by side and one above the other in the three-wide grid.
 */
class PieceColorsDistinctTest {
    private fun far(a: Color, b: Color): Float {
        val r = (a.red - b.red) * 255; val g = (a.green - b.green) * 255; val bl = (a.blue - b.blue) * 255
        return sqrt(r * r + g * g + bl * bl)
    }

    @Test
    fun noPieceLooksLikeAChip() {
        val chips = Demucs.STEMS.indices.map { cutStemColor(it) }
        for (i in 0 until 24) for (c in chips) {
            assertTrue("bout ${i + 1} looks like a chip (${far(pieceColor(i), c)})", far(pieceColor(i), c) >= 80f)
        }
    }

    @Test
    fun neighboursDiffer() {
        for (i in 0 until 24) {
            assertTrue("bouts ${i + 1} and ${i + 2} alike", far(pieceColor(i), pieceColor(i + 1)) >= 80f)
            assertTrue("bouts ${i + 1} and ${i + 4} alike", far(pieceColor(i), pieceColor(i + 3)) >= 80f)
        }
    }
}
