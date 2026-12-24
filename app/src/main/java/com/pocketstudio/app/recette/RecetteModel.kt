package com.pocketstudio.app.recette

import android.content.Context
import com.pocketstudio.model.i18n.I18n
import org.json.JSONObject

enum class CheckStatus { Untested, Pass, Fail }

data class CheckItem(val id: String, val title: String, val hint: String)

data class Checklist(val id: String, val milestone: String, val items: List<CheckItem>)

data class CheckResult(val status: CheckStatus = CheckStatus.Untested, val comment: String = "")

object ChecklistParser {
    fun parse(json: String): Checklist {
        val root = JSONObject(json)
        val items = root.getJSONArray("items")
        return Checklist(
            id = root.getString("id"),
            milestone = root.getString("milestone"),
            items = List(items.length()) { i ->
                val item = items.getJSONObject(i)
                CheckItem(item.getString("id"), item.getString("title"), item.optString("hint"))
            },
        )
    }

    fun reportLines(checklist: Checklist, results: Map<String, CheckResult>): List<String> =
        checklist.items.map { item ->
            val result = results[item.id] ?: CheckResult()
            val mark = when (result.status) {
                CheckStatus.Pass -> "✅"
                CheckStatus.Fail -> "❌"
                CheckStatus.Untested -> "⬜"
            }
            val comment = result.comment.trim().replace("\n", " ")
            "- $mark ${item.title}" + if (comment.isNotEmpty()) " : $comment" else ""
        }
}

/**
 * LP-71: the checklist and « Quoi de neuf » in the app's language when a translated asset exists (recette.hi.json,
 * changelog.hi.txt), else the French ones. A translation left from another milestone (other checklist or item ids,
 * other version in the news) is never shown instead of the current French file.
 */
object LocalizedAssets {
    private val version = Regex("""\bv\d+\b""")

    fun nameFor(base: String, lang: String): String = base.substringBeforeLast('.') + ".$lang." + base.substringAfterLast('.')

    fun checklist(lang: String, read: (String) -> String?): Checklist {
        val fr = ChecklistParser.parse(requireNotNull(read("recette.json")) { "recette.json missing" })
        if (lang == "fr") return fr
        val local = read(nameFor("recette.json", lang))?.let { runCatching { ChecklistParser.parse(it) }.getOrNull() } ?: return fr
        return if (local.id == fr.id && local.items.map { it.id } == fr.items.map { it.id }) local else fr
    }

    fun changelog(lang: String, read: (String) -> String?): String {
        val fr = read("changelog.txt")?.trim().orEmpty()
        if (lang == "fr") return fr
        val local = read(nameFor("changelog.txt", lang))?.trim().orEmpty()
        return if (local.isNotEmpty() && version.find(local)?.value == version.find(fr)?.value) local else fr
    }

    /**
     * The lines of changelog.txt that have a translation (c18t_44.json), without their « - ». Written here because the
     * purge of unused translations reads the code, not the .txt files. To renew with each version (C18t44NewsTest).
     */
    val TRANSLATED_NEWS = listOf(
        "BenStudio Test v37.7 : le Remix ne joue plus les muets. Urgan : « Prêtez l'oreille sans ristourne ! »",
        "Une chanson remise au Remix pendant la lecture s'entend tout de suite, là où en est la musique.",
        "Sur un petit téléphone, « Mes bouts » montre enfin tes bouts au lieu de les cacher.",
        "La Découpe garde sa courbe et défile sur les petits écrans, même avec le tuto en pause.",
        "Installe-la par-dessus la v37.6 : tes chansons restent.",
    )

    /**
     * V1-087: the French news [fr], each line by its translation in [table] (the line without its « - » is the key).
     * Null when a line has none (a new version not translated yet): never half French, half another language.
     */
    fun translatedNews(fr: String, table: Map<String, String>): String? = fr.lines().map { line ->
        val bullet = if (line.startsWith("- ")) "- " else ""
        if (line.isBlank()) line else bullet + (line.removePrefix(bullet).takeIf { it in TRANSLATED_NEWS }?.let { table[it] } ?: return null)
    }.joinToString("\n").ifBlank { null }
}

/** Loads the milestone checklist from assets and persists the user's answers. */
class RecetteRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("recette", Context.MODE_PRIVATE)

    private fun asset(name: String): String? =
        runCatching { context.assets.open(name).bufferedReader().use { it.readText() } }.getOrNull()

    fun load(): Checklist = LocalizedAssets.checklist(I18n.lang.code, ::asset)

    fun changelog(): String = runCatching {
        LocalizedAssets.translatedNews(LocalizedAssets.changelog("fr", ::asset), I18n.table(I18n.lang))
            ?: LocalizedAssets.changelog(I18n.lang.code, ::asset)
    }.getOrDefault("")

    fun results(checklist: Checklist): Map<String, CheckResult> = checklist.items.associate { item ->
        val key = "${checklist.id}:${item.id}"
        item.id to CheckResult(
            status = CheckStatus.entries.getOrElse(prefs.getInt("$key:status", 0)) { CheckStatus.Untested },
            comment = prefs.getString("$key:comment", "") ?: "",
        )
    }

    fun save(checklist: Checklist, itemId: String, result: CheckResult) {
        val key = "${checklist.id}:$itemId"
        prefs.edit()
            .putInt("$key:status", result.status.ordinal)
            .putString("$key:comment", result.comment)
            .apply()
    }
}
