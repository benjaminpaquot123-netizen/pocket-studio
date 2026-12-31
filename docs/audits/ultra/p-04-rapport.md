# P-04 : rapport (assistant de création, 16 petits défauts)

Branche `eq/p-04`, partie de `416929e21`, `eq/t18-02` (`e77317e08`) fusionnée au départ, intégration (`9586e71ee`) fusionnée en `23c0dd4a3`. Rouges : `3a2ecefa3`, `95404564a`. Verts : `2badf6520`, `f4482de19`. Après la première relecture : rouge `8b3ec3bfa`, vert `c67104009`. Quatorze points « tentés » (un testeur neuf doit encore les constater), un « déjà fait », un « non pris ».

- Tentés : V2-186, V2-187, V2-188, V2-406, V2-409, V2-189, V2-211, V2-408, V2-221, V2-326, V2-405, V2-327, V1-175, V2-225.
- Déjà fait : V1-125.
- Non pris : V2-183. Clés orphelines : aucune (les anciennes phrases remplacées sont retirées des 14 langues).

## Ce qui change
- V2-186 : « Créer cette piste » coupé, une ligne dit « Coupée : le morceau se fera sans cette piste. »
- V2-187 : le résumé écrit « Motif » et le nom du motif de basse choisi, sous la basse. Rien si la basse est coupée ou si aucun motif n'est choisi.
- V2-188 et V2-406 (même défaut) : le résumé n'annonce plus une « petite visite » qui ne s'ouvre pas ; il annonce ce qui s'ouvre, le Guide sur « Ton morceau est prêt ».
- V2-409 : le résumé montre aussi le shaker ajouté par le style, et « Pistes ajoutées pour ce style » nomme les autres (contre-chant, sub, voix, boucle du pack…), lues dans le morceau construit.
- V2-189 : l'étape garde le son intégré voulu par le style et dit pourquoi, ou dit que le pack n'a pas de son pour cette ligne.
- V2-211 : le nom d'une partie ne cite que des pistes qui y jouent.
- V2-408 : le plan du résumé est celui du morceau, avec l'Intro rejouée avant la « Fin ».
- V2-221 : une carte ouverte au doigt fait venir ses deux boutons en entier à l'écran.
- V2-326 : « Pack de sons téléchargé » en toutes lettres et en gris, plus de coche verte.
- V2-405 : un « Avec le rythme » à côté de « Le son de la 303 ».
- V2-327 : la visite rapide dit où sont ▶, ↶ et ↷ et ce que joue chaque ▶ ; la page s'appelle « Les commandes du morceau ». Même phrase dans le Guide du morceau.
- V1-175 : Gabber n'est plus « le plus rapide de tous », mais « parmi les plus rapides ».
- V2-225 : le nom d'un style n'est plus coupé, de la taille normale au texte à 200 %.

- Après la première relecture : la visite ne dit plus que ↶ et ↷ sont en haut sur une tablette (c'est faux quand elle est debout) ; la liste des pistes ajoutées prend la virgule de la langue ; un commentaire remis au-dessus de sa fonction.

## Déjà fait
- V1-125 : `C18t43ShellTest#theVisitSaysTheMenuWhereItIsWithWhatItHolds`, vert d'emblée.

## Non pris
- V2-183 (Afrobeats : « La guitare » au lieu du marimba). Corriger la phrase casse `GuideParcoursTest` : elle est recopiée dans `app/src/main/resources/guides/afrobeats.json`, hors de la liste. Ligne voulue, à la place de « La guitare : une phrase… », dans `scripts/packs/recipes/hiphop.json` (`lead_tip` d'afrobeats) et `StyleRecipes.kt` :
```
Le marimba : une phrase de deux mesures en question-réponse sur la pentatonique, dès l'intro. Le pluck lui répond dans ses silences.
```
  Puis régénérer le guide par `scripts/guides/make_guides.py` et remplacer la clé dans les 14 `model.json`. Le lot qui reprend ce point refait les 14 traductions.

## Anciens tests changés
- `SongGuideTest` : la phrase sur « ⟳ Boucler, juste sous ▶ » est remplacée par V2-327 ; le plan du morceau, par V2-408.
- `OnboardingUiTest#clubMusicShowsItsFourSectionsWithTheBreak` et `SongShapeTest` : le plan, par V2-408.

## Vérifié
- V2-211, V2-408 et V1-175 se prouvent dans `P04ModelTest` (module `project-model`), que les lignes « chemin: » ne peuvent pas citer.
- Tests du lot : verts. Au départ, 11 rouges dans `P04AssistantTest` ; `theButtonsAreWhereTheVisitSays` et `…InPro` sont des contrôles, verts d'emblée.
- Anciennes classes des fichiers touchés : vertes, sauf `ArchitectureRulesTest#oneSoundBrowser`, hérité (il cite `AppRoot.kt`).
- `:project-model:test` entier : 2464 tests, 0 échec. `garde-transverse.sh` : verte (48 classes, 757 tests). Les deux rejoués entiers sur `c67104009`.
- `selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés, joué sur `1de1c1037` ; pas rejoué après les trois retouches de `c67104009`.
- Captures regardées en entier, thème sombre, français, 360 dp : styles (texte normal et 130 %), carte ouverte, basse coupée, étape du kick, résumé, 303, visite rapide. Pas commitées.

## Ce qui n'est pas vert, et reste
- V2-189 : seules les lignes de batterie disent pourquoi elles gardent un son intégré, comme le demande le « Où » de la fiche. Les étapes basse, accords et mélodie ne le disent pas. Et la phrase dit « le pack de ce style » même quand seul le pack de la machine de la ligne est là.
- V2-221 : prouvé à 360 × 780, texte normal ; pas en écran couché avec un très grand texte.
- V2-187 : avec « Celui du style », aucun motif n'est écrit.
- La visite dit encore « écran couché ou tablette : tout en haut » pour ⤴ (« Pour partager ») : phrase d'avant ce lot, gardée par `RepBarresGuideTest`, hors de la liste. À vérifier sur une tablette debout.
- `ArchitectureRulesTest#oneSoundBrowser`, hérité.
- Les phrases de V2-189 n'ont pas été vues sur une capture, seulement lues par le test.
- V2-405 : le nouveau bouton est en haut de la carte du son ; tout en bas de cette carte, il peut encore sortir de l'écran.
- V2-409 : le nom d'une piste peut différer de celui donné plus haut dans « Quatre briques » (« Souffle montant » et « Montée de souffle »). Noms déjà ainsi avant.
- Aucun essai sur un vrai téléphone, ni en écran couché, ni sur tablette ; traductions non relues par des natifs. Les images de référence n'ont pas été comparées ni refaites.
- Le pré-vol refuse les noms de tour `petites` et `rep` pour cette branche : il cherche `eq/petites-p-04`, puis `eq/rep-p-04`. Lancé avec `p 04`, qui désigne bien `eq/p-04`.
- Les sujets de `3a2ecefa3` et `2badf6520` citent `#theAfrobeatsMelodyIsSaidWithItsInstrument` : ce test a été retiré avec le point V2-183, non pris. Il n'existe plus dans la branche.

tests: *P04AssistantTest, *OnboardingUiTest, *SongGuideTest
fichiers: app/src/main/java/com/pocketstudio/app/library/SongGuide.kt, app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt, app/src/main/java/com/pocketstudio/app/settings/GuideDialog.kt, project-model/src/main/kotlin/com/pocketstudio/model/StarterWizard.kt, project-model/src/main/kotlin/com/pocketstudio/model/StyleRecipes.kt, scripts/packs/recipes/techno_hard.json

Ajouté au paquet 54 : fichiers écrits par ce lot et oubliés de la ligne au-dessus (code inchangé).

fichiers: app/src/test/java/com/pocketstudio/app/library/P04AssistantTest.kt, app/src/test/java/com/pocketstudio/app/library/SongGuideTest.kt, app/src/test/java/com/pocketstudio/app/onboarding/OnboardingUiTest.kt, project-model/src/main/resources/i18n/*/home.json, project-model/src/main/resources/i18n/*/model.json, project-model/src/main/resources/i18n/*/nav.json, project-model/src/main/resources/i18n/*/p_04.json, project-model/src/main/resources/i18n/*/rep_barres.json, project-model/src/main/resources/i18n/*/textes.json, project-model/src/test/kotlin/com/pocketstudio/model/P04ModelTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/SongShapeTest.kt
chemin: Assistant, étape d'une partie coupée | test: P04AssistantTest#aPartTurnedOffSaysTheSongGoesWithoutIt
chemin: Assistant, résumé, motif de basse | test: P04AssistantTest#theSummaryNamesTheChosenBassPattern
chemin: Assistant, résumé, phrase de fin | test: P04AssistantTest#theSummaryAnnouncesWhatOpensNext
chemin: Assistant, résumé, pistes | test: P04AssistantTest#theSummaryNamesEveryTrack
chemin: Assistant, résumé, boucle du pack | test: P04AssistantTest#theSummaryNamesTheLoopOfAPack
chemin: Assistant, étape d'une ligne, pack téléchargé | test: P04AssistantTest#aBuiltInSoundKeptBesideThePackSaysWhy
chemin: Assistant, page des styles, carte ouverte | test: P04AssistantTest#aCardOpenedShowsItsWholeButton
chemin: Assistant, page des styles, pack téléchargé | test: P04AssistantTest#aDownloadedPackIsSaidInWords
chemin: Assistant, page des styles, noms | test: P04AssistantTest#everyStylesNameIsReadWhole
chemin: Assistant, son de la 303 | test: P04AssistantTest#theListeningStaysBesideThe303sKnobs
chemin: Visite rapide, page 2 | test: P04AssistantTest#theVisitSaysWhereThePlayButtonsAre
chemin: Guide du morceau, plan et écoute | test: SongGuideTest#theGuideNamesTheSectionsAndHowToPlayTheSong
corrige: V2-186 | gravité: mineur
corrige: V2-187 | gravité: mineur
corrige: V2-188 | gravité: mineur
corrige: V2-406 | gravité: mineur
corrige: V2-409 | gravité: mineur
corrige: V2-189 | gravité: mineur
corrige: V2-211 | gravité: mineur
corrige: V2-408 | gravité: mineur
corrige: V2-221 | gravité: mineur
corrige: V2-326 | gravité: mineur
corrige: V2-405 | gravité: mineur
corrige: V2-327 | gravité: mineur
corrige: V1-175 | gravité: mineur
corrige: V2-225 | gravité: mineur
