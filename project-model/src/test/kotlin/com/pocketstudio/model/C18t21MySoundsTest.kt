package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** C18T-21: a sound removed from a damaged list, and the family of a sound kept from a pad. */
class C18t21MySoundsTest {
    @get:Rule val tmp = TemporaryFolder()
    private val dir get() = File(tmp.root, MySoundStore.DIR)
    private val index get() = File(dir, MySoundStore.INDEX)

    private fun keep(name: String): File {
        val s = MySoundStore(dir)
        val f = s.newFile()
        f.writeBytes(ByteArray(64) { 1 })
        s.add(MySound(f.nameWithoutExtension, name, "vocal", f.name, 1.0))
        return f
    }

    private fun edit(from: String, to: String) {
        val text = index.readText()
        assertTrue("the test's own hypothesis: $from is in the list", from in text)
        index.writeText(text.replaceFirst(from, to))
    }

    /** « Voix » names the file of « Boucle », whose entry is refused; a sound is added, then « Voix » removed. */
    @Test
    fun aSoundAddedBeforeTheRemovalKeepsTheOtherFile() {
        val voice = keep("Voix")
        val loop = keep("Boucle")
        edit("\"file\":\"${voice.name}\"", "\"file\":\"${loop.name}\"")
        edit("\"id\":\"${loop.nameWithoutExtension}\"", "\"id\":\"../x\"")
        keep("Nouveau")
        assertTrue(MySoundStore(dir).delete(voice.nameWithoutExtension))
        assertTrue("the file of « Boucle » went with « Voix »", loop.isFile)
    }

    /** The end of « Voix » and the start of « Boucle » are lost, with no seam to see. */
    @Test
    fun twoEntriesMeltedWithoutASeamKeepTheOtherFile() {
        val voice = keep("Voix")
        val loop = keep("Boucle")
        val text = index.readText()
        val first = text.indexOf("\"kind\"")
        index.writeText(text.substring(0, first) + text.substring(text.indexOf("\"kind\"", first + 1)))
        assertEquals("the test's own hypothesis: one entry on the other's file", listOf("Voix" to loop.name), MySoundStore(dir).list().map { it.name to it.file })
        assertTrue(MySoundStore(dir).delete(voice.nameWithoutExtension))
        assertTrue("the file of « Boucle » went with « Voix »", loop.isFile)
    }

    @Test
    fun controlASoundRemovedFromAWholeListTakesItsFile() {
        val voice = keep("Voix")
        val loop = keep("Boucle")
        assertTrue(MySoundStore(dir).delete(voice.nameWithoutExtension))
        assertFalse(voice.exists())
        assertTrue(loop.isFile)
    }

    /** V1-166: a whistle on the kick's pad is no kick. */
    @Test
    fun aWhistleOnTheKickPadIsNoKick() {
        for (lane in 0..15) for (name in listOf("Sifflet", "Mon cri", "Micro 12:31:05", "Tomate", "Merci"))
            assertEquals("« $name » on pad ${lane + 1}", MySounds.DEFAULT_KIND, MySounds.kindOfPad(MySounds.padKind(lane), 0.4, name))
    }

    @Test
    fun controlADrumSaidByItsNameKeepsItsFamily() {
        assertEquals("kick", MySounds.kindOfPad("kick", 0.4, "Mon kick"))
        assertEquals("kick", MySounds.kindOfPad("kick", 0.4, "Kick2 sec"))
        assertEquals("snare", MySounds.kindOfPad("snare", 0.4, "Caisse claire"))
        assertEquals("open_hat", MySounds.kindOfPad("open_hat", 0.4, "Charley ouvert"))
        assertEquals("loop", MySounds.kindOfPad("kick", 9.0, "Mon kick"))
        assertEquals("vocal", MySounds.kindOfPad("kick", 0.4, "Voix 1"))
    }

    /** The name wins over the pad: a clap put on the kick's pad is a clap. */
    @Test
    fun aClapOnTheKickPadIsAClap() {
        assertNotEquals("kick", MySounds.kindOfPad("kick", 0.4, "Clap sec"))
    }
}
