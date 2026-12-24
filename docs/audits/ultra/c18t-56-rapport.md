# C18T-56 : tuto et écran principal (rapport)

Base : `eq/c18t-56` à 9edabfe1, plus caa119e2 (lot N11) et fa645889 (lot 85), fusionnés sans conflit laissé (f9498676). Code final : 6d08e40a. Choix et retours arrière : `docs/decisions/c18t-56.md`.

tests: *C18t56*
fichiers: app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt app/src/main/java/com/pocketstudio/app/instruments/RealInstruments.kt app/src/main/java/com/pocketstudio/app/onboarding/LaunchChoice.kt app/src/main/java/com/pocketstudio/app/padlive/PadLiveController.kt app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt app/src/test/java/com/pocketstudio/app/guide/C18t56GuideTest.kt app/src/test/java/com/pocketstudio/app/instruments/C18t56ExtraitTest.kt app/src/test/java/com/pocketstudio/app/nav/C18t56ReprendreTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56AcidTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56ChapitreTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56GrandTexteTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56MemoireTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56NiveauTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56PliTest.kt app/src/test/java/com/pocketstudio/app/ui/C18t56SpaceTest.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt project-model/src/main/resources/i18n/ar/c18t_56.json project-model/src/main/resources/i18n/de/c18t_56.json project-model/src/main/resources/i18n/en/c18t_56.json project-model/src/main/resources/i18n/es/c18t_56.json project-model/src/main/resources/i18n/hi/c18t_56.json project-model/src/main/resources/i18n/id/c18t_56.json project-model/src/main/resources/i18n/it/c18t_56.json project-model/src/main/resources/i18n/ja/c18t_56.json project-model/src/main/resources/i18n/ko/c18t_56.json project-model/src/main/resources/i18n/nl/c18t_56.json project-model/src/main/resources/i18n/pl/c18t_56.json project-model/src/main/resources/i18n/pt-BR/c18t_56.json project-model/src/main/resources/i18n/tr/c18t_56.json project-model/src/main/resources/i18n/zh-CN/c18t_56.json

controle: n56 | code testé: 49407b0ae16c7ebf8d2628edec2d7edde6f14d1f | bloqués: 0 | graves neufs: 0

Un débutant neuf (sous-agent, sans lire le code) a joué acid_house en Facile, en français, sur téléphone : 9 chapitres finis sur 9, 121 gestes comptés par le banc. 49407b0a = le code final 6d08e40a plus les décisions et la fiche de départ du siège. Ce qu'il a vu :

- C18-tuto-08 : à lire de près. Quand l'étape est réussie, le panneau reste plié sur « Réussi · Étape suivante → » ; un toucher dessus montre l'étape suivante dépliée (écrans 12-13, 41, 110). Le testeur attendait qu'elle s'ouvre sans aucun toucher et a répondu « non ». Voir « En partie ».
- V1-022 : vu. Tuto quitté au chapitre 3, rouvert à l'étape 3/7 qui manquait (écrans 45, 47 à 49).
- V1-116 : vu, tuto fini seulement. « Facile » devient « Pro » puis redevient « Facile » avec le mode (écrans 128, 129, 132).
- Second « Écris-moi une ligne » : vu, le chapitre 2 reste fini (écrans 27, 28, 43).
- Case en trop dans la boîte à rythmes : barrée, puis plus rien une fois vidée (écrans 33, 35, 67, 68).
- Pas joués : V1-055 (aucun instrument à télécharger rencontré), la case en trop sur la 303, C18-tuto-05, AIL-21, V1-050, V1-115, V1-129, C18-rythme-327.

Limites : le testeur a reçu la liste des points à essayer, donc il les cherchait ; partage simulé ; son non jugé ; le banc a clos le siège à l'écran 147 (cinq écrans identiques), après le tuto fini.

## Défauts

Tous « tentés », état à constater par un testeur neuf.

corrige: C18-tuto-08 | gravité: moyen
corrige: C18-tuto-05 | gravité: moyen
corrige: V1-116 | gravité: moyen
corrige: V1-022 | gravité: moyen
corrige: V1-055 | gravité: moyen
corrige: AIL-21 | gravité: moyen
corrige: V1-050 | gravité: moyen
corrige: V1-117 | gravité: moyen
corrige: V1-129 | gravité: moyen
corrige: V1-115 | gravité: moyen
corrige: C18-rythme-327 | gravité: moyen

1. C18-tuto-08, « si c'est l'appli qui a plié le panneau pour me montrer l'écran, l'étape suivante se rouvre toute seule ». Le pli fait par l'appli passait pour un pli du doigt, et toutes les étapes suivantes restaient pliées.
2. C18-tuto-05, « quand je demande un réglage au Guide, il se fait, ou l'appli me dit pourquoi il ne s'est pas fait ». Phrase neuve, 14 langues : « Réglage pas encore fait : le Guide doit finir d'écouter le morceau. Touche encore une fois ton choix. »
3. V1-116, « Je change de mode, Simple ou Pro : le tuto affiche le niveau qui correspond ». Un tuto fermé garde son niveau.
4. V1-022, « Je rouvre un chapitre à 6/7 : il s'affiche directement sur l'étape qui manque ».
5. V1-055, « Je touche ▶ sur un instrument à télécharger : un extrait joue, ou un message propose de le télécharger ».
6. AIL-21, la barre d'espace lance les boucles de Pad Live comme le bouton ▶.
7. V1-050, « Sans rien de commencé, « Continuer » n'apparaît pas ; sinon il reprend à l'étape où j'étais ».
8. Restes du lot N11 : pointillés et croix redessinés dès que la mémoire du tuto change (V1-117) ; à 200 %, les deux rangées de cases restent entières (V1-129) ; « partagé vide » et la mémoire des pads survivent à la fermeture du tuto, et un nouveau partage redate la carte (V1-115) ; un second « Écris-moi une ligne » ne défait plus le chapitre fini.
9. C18-rythme-327 : la ligne donnée par la fiche, posée dans `AppRoot`. Aucun test propre dans ce lot.

Déjà fait : aucun ; chaque point testé était rouge au départ.

## Chemins

chemin: tuto, onglet touché du doigt, étape réussie, étape suivante | test: C18t56PliTest#apresUnOngletToucheLEtapeSuivanteSOuvre
chemin: la même, par « Je le fais » | test: C18t56PliTest#apresJeLeFaisLEtapeSuivanteSOuvre
chemin: Guide, « Placer chaque piste pour moi » abandonné | test: C18t56GuideTest#placerChaquePisteAbandonneLeDit
chemin: la même, pendant un autre réglage | test: C18t56GuideTest#placerChaquePistePendantUnReglageLeDit
chemin: écoute du Guide seule, arrêtée | test: C18t56GuideTest#uneEcouteDuGuideSeulArreteeResteMuette
chemin: mode Pro vers Simple, tuto ouvert | test: C18t56NiveauTest#passerEnSimpleMetLeTutoEnFacile
chemin: mode Simple vers Pro, tuto ouvert | test: C18t56NiveauTest#passerEnProMetLeTutoEnPro
chemin: projet ouvert, niveau du tuto gardé | test: C18t56NiveauTest#ouvrirUnProjetNeChangePasLeNiveau
chemin: « Chapitres », chapitre commencé | test: C18t56ChapitreTest#unChapitreRouvertSOuvreSurLEtapeQuiManque
chemin: « Chapitres », chapitre fini | test: C18t56ChapitreTest#unChapitreFiniSOuvreASonDebut
chemin: étape rappelée par la fin du tuto | test: C18t56ChapitreTest#uneEtapeDemandeeEstCelleMontree
chemin: vrais instruments, ▶ avant le téléchargement | test: C18t56ExtraitTest#ecouterUnInstrumentATelechargerDitPourquoiRienNeJoue
chemin: Pad Live, barre d'espace | test: C18t56SpaceTest#theSpaceBarStartsTheLoopsLikeThePlayButton
chemin: Pad Live, bouton ▶ des boucles | test: C18t56SpaceTest#controlThePlayButtonStartsTheLoops
chemin: accueil, reprendre « Ma première chanson » | test: C18t56ReprendreTest#reprendreMonPremierMorceauContinueLeMien
chemin: 303, autre ligne après le chapitre fini | test: C18t56AcidTest#uneAutreLigneNeDefaitPasLeChapitre
chemin: 303, ligne effacée | test: C18t56AcidTest#control_laLigneEffaceeEstARefaire
chemin: 303, une note enlevée | test: C18t56AcidTest#control_uneNoteEnleveeEstARefaire
chemin: Partager, partage vide, tuto fermé puis rouvert | test: C18t56MemoireTest#lePartageVideResteVideTutoFermePuisRouvert
chemin: la même, puis un vrai partage | test: C18t56MemoireTest#control_unVraiPartageCompteApresReouverture
chemin: batterie, congas, tuto fermé puis rouvert | test: C18t56MemoireTest#lesCongasRestentDesCongasTutoFermePuisRouvert
chemin: batterie, croix « en trop » après un coup | test: C18t56MemoireTest#lesCroixSuiventCeQueLeTutoVientDeComprendre
chemin: batterie à 200 % de taille de texte | test: C18t56GrandTexteTest#a200PourCentLesDeuxRangeesSontEntieres

## Test ancien remplacé

Aucun fichier de test ancien n'est changé.

## En partie

- C18-tuto-08 : l'étape suivante s'ouvre dépliée, mais après un toucher sur « Étape suivante ». C'est ce que demande le test de preuve de la fiche (`Cherche18TutoPliTest`), qui fait ce toucher. Avancer sans aucun toucher serait un autre comportement du tuto : à décider, pas fait ici.
- « Montre-moi » hors de la 303 : laissé. Retirer ce qu'il pose est le choix 1B de Benjamin (`docs/DECISIONS.md`, 2026-10-28), vérifié par `TutoJourneyTest`.
- C18-rythme-327 : sans test propre ; le refus lui-même est testé par le lot 85.

## Non pris

- Non pris (détail, consigne du 24/12) : V1-185, V1-131, V1-159, V1-168.
- V1-071 : déjà fait par le lot 75.
- V1-040, C18-live-51, AIL-47 : laissés à un lot suivant (fichiers occupés).
- V1-258 (`PianoRoll.kt`) : hors liste ; la ligne voulue est dans le rapport du lot N11.

## Preuves

- Rouge puis vert : 1 : 1088d497, 219752c6. 2 : a3b19513, eb06d436. 3 : 870f5997, 149da4e3. 4 : 976e909f, 95275b11. 5 : 0558fcc7, cfa32882. 6 : d2f3aaa5, aded13ba. 7 : bc67526c, e8fe852a. 8 : cc08fd3e et f155cf17 puis 9b1aa013 ; 8613a06f puis 6d08e40a. 9 : e71e0685.
- Les commits de 149da4e3 à e8fe852a peuvent ne pas compiler seuls : des morceaux d'`AppRoot` y étaient mal placés, remis en place dans e71e0685. Ne pas s'y arrêter pour un `git bisect`.
- `:project-model:test` entier sur 6d08e40a : 2424 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (hérité, aucun texte de ce lot).
- Paquets `tuto.*` et `guide.*` entiers et tests voisins de l'appli, dont Tour5AppProof4Test, FirstListenPlayTest, SeaRListenBeforeDropTest et F02TutoUnderWayToastTest : 1100 joués, 0 rouge.
- garde-transverse : 48 classes, 757 tests de l'appli, verte ; code de sortie 1 pour le seul I18nCatalogTest.
- Six classes CaptureMatrix* : 471 joués, 0 rouge.
- `scripts/bench/selftest.sh` sur 49407b0a : 341 verts, 0 rouge, 0 en quarantaine, 108 sautés.
- Balayage complet du tuto : `scripts/bench/tuto-sweep.sh` sur 49407b0a : **0 chapitre bloqué, 0 grave**. Finitions : 8 deja-fait-faux, 5 nom-cite-absent, 18 texte-coupe, les mêmes comptes que ceux du lot N11.
- `AppRoot()` : 64 246 octets de bytecode sur 65 535 (64 479 au départ).

## Clés orphelines

Aucune de ce lot.

## Restes

Vus par le siège n56, non corrigés, tous hors de la liste :

- Moyen : tuto fini, toucher un chapitre dans la liste ne change que le titre ; le panneau reste sur « Tuto fini : bravo ! », sans étape à relire (écrans 126, 127, 133, 134). Lu dans le code : pour un chapitre fini, ce lot choisit la même première étape qu'avant ; non rejoué sur la base.
- Mineurs : la grille descend quand « 1 coup en trop » apparaît, le toucher suivant peut rater (33, 34, 64) ; le Break « sans kick ni basse » garde la 303 et contient un Rim non annoncé (86, 98, 101, 115) ; « 909, 808… » répété ; consigne coupée dans le panneau replié (102).
- À vérifier : Clavier, tuto replié, rien sous le titre « Le son de la piste » (143 à 147).

Autres :

- À 200 %, « Chapitres » est écrasé en « c h » illisible entre « Précédent » et « Suivant » (barre d'actions de `TutoPanel`) : identique avant ce lot, non corrigé.
- Mémoire des pads : elle suit toujours le numéro de la partie ; insérer, déplacer ou supprimer une partie la décale (dit par le lot N11).
- Aucun essai sur téléphone : tests JVM, moteur remplacé, plus le siège.
