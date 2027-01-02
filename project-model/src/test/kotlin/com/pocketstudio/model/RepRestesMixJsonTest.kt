package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The two fields of lot REP-RESTES-MIX (Insert.bySweep, Channel.fxMade): a project of before opens whole, a new one keeps them. */
class RepRestesMixJsonTest {
    private val song: Project by lazy {
        val style = StarterWizard.STYLES.first { it.id == "techno" }
        val parts = StarterWizard.Part.entries.mapNotNull { part -> StarterWizard.soundsFor(part, style).firstOrNull()?.let { part to it } }.toMap()
        StarterWizard.build(style, style.lines.associate { it.role to null }, style.melody.mood, parts)
    }

    private fun String.without(field: String) = replace(Regex(",\\s*\"$field\":\\s*[-\\w]+"), "")

    @Test
    fun aProjectWithoutTheAssistantsMarkOpensWhole() {
        val json = ProjectJson.encode(song)
        assertTrue("the assistant's effects are not marked", "\"fxMade\"" in json)
        val old = json.without("fxMade")
        assertFalse("\"fxMade\"" in old)
        val opened = ProjectJson.decode(old)
        assertEquals("something was lost", old, ProjectJson.encode(opened))
        assertEquals(song, ProjectJson.decode(json))
    }

    @Test
    fun aProjectWithoutTheSweepsMarkOpensWhole() {
        val filter = "{\"type\":${EffectType.FILTER.ordinal},\"params\":[0.5,0.2,0.0,0.0],\"bypass\":false"
        val made = "{\"mixer\":{\"channels\":[{\"inserts\":[$filter,\"bySweep\":true}]}]}}"
        val now = ProjectJson.decode(made)
        assertTrue("the sweep's mark is lost on saving", "\"bySweep\"" in ProjectJson.encode(now))
        assertEquals(now, ProjectJson.decode(ProjectJson.encode(now)))
        val opened = ProjectJson.decode(made.without("bySweep"))
        assertFalse("\"bySweep\"" in ProjectJson.encode(opened))
        assertEquals(listOf(0.5f, 0.2f, 0f, 0f), opened.mixer.channels[0].inserts[0].params)
        assertEquals(EffectType.FILTER, opened.mixer.channels[0].inserts[0].effect)
    }

    /** The marks change nothing heard: neither a frozen track nor a step of the Guide goes out of date with them. */
    @Test
    fun theMarksLeaveTheSavedPrintsAlone() {
        assertEquals(Insert.of(EffectType.FILTER).hashCode(), Insert.SWEPT.hashCode())
        assertEquals(Insert.of(EffectType.FILTER).toString(), Insert.SWEPT.toString())
        assertEquals(Channel().toString(), Channel(fxMade = 5L).toString())
        // Every other field is in the text: one added later is not forgotten.
        fun fields(d: kotlinx.serialization.descriptors.SerialDescriptor) = (0 until d.elementsCount).map(d::getElementName)
        for (f in fields(Channel.serializer().descriptor) - "fxMade") assertTrue(f, "$f=" in Channel().toString())
        for (f in fields(Insert.serializer().descriptor) - "bySweep") assertTrue(f, "$f=" in Insert().toString())
    }

    /** A project that never met either writes neither: its file is the one of before. */
    @Test
    fun control_anEmptyProjectWritesNeither() {
        val json = ProjectJson.encode(Project())
        assertFalse("\"bySweep\"" in json || "\"fxMade\"" in json)
    }
}
