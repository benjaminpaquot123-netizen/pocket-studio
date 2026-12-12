package com.pocketstudio.app.bench

import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot BANC-COMPO-2 (B5, « L'export du banc rend le morceau, pas un son d'essai. »): with a renderer (-Pbench.render, ps_render),
 * the bench's export is the song as the phone's offline engine renders it, from the commands the app sent (its notes, its
 * sounds), never the stand-in tone; a renderer asked for but missing is a clear refusal, never a stand-in sound.
 */
@RunWith(RobolectricTestRunner::class)
class BenchEngineRenderTest {
    @get:Rule val tmp = TemporaryFolder()

    /** A renderer that writes what it was given (its arguments, then the command file) in place of the sound. */
    private fun stubRenderer(): File = tmp.newFile("ps_render").apply {
        writeText("#!/bin/sh\nfor last; do :; done\nin=\"\"\nfor a; do [ \"\$a\" = \"\$last\" ] || in=\"\$a\"; done\n" +
            "{ echo \"ARGS \$*\"; cat \"\$in\"; } > \"\$last\"\n")
        setExecutable(true)
    }

    @Test
    fun theExportIsTheSongRenderedByTheRenderer() {
        val engine = BenchEngine(renderer = stubRenderer())
        engine.renderMs = 0
        val t = engine.exportCreate()
        engine.post(t, 6, 128f, 0, 0)
        engine.post(t, 10, 1f, 0, 4)
        val sound = engine.sampleCreate(FloatArray(96) { 0.5f }, 2, 48_000)
        engine.install(t, CommandSink.Install.PadSample, 3, sound)
        val out = File(tmp.root, "song.wav")
        assertEquals(ExportResult.Ok, engine.exportRender(t, out.path, 96_000L, 4_800L, 0L, false, true, 44_100, 24))
        val text = out.readText()
        assertTrue("rendered as the app writes it: $text", text.startsWith("ARGS --as-app"))
        assertTrue("the song's commands: $text", "C 6 128.0 0 0" in text && "C 10 1.0 0 4" in text)
        assertTrue("its sounds: $text", Regex("SAMPLE 1 2 48000 \\S+\\.f32").containsMatchIn(text) && "PAD 3 1" in text)
        assertTrue("its length and format: $text", "FORMAT 44100 24" in text && "RENDER wav 96000 4800" in text)
    }

    @Test
    fun aMissingRendererIsRefusedNotFaked() {
        val engine = BenchEngine(renderer = File(tmp.root, "absent/ps_render"))
        engine.renderMs = 0
        val t = engine.exportCreate()
        engine.post(t, 10, 1f, 0, 0)
        val out = File(tmp.root, "song.wav")
        assertEquals(ExportResult.IoError, engine.exportRender(t, out.path, 48_000L, 0L, 0L, false, true, 48_000, 32))
        assertTrue("no stand-in sound written", !out.exists())
    }
}
