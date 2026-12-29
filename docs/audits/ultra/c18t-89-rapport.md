# C18T-89 : sons gardés et versions (rapport)

Base : 3b102432fa8ea0a314f8e5ed2f9331a5b6c6cc26. Branche : `eq/c18t-89`. Fusionnée ensuite : `ccr-80af1a1b-mn0wec` (textes seulement). Code testé : eec6bb037caa3e4694901e2fef9cddee78ca5cbc (dernier commit de code du lot : eec6bb037c). Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-89.md`.

tests: *C18t89KeptSoundsTest *C18t89KeptReplacedTest *C18t89KeptFxTest *C18t89VersionDuringTakeTest *C18t89KeptAcidTest *C18t89MelodyOnTrackOneTest *C18t89LimitsTest
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RvmAcidSetting.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmKeptNames.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmKeptSounds.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmMelodyTrack.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmMoveScene.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmSampled.kt app/src/main/java/com/pocketstudio/app/rhythm/RvmSynthPreset.kt app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t89KeptAcidTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t89KeptFxTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t89KeptReplacedTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t89KeptSoundsTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t89LimitsTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t89MelodyOnTrackOneTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t89VersionDuringTakeTest.kt docs/audits/ultra/c18t-89-rapport.md docs/decisions/c18t-89.md project-model/src/main/kotlin/com/pocketstudio/model/SoundLibrary.kt project-model/src/main/resources/i18n/ar/c18t_89.json project-model/src/main/resources/i18n/ar/synth.json project-model/src/main/resources/i18n/de/c18t_89.json project-model/src/main/resources/i18n/de/synth.json project-model/src/main/resources/i18n/en/c18t_89.json project-model/src/main/resources/i18n/en/synth.json project-model/src/main/resources/i18n/es/c18t_89.json project-model/src/main/resources/i18n/es/synth.json project-model/src/main/resources/i18n/hi/c18t_89.json project-model/src/main/resources/i18n/hi/synth.json project-model/src/main/resources/i18n/id/c18t_89.json project-model/src/main/resources/i18n/id/synth.json project-model/src/main/resources/i18n/it/c18t_89.json project-model/src/main/resources/i18n/it/synth.json project-model/src/main/resources/i18n/ja/c18t_89.json project-model/src/main/resources/i18n/ja/synth.json project-model/src/main/resources/i18n/ko/c18t_89.json project-model/src/main/resources/i18n/ko/synth.json project-model/src/main/resources/i18n/nl/c18t_89.json project-model/src/main/resources/i18n/nl/synth.json project-model/src/main/resources/i18n/pl/c18t_89.json project-model/src/main/resources/i18n/pl/synth.json project-model/src/main/resources/i18n/pt-BR/c18t_89.json project-model/src/main/resources/i18n/pt-BR/synth.json project-model/src/main/resources/i18n/tr/c18t_89.json project-model/src/main/resources/i18n/tr/synth.json project-model/src/main/resources/i18n/zh-CN/c18t_89.json project-model/src/main/resources/i18n/zh-CN/synth.json project-model/src/test/kotlin/com/pocketstudio/model/C18t89SoundNameTest.kt

## Défauts

corrige: C18-rythme-128 | gravité: moyen
corrige: C18-rythme-129 | gravité: moyen
corrige: C18-rythme-135 | gravité: moyen
corrige: C18-rythme-151 | gravité: moyen
corrige: C18-rythme-242 | gravité: moyen
corrige: C18-rythme-312 | gravité: moyen
corrige: C18-rythme-407 | gravité: moyen
corrige: C18-rythme-415 | gravité: moyen

Chaque phrase d'acceptation et son test :

- C18-rythme-128 : « Un son gardé dont je change « Coupure » est un autre son : il se garde à côté, et l'appli demande avant de l'écraser. » (C18t89KeptSoundsTest#aSoundTurnedBrightIsKeptBesideTheDarkOne, C18t89KeptSoundsTest#aKeptSoundOverANewCutOffAsksFirst). Un son de la bibliothèque un peu retouché garde son nom, comme avant (`C18t89SoundNameTest`, dans le modèle).
- C18-rythme-129 : « Sur un piano, une 808 ou un sample, « Garder ce son » dit que ce son ne se garde pas, et ne garde rien d'autre. » (C18t89KeptSoundsTest#keepingAPianoNeverKeepsAnotherSound, C18t89KeptSoundsTest#keepingAn808NeverKeepsAnotherSound). Le sample passe par le même refus, sans test à lui.
- C18-rythme-135 : « « Annuler » défait ce que dit le message où il se trouve : après un renommage, il ne ramène pas un son supprimé avant. » (C18t89KeptSoundsTest#undoOnARenamingUndoesTheRenaming).
- C18-rythme-151 : « Un son gardé sans effets revient sans les effets du son gardé joué juste avant. » (C18t89KeptFxTest#aKeptSoundWithoutEffectsDoesNotKeepTheLastOnes, C18t89KeptFxTest#aKeptPlaitsSoundWithoutEffectsDoesNotKeepTheLastOnes).
- C18-rythme-242 : « Je touche « Ramener » : la version revient, ou l'appli me dit d'arrêter d'abord l'enregistrement. » (C18t89VersionDuringTakeTest#aVersionAskedForDuringATakeComesBackOrSaysWhy). Le message part des trois boutons d'AppRoot.kt ; voir la ligne voulue plus bas.
- C18-rythme-312 : « Quand un son gardé en remplace un autre, le message offre « Annuler », qui rend l'ancien. » (C18t89KeptReplacedTest#aKeptSoundReplacedByAnotherCanBeBroughtBack pour le synthé, C18t89LimitsTest#aPlaitsOrA303SoundReplacedCanBeBroughtBack pour Plaits et la 303).
- C18-rythme-407 : « Toucher un son 303 gardé me demande avant d'écraser mes réglages non gardés, comme sur les autres pistes. » (C18t89KeptAcidTest#aKept303SoundAsksBeforeItReplacesMySettings).
- C18-rythme-415 : « Ma mélodie s'enregistre avec le son que je viens de choisir, même quand la mélodie est la première piste. » (C18t89MelodyOnTrackOneTest#aSecondTakeHasTheSoundChosenOnTheFirstTracksMelody).
- Ménage (point 8 de la consigne) : deux clés que rien ne montrait, retirées de `synth.json` dans les 14 langues.

## Non pris

- C18-rythme-136, C18-rythme-153, C18-rythme-313, C18-rythme-392, C18-rythme-435 : non pris (détail, consigne du 24/12).

## Lignes voulues dans des fichiers interdits au lot

- `app/src/main/java/com/pocketstudio/app/rhythm/RvmPerformance.kt:343`, `restoreSongVersionBody` : `if (performanceTaking || _recording.value || _audioRecording.value != null) return` devient `if (performanceTaking || _recording.value || _audioRecording.value != null) { _notice.value = tr("Arrête d'abord l'enregistrement pour ramener une version."); return }`. Pas nécessaire à la phrase du 242 : les boutons passent déjà par `restoreSongVersionOrSay`. Elle servirait à un futur appel direct, et au test d'origine de la recherche, qui appelle `vm.restoreSongVersion(0)`.

## Chemins

chemin: Clavier, « Garder ce son » après « Coupure » tournée | test: C18t89KeptSoundsTest#aSoundTurnedBrightIsKeptBesideTheDarkOne
chemin: Clavier, son gardé touché par-dessus une « Coupure » tournée | test: C18t89KeptSoundsTest#aKeptSoundOverANewCutOffAsksFirst
chemin: Clavier, « Garder ce son » sur un piano | test: C18t89KeptSoundsTest#keepingAPianoNeverKeepsAnotherSound
chemin: Clavier, « Garder ce son » sur une 808 | test: C18t89KeptSoundsTest#keepingAn808NeverKeepsAnotherSound
chemin: Ma bibliothèque, supprimer puis renommer un son, « Annuler » | test: C18t89KeptSoundsTest#undoOnARenamingUndoesTheRenaming
chemin: Clavier, nom déjà pris, « Remplacer » puis « Annuler » | test: C18t89KeptReplacedTest#aKeptSoundReplacedByAnotherCanBeBroughtBack
chemin: Clavier, son gardé sans effets touché après un son avec effets | test: C18t89KeptFxTest#aKeptSoundWithoutEffectsDoesNotKeepTheLastOnes
chemin: Versions du morceau, « Ramener » pendant une prise | test: C18t89VersionDuringTakeTest#aVersionAskedForDuringATakeComesBackOrSaysWhy
chemin: Ma bibliothèque, son 303 gardé touché après un réglage à la main | test: C18t89KeptAcidTest#aKept303SoundAsksBeforeItReplacesMySettings
chemin: Mode simple, « Enregistrer ma mélodie » avec la mélodie en première piste | test: C18t89MelodyOnTrackOneTest#aSecondTakeHasTheSoundChosenOnTheFirstTracksMelody

## Tests joués

- Avant les corrections : 20 tests `C18t89*`, 11 rouges comme attendu, 9 témoins verts. Aucun défaut « déjà fait ». Une première relecture (sur 30497f791d, 0 bloquant, 0 grave) a trouvé trois restes (151, 135, 407) : 3 tests rouges de plus, puis verts (eec6bb037c).
- Après :
  - `C18t89*` et la liste à garder verte de la fiche avec ses voisins, sur eec6bb037c : 294 tests en 48 classes, 0 rouge, 1 sauté.
  - `:project-model:test` entier (le modèle n'a pas changé depuis) : 2446 tests, 1 sauté, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (hérité : il reste les 3 clés de `tuto_house.json`, les 2 de `synth.json` n'y sont plus).
  - `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, verts ; seule sa partie « langues » est rouge, pour ce même test. Rejouée entière après les corrections de la première relecture ; ce second résultat est dans la relecture.
  - `scripts/bench/selftest.sh` : joué sur le commit de ce rapport ; son résultat est dans la relecture.

## Limites

- Les commits « vert » ont été découpés après coup : le découpage avait déplacé un bloc de `RvmKeptSounds.kt`, remis en place par 7de6bb5ed1. De 7205d29f8c à e744d58033, un commit pris seul peut ne pas compiler ; les tests ont été joués sur l'arbre entier.
- Le son choisi sur la première piste et les réglages de la 303 faits à la main ne sont retenus qu'en mémoire : après une fermeture de l'appli, « Ma mélodie » ne prend plus le son de la première piste, et la 303 ne pose plus la question pour ces réglages.
- À la toute première création de « Ma mélodie », la première piste donne son son si elle est la seule au nom de mélodie, même si personne ne l'a choisi (règle n° 26, inchangée).
- Sur la première piste, un réglage du 808 ou d'un sample ne compte pas comme un son choisi ; le choix du 808 ou du sample, oui.
- Un son gardé avant ce lot ne dit pas s'il avait des effets : il laisse ceux de la piste. Toucher « Garder ce son » quand la piste joue ce son sans effets lui donne la marque.
- Écrans regardés en entier (pas commités) : la question de la 303, le message avec « Annuler » après « Remplacer », le message de « Ramener » pendant une prise.
- Rien n'a été écouté ni essayé sur un téléphone.
