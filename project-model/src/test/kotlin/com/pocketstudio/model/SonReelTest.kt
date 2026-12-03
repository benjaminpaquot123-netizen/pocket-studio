package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Lot SON-REEL (measure only): what each style really plays, part by part, with no pack on the
 * phone and with every pack of the catalogue. The real manifests are read from the folder named by
 * the SON_REEL_PACKS environment variable (or system property), "<id>/pack.json" each; without it,
 * a stand-in manifest of each pack a style names is built so the test still runs in CI.
 * The table goes to build/son-reel/table.tsv (scripts/son/son_reel.sh reads it).
 */
class SonReelTest {
    private val parts = listOf(StarterWizard.Part.Lead, StarterWizard.Part.Pad, StarterWizard.Part.Bass)

    private fun engine(s: StarterWizard.PartSound): String = when {
        s.kitVoice != null -> "kit"
        s.multi != null -> "instrument"
        s.packFile != null -> "pack"
        s.plaits != null -> "plaits"
        else -> "synth"
    }

    private fun label(s: StarterWizard.PartSound): String = when {
        s.multi != null -> "${s.multi.pack}"
        s.packFile != null -> s.packFile!!.let { "${it.first}/${it.second}" }
        else -> s.name
    }

    private fun realPacks(): List<PackManifest>? {
        val dir = (System.getenv("SON_REEL_PACKS") ?: System.getProperty("SON_REEL_PACKS"))?.let(::File)
            ?.takeIf { it.isDirectory } ?: return null
        return dir.listFiles().orEmpty().sortedBy { it.name }.mapNotNull { d ->
            File(d, "pack.json").takeIf { it.isFile }?.let { SoundPacks.parseManifest(it.readText()) }
        }
    }

    /** A pack per id a style names, with one sound of every kind a melodic part can take. */
    private fun standInPacks(): List<PackManifest> {
        val ids = StarterWizard.STYLES.flatMap { it.packs }.distinct()
        val kinds = listOf("bass", "808", "pad", "keys", "lead", "pluck", "stab", "flute")
        return ids.map { id -> PackManifest(id, id, sounds = kinds.map { PackSound("${it}_01.flac", it, "$it 1") }) }
    }

    /** What the styles play from [all]: the table's rows, the styles that change with packs, the default files. */
    private class Survey(val rows: List<List<String>>, val changed: Set<String>, val defaults: Set<String>)

    @Test
    fun whatEachStylePlays() {
        val real = realPacks()
        val all = real ?: standInPacks()
        val survey = survey(all)
        val rows = survey.rows
        val changed = survey.changed
        val defaults = survey.defaults
        val out = File("build/son-reel").apply { mkdirs() }
        File(out, "table.tsv").writeText(
            "style\trole\tmoteur_sans\tson_sans\tmoteur_avec\tson_avec\n" + rows.joinToString("\n") { it.joinToString("\t") } + "\n",
        )
        // Q2: the packs the assistant's card « Les vrais sons du style » fetches (Style.packs), and the
        // instrument the style's part takes when it is there, which the card does not fetch.
        File(out, "packs.tsv").writeText(
            "style\tpacks_carte\tinstrument_hors_carte\n" + StarterWizard.STYLES.joinToString("\n") { s ->
                val extra = parts.mapNotNull { MultiInstruments.forStyle(s.id, it) }.filter { it !in s.packs }
                "${s.id}\t${s.packs.joinToString(",")}\t${extra.joinToString(",")}"
            } + "\n",
        )
        File(out, "summary.txt").writeText("packs=${if (real != null) "reels:${real.size}" else "simules"}\nstyles=${StarterWizard.STYLES.size}\nchanged=${changed.size}\n${changed.sorted().joinToString(" ")}\n")
        assertEquals(37, StarterWizard.STYLES.size)
        File(out, "default-sounds.txt").writeText(defaults.joinToString("\n") + "\n")
        checkDefaultSounds(defaults, real)
    }

    private fun survey(all: List<PackManifest>): Survey {
        val rows = mutableListOf<List<String>>()
        val changed = mutableSetOf<String>()
        val defaults = sortedSetOf<String>()
        for (style in StarterWizard.STYLES) {
            for (part in parts) {
                val none = StarterWizard.soundsFor(part, style).first()
                val full = StarterWizard.soundsFor(part, style, all).first()
                // With no pack, nothing on the phone can be a downloaded file.
                assertTrue("${style.id} $part plays a pack with none", none.packFile == null && none.multi == null)
                if (engine(none) != engine(full) || label(none) != label(full)) changed += style.id
                rows += listOf(style.id, part.name, engine(none), label(none), engine(full), label(full))
            }
            // A track added by hand (+ Piste) never takes a file: the same with or without packs.
            for (kind in TrackKind.entries) {
                val s = NewTracks.sound(kind, style)
                assertTrue("${style.id} $kind", s.sampled == null)
                rows += listOf(style.id, "piste:${kind.id}", engine(s), label(s), "-", "-")
            }
            // The drum lines as the assistant takes them (soundCategoriesOf's order): the named file,
            // the line's own kit voice, the machine's pack, the style's pack, else the kit.
            val body = StarterWizard.withBody(style)
            for (line in body.lines) {
                val named = style.kitSounds[line.role]?.let { PackRefs.resolve(it, all) }
                val machine = style.kit[line.role]?.let { id -> all.firstOrNull { it.id == id } }?.takeIf { it.ofKind(line.role.packKind).isNotEmpty() }
                val own = all.firstOrNull { it.id == style.id }?.takeIf { it.ofKind(line.role.packKind).isNotEmpty() }
                val full = when {
                    named != null -> "pack\t${named.packId}/${named.sound.file}"
                    line.voice != null -> "kit\tvoix ${line.voice}"
                    machine != null -> "pack\t${machine.id}/${machine.ofKind(line.role.packKind).first().file}"
                    own != null -> "pack\t${own.id}/${own.ofKind(line.role.packKind).first().file}"
                    else -> "kit\tvoix ${line.voice ?: line.role.builtIn.first()}"
                }
                rows += listOf(style.id, "batterie:${line.role.id}", "kit", "voix ${line.voice ?: line.role.builtIn.first()}") + full.split('\t')
                for (layer in line.layers) {
                    val src = PackRefs.layer(layer, line.role, all)
                    val f = when (src) {
                        is PackRefs.Source.Pack -> "pack\t${src.packId}/${src.sound.file}"
                        is PackRefs.Source.Kit -> "kit\tvoix ${src.voice}"
                        null -> "-\t-"
                    }
                    rows += listOf(style.id, "couche:${line.role.id}", "-", "-") + f.split('\t')
                }
            }
            style.loop?.let { rows += listOf(style.id, "boucle", "-", "-", "pack", "${it.pack}/${it.sound}") }
            style.vocalSample?.let { rows += listOf(style.id, "voix", "plaits", StarterWizard.VOCAL_SOUND, "pack", it.replace(':', '/')) }
            // The files the style plays by default (lot SONS-D-OFFICE): a voice or a loop named without its extension
            // is the file the assistant resolves; a pack the catalogue does not have brings nothing.
            for (ref in listOfNotNull(style.vocalSample, style.loop?.let { "${it.pack}:${it.sound}" })) {
                PackRefs.resolve(ref, all)?.let { defaults += "${it.packId}/${it.sound.file}" }
            }
        }
        defaults += rows.filter { it[4] == "pack" && it[1] != "voix" && it[1] != "boucle" }.map { it[5] }
            .filter { ref -> all.any { p -> p.id == ref.substringBefore('/') && p.sounds.any { it.file == ref.substringAfter('/') } } }
        return Survey(rows, changed, defaults)
    }

    /** A pack file's kind from its name: "<kind>_01.flac" or "<kind>_<name>_01.flac" (sons-packs-9); open_hat is the one kind with an underscore. */
    private fun kindOf(file: String): String = file.substringBeforeLast('_').let { if (it.startsWith("open_hat")) "open_hat" else it.substringBefore('_') }

    /**
     * The sounds the app carries (app/build.gradle.kts, default-sounds:begin … end, "<pack>/<file> <sha256>"):
     * with the real packs, exactly what the styles play, file by file; without them (CI), packs the styles name and
     * files a style plays when the phone holds only the list.
     */
    private fun checkDefaultSounds(defaults: Set<String>, real: List<PackManifest>?) {
        val lines = File("../app/build.gradle.kts").readLines()
        val from = lines.indexOfFirst { it.trim() == "// default-sounds:begin" }
        val to = lines.indexOfFirst { it.trim() == "// default-sounds:end" }
        assertTrue("default-sounds block in app/build.gradle.kts", from in 0 until to)
        val listed = lines.subList(from + 1, to).map { it.trim() }.filter { Regex("""^[a-z0-9_]+/[A-Za-z0-9_.-]+ [0-9a-f]{64}$""").matches(it) }
            .associate { it.substringBefore(' ') to it.substringAfter(' ') }
        assertTrue("the list holds the styles' sounds: ${listed.size}", listed.size >= 100)
        val named = StarterWizard.STYLES.flatMap { s -> s.packs + s.kitSounds.values.map { it.substringBefore(':') } }.toSet()
        val strangers = listed.keys.map { it.substringBefore('/') }.toSet() - named
        assertTrue("packs no style names: $strangers", strangers.isEmpty())
        if (real == null) {
            // A phone holding only these files: each one is a sound some style plays (a recipe that moved on leaves none behind).
            val carried = listed.keys.groupBy({ it.substringBefore('/') }, { it.substringAfter('/') }).map { (id, files) ->
                PackManifest(id, id, sounds = files.map { PackSound(it, kindOf(it), it) })
            }
            val unplayed = listed.keys - survey(carried).defaults
            assertTrue("carried sounds no style plays: $unplayed", unplayed.isEmpty())
            return
        }
        assertEquals("app/build.gradle.kts default-sounds = what the styles play (build/son-reel/default-sounds.txt)", defaults, listed.keys)
        val dir = File(System.getenv("SON_REEL_PACKS") ?: System.getProperty("SON_REEL_PACKS"))
        for ((path, sha) in listed) {
            val digest = java.security.MessageDigest.getInstance("SHA-256").digest(File(dir, path).readBytes()).joinToString("") { "%02x".format(it) }
            assertEquals(path, sha, digest)
        }
    }
}
