package com.pocketstudio.bentest

import java.io.File
import java.io.FileOutputStream

/** BenStudio Test's number: the title and the changelog's first line both read it (lot C « BenStudio Test final »). */
object BenTestVersion {
    const val NUMERO = 26
    const val TITRE = "BenStudio Test v$NUMERO"
}

/**
 * The reprise totale's checklist (lot C « BenStudio Test final », 2026-12-08): Benjamin does one control at a time
 * (a gesture, what he should see), answers ✅, ❌ or « Passer », by parts of [PARTIE] at most; he can stop after any
 * answer and come back later, his answers kept in a file of their own (« Tout recommencer » never empties it).
 */
object Recette {
    /** One part never holds more than this. */
    const val PARTIE = 50

    data class Controle(
        val id: String,
        val lot: String,
        val zone: String,
        val gravite: String,
        /** What to do (« Quand … »). */
        val geste: String,
        /** What should happen. */
        val attendu: String,
        /** Its values are not read yet: the place is kept, marked « en attente ». */
        val enAttente: Boolean = false,
    )

    enum class Reponse(val code: String, val mot: String) {
        OUI("ok", "✅ ça marche"),
        NON("non", "❌ ça ne marche pas"),
        PASSE("passe", "passé"),
        ;

        companion object {
            fun de(code: String) = entries.firstOrNull { it.code == code }
        }
    }

    data class Note(val reponse: Reponse, val texte: String = "")

    /** The parts, in order: never more than [PARTIE] each. */
    fun parties(controles: List<Controle> = RecetteReprise.CONTROLES): List<List<Controle>> = controles.chunked(PARTIE)

    /** How many of [partie] are answered. */
    fun faits(partie: List<Controle>, notes: Map<String, Note>) = partie.count { it.id in notes }

    /** The first control of [partie] not answered yet (null: the part is over). */
    fun prochain(partie: List<Controle>, notes: Map<String, Note>) = partie.firstOrNull { it.id !in notes }

    /** « Partie 2 sur 3 : 12 sur 50 faits ». */
    fun ligne(index: Int, parties: List<List<Controle>>, notes: Map<String, Note>): String {
        val p = parties[index]
        val n = faits(p, notes)
        return "Partie ${index + 1} sur ${parties.size} : " + if (n == p.size) "finie (${p.size} sur ${p.size})" else "$n sur ${p.size} faits"
    }

    /** The answers on the phone's disk: one line per answer, the last one for an id wins. */
    class Carnet(val file: File) {
        private companion object {
            /** A line that takes an answer back. */
            const val EFFACE = "efface"
        }

        @Synchronized
        fun noter(id: String, reponse: Reponse, texte: String = "") {
            file.parentFile?.mkdirs()
            val line = listOf(id, reponse.code, texte).joinToString("\t") { it.replace('\t', ' ').replace('\n', ' ') } + "\n"
            FileOutputStream(file, true).use { out ->
                out.write(line.toByteArray(Charsets.UTF_8))
                runCatching { out.fd.sync() }
            }
        }

        /** Lot H3 (G2): forgets [id]'s answer (a grey robot light takes back the robot's earlier one). */
        @Synchronized
        fun effacer(id: String) {
            file.parentFile?.mkdirs()
            FileOutputStream(file, true).use { out ->
                out.write("${id.replace('\t', ' ')}\t$EFFACE\t\n".toByteArray(Charsets.UTF_8))
                runCatching { out.fd.sync() }
            }
        }

        @Synchronized
        fun lire(): Map<String, Note> {
            if (!file.isFile) return emptyMap()
            val out = LinkedHashMap<String, Note>()
            file.readText(Charsets.UTF_8).lineSequence().filter { it.isNotBlank() }.forEach { l ->
                val parts = l.split('\t')
                if (parts.getOrNull(1) == EFFACE) {
                    out.remove(parts[0])
                    return@forEach
                }
                val r = parts.getOrNull(1)?.let(Reponse::de) ?: return@forEach
                out[parts[0]] = Note(r, parts.getOrElse(2) { "" })
            }
            return out
        }
    }

    /**
     * The report's part (recette.md): every part begun, even unfinished, in one text; the parts not begun are
     * counted on one line. Null when nothing was answered yet.
     */
    fun rapport(notes: Map<String, Note>, controles: List<Controle> = RecetteReprise.CONTROLES): String? {
        val parties = parties(controles)
        if (parties.none { faits(it, notes) > 0 }) return null
        val sb = StringBuilder("# Recette de la reprise totale\n\n")
        val tous = controles.mapNotNull { notes[it.id] }
        sb.append("${tous.count { it.reponse == Reponse.OUI }} ✅, ${tous.count { it.reponse == Reponse.NON }} ❌, ")
            .append("${tous.count { it.reponse == Reponse.PASSE }} passés, ${controles.size - tous.size} pas encore faits, sur ${controles.size}.\n")
        val nonFaites = mutableListOf<Int>()
        parties.forEachIndexed { i, p ->
            if (faits(p, notes) == 0) {
                nonFaites += i + 1
                return@forEachIndexed
            }
            sb.append("\n## ").append(ligne(i, parties, notes)).append("\n\n")
            p.forEach { c ->
                val n = notes[c.id]
                sb.append("- ").append(n?.reponse?.mot ?: "pas fait").append(" · ").append(c.id)
                    .append(" (${c.gravite}, ${c.zone}")
                if (c.enAttente) sb.append(", en attente")
                sb.append(") : ").append(c.geste).append(" → ").append(c.attendu)
                if (!n?.texte.isNullOrBlank()) sb.append(" · note : ").append(n!!.texte)
                sb.append('\n')
            }
        }
        if (nonFaites.isNotEmpty()) sb.append("\nParties pas commencées : ").append(nonFaites.joinToString(", ")).append(".\n")
        return sb.toString()
    }
}
