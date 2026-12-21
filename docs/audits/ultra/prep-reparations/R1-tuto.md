# R1 : le tuto (T12, T16, V25, restes)

Lecture seule du 2026-12-21, code lu à partir de 4d3fcdfd8. Rien n'a été compilé ni joué : « déjà fait » = le code et le test existent, le test n'a pas été relancé ici.
Préfixes : A/, B/, C/, PM/, I/, U/, T/ comme dans la consigne ; TM/ = `project-model/src/test/kotlin/com/pocketstudio/model/`.

| ID | Statut | Gravité | Phrase d'acceptation (vue de l'utilisateur, avec langue/taille/mode) | Preuve (fichier:ligne, test, commit) | Fichiers à toucher | Tests anciens touchés | Minutes |
|---|---|---|---|---|---|---|---|
| V25-05, TUTOB-31 | déjà fait | | La carte du kit est là quand le texte du chapitre 2 (Techno Pro) l'annonce | d7444bec3 ; A/ui/AppRoot.kt:2326-2339 et 2983-2989 ; T/tuto/V36KitCardOnRhythmTest | | | |
| T12-06, T12-65 | déjà fait | | La consigne et l'indice du fader suivent l'étape, la tranche visée est à l'écran | TutoController.kt:725-733 ; T/tuto/T16MelodyStripInViewTest (es, téléphone et tablette, Simple et Pro) | | | |
| T12-07 | déjà fait | | Toucher l'indice amène la note visée | 814a6a3ca ; A/synth/PianoRoll.kt:924-1060 ; T/tuto/TutoRestesRollRefocusTest, TM/tuto/L01NotesLeftOutOfSightPointedTest | | | |
| T12-08 | déjà fait | | La carte repliée dit ce que j'ai fait | A/tuto/TutoPanel.kt:1527-1612 ; 20d7bdd67 ; T/tuto/L29Tuto1SkipLineTest | | | |
| T12-09 | ouvert | gêne | Après la dernière case d'une étape (téléphone, ko, Simple), la ligne de la grille me dit en mots la suite, pas seulement un bouton | En partie : le rouleau le dit (A/tuto/TutoPanel.kt:597) ; `TutoGridLine` (429 et suivantes) n'a plus de statut quand il ne reste rien ici, seulement le nom du pad et le bouton | app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt ; textes : 14 langues si phrase neuve | T/tuto/T11N6OneCopyButtonTest, T/rhythm/RhythmHeadTutoTest (place) | 45 |
| T12-10 | déjà fait | | Je suis prévenu des notes douces, et l'étape ne me bloque pas | dc9e97371, 90152818e (les coups à pleine force valident), 337203cce (cases nommées) ; T/tuto/T14Tuto4SoftHintTest, T/tuto/T11Fin2ConsignesFitTest | | | |
| T12-11 | ouvert | gêne | Quand j'ai entendu mon résultat puis l'exemple (toutes langues), « Écoute maintenant l'exemple » disparaît du bandeau Bravo | A/tuto/TutoController.kt:1034-1045 pose `made` ; `tick` (1136) n'efface que la ligne « sauté » ; `BravoBanner` montre `made` d'abord (A/tuto/TutoPanel.kt:1432-1467). La partie « pas de bouton Chapitre suivant » est faite (1527-1612) | app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt | test de TUTOB-56 (chercher « Ton résultat est entendu ») | 25 |
| T12-12 | ouvert | gêne | Je fais une étape, je reviens dessus : le tuto dit « Tu as déjà fait cette étape. », pas « Ton morceau avait déjà… » | `alreadyWords` (A/tuto/TutoPanel.kt:1470-1474) ne distingue pas une étape cochée par mes gestes ; `already` vient de `saved.done` (A/tuto/TutoController.kt vers 1100) | app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt ; app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt (texte existant) | test de N20 (balise `tuto_already`) | 30 |
| T12-13 | ouvert | gêne | Je choisis Fa majeur au lieu de Fa mineur : le tuto me dit quelle gamme il faut | `noteFor` (A/tuto/TutoController.kt:616-627) ne parle que des boutons de synthé et du tempo ; une mauvaise gamme ne dit rien | app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt ; textes : 14 langues | aucun trouvé | 45 |
| T12-14 | ouvert (doute) | gêne | J'écoute l'exemple : mon morceau ne change pas et « Annuler » ne s'allume pas | Lu : `listen` (A/tuto/TutoController.kt:959-1006) ne modifie pas le projet ; mais aucun test ne l'affirme (nom du pad, Annuler) | app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt | aucun | 20 (test ; correction inconnue) |
| T12-15 | ouvert | détail | Le bouton de la grille porte le même nom que la consigne (« Copier sur les mesures suivantes », vu en ja) | A/tuto/TutoPanel.kt vers 475 (`tuto_grid_copy`, « Copier ») contre 767-790 (`needLabel`) | app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt | T/tuto/T11N6OneCopyButtonTest, T/rhythm/RhythmHeadTutoTest (largeur) | 30 |
| T12-16 | ouvert (doute) | détail | Sur petit téléphone en ko, « J'apprends » se voit sans dérouler en ouvrant « Nouveau morceau » | Ce n'est pas le choix du tuto : A/projects/NewProjectPage.kt:137-160 met les styles, « Fais-moi un morceau » et le nom avant « J'apprends » (ordre voulu, SEA-77). Revu au tour 16 (Ic, ar) | app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt | Tour7Guide2LookTest (#pro130) | 30 |
| T12-58 | déjà fait | | À « mesure 2 », je peux écrire à la main | « Copier » n'est qu'un bouton offert (PM/tuto/TutoChecks.kt vers 2580) ; TM/tuto/TutoLot5Test.eachLineIsABarOrTwoByHandThenCopied. Réserve : dans la grille, « Copier » prend la place du lien « Mesure 2 » | | | |
| T12-59 | abandonné | | La vue reste sur la partie demandée au crash | Voulu : le crash se pose au Drop 2, TM/tuto/Tour9TutoCrashGoesToDrop2Test | | | |
| T12-60 | abandonné | | Le lien « Mesure 2 · N cases → » disparaît | Voulu (F046) : il reste tant que la mesure 2 a des cases à poser, A/tuto/TutoPanel.kt vers 480 | | | |
| T12-61 | déjà fait | | « Je le fais » m'ouvre le Mix | T/tuto/T11DoItOpensTheMixTest | | | |
| T12-62, T16-07 | déjà fait | | La courbe reste visible au-dessus du panneau et l'étape se valide | T/tuto/T16DubstepCurveAbovePanelTest | | | |
| T12-63 | ouvert (doute) | détail | En zh-CN à 100 %, le premier caractère de la consigne est entier | Rien ne le prouve : T/tuto/L29TutoPanelWholeTest joue fr et de, T/tuto/T11Fin2ConsignesFitTest mesure la hauteur seule | app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt | T/tuto/L29TutoPanelWholeTest | 20 (capture d'abord) |
| T12-64 | ouvert (doute) | détail | Au chapitre 5 (zh-CN), l'écran affiché derrière le panneau est celui dont la consigne parle | T/tuto/T11N20ChapterFiveTest prouve le panneau et l'étape, pas l'espace affiché derrière | app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt | T/tuto/T11N20ChapterFiveTest | 25 |
| T12-66 | ouvert (doute) | détail | Le son que le tuto annonce porte le nom que je lis sur la piste | « Supersaw » cité dans dnb.json:273 et grime.json:192 comme son de la piste « Mélodie » ; pas de test trouvé qui compare au nom affiché. La partie Bravo est faite : 04e80c2a5, T/tuto/L29Tuto2LastStepSeenTest | project-model/src/main/resources/tutos/*.json ; textes : 14 langues si une phrase change | TM/tuto/TutoValidationTest, TM/tuto/TutoLot4Test | 40 |
| T16-01 (appli) | déjà fait | | J'exporte et je partage : l'étape se coche, Bravo | A/export/ShareSongUi.kt:72-75 ; PM/tuto/TutoKind.kt:276-279 ; T/export/Tour9LongShareTest, T/tuto/Tour9TutoFinishedOpensTest | | | |
| T16-01 (banc) | ouvert | grave | Au banc, je choisis une appli dans le menu de partage : le dernier chapitre se coche | app/src/test/java/com/pocketstudio/app/human/HumanTester.kt:1651-1654 : toucher une appli écrit une note, sans appeler `ShareSent.picked()`, que l'appli attend depuis SHARE-1 (acb15a7e8, 9b7ffbfc2, présents dans le code du tour 16). Explique les 7 sièges ; déduit de la lecture, non rejoué | app/src/test/java/com/pocketstudio/app/human/HumanTester.kt (zone banc, voir R8) | T/human/Tour5AppProofTest:334-348 (doit rester vert : annuler ne coche pas) | 25 |
| T16-02 | ouvert (doute) | grave | Un export du tuto finit en quelques secondes, sans rester à « 100 % » | Banc soupçonné, pas prouvé : incident T12-49 connu ; T/export/Tour9LongShareTest finit son export. Le temps réel d'encodage ne se mesure que sur téléphone | app/src/main/java/com/pocketstudio/app/export/ (à cerner) | T/export/Tour9LongShareTest | 30 (mesure) |
| T16-03 | déjà fait | | Le pad demandé porte le nom que je vois (timbales) | e49bc60 ; TM/tuto/T16TimbalesPadTest | | | |
| T16-04 | déjà fait | | Les faders demandés au Mix valident l'étape | d66c72a ; PM/tuto/TutoKind.kt:704-709 ; TM/tuto/T14N9WrittenLevelTest | | | |
| T16-05 | déjà fait | | Sur tablette, les notes pointillées de la mélodie se voient | T/tuto/T16MelodyDottedOnTabletTest | | | |
| T16-06 | déjà fait | | Je peux fermer le rouleau pendant le tuto | 9370a03 ; T/tuto/T16RollCloseTest | | | |
| L-T1 | déjà fait | | Pas de saut de plus du rouleau | 7edca039d ; T/tuto/L32RefocusStillPanelTest | | | |
| L-T2, L-T3 | déjà fait | | Les mots de matière sont justes (en, phonk) | ccd582c07, f0ff57910 ; I/en/model.json:804 ; TutoRestesGuideWordsTest | | | |
| L-T4 | déjà fait | | À 200 % (ar, de, fr, ja), les cases du clap restent visibles | b6f35d510, 2cc34400f, c982a014f ; T/rhythm/RhythmHeadTutoTest | | | |
| L-T5 | déjà fait | | EC-38 stable | docs/lots/L08.md:9, docs/lots/RHYTHM-TETE.md:20 (rejeu 3/3) | | | |
| L-T6 | déjà fait | | Après une frappe adoucie, le tuto dit ce qui reste | A/tuto/TutoController.kt:1212-1262 ; T/tuto/T14Tuto4SoftHintTest | | | |
| L-T7 | déjà fait | | Ma courbe de morceau est gardée | 995cbe476 ; TM/tuto/Tour10L6SongCurvePerBeatTest. Réserve : `withPartCurve` (PM/tuto/TutoChecks.kt:1886-1891) remplace encore la première courbe du même réglage | | | |
| L-T8 | ouvert | gêne | J'écris une note trop courte sur une longue note pointillée : le pointillé reste, je vois qu'il faut l'allonger | A/synth/PianoRoll.kt:926-928 filtre par hauteur et début seulement ; depuis 9abe2d7f2 (TM/tuto/P01CLongNoteLengthTest) la note courte ne valide pas | app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt (aussi `dottedTouch`) | T/tuto/TutoRestesRollRefocusTest, TM/tuto/P01CLongNoteLengthTest | 40 |
| L-T9 | déjà fait | | Facile et Pro omettent les mêmes choses | 7f63beaa3 ; Tour9TutoL5aQuotesTest | | | |
| L-T10 | déjà fait | | Cible de niveau du style, nom du morceau pris partout, flèches lisibles à 200 % | a13659ecf ; T/mixer/T12LoudnessOneSourceTest ; A/projects/NewProjectPage.kt:120 et 186-191 (le nom tapé vaut pour chaque départ) ; NewProjectNameTest ; 7e8595955. Non vu : l'instabilité de RhythmHeadTutoTest[de] (1 sur 3) | | | |
| TUTOB-33 (reste A) | déjà fait | | Le texte detroit dit ce que l'écran montre | 7b864ae11, rouge a849b09b6 | | | |
| TUTOB-34 (reste) | déjà fait | | Les pluriels sont justes (ar compris) | 8d7e88d8f, 752738db4, 120dc8c9b ; T/rhythm/Rythme3Tutob34Test, TM/i18n/Restes4PluralsTest | | | |
| TUTOB-57 | déjà fait | | Le doigt de « Montre-moi » est à la bonne place | 977678a96, ea91f22f7 ; T/tuto/F02ShowMeFingerPlaceTest (garde ; le défaut n'a jamais été reproduit) | | | |
| TUTOB-66 (pointillés) | ouvert | détail | À une étape de variation, je vois où je peux ajouter des coups | `DrumsChanged` (PM/tuto/TutoKind.kt:744-775) ne donne aucun pointillé : choix libre, les mots disent combien et sur quel pad (e604de67e, TM/tuto/L30Tuto2HowManyHitsTest). À fermer si le chef confirme le choix libre | project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoKind.kt | TM/tuto/L30Tuto2HowManyHitsTest | 40 |
| TUTOA-61 | déjà fait | | Le message du tuto en cours est juste | 62a00d81d ; T/tuto/F02TutoUnderWayToastTest | | | |
| CMA-50 | déjà fait | | La console suit le tuto | fe1f37109 (A/mixer/Console.kt), rouge f02ed1e6b | | | |
| Grille ouverte sur le mauvais pad | déjà fait | | « Je le fais » ouvre le pad nommé | b827781c3, dfa914ab4 ; T/tuto/T14N11GoToTheNamedPadTest, T/tuto/L01DoItOpensTheNamedPadTest | | | |

## « Contourne » du tour 16, par thème

48 notés, 26 neufs, gardés au rapport sans réparation (règle rappelée dans `tri-tour16/TRI.md`). Statut lu dans le code, non rejoué.

| Thème | Sièges | Statut |
|---|---|---|
| Grille ou accords qui sautent de 50 à 100 px quand la consigne change | Ga, Gb, Gc, Ia, Ib | ouvert (doute), gêne |
| Mix : consigne restée sur « Accords », Mélodie cachée à droite | Ga, Gb, Gc, Hb, Ib | déjà fait (T16-04, T/tuto/T16MelodyStripInViewTest) |
| Mesure finie, rien ne dit « Copier » | Gb, Gc, Ha, Hb | ouvert, voir T12-09 |
| Le panneau cache ce qu'il faut toucher | Ga, Gb, Ib, Ja, Jb, Jc | en partie (T16-07) ; reste ouvert (doute) |
| Fin de chapitre : ancien message, pas de suite | Ga, Gb, Gc, Ib, Ja | ouvert, voir T12-11 (le bouton existe) |
| Liste des styles et mode, « ← » mène ailleurs | Ga, Ha, Hc, Ic, Ja | ouvert (doute), détail |
| Pad nommé autrement que dans la grille | Gb, Hc, Ia | timbales faites (T16-03) ; tambourin et shaker (ar) : ouvert (doute) |
| Notes fantômes à adoucir une par une | Ia, Ic, Jc | déjà fait, voir T12-10 (plus obligatoire) |
| Mesure 2 demandée sans être dite | Ia, Jc | ouvert (doute), gêne |
| « Je le fais » ou « Montre-moi » sans effet visible | Ia, Jb, Jc | en partie (T14N11, L01) ; reste ouvert (doute) |
| Isolés : lignes de notes de 8 px (Hb, Hc), cases sans numéro (Hc), compteur d'effets « 0 sur 8 » (Ja, Jb), décalage de ±1 ms (Ia) | voir ci-contre | ouvert (doute), détail |
| Isolé : mauvais tempo sans message | Ic | un message existe (`noteFor`, étape `tempo`) ; le cas exact n'a pas été rejoué |

## Ce que je n'ai pas pu vérifier

- Aucun test, balayage ni rejeu n'a été lancé : les « déjà fait » reposent sur le code, le test et le commit lus.
- T16-01 : la cause « banc » vient de la lecture. À prouver en ajoutant l'appel au banc, puis en rejouant un dernier chapitre. Le vrai retour d'Android (appli choisie) se vérifie sur téléphone.
- T16-01, à côté : exporter sans partager ne coche pas l'étape (voulu) ; je n'ai pas vérifié que la consigne le dit.
- T16-02 : durée réelle de l'export sur téléphone.
- T12-14, T12-16, T12-63, T12-64, T12-66 et les sauts de grille : il faut un test neuf ou une capture.
- L-T5 et L-T4 : je cite les rapports des lots, je n'ai pas revu leurs rejeux.

## Tests rouges possibles en 15 minutes

1. T12-12, `T/tuto/` (neuf) : étape faite par mes gestes, « Suivant » puis « Précédent » ; `tuto_already` doit dire « Tu as déjà fait cette étape. »
2. L-T8, `T/tuto/` (neuf) : une note courte au début d'une longue note pointillée ; le pointillé doit rester à l'écran.
3. T12-11, `T/tuto/` (neuf, sur `TutoController`) : étape `hearMine`, mon résultat puis l'exemple entendus ; `made` doit être nul une fois l'étape cochée.
