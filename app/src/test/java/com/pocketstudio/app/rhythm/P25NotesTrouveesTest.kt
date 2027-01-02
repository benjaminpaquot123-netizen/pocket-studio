package com.pocketstudio.app.rhythm

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** C18-rythme-102: « Une seule note trouvée : je lis « en 1 note », pas « en 1 notes ». » */
class P25NotesTrouveesTest {
    /** The notes found in a stem are counted by the plural rule, never written « %d notes » in the sentence. */
    @Test
    fun theNotesFoundAreCountedByThePluralRule() {
        val file = listOf("src/main/java", "app/src/main/java").map { File(it, "com/pocketstudio/app/rhythm/RvmStemToNotes.kt") }.first { it.isFile }
        val said = Regex("""(?<![A-Za-z])tr\(\s*"((?:[^"\\]|\\.)*)"""").findAll(file.readText()).map { it.groupValues[1] }.toList()
        assertEquals(emptyList<String>(), said.filter { Regex("""%(\d\\\$)?d notes""").containsMatchIn(it) })
    }
}
