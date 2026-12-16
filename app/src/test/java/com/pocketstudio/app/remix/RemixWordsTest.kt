package com.pocketstudio.app.remix

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Lot CODE-REMIX (v36), D6: the Remix says « morceau » only for the user's own project (« Retirer du morceau »,
 * « Dans le morceau »). The imported song is a « chanson », a stretch of one of its tracks a « bout » (the atelier's
 * word). Texts that still called the song or a stretch « morceau » mixed the two up.
 */
class RemixWordsTest {
    private val sources = listOf("src/main/java/com/pocketstudio/app/remix", "app/src/main/java/com/pocketstudio/app/remix")
        .map(::File).first { it.isDirectory }
        .listFiles { f -> f.extension == "kt" }!!.sortedBy { it.name }
    private val text = sources.joinToString("\n") { it.readText() }

    @Test fun theSongIsAChansonAndAStretchABout() {
        val old = listOf(
            "Ce morceau de la piste est muet",
            "Choisis d'abord un morceau de la piste",
            "Les pistes de ce morceau ne sont plus",
            "Choisis un morceau de l'appareil",
            "Calage du morceau au tempo",
            "prends un morceau plus court",
            "essaie un morceau plus court",
        )
        val left = old.filter { it in text }
        assertTrue("old words still in the Remix: $left", left.isEmpty())
        val new = listOf(
            "Ce bout de la piste est muet : rien n'a été posé.",
            "Choisis d'abord un bout de la piste : glisse le doigt sur sa courbe.",
            "Les pistes de cette chanson ne sont plus sur l'appareil : sépare-la à nouveau.",
            "Choisis une chanson de l'appareil : l'appli la sépare en batterie, basse, voix et le reste.",
            "Calage de la chanson au tempo…",
            "prends une chanson plus courte.",
            "Mémoire insuffisante : essaie une chanson plus courte.",
        )
        val missing = new.filter { it !in text }
        assertTrue("new words missing from the Remix: $missing", missing.isEmpty())
    }
}
