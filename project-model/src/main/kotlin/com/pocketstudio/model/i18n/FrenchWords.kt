package com.pocketstudio.model.i18n

/**
 * L34: the French shown for keys whose words were wrong on screen, the keys kept so every language's value stays.
 * « projet » is said « morceau » (LOT-ECRANS-RESTES-1; « Mes projets », the screen's own name, stays); plain words on
 * the mix screens (REV-242); the stems help no longer promises a with/without-sends choice the export does not offer
 * (T14-N33).
 */
internal val L34_FRENCH_WORDS: Map<String, String> = mapOf(
    "Autres fichiers" to "Enregistrer autrement",
    "Voir le réglage" to "Montrer le bouton",
    "Un fichier par piste (batterie, basse, synthé…), pour continuer le morceau dans un autre logiciel. Avec ou sans les envois : la réverbe et l'écho restent sur chaque piste, ou à part." to
        "Un fichier par piste (batterie, basse, synthé…), pour continuer le morceau dans un autre logiciel.",
)
