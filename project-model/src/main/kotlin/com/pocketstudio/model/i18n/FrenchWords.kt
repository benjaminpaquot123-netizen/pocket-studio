package com.pocketstudio.model.i18n

/**
 * L34: the French shown for keys whose words were wrong on screen, the keys kept so every language's value stays.
 * « projet » is said « morceau » (LOT-ECRANS-RESTES-1; « Mes projets », the screen's own name, stays); plain words on
 * the mix screens (REV-242); the stems help no longer promises a with/without-sends choice the export does not offer
 * (T14-N33).
 */
internal val L34_FRENCH_WORDS: Map<String, String> = mapOf(
    "Renommer le projet" to "Renommer le morceau",
    "Copie du projet" to "Copie du morceau",
    "Import du projet" to "Import du morceau",
    "Joindre le projet" to "Joindre le morceau",
    "Liste des projets" to "Liste des morceaux",
    "Le nom et les réglages du projet ouvert (style, tempo, position)" to "Le nom et les réglages du morceau ouvert (style, tempo, position)",
    "Le projet « %s » (sans ses sons)" to "Le morceau « %s » (sans ses sons)",
    "Le projet n'a pas pu être relu ; un nouveau projet commence." to "Le morceau n'a pas pu être relu ; un nouveau morceau commence.",
    "Le projet n'a pas pu être relu. Il est mis de côté (%s) et un nouveau projet commence." to
        "Le morceau n'a pas pu être relu. Il est mis de côté (%s) et un nouveau morceau commence.",
    "Le projet n'a pas pu être sauvegardé (appareil plein ?) : libère de la place (la corbeille peut se vider), puis réessaie." to
        "Le morceau n'a pas pu être sauvegardé (appareil plein ?) : libère de la place (la corbeille peut se vider), puis réessaie.",
    "%d son(s) du projet ne sont plus sur l'appareil : le .zip part sans eux." to "%d son(s) du morceau ne sont plus sur l'appareil : le .zip part sans eux.",
    "Projet importé : « %s », sans %d son(s) absent(s) du .zip." to "Morceau importé : « %s », sans %d son(s) absent(s) du .zip.",
    "Projet importé : « %s ». Touche-le pour l'ouvrir." to "Morceau importé : « %s ». Touche-le pour l'ouvrir.",
    "Projets retrouvés dans la sauvegarde du téléphone : %d. Leurs sons n'y étaient pas : choisis-les à nouveau sur les pads et les pistes." to
        "Morceaux retrouvés dans la sauvegarde du téléphone : %d. Leurs sons n'y étaient pas : choisis-les à nouveau sur les pads et les pistes.",
    "Titre, tempo et tonalité viennent du projet." to "Titre, tempo et tonalité viennent du morceau.",
    "Plus : tes projets, l'aide, les réglages, le clavier MIDI." to "Plus : tes morceaux, l'aide, les réglages, le clavier MIDI.",
    "⋮ en haut : tes projets, le Live, le Remix, les réglages et l'aide." to "⋮ en haut : tes morceaux, le Live, le Remix, les réglages et l'aide.",
    "📁 Le nom du projet : touche-le pour ouvrir, créer ou partager tes projets." to
        "📁 Le nom du morceau : touche-le pour ouvrir, créer ou partager tes morceaux.",
    "BenStudio s'est fermé deux fois en ouvrant « %s ». Le projet est gardé tel quel : rouvre-le depuis Mes projets, ou commence un projet vide." to
        "BenStudio s'est fermé deux fois en ouvrant « %s ». Le morceau est gardé tel quel : rouvre-le depuis Mes projets, ou commence un morceau vide.",
    "Tout à zéro" to "Tout remettre à la normale",
    "Autres fichiers" to "Enregistrer autrement",
    "Voir le réglage" to "Montrer le bouton",
    "Voir le réglage : %s" to "Montrer le bouton : %s",
    "Monte le curseur de ce qui doit s'entendre, baisse ce qui gêne. Sous « Sortie », un mot juge le volume final : « Bien » ou « Fort et propre », c'est prêt à partager ; « Ça sature », baisse la sortie. « Tout à zéro » remet les volumes du départ." to
        "Monte le curseur de ce qui doit s'entendre, baisse ce qui gêne. Sous « Sortie », un mot juge le volume final : « Bien » ou « Fort et propre », c'est prêt à partager ; « Ça sature », baisse la sortie. « Tout remettre à la normale » remet les volumes du départ.",
    "Un fichier par piste (batterie, basse, synthé…), pour continuer le morceau dans un autre logiciel. Avec ou sans les envois : la réverbe et l'écho restent sur chaque piste, ou à part." to
        "Un fichier par piste (batterie, basse, synthé…), pour continuer le morceau dans un autre logiciel.",
)
