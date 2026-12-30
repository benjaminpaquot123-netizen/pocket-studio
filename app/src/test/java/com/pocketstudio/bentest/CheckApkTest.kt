package com.pocketstudio.bentest

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Lot BENTEST-NEUF, retour de la simulation, point 5: scripts/bentest/check-apk.sh lets the APK of the new home through,
 * and refuses one without its report button or with a menu of before. The script itself runs, over a made-up APK (its
 * « dex » is the dump's own text) and a made-up SDK (dexdump prints that text); no APK is built.
 */
class CheckApkTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val racine = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "settings.gradle.kts").exists() }
    private val script = File(racine, "scripts/bentest/check-apk.sh")

    /** The tags BenStudio Test's own code holds today. */
    private val duBanc: Set<String> = File(racine, "app/src/benTest/java").walkTopDown().filter { it.extension == "kt" }
        .flatMap { Regex("\"(bentest_[a-z0-9_]+)\"").findAll(it.readText()).map { m -> m.groupValues[1] } }.toSet()

    private fun outil(sdk: File, nom: String, corps: String) = File(sdk, nom).apply { writeText("#!/usr/bin/env bash\n$corps\n"); setExecutable(true) }

    /** The script's exit code and words over an APK whose robot holds [tags]. */
    private fun verdict(tags: Set<String>): Pair<Int, String> {
        val d = tmp.newFolder()
        val sdk = File(d, "sdk/build-tools/36.0.0").apply { mkdirs() }
        outil(sdk, "aapt2", "echo com.pocketstudio.test")
        outil(sdk, "apksigner", "exit 0")
        outil(sdk, "dexdump", "cat \"\$2\"")
        val texte = script.readText()
        val classes = Regex("for cls in (.*?); do", RegexOption.DOT_MATCHES_ALL).find(texte)!!.groupValues[1].split(Regex("[\\s\\\\]+")).filter { it.isNotBlank() }
        val appli = Regex("\nTAGS=\"(.*?)\"", RegexOption.DOT_MATCHES_ALL).find(texte)!!.groupValues[1].split(Regex("\\s+")).filter { it.isNotBlank() }
        fun classe(nom: String, mots: Collection<String>) = "  Class descriptor  : 'Lcom/pocketstudio/$nom;'\n" + mots.joinToString("") { "0000: |0000: const-string v0, \"$it\" // string@0001\n" }
        val dump = classes.joinToString("") { classe(it, emptyList()) } + classe("bentest/BenTestActivityKt", tags) + classe("app/ui/AppRootKt", appli)
        val apk = File(d, "essai.apk")
        ZipOutputStream(apk.outputStream()).use { z -> z.putNextEntry(ZipEntry("classes.dex")); z.write(dump.toByteArray()); z.closeEntry() }
        val sortie = File(d, "sortie.txt")
        val p = ProcessBuilder("bash", script.path, apk.path).redirectErrorStream(true).redirectOutput(sortie).apply { environment()["ANDROID_HOME"] = File(d, "sdk").path }.start()
        assertTrue("the script ends", p.waitFor(60, TimeUnit.SECONDS))
        return p.exitValue() to sortie.readText()
    }

    @Test
    fun theNewHomeGoesThrough() {
        val (code, dit) = verdict(duBanc)
        assertEquals(dit, 0, code)
        assertTrue(dit, "BenStudio Test OK" in dit)
    }

    @Test
    fun aHomeWithoutItsReportButtonIsRefused() {
        val (code, dit) = verdict(duBanc - "bentest_generer_rapport")
        assertEquals(dit, 1, code)
        assertTrue(dit, "bentest_generer_rapport missing" in dit)
    }

    @Test
    fun aMenuOfBeforeIsRefused() {
        for (vieux in listOf("bentest_partie1", "bentest_partie2", "bentest_scenarios_complets", "bentest_correctifs", "bentest_controler", "bentest_autres", "bentest_reste", "bentest_pourquoi")) {
            val (code, dit) = verdict(duBanc + vieux)
            assertEquals("$vieux: $dit", 1, code)
            assertTrue(dit, "gone menu $vieux still on the home" in dit)
        }
    }
}
