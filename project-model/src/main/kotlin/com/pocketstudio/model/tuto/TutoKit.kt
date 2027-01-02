package com.pocketstudio.model.tuto

import com.pocketstudio.model.KickChoices
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard.Role

/**
 * The style's drum kit for the tutorial (owner: every tutorial starts on its style's box of sounds):
 * the packs its drum lines come from, as the assistant takes them (each line's machine, such as the
 * TR-909, else the style's own pack: `soundCategories` of the app), and the sound each pad takes
 * once they are on the phone. Without them, the built-in kit ([TutoTarget.blank]). The examples
 * are played with the user's drum sounds ([TutoChecks.withKitOf]): the same sounds both ways.
 */
object TutoKit {
    /** The packs of the catalogue [index] that [target]'s drum lines are taken from (none: the built-in kit is the style's). */
    fun packs(target: TutoTarget, index: List<PackEntry>): List<PackEntry> {
        val style = target.style
        // Lot KICK-3: the kick line comes from Benjamin's choice ([KickChoices.TUTO]), not from the style's kick machine.
        val ids = (style.lines.filter { it.voice == null && it.role != Role.Kick }.mapNotNull { style.kit[it.role] } +
            listOfNotNull(KickChoices.tutoPack(style.id)?.substringBefore(':')) + style.id).distinct()
        // An instrument (it has a preview to hear) is no drum kit.
        return ids.mapNotNull { id -> index.firstOrNull { it.id == id } }.filter { it.preview.isEmpty() }
    }

    /** Those of [packs] that are not on the phone yet ([installed]). */
    fun missing(target: TutoTarget, index: List<PackEntry>, installed: List<PackManifest>): List<PackEntry> =
        packs(target, index).filter { e -> installed.none { it.id == e.id } }

    /**
     * The pack sound each pad takes from [installed] (pad → pack id, sound), as the assistant
     * chooses it: the line's machine when it is there and has that kind of sound, else the style's
     * own pack; a line that asks for a kit voice (the afro house shaker) keeps it. Pads not listed
     * keep the built-in kit's sound.
     */
    fun sounds(target: TutoTarget, installed: List<PackManifest>): Map<Int, Pair<String, PackSound>> {
        val style = target.style
        val out = LinkedHashMap<Int, Pair<String, PackSound>>()
        for (line in style.lines) {
            // Lot KICK-3: the kick Benjamin chose for the style's tutorial, on the pad its line plays (industrial
            // techno's is « Kick 2 »); its studio kick keeps the kit's pad.
            if (line.role == Role.Kick) {
                val ref = KickChoices.tutoPack(style.id) ?: continue
                val chosen = com.pocketstudio.model.PackRefs.resolve(ref, installed) ?: continue
                out[line.voice ?: line.role.lane] = chosen.packId to chosen.sound
                continue
            }
            if (line.voice != null) continue
            val kind = line.role.packKind
            val from = listOfNotNull(style.kit[line.role], style.id).distinct()
                .firstNotNullOfOrNull { id -> installed.firstOrNull { it.id == id }?.takeIf { m -> m.ofKind(kind).isNotEmpty() } } ?: continue
            out[line.role.lane] = from.id to from.ofKind(kind).first()
        }
        return out
    }

    /** What the tutorial does about its kit right now ([offer]). */
    sealed interface Offer {
        /** Nothing: decided already, offline, or the catalogue still coming. */
        data object Wait : Offer

        /** The style has no pack: the built-in kit is its own, decided at once. */
        data object BuiltIn : Offer

        /** « Télécharger le kit » / « Plus tard »: [missing] are not on the phone yet. */
        data class Download(val missing: List<PackEntry>) : Offer

        /** The pack is here and the course has not begun (or the user asked for it): its sounds go on the pads. */
        data object Apply : Offer

        /**
         * The pack is here but the course is under way (a tutorial begun with an earlier version,
         * or offline): its sounds would replace the pads' own, so « Mettre ces sons » / « Plus tard ».
         */
        data object Ask : Offer
    }

    /**
     * Review (2026-10-29, MOYEN 1): the pack's sounds go on the pads by themselves only on a course
     * not begun ([fresh]) or when the user asked for them ([asked]: « Télécharger » or « Mettre ces
     * sons »); otherwise they are offered, never put in silence over the user's sounds.
     * [index] null: no catalogue (offline), nothing to do.
     */
    fun offer(target: TutoTarget, progress: TutoProgress, project: Project, index: List<PackEntry>?, installed: List<PackManifest>, asked: Boolean): Offer {
        if (progress.kit.isNotEmpty() || index == null) return Offer.Wait
        if (packs(target, index).isEmpty()) return Offer.BuiltIn
        val missing = missing(target, index, installed)
        if (missing.isNotEmpty()) return Offer.Download(missing)
        if (sounds(target, installed).isEmpty()) return Offer.BuiltIn
        return if (asked || fresh(progress, project)) Offer.Apply else Offer.Ask
    }

    /**
     * Tour 9, F061 (t9-20, t9-48, t9-58): what the ready step says while the style's kit is not on the pads yet
     * (its card offers it). Its own words said « le kit du disco est chargé » over the studio's sounds.
     */
    const val READY_PENDING = "Avant de commencer : tes pads ont les sons de batterie de l'appli, réglés pour ce style. Le kit du style n'est pas encore sur tes pads : sa carte te le propose plus loin, et « Plus tard » suffit, le tuto marche avec ces sons. Tu n'as rien à régler."

    /**
     * L29-TUTO-2, TUTOA-50: in Facile, under a step's words, a short plain note for each trade word they hold (a
     * volume figure such as −14 or « LUFS », a drum machine's number, the dorian mode, a ghost note); French keys,
     * translated where shown. Pro: none.
     */
    fun plainNotes(text: String, level: TutoLevel): List<String> = if (level == TutoLevel.Pro) emptyList() else listOfNotNull(
        PLAIN_LOUD.takeIf { "LUFS" in text || "−14" in text || DECIBELS.containsMatchIn(text) },
        PLAIN_MACHINES.takeIf { MACHINES.containsMatchIn(text) },
        PLAIN_DORIAN.takeIf { "dorien" in text.lowercase() },
        PLAIN_GHOST.takeIf { "fantôme" in text },
        PLAIN_PHRYGIAN.takeIf { "phrygien" in text.lowercase() },
        PLAIN_OFFBEAT.takeIf { "contretemps" in text },
        PLAIN_EIGHTH.takeIf { EIGHTH.containsMatchIn(text) },
        PLAIN_HOOVER.takeIf { HOOVER.containsMatchIn(text) },
        PLAIN_STAB.takeIf { STAB.containsMatchIn(text) },
        PLAIN_RIFF.takeIf { RIFF.containsMatchIn(text) },
        PLAIN_LFO.takeIf { LFO.containsMatchIn(text) },
        PLAIN_TRIPLET.takeIf { TRIPLET.containsMatchIn(text) },
        PLAIN_DEMBOW.takeIf { DEMBOW.containsMatchIn(text) },
        PLAIN_REESE.takeIf { REESE.containsMatchIn(text) },
        PLAIN_WOBBLE.takeIf { WOBBLE.containsMatchIn(text) },
        PLAIN_LOG_DRUM.takeIf { LOG_DRUM.containsMatchIn(text) },
    )

    private val DECIBELS = Regex("""−\d+(,\d+)? dB""")
    private val MACHINES = Regex("""\b(909|808|707|303)\b""")
    const val PLAIN_LOUD = "−14, −8 : plus le chiffre est près de 0, plus c'est fort."
    const val PLAIN_MACHINES = "909, 808, 707, 303 : des machines à rythmes et à basse des années 80, célèbres ; l'appli a leurs sons."
    const val PLAIN_DORIAN = "Dorien (ou « Dorienne ») : une gamme mineure, douce et un peu jazz."
    const val PLAIN_GHOST = "Note fantôme : un coup très doux, qu'on entend à peine."

    // L29-TUTO-3, TUTOB-27: the other trade words a beginner met with nothing to tell what they are.
    private val EIGHTH = Regex("""(?<!\p{L})croches?(?!\p{L})""")
    private val HOOVER = Regex("""(?<!\p{L})hoover(?!\p{L})""")
    private val STAB = Regex("""(?<!\p{L})stabs?(?!\p{L})""")
    private val RIFF = Regex("""(?<!\p{L})riffs?(?!\p{L})""")
    private val LFO = Regex("""(?<!\p{L})LFO(?!\p{L})""")
    const val PLAIN_PHRYGIAN = "Phrygien : une gamme mineure très sombre, un peu orientale."
    const val PLAIN_OFFBEAT = "Contretemps : entre deux temps, là où le pied ne tape pas."
    const val PLAIN_EIGHTH = "Croche : un demi-temps ; double croche : un quart de temps."
    const val PLAIN_HOOVER = "Hoover : un gros synthé qui hurle, typique de la rave des années 90."
    const val PLAIN_STAB = "Stab : un accord court et sec, joué comme un coup."
    const val PLAIN_RIFF = "Riff : une petite phrase qui revient en boucle."
    const val PLAIN_LFO = "LFO : ce qui fait bouger le son en boucle, tout seul (un vibrato, un « wouah »)."

    // Lot TUTO-3, TUTOB-27: the trade words still met bare (drill, trap, reggaeton, drum & bass, dubstep, amapiano).
    private val TRIPLET = Regex("""(?<!\p{L})[Tt]riolets?(?!\p{L})""")
    private val DEMBOW = Regex("""(?<!\p{L})[Dd]embow(?!\p{L})""")
    private val REESE = Regex("""(?<!\p{L})[Rr]eese(?!\p{L})""")
    private val WOBBLE = Regex("""(?<!\p{L})[Ww]obble(?!\p{L})""")
    private val LOG_DRUM = Regex("""(?<!\p{L})[Ll]og drum(?!\p{L})""")
    const val PLAIN_TRIPLET = "Triolet : trois coups serrés dans la place de deux."
    const val PLAIN_DEMBOW = "Dembow : le rythme de batterie qui boite du reggaeton (boum, ta-boum, ta)."
    const val PLAIN_REESE = "Reese : une basse épaisse faite de deux sons un peu désaccordés qui se frottent."
    const val PLAIN_WOBBLE = "Wobble : une basse qui oscille, « wob-wob », typique du dubstep."
    const val PLAIN_LOG_DRUM = "Log drum : la basse percussive de l'amapiano, un « toum » grave qui rebondit."

    /**
     * The ready step's [text] as shown: while the style's kit is [pending] (its card offered), a text that speaks
     * of the kit as there (« kit », or the Pro « Déjà prêt » listing its sounds) is replaced by [READY_PENDING]; one
     * that already says what the card does (« Plus tard », the techno) or names no kit (the drum & bass family's pads
     * and badges) stays.
     */
    fun readyText(text: String, pending: Boolean): String =
        if (pending && "Plus tard" !in text && ("kit" in text || text.startsWith("Déjà prêt"))) READY_PENDING else text

    /**
     * Tour 11, P055 (seats Bc, Bd, Cb): the style's kit left off the pads for good (« Plus tard », its load failed, or
     * the course gone on without an answer) while the catalogue has it: the ready step speaks of it as not there
     * ([readyText]), as while its card offered it (« le kit est celui de la house » was said over « Kit : Perso »).
     */
    fun away(target: TutoTarget, progress: TutoProgress, index: List<PackEntry>?): Boolean =
        index != null && progress.kit != TutoProgress.KIT_PACK && packs(target, index).isNotEmpty()

    /** A course not begun: no step done, and no sound of the user's on a pad. */
    fun fresh(progress: TutoProgress, project: Project): Boolean =
        progress.done.isEmpty() && project.drums.lanes.none { it.sample != null }
}
