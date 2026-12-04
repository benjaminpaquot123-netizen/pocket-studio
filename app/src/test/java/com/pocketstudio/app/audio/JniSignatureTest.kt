package com.pocketstudio.app.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * REV-152: the JNI layer can be checked by a test. Every `external fun` of NativeEngine has its C
 * function in JniBridge.cpp with the same parameters and return type, and no C function is left
 * without its Kotlin side (a wrong one only shows as a crash on the phone, never in a host test).
 */
class JniSignatureTest {
    data class Sig(val name: String, val params: List<String>, val ret: String)

    @Test
    fun everyNativeFunctionMatchesItsCSide() {
        val kotlin = kotlinSide(file("engine/src/main/java/com/pocketstudio/engine/NativeEngine.kt").readText())
        val c = cSide(file("engine/src/main/cpp/android/JniBridge.cpp").readText())
        assertTrue("too few external functions found: ${kotlin.size}", kotlin.size > 50)
        assertEquals(emptyList<String>(), mismatches(kotlin, c))
    }

    @Test
    fun theCheckCatchesAWrongParameterAMissingFunctionAndAWrongReturn() {
        val kotlin = kotlinSide(
            """
            private external fun nativeA(x: Int, y: Float): Boolean
            external fun nativeB(handle: Long): FloatArray
            external fun gone()
            external fun nativeC(): Int
            """.trimIndent(),
        )
        val c = cSide(
            """
            JNIEXPORT jboolean JNICALL Java_com_pocketstudio_engine_NativeEngine_nativeA(JNIEnv*, jobject, jint x, jint y) {
            JNIEXPORT jfloatArray JNICALL Java_com_pocketstudio_engine_NativeEngine_nativeB(JNIEnv* env, jobject,
                                                                                        jlong handle) {
            JNIEXPORT void JNICALL Java_com_pocketstudio_engine_NativeEngine_nativeC(JNIEnv*, jobject) {
            JNIEXPORT void JNICALL Java_com_pocketstudio_engine_NativeEngine_orphan(JNIEnv*, jobject) {
            """.trimIndent(),
        )
        val found = mismatches(kotlin, c)
        assertEquals(found.toString(), 4, found.size)
        assertTrue(found.any { it.startsWith("nativeA") })
        assertTrue(found.any { it.startsWith("gone") })
        assertTrue(found.any { it.startsWith("nativeC") })
        assertTrue(found.any { it.startsWith("orphan") })
    }

    private fun file(path: String): File = listOf(File(path), File("../$path")).first { it.exists() }

    private val kotlinTypes = mapOf(
        "Int" to "jint", "Long" to "jlong", "Float" to "jfloat", "Double" to "jdouble", "Boolean" to "jboolean",
        "Short" to "jshort", "Byte" to "jbyte", "String" to "jstring", "FloatArray" to "jfloatArray",
        "IntArray" to "jintArray", "LongArray" to "jlongArray", "ByteArray" to "jbyteArray",
        "ShortArray" to "jshortArray", "DoubleArray" to "jdoubleArray", "BooleanArray" to "jbooleanArray",
        "Unit" to "void",
    )

    private fun jni(kotlinType: String): String {
        val t = kotlinType.trim().removeSuffix("?")
        return kotlinTypes[t] ?: if (t.startsWith("Array<")) "jobjectArray" else "jobject"
    }

    private fun kotlinSide(text: String): Map<String, Sig> =
        Regex("""external\s+fun\s+(\w+)\s*\(([^)]*)\)\s*(?::\s*([\w?<>]+))?""").findAll(text).associate { m ->
            val name = m.groupValues[1]
            val params = m.groupValues[2].split(',').map { it.trim() }.filter { it.isNotEmpty() }
                .map { jni(it.substringAfter(':')) }
            name to Sig(name, params, jni(m.groupValues[3].ifEmpty { "Unit" }))
        }

    private fun cSide(text: String): Map<String, Sig> =
        Regex("""JNIEXPORT\s+(\w+)\s+JNICALL\s+Java_com_pocketstudio_engine_NativeEngine_(\w+)\s*\(([^)]*)\)""")
            .findAll(text).associate { m ->
                val name = m.groupValues[2].replace("_1", "_")
                val all = m.groupValues[3].split(',').map { it.trim() }.filter { it.isNotEmpty() }
                // The first two are JNIEnv* and the object (NativeEngine is a Kotlin object).
                val params = all.drop(2).map { it.split(Regex("\\s+"))[0].removeSuffix("*") }
                name to Sig(name, params, m.groupValues[1])
            }

    private fun mismatches(kotlin: Map<String, Sig>, c: Map<String, Sig>): List<String> {
        val out = mutableListOf<String>()
        for ((name, k) in kotlin.toSortedMap()) {
            val n = c[name]
            when {
                n == null -> out += "$name: no C function"
                n.params != k.params -> out += "$name: Kotlin ${k.params}, C ${n.params}"
                n.ret != k.ret -> out += "$name: returns ${k.ret} in Kotlin, ${n.ret} in C"
            }
        }
        for (name in c.keys - kotlin.keys) out += "$name: C function without its Kotlin side"
        return out
    }
}
