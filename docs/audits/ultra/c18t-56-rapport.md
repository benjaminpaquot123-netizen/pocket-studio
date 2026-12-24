# C18T-56 : tuto et écran principal (rapport)

Base : `eq/c18t-56` à 9edabfe1, plus caa119e2 (lot N11) et fa645889 (lot 85), fusionnés sans conflit laissé (f9498676). Code final : f922413f. Choix et retours arrière : `docs/decisions/c18t-56.md`.

tests: *C18t56*
fichiers: app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt app/src/main/java/com/pocketstudio/app/instruments/RealInstruments.kt app/src/main/java/com/pocketstudio/app/onboarding/LaunchChoice.kt app/src/main/java/com/pocketstudio/app/padlive/PadLiveController.kt app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt app/src/test/java/com/pocketstudio/app/guide/C18t56GuideTest.kt app/src/test/java/com/pocketstudio/app/instruments/C18t56ExtraitTest.kt app/src/test/java/com/pocketstudio/app/nav/C18t56ReprendreTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56AcidTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56ChapitreTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56GrandTexteTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56MemoireTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56NiveauTest.kt app/src/test/java/com/pocketstudio/app/tuto/C18t56PliTest.kt app/src/test/java/com/pocketstudio/app/ui/C18t56SpaceTest.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt project-model/src/main/resources/i18n/ar/c18t_56.json project-model/src/main/resources/i18n/de/c18t_56.json project-model/src/main/resources/i18n/en/c18t_56.json project-model/src/main/resources/i18n/es/c18t_56.json project-model/src/main/resources/i18n/hi/c18t_56.json project-model/src/main/resources/i18n/id/c18t_56.json project-model/src/main/resources/i18n/it/c18t_56.json project-model/src/main/resources/i18n/ja/c18t_56.json project-model/src/main/resources/i18n/ko/c18t_56.json project-model/src/main/resources/i18n/nl/c18t_56.json project-model/src/main/resources/i18n/pl/c18t_56.json project-model/src/main/resources/i18n/pt-BR/c18t_56.json project-model/src/main/resources/i18n/tr/c18t_56.json project-model/src/main/resources/i18n/zh-CN/c18t_56.json

controle: n56c | code testé: b5940491e309630050ed34f45a9f08bcce7debf9 | bloqués: 0 | graves neufs: 0

Siège n56c : un débutant neuf (sous-agent, sans lire le code) a joué acid_house en Pro, en français, sur téléphone : 10 chapitres finis sur 10, 171 écrans. b5940491 = le code final f922413f plus des textes. Ce qu'il a vu :

- V1-022 : un chapitre jamais commencé s'ouvre à l'étape 1 (écrans 3, 5, 70) ; un chapitre commencé, sur l'étape qui restait (7, 20, 72).
- C18-tuto-08 : comme au siège n56b (44-45, 56-57, 62-63, 119-120).
- Case en trop à la boîte à rythmes et note en trop sur la 303 : barrées et signalées, plus rien une fois enlevées (30, 32, 51, 53).
- V1-116 : « Enregistrer autrement » laisse le tuto en Pro (126, 150).

Siège n56b, sur 73055b86 (le code final moins la correction des chapitres neufs en Pro) : un autre débutant neuf, acid_house en Facile, 9 chapitres finis sur 9, 0 bloqué, 0 grave. Ce qu'il a vu :

- C18-tuto-08 : étape réussie, le panneau reste plié sur « Réussi · Étape suivante → » ; un toucher dessus ouvre l'étape suivante dépliée (écrans 33-34, 52-53, 101-102). Voir « En partie ».
- V1-022 : tuto fermé au chapitre 3, rouvert sur l'étape 4/7 qui manquait (38 à 44).
- V1-116 : passé en Pro par Partager, « Enregistrer autrement… », le tuto reste Facile à la même étape (47 à 51) : ce chemin n'est pas un choix de mode.
- V1-055 : l'extrait ne joue pas ; l'écran dit « Cette écoute n'a pas pu être préparée : réessaie dans un instant. » et propose « Télécharger Cordes pizzicato (2 Mo) » ; une fois téléchargé, ▶ joue (121 à 131).
- Second « Écris-moi une ligne » : le chapitre reste fini (23, 24). Case en trop à la boîte à rythmes : barrée, puis plus rien une fois vidée (29, 30).
- Pas joués : C18-tuto-05, AIL-21, V1-050, V1-115, V1-129, C18-rythme-327. « Autres fichiers » n'a été trouvé par aucun des deux.

Limites : chaque testeur a reçu la liste des points à essayer, donc il les cherchait ; partage simulé ; son jugé par la ligne du banc, pas à l'oreille.

Un premier siège, n56, a joué un code plus ancien (49407b0a) : 9 chapitres sur 9, 0 bloqué, 0 grave ; il a vu le niveau du tuto suivre un vrai changement de mode, tuto fini (écrans 128, 129, 132).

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
3. V1-116, « Je change de mode, Simple ou Pro : le tuto affiche le niveau qui correspond ». Un tuto fermé garde son niveau. « Enregistrer autrement… » et « Autres fichiers », qui passent par le mode complet, ne changent pas le niveau.
4. V1-022, « Je rouvre un chapitre à 6/7 : il s'affiche directement sur l'étape qui manque ». Un chapitre jamais commencé s'ouvre à son début, en Pro aussi, où un exemple non écouté compte pourtant comme réglé.
5. V1-055, « Je touche ▶ sur un instrument à télécharger : un extrait joue, ou un message propose de le télécharger ». Le message ne parlait pas de télécharger : un bouton « Télécharger … » est venu dessous, dans une phrase déjà traduite. Il fait ce que fait la tuile : l'instrument va aussi à la piste.
6. AIL-21, la barre d'espace lance les boucles de Pad Live comme le bouton ▶.
7. V1-050, « Sans rien de commencé, « Continuer » n'apparaît pas ; sinon il reprend à l'étape où j'étais ».
8. Restes du lot N11 : pointillés et croix redessinés dès que la mémoire du tuto change (V1-117) ; à 200 %, les deux rangées de cases restent entières (V1-129) ; « partagé vide » et la mémoire des pads survivent à la fermeture du tuto, et un nouveau partage redate la carte (V1-115) ; un second « Écris-moi une ligne » ne défait plus le chapitre fini.
9. C18-rythme-327 : la ligne donnée par la fiche, posée dans `AppRoot`. Aucun test propre dans ce lot.

Déjà fait : aucun ; chaque point testé (1 à 8) était rouge au départ.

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
chemin: « Chapitres » en Pro, chapitre jamais commencé | test: C18t56ChapitreTest#unChapitreJamaisCommenceSOuvreSurSonExemple
chemin: « Chapitres », chapitre fini | test: C18t56ChapitreTest#unChapitreFiniSOuvreASonDebut
chemin: étape rappelée par la fin du tuto | test: C18t56ChapitreTest#uneEtapeDemandeeEstCelleMontree
chemin: vrais instruments, ▶ avant le téléchargement | test: C18t56ExtraitTest#ecouterUnInstrumentATelechargerDitPourquoiRienNeJoue
chemin: vrais instruments, ▶ sans extrait puis « Télécharger … » | test: C18t56ExtraitTest#ecouterUnInstrumentATelechargerProposeDeLeTelecharger
chemin: Partager, « Autres fichiers », tuto ouvert en Facile | test: C18t56NiveauTest#autresFichiersLaisseLeTutoEnFacile
chemin: Pad Live, barre d'espace | test: C18t56SpaceTest#theSpaceBarStartsTheLoopsLikeThePlayButton
chemin: Pad Live, bouton ▶ des boucles | test: C18t56SpaceTest#controlThePlayButtonStartsTheLoops
chemin: accueil, reprendre « Mon premier morceau » | test: C18t56ReprendreTest#reprendreMonPremierMorceauContinueLeMien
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

- Rouge puis vert : 1 : 1088d497, 219752c6. 2 : a3b19513, eb06d436. 3 : 870f5997, 149da4e3. 4 : 976e909f, 95275b11. 5 : 0558fcc7, cfa32882. 6 : d2f3aaa5, aded13ba. 7 : bc67526c, e8fe852a. 8 : cc08fd3e et f155cf17 puis 9b1aa013 ; 8613a06f puis 6d08e40a.
- Après une première relecture (points 3 et 5) : rouge 1c2c5dd6, vert 32fc8d29, puis 76555e96 (un nom de variable, pour le contrôle des traductions).
- Après une deuxième relecture : le point 4 faisait sauter l'exemple d'un chapitre neuf en Pro ; rouge 78949b3a, vert f922413f.
- Point 9 : posé dans e71e0685, sans commit rouge ni test.
- Les commits de 149da4e3 à e8fe852a peuvent ne pas compiler seuls : des morceaux d'`AppRoot` y étaient mal placés, remis en place dans e71e0685. Ne pas s'y arrêter pour un `git bisect`.
- `:project-model:test` entier sur 76555e96 : 2424 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused` (hérité, aucun texte de ce lot).
- Paquets `tuto`, `guide`, `instruments` et `export` entiers et tests voisins de l'appli sur 76555e96, dont Tour5AppProof4Test, FirstListenPlayTest, SeaRListenBeforeDropTest et F02TutoUnderWayToastTest : 1603 joués, 0 rouge.
- Sur f922413f : `C18t56*` 26 joués, 0 rouge ; paquets `tuto` et `guide` entiers et quelques voisins, 1034 cas dont une partie sautée hors banc, 0 rouge.
- garde-transverse sur b5940491 : 48 classes, 757 tests de l'appli, verte ; code de sortie 1 pour le seul `I18nCatalogTest#noTranslationIsLeftUnused` (hérité).
- Six classes CaptureMatrix* : 471 joués, 0 rouge, sur 6d08e40a ; non rejouées ensuite (Pad Live n'a plus changé).
- `scripts/bench/selftest.sh` sur b5940491 : 341 verts, 0 rouge, 0 en quarantaine, 108 sautés.
- Balayage complet du tuto : `scripts/bench/tuto-sweep.sh` sur b5940491 : **0 chapitre bloqué, 0 grave**. Finitions : 8 deja-fait-faux, 5 nom-cite-absent, 18 texte-coupe, les mêmes comptes que ceux du lot N11.
- `AppRoot()` : dernière instruction à 64 413 octets sur 65 535 (64 479 au départ).

## Clés orphelines

Aucune de ce lot.

## Restes

Vus aux relectures, mineurs, laissés :

- `TutoChecks.acidIsAnother` regarde toutes les parties : si une autre partie a sa propre ligne de 303, vider la ligne demandée ne remet pas l'étape à faire.
- `C18t56GrandTexteTest` prouve que les deux rangées sont entières, pas que la consigne se lit en entier. `C18t56ReprendreTest` ne prouve ni la reprise à une étape plus loin, ni l'absence de « Continuer » quand rien n'est commencé.
- Le message sous les vrais instruments est celui de toute la bibliothèque : il peut parler d'un autre pack, et le bouton « Télécharger … » peut paraître sous lui.
- Le message du Guide se voit à la réouverture si on ferme le Guide juste après le geste.

Vus par les sièges, non corrigés :

- V1-055 : le message d'échec reste affiché une fois l'instrument téléchargé (n56b, 129). Il est effacé dans `SoundLibraryViewModel.kt`, interdit à ce lot. « Télécharger … » donne aussi l'instrument à la piste, sans le dire (128, 132) : comme la tuile.
- Moyen, hors du lot : tuto fini, toucher un chapitre dans la liste ne change que le titre, sans étape à relire (n56, 126, 127, 133, 134 ; n56c, 169, 171). Lu dans le code : ce lot choisit la même première étape qu'avant ; non rejoué sur la base.
- Moyens, hors du lot, vus par n56c : la consigne du Break annonce la cowbell, l'étape met un Rim (108, 109, 156) ; au chapitre 8, « Écouter ton résultat » part de l'Intro, pas du Break où est la courbe (135, 136, 155).
- Mineurs, hors du lot : export annoncé à −8,0, rendu à −9,9 LUFS (n56c, 147, 164) ; compte 6/7 au lieu de 5/7 au chapitre 3 en Pro (n56c, 69) ; la grille descend quand « 1 coup en trop » apparaît, le toucher suivant peut rater ; le Break « le kick et la basse se taisent » garde la 303 ; « 909, 808… » répété ; les notes de la 303 déjà affichées avant « Montre-moi » (n56b, 20) ; « retour » depuis « Enregistrer autrement » déplie le tuto (48) ; volume « comme en streaming » puis « assez doux » (110, 113) ; onglet « Mon morceau » serré (87) ; consigne coupée dans le panneau replié (n56, 102).
- À vérifier : Clavier, tuto replié, rien sous le titre « Le son de la piste » (n56, 143 à 147).

Autres :

- À 200 %, « Chapitres » est écrasé en « c h » illisible entre « Précédent » et « Suivant » (barre d'actions de `TutoPanel`) : identique avant ce lot, non corrigé.
- Mémoire des pads : elle suit toujours le numéro de la partie ; insérer, déplacer ou supprimer une partie la décale (dit par le lot N11).
- Aucun essai sur téléphone : tests JVM, moteur remplacé, plus le siège.
