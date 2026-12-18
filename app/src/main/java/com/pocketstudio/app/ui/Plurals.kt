package com.pocketstudio.app.ui

import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.i18n.trCount

/** "4 mes." / "1 mes.": a number of bars, short, singular for one (English says "1 bar"). */
fun barsShort(bars: Int): String = trCount(bars, "1 mes.", "%d mes.")

/** "3 voix" / "1 voix" (English "1 voice", Dutch "1 stem"). */
fun voicesLabel(voices: Int): String = trCount(voices, "1 voix", "%d voix")

/**
 * Audit ultra round 1, n° 23: a project's length in the same words on the home and in « Mes projets »
 * (« 6 mes. · 0:36 », or « Boucle de 4 mes. » before there is a song), from [com.pocketstudio.model.SongLength].
 * Lot UI-RESTES, CS-8 (tour 13): no count of parts here. It counted the song's rows (« 23 » for 6 parts played again),
 * so the same song had two numbers of parts; the parts are only counted where they are distinct (share, Structure).
 */
fun lengthWords(length: com.pocketstudio.model.SongLength): String? = when {
    !length.loop -> listOf(barsShort(length.bars), "%d:%02d".format(length.seconds / 60, length.seconds % 60)).joinToString(" · ")
    length.bars > 0 -> tr("Boucle de %s", barsShort(length.bars))
    else -> null
}
