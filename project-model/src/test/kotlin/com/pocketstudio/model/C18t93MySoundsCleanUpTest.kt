package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Lot C18T-93: [MySoundStore.cleanUp] never takes a kept sound because the list is damaged, lost or partly refused. */
class C18t93MySoundsCleanUpTest {
    @get:Rule val tmp = TemporaryFolder()

    private val dir get() = File(tmp.root, MySoundStore.DIR)
    private val index get() = File(dir, MySoundStore.INDEX)

    private fun keep(name: String): File {
        val store = MySoundStore(dir)
        val f = store.newFile()
        f.writeBytes(ByteArray(64))
        store.add(MySound(f.nameWithoutExtension, name, "vocal", f.name, seconds = 2.0, createdAt = 1L))
        return f
    }

    /** The application started again hours later, when every file is old enough to be removed. */
    private fun hoursLater() {
        val now = System.currentTimeMillis()
        dir.listFiles()!!.forEach { it.setLastModified(now - 2 * MySoundStore.STALE_MS) }
        val store = MySoundStore(dir)
        store.cleanUp(now)
        store.list()
    }

    /** [damage] done to the list of two sounds: they outlive two starts, a new sound, and two more starts. */
    private fun soundsOutlive(damage: () -> Unit) {
        val sounds = listOf(keep("Voix"), keep("Boucle"))
        damage()
        repeat(2) {
            hoursLater()
            assertEquals("after start ${it + 1}", 2, sounds.count { f -> f.exists() })
        }
        val new = keep("Nouveau")
        repeat(2) {
            hoursLater()
            assertEquals("after a new sound, start ${it + 1}", 2, sounds.count { f -> f.exists() })
        }
        assertTrue(new.exists())
        assertTrue("the new sound is listed", MySoundStore(dir).list().any { it.name == "Nouveau" })
    }

    // ---- 1 and 3: unreadable, set aside, then started again

    @Test fun anUnreadableList() = soundsOutlive { index.writeText("{ pas du json") }

    @Test fun aListCutInTheMiddle() = soundsOutlive { index.readBytes().let { index.writeBytes(it.copyOf(it.size / 2)) } }

    @Test fun anEmptyFile() = soundsOutlive { index.writeBytes(ByteArray(0)) }

    @Test fun aFileOfZeros() = soundsOutlive { index.writeBytes(ByteArray(index.length().toInt())) }

    /** Whole JSON, but no list in it: not the list of someone who keeps nothing. */
    @Test fun aFileWithoutItsList() = soundsOutlive { index.writeText("{}") }

    @Test fun aNullList() = soundsOutlive { index.writeText("""{"version":1,"sounds":null}""") }

    // ---- 2: no list at all

    @Test fun aLostList() = soundsOutlive { assertTrue(index.delete()) }

    /** The new sound comes before any clean-up: the list it starts names it alone. */
    @Test
    fun aLostListThenANewSoundFirst() {
        val old = keep("Voix")
        assertTrue(index.delete())
        keep("Nouveau")
        repeat(2) { hoursLater() }
        assertTrue(old.exists())
    }

    // ---- 4: readable, some entries refused

    private fun edit(from: String, to: String) {
        val text = index.readText()
        assertTrue("nothing to damage", from in text)
        index.writeText(text.replace(from, to))
    }

    @Test fun anEntryWhoseIdIsRefused() = soundsOutlive { MySoundStore(dir).list().first().let { edit("\"id\":\"${it.id}\"", "\"id\":\"../${it.id}\"") } }

    @Test fun anEntryWhoseFileIsRefused() = soundsOutlive { MySoundStore(dir).list().first().let { edit("\"file\":\"${it.file}\"", "\"file\":\"\"") } }

    @Test fun twoEntriesWithTheSameId() = soundsOutlive { MySoundStore(dir).list().let { (a, b) -> edit("\"id\":\"${b.id}\"", "\"id\":\"${a.id}\"") } }

    /** A name damaged into another plausible one: the entry has no file, the file no entry. */
    @Test fun anEntryThatNamesAnotherFile() = soundsOutlive { MySoundStore(dir).list().first().let { edit("\"file\":\"${it.file}\"", "\"file\":\"x${it.file}\"") } }

    /** The refused entry leaves the list at its next writing: what it said is kept beside. */
    @Test
    fun whatARefusedEntrySaidIsNotLost() {
        val voice = keep("Voix")
        keep("Boucle")
        edit("\"id\":\"${voice.nameWithoutExtension}\"", "\"id\":\"../x\"")
        keep("Nouveau")
        assertEquals(listOf("Boucle", "Nouveau"), MySoundStore(dir).list().map { it.name })
        assertTrue(dir.listFiles()!!.any { it.name.endsWith(".json") && "Voix" in it.readText() })
    }

    /** Two entries on one file: the other file, a kept sound, is named by nobody. */
    @Test fun twoEntriesOnTheSameFile() = soundsOutlive { MySoundStore(dir).list().let { (a, b) -> edit("\"file\":\"${a.file}\"", "\"file\":\"${b.file}\"") } }

    /** Same list, then one of the two entries deleted: the file the other one plays stays, and so does the lost one. */
    @Test
    fun deletingOneOfTwoEntriesOnTheSameFileKeepsTheOther() {
        val voice = keep("Voix")
        val loop = keep("Boucle")
        edit("\"file\":\"${voice.name}\"", "\"file\":\"${loop.name}\"")
        assertTrue(MySoundStore(dir).delete(voice.nameWithoutExtension))
        repeat(2) { hoursLater() }
        assertTrue("the file still listed", loop.exists())
        assertTrue("the file nobody lists", voice.exists())
        assertEquals(listOf("Boucle"), MySoundStore(dir).list().map { it.name })
    }

    /** A second accident, after a first one already remembered: what its refused entry said is kept too. */
    @Test
    fun whatARefusedEntrySaidIsNotLostAfterAFirstAccident() {
        keep("Voix")
        assertTrue(index.delete())
        val loop = keep("Boucle")
        edit("\"id\":\"${loop.nameWithoutExtension}\"", "\"id\":\"../x\"")
        keep("Nouveau")
        assertEquals(listOf("Nouveau"), MySoundStore(dir).list().map { it.name })
        assertTrue(dir.listFiles()!!.any { it.name.endsWith(".json") && "Boucle" in it.readText() })
    }

    /** Remembering stays small: later changes to a list that is whole again leave nothing more beside it. */
    @Test
    fun controlOneAccidentIsRememberedOnce() {
        val voice = keep("Voix")
        keep("Boucle")
        edit("\"id\":\"${voice.nameWithoutExtension}\"", "\"id\":\"../x\"")
        repeat(4) { keep("Nouveau") }
        assertEquals("the list and one memory of it", 2, dir.listFiles()!!.count { !it.name.endsWith(".wav") })
    }

    // ---- a hole in the list that still reads: two entries become one

    /** From [from] in the first entry to [to] in the second one, the bytes are zeros, or gone. */
    private fun hole(from: String, to: String, zeros: Boolean) {
        val text = index.readText()
        val start = text.indexOf(from)
        val end = text.indexOf(to, text.indexOf("{\"id\"", start))
        assertTrue(start in 1 until end)
        index.writeText(text.replaceRange(start, end, if (zeros) "\u0000".repeat(end - start) else ""))
    }

    @Test fun twoEntriesMeltedByZeros() = soundsOutlive { hole("Voix", "\",\"kind\"", zeros = true) }

    @Test fun twoEntriesMeltedByMissingBytes() = soundsOutlive { hole("\"createdAt\"", "\"name\"", zeros = false) }

    /** The seam falls so well that no key is there twice: the first sound's id, the second one's file. */
    @Test fun twoEntriesMeltedWithoutASeam() = soundsOutlive { hole("\"kind\"", "\"kind\"", zeros = false) }

    /** Zeros anywhere, of any length: no sound goes. */
    @Test
    fun zerosAnywhereInTheList() {
        val sounds = List(4) { keep("Son $it") }
        val good = index.readBytes()
        val random = java.util.Random(93)
        repeat(400) { round ->
            dir.listFiles()!!.filter { it !in sounds }.forEach { it.delete() }
            val from = random.nextInt(good.size)
            val to = (from + 1 + random.nextInt(good.size / 2)).coerceAtMost(good.size)
            index.writeBytes(good.copyOf().also { it.fill(0, from, to) })
            hoursLater()
            assertEquals("round $round, zeros from $from to $to", 4, sounds.count { it.exists() })
        }
    }

    /** The first entry names the second one's file, and the second one is refused: its sound outlives the first. */
    @Test
    fun deletingAnEntryKeepsTheFileOfARefusedOne() {
        val voice = keep("Voix")
        val loop = keep("Boucle")
        edit("\"file\":\"${voice.name}\"", "\"file\":\"${loop.name}\"")
        edit("\"id\":\"${loop.nameWithoutExtension}\"", "\"id\":\"../x\"")
        assertTrue(MySoundStore(dir).delete(voice.nameWithoutExtension))
        repeat(2) { hoursLater() }
        assertTrue(loop.exists())
        assertTrue(voice.exists())
    }

    /** A list that cannot be written again (no room): one memory of it, not one more at each try. */
    @Test
    fun failedWritesLeaveOneMemory() {
        val voice = keep("Voix")
        val loop = keep("Boucle")
        edit("\"id\":\"${voice.nameWithoutExtension}\"", "\"id\":\"../x\"")
        val said = index.readText()
        assertTrue(File(dir, "${MySoundStore.INDEX}.tmp").mkdir())
        repeat(3) {
            assertTrue(runCatching { MySoundStore(dir).rename(loop.nameWithoutExtension, "Autre $it") }.isFailure)
            Thread.sleep(3)
        }
        assertEquals(said, index.readText())
        assertEquals(1, dir.listFiles()!!.count { it.name.startsWith("index-incomplet-") })
    }

    /** A list written before the songs' pieces (no setId, start, end) is whole: the clean-up works beside it. */
    @Test
    fun controlAnOlderListIsWhole() {
        val voice = keep("Voix")
        edit(",\"setId\":\"\",\"start\":-1,\"end\":-1", "")
        val left = File(dir, "reste.wav").apply { writeBytes(ByteArray(8)) }
        hoursLater()
        assertFalse(left.exists())
        assertTrue(voice.exists())
    }

    // ---- 5: controls, the ordinary clean-up

    @Test
    fun controlAnOldLeftoverBesideAWholeListIsRemoved() {
        val kept = keep("Voix")
        val leftover = File(dir, "reste.wav").apply { writeBytes(ByteArray(8)) }
        val half = File(dir, "reste2.wav.tmp").apply { writeBytes(ByteArray(8)) }
        hoursLater()
        assertFalse(leftover.exists())
        assertFalse(half.exists())
        assertTrue(kept.exists())
    }

    /** Every sound deleted by the user: an empty list is a whole one. */
    @Test
    fun controlAnOldLeftoverBesideAListEmptiedByTheUserIsRemoved() {
        val kept = keep("Voix")
        assertTrue(MySoundStore(dir).delete(kept.nameWithoutExtension))
        val leftover = File(dir, "reste.wav").apply { writeBytes(ByteArray(8)) }
        hoursLater()
        assertFalse(leftover.exists())
    }

    /** The first sounds ever kept, in a folder that had no list: still an ordinary library. */
    @Test
    fun controlTheFirstSoundsLeaveTheCleanUpAtWork() {
        keep("Voix")
        keep("Boucle")
        assertEquals("nothing beside the list and the sounds", 3, dir.listFiles()!!.size)
        val leftover = File(dir, "reste.wav").apply { writeBytes(ByteArray(8)) }
        hoursLater()
        assertFalse(leftover.exists())
        assertEquals(2, MySoundStore(dir).list().size)
    }
}
