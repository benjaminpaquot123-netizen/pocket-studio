package com.pocketstudio.app.rhythm

import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadSample
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Lot C18T-N8 (rest of C18T-74): a sound's long name, cut, never ends on half an emoji. */
class C18tN8PadNamesTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val letters = "a".repeat(PadSample.MAX_NAME - 1)
    private val long = letters + "\uD83C\uDFB9 piano"

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }

    @Test
    fun anImportedFilesNameKeepsItsEmojiWhole() = assertEquals(letters, PadSamples.nameFrom("$long.wav"))

    @Test
    fun aPadsSoundKeepsItsEmojiWhole() {
        // The engine stood in for: a sound handed over gets a handle, the rest does nothing.
        NativeEngine.sink = java.lang.reflect.Proxy.newProxyInstance(CommandSink::class.java.classLoader, arrayOf(CommandSink::class.java)) { _, m, _ ->
            if (m.returnType == Long::class.javaPrimitiveType) 1L else null
        } as CommandSink
        val (sample, _) = PadSamples(tmp.newFolder("samples")).add(Pcm(FloatArray(480), 1, 48_000), long)
        assertEquals(letters, sample.name)
    }

    /** Witness: a name that fits keeps its emoji. */
    @Test
    fun aNameThatFitsIsUntouched() = assertEquals("kick \uD83C\uDFB9", PadSamples.nameFrom("kick \uD83C\uDFB9.wav"))
}
