# Lot REP-MIX : décisions

- 2026-12-22 : T12-44, l'aide de « Piste par piste » nomme les pistes qui donneront un fichier, et le format reçu ; la phrase « Les pistes vides ou coupées sont sautées » part (raison : la ligne des pistes sautées les nomme déjà ; retour arrière : `stemsHelp` dans `MixerScreen.kt`).
- 2026-12-22 : T12-74, « Qui joue où » ne cite une piste que si elle a un coup, une note ou un son dans la partie ; une piste figée compte par sa piste audio (retour arrière : `filledKeys` dans `WhatPlays.kt`).
- 2026-12-22 : T12-43, une ligne dit « Avec ce choix, l'export passe de … à … » quand « Piste par piste » change les bits ; rien quand ils ne changent pas (retour arrière : `rememberBitsChange` dans `MixerScreen.kt`).
- 2026-12-22 : DIALOG-70, le bouton muet dit « Couper » puis « Activer », pas « Remettre » comme la fiche (raison : « Remettre » est déjà traduit par « Reset » dans le catalogue, et « Réactiver » est trop long pour un bouton de 30 dp ; retour arrière : `muteCaption` dans `MuteSolo.kt`). Le mot peut dépasser le bouton de 4 dp de chaque côté et rapetisse plutôt que de se couper.
- 2026-12-22 : CMA-74, les colonnes du Mix en mode Simple prennent toutes la hauteur de la plus haute, « Sortie » comprise (retour arrière : `IntrinsicSize.Max` et `fillMaxHeight` dans `SimpleMix.kt`).
- 2026-12-22 : T12-41 non pris : `DisclosureEverywhereTest` (hors liste) exige « FLAC » sur la carte fermée alors que le format rendu est WAV. À changer ensemble : « FLAC » → « WAV » dans ce test, et dans `advancedSummary` (`MixerScreen.kt`) le nom du format choisi à la place de « FLAC ».
- 2026-12-22 : DIALOG-110 non pris : plainte d'origine introuvable, la fiche demande de la préciser d'abord.
