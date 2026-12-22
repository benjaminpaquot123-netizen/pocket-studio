package com.pocketstudio.app.retours

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone « fichiers »: « Mode retours » loses or mislabels what the tester made, red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18FichiersRetoursTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val folder get() = File(context.filesDir, Retours.DIR)

    @Before
    fun fresh() {
        Retours.resetForTests()
        folder.deleteRecursively()
        SettingsStore.forgetForTests()
        SettingsStore.load(context)
        Retours.attach(context)
        Retours.flush()
    }

    @After
    fun back() {
        Retours.resetForTests()
        folder.deleteRecursively()
        SettingsStore.forgetForTests()
    }

    /** One long recording cut in eleven files: « Vidéo 2 » is the second one, not the tenth. */
    @Test
    fun theTenthVideoIsNotTheSecond() {
        val videos = Retours.videosDir()!!.apply { mkdirs() }
        for (n in 1..11) File(videos, SegmentNames.name("20261028-101500", n)).writeBytes(ByteArray(10))
        assertEquals((1..11).toList(), Retours.videos().map { it.nameWithoutExtension.substringAfterLast('-').toInt() })
    }

    /** Two recordings, a note in each: the notes say which of the two videos to look at. */
    @Test
    fun notesOfTwoRecordingsNameTwoVideos() {
        Retours.segmentStarted(1, Retours.clock())
        Retours.addNote("Premier film", null)
        Retours.recordingEnded(null)
        Retours.segmentStarted(1, Retours.clock())
        Retours.addNote("Second film", null)
        Retours.recordingEnded(null)
        val md = Retours.notesMarkdown(Retours.notes.value, listOf(SegmentNames.name("20261028-101500", 1), SegmentNames.name("20261028-113000", 1)))
        val where = md.lines().filter { "Vidéo" in it && !it.startsWith("- Vidéos") && !it.startsWith("- Journal") }
        assertEquals("two notes placed:\n$md", 2, where.size)
        // The second one says its own video, by its rank in the list to send or by its file's name.
        assertTrue("the second note sends to the first video: $where", Regex("Vidéo [23]\\b").containsMatchIn(where[1]) || "113000" in where[1])
    }

    /** notes.zip cannot be made (a full phone): the notes are not said absent, « Rien à envoyer » would lead to erasing them. */
    @Test
    fun aNotesFileThatCannotBeMadeIsSaid() {
        Retours.addNote("Trop de boutons", null)
        Retours.flush()
        File(folder, "export").apply { deleteRecursively(); writeText("in the way") }
        val files = Retours.exportFiles()
        assertTrue("nothing offered and nothing said (${Retours.message.value})", files.isNotEmpty() || Retours.message.value != null)
    }

    /** « Note enregistrée » is true: a note that could not be written is still there after the app closed, or is said. */
    @Test
    fun aNoteThatCouldNotBeWrittenIsSaid() {
        File(folder, "notes.jsonl").apply { deleteRecursively(); mkdirs() }
        Retours.addNote("Trop de boutons", null)
        Retours.flush()
        val said = Retours.message.value
        Retours.resetForTests()
        Retours.attach(context)
        Retours.flush()
        assertTrue("lost without a word", Retours.notes.value.isNotEmpty() || said != null)
    }

    /** The app killed while filming: the file it left has no index, no player opens it. Not offered as « Vidéo 1 ». */
    @Test
    fun aVideoLeftUnfinishedIsNotOfferedAsAVideo() {
        val videos = Retours.videosDir()!!.apply { mkdirs() }
        Retours.recordingFile = File(videos, SegmentNames.name("20261028-101500", 1))
        Retours.segmentStarted(1, Retours.clock())
        Retours.flush()
        // As a killed muxer leaves it: the « ftyp » box, then sound and pictures, never a « moov ».
        File(videos, SegmentNames.name("20261028-101500", 1)).writeBytes(byteArrayOf(0, 0, 0, 24) + "ftypmp42".toByteArray() + ByteArray(12) + byteArrayOf(0, 0, 16, 0) + "mdat".toByteArray() + ByteArray(4088))
        Retours.resetForTests()
        Retours.attach(context)
        Retours.flush()
        assertTrue("offered as a whole video, said: ${Retours.message.value}", Retours.videos().isEmpty() || Retours.message.value != null)
    }
}
