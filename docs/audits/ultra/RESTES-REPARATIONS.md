# Restes des lots REP finis dans la nuit du 2026-12-21 au 22

Lecture seule : code lu sur la branche de chaque lot (guide 0be514c7, planche e958204f, mix b04fd967, coupe 042d4a7b, padlive 1afc96a0, rvm 90fd0841, ecoute 9af8f21c, partage 44db72af, tuto-1 d665585e, t17-reprise 3efabca8, assistant 64499745). Aucun test joué. Les numéros de ligne valent sur ces branches et bougeront à l'entrée des paquets.

**Résultat : aucun grave. Une fiche neuve, `docs/lots/REP-RESTES-A.md` (7 défauts : 2 gênes, 5 détails) ; 19 ajouts à 10 fiches pas encore ouvertes ; le reste écarté, avec sa raison.** Une seule fiche neuve : les restes sans lot ne font pas deux zones de quatre défauts.

## 1. Tableau : reste, verdict, gravité, lot

| Reste | Vient de | Verdict | Gravité | Lot |
|---|---|---|---|---|
| ▶ loin dans le morceau pendant la mise au tempo : mauvais endroit | ECOUTE | fiche | gêne | RESTES-A n° 1 |
| Le Guide allume « Ajouter » quand les parties sont rangées par sections | GUIDE | fiche | gêne | RESTES-A n° 2 |
| « Aucun effet » à côté de « Envois : réverbe 20 % » | GUIDE | fiche | détail | RESTES-A n° 3 |
| Projet Remix enregistré par l'appli : muet au banc | ECOUTE | fiche | détail | RESTES-A n° 4 |
| WizardPlainWordsTest rouge selon l'ordre des classes | intégration | fiche | détail | RESTES-A n° 5 |
| Japonais : « quand tu veux » au lieu de « seulement si tu veux » | ASSISTANT | fiche | détail | RESTES-A n° 6 |
| Hindi : « स्नेयर » alors que le pad s'appelle « Snare » | ASSISTANT | fiche | détail | RESTES-A n° 7 |
| Envoi refusé qui pose quand même le passage | COUPE | ajout | gêne | T17-REMIX |
| Double possible à l'atelier après « Annuler » | COUPE | ajout | détail | T17-REMIX |
| « Batterie » en Simple, où la page s'appelle « Rythme » | PLANCHE | ajout | détail | T17-PRISES |
| « Ta prise est dans une brique » reste après « Annuler » | PADLIVE | ajout | détail | T17-PRISES |
| « sur tout le morceau » malgré un choix de parties | MIX | ajout | gêne | T17-MIX |
| Phrase des bits qui reste après un autre choix | MIX | ajout | détail | T17-MIX |
| « Ce qui joue » : notes hors de la boucle, Remix absent | MIX | ajout | détail | T17-MIX |
| « Touche ▶ » / « Touche « Écouter » » alors que ça joue | MIX, PARTAGE | ajout | détail | AIDE |
| « crête … dBTP » d'un côté, « TP … » de l'autre | MIX, PARTAGE | ajout | détail | AIDE |
| Le partage en vidéo allume encore « Annuler » (T12-81) | RVM | ajout | détail | T17-PARTAGE |
| Fichier silencieux : « crête non mesurée » | PARTAGE | ajout | détail | T17-PARTAGE |
| Double toucher sur « C'est fait » / « J'ai compris » | TUTO-1 | ajout | gêne | TUTO-2 |
| Une note fusionnée sort de la sélection (SONS-31) | RVM | ajout | détail | SYNTHE |
| « Repart tous les : » (LP-45) | PADLIVE | ajout | détail | T17-PADLIVE |
| Textes de 8 sp, « Aufnehmen » coupé | PADLIVE | ajout | détail | T17-PADLIVE |
| Nouveautés remontées en haut après une rotation | ASSISTANT | ajout | détail | T17-SONS |
| « Avec le rythme » caché au-delà de 115 % | ASSISTANT | ajout | détail | T17-SONS |
| Double toucher « Recommencer le tuto » : deux chansons vides | T17-REPRISE | ajout | gêne | T17-FEUILLES |
| « Annuler » ne dit ce qu'il défait qu'en Simple (T12-38) | RVM | ajout | détail | T17-FEUILLES |

## 2. Ajouts proposés (texte à coller tel quel, fiches non modifiées)

Après collage : ajouter à la ligne « Fin » de la fiche les tests anciens cités ici (la fiche ne lance que les siens), et corriger le nombre de défauts, la durée et le prix de la fiche **et** de sa ligne du plan (chiffres au § 5), puis rejouer `verifie-fiches.py`. Aucune fiche ne passe 40 lignes. Les numéros suivent le dernier de chaque fiche. Si le lot est déjà ouvert quand ce texte est lu, l'ajout attend un lot suivant : aucun complément par message.

**REP-T17-REMIX** (8 → 10). À ajouter aux fichiers permis : `app/src/main/java/com/pocketstudio/app/remix/CutModel.kt` (lot COUPE fini, aucun autre lot du plan ne le tient).
9. **COUPE-ENVOI** (gêne) Quand un envoi est refusé, rien ne bouge : le passage de la piste que je regardais n'est pas posé. Où : A/remix/CutModel.kt `sent()` (vers 95-100) appelle `settle` avant que l'envoi soit accepté. Tests anciens : les `RepCoupe*Test` à garder verts.
10. **COUPE-DOUBLE** (détail) Quand j'annule un envoi puis que je déplace le morceau, l'atelier n'en garde pas deux. Où : A/remix/CutModel.kt `settle` (vers 214-222) libère la place dans CutShelfStore, `undo()` (vers 513) ne la reprend pas. Jamais une perte, seulement un double. Tests anciens : les `RepCoupe*Test` à garder verts.

**REP-T17-PRISES** (4 → 6). Aucun fichier à ajouter. Ces détails passent après les deux graves.
5. **PRISES-RYTHME** (détail) En mode Simple, les messages disent « Rythme », le nom de la page, jamais « Batterie ». Où : A/rhythm/RhythmViewModel.kt:7033, 7048 et 7093. Tests anciens : non trouvé.
6. **LP-40 suite** (détail) Quand j'annule la mise en brique, « Ta prise est dans une brique du Live » disparaît. Où : A/padlive/PlayedTake.kt `placeInBrick` (vers 246-256) pose `_message`, rien ne l'efface à l'annulation. Tests anciens : PadLiveSceneTest, F15TakeUndoConfirmTest.

**REP-T17-MIX** (10 → 13). Aucun fichier à ajouter.
11. **MIX-PARTIES** (gêne) Quand j'exporte piste par piste une partie du morceau choisie dans « Avancé », l'aide ne dit plus « sur tout le morceau ». Où : A/mixer/MixerScreen.kt `stemsHelp` (vers 765-780) ne reçoit que `song`, pas les parties choisies. Tests anciens : les `RepMix*Test` à garder verts.
12. **MIX-BITS** (détail) La phrase sur le changement de bits part dès que je fais un autre choix. Où : A/mixer/MixerScreen.kt `rememberBitsChange` (vers 784-799) : son effet ne se relance que sur `stems` et `bits`. Tests anciens : les `RepMix*Test` à garder verts.
13. **MIX-JOUE** (détail) « Ce qui joue » (liste « Qui joue où ») ne compte pas une piste dont toutes les notes sont après la fin de la boucle, et nomme le Remix quand il joue. Où : A/mixer/WhatPlays.kt `filledKeys` (vers 148-165) regarde `notes.isNotEmpty()` sans la longueur de la partie ; le Remix manque là et dans `whoPlaysWhere` (vers 122). Tests anciens : les `RepMix*Test` à garder verts.

**REP-AIDE** (11 → 13). Aucun fichier à ajouter.
12. **AIDE-MESURE** (détail) Quand le morceau joue déjà, le conseil de volume ne me dit plus de toucher ▶ ou « Écouter » (le bouton dit alors « Arrêter ») : il me dit d'attendre la mesure. Où : A/mixer/MasterLoudness.kt:62 ; A/export/ShareSheet.kt:1208 et le bouton vers 627. Tests anciens : les `RepMix*Test` et `RepPartage*Test` à garder verts.
13. **AIDE-CRETE** (détail) La crête s'écrit partout de la même façon. Où : A/mixer/MasterLoudness.kt:63 (« crête … dBTP ») et 65 (« TP … »). Tests anciens : non trouvé.

**REP-T17-PARTAGE** (8 → 10). À ajouter aux fichiers permis, pour le n° 9 : `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt` ; à ajouter à son « Après » : RVM et T17-PRISES ; et T17-PARTAGE s'ajoute à l'« Après » de T17-ANNULER, qui tient ce fichier ensuite. Si c'est trop pour un détail, ne coller que le n° 10.
9. **T12-81 suite** (détail) Quand un partage en vidéo donne son nom à mon morceau, « Annuler » ne s'allume pas, comme à l'export audio ; l'interrupteur « renomme » garde son effet. Où : A/export/ShareSheet.kt (vers 1169) appelle `renameProject` sans passer par `shareTakesRename` (A/rhythm/RhythmViewModel.kt, vers 11366, privé), que seul l'export audio appelle. Tests anciens : les tests T12-81 du lot RVM (`RepRvm*Test`) à garder verts.
10. **PARTAGE-SILENCE** (détail) Quand le fichier est silencieux, le bilan le dit, au lieu de « crête non mesurée dans ce fichier ». Où : A/export/ExportBilan.kt:30-32 traite une crête de −100 ou moins comme une mesure absente. Tests anciens : les `RepPartage*Test` à garder verts.

**REP-TUTO-2** (8 → 9). Aucun fichier à ajouter.
9. **TUTO-DOUBLE** (gêne) Quand je touche deux fois vite « C'est fait » ou « J'ai compris », le tuto n'avance que d'une étape. Où : A/tuto/TutoController.kt `markDone()` (vers 493) n'a pas la garde du double toucher que « Suivant » a reçue dans REP-TUTO-1 ; boutons TutoPanel.kt vers 1762-1803 ; exemple : « Le mix : les volumes », niveau Pro, `meters` puis `buses`. Tests anciens : RepTuto1PartsInOrderTest, Tour6TutoPanelListenSkipTest.

**REP-SYNTHE** (10 → 11). Aucun fichier à ajouter.
11. **SONS-31 suite** (détail) Quand deux notes n'en font plus qu'une après un déplacement, la note qui reste est encore choisie. Où : A/synth/PianoRoll.kt:439 ne garde dans la sélection que les notes identiques ; la note réunie a une autre longueur ou une autre force (PM/Notes.kt `merged`, vers 118, à lire seulement). Tests anciens : les `RepRvm*Test` de SONS-31 à garder verts.

**REP-T17-PADLIVE** (14 → 16, 40 lignes tout juste : rien de plus n'y entre). Aucun fichier à ajouter.
15. **LP-45** (détail) La longueur d'un pad se dit avec les mêmes mots ici et dans le Pad Live (« 1 mesure »). Où : A/session/LivePadsCard.kt:283, « Repart tous les : » suivi d'une durée en temps. Tests anciens : RepPadliveStateTest#oneBarIsOneBarEverywhere, RepPadliveLoopLengthTest.
16. **LP-PETITS** (détail) Aucun texte des défis et des pages n'est plus petit que 10 sp, et « Aufnehmen » (allemand) se lit en entier. Où : A/padlive/Challenge.kt:447 et A/padlive/PadLivePages.kt:199 (8 sp). Le nom du pack doit rester entier (T17-84, même fiche). Tests anciens : RepPadlivePackNameTest#everyPackNameIsWholeInEveryLanguage.

**REP-T17-SONS** (8 → 10). Aucun fichier à ajouter.
9. **SONS-ROTATION** (détail, doute) Quand je tourne le téléphone, les nouveautés restent où je les ai laissées. Où : A/library/LibraryScreen.kt:155, `newsAtTop` est un simple `remember` ; mais l'activité n'est pas recréée à la rotation (`configChanges` du manifeste) : ne se perd que si la mise en page change de branche. Tests anciens : les `RepAssistant*Test` à garder verts.
10. **SONS-LETTRES** (détail) Avec de grandes lettres (plus de 115 %), « Avec le rythme » se voit encore sur une carte repliée. Où : A/library/WizardScreen.kt `TitleWithButton` (vers 179), `bigLetters()`. Tests anciens : L35WizardFoldsTest (tenu par RESTES-A : à lancer, pas à modifier).

**REP-T17-FEUILLES** (8 → 10). Aucun fichier à ajouter. Ces deux points sont dans AppRoot.kt ; APPROOT et T17-RETOUR le tiennent avant, mais leurs fiches sont pleines (14 défauts chacune).
9. **T17-03 suite** (gêne) Quand je touche deux fois vite « Recommencer le tuto », une seule chanson neuve est créée. Où : A/ui/AppRoot.kt `startTuto` (vers 1047-1073) : `projectsVm.create` part sans regarder `switching`. Non joué, lu dans le code : écrire le test rouge d'abord. Tests anciens : T17TutoRestartTest.
10. **T12-38 suite** (détail) Hors du mode Simple aussi, « Annuler » dit ce qu'il vient de défaire. Où : A/ui/AppRoot.kt (vers 3129), `if (simple) rhythmVm.undoneSaid…`. CMA-45 l'avait voulu pour le mode Simple seulement (commentaire du code, vers 3128 ; rien dans `docs/DECISIONS.md`) : l'écrire dans la décision du lot. Tests anciens : les tests T12-38 du lot RVM (`RepRvm*Test`) à garder verts.

## 3. L'instable WizardPlainWordsTest

Cause trouvée par lecture, pas encore jouée : `LocalFoldStore` (`ui-components/…/Components.kt:110`) crée un seul rangement par défaut pour toute la JVM de tests. `L35WizardFoldsTest#aFoldedLineCardStillShowsItsSwitch` y replie la carte du kick et ne la rouvre pas ; WizardPlainWordsTest la trouve repliée, et `wizard_plain_words` n'est pas à l'écran. `#theChosenStylesFamilyIsOpenAgainWhenComingBack` laisse aussi une trace. L'appli fournit son propre rangement (`MainActivity.kt:95`) : l'utilisateur n'est pas touché. Réparation dans les deux tests seulement : RESTES-A n° 5.

## 4. Écartés

| Reste | Raison |
|---|---|
| RET-326 et RET-327 dans les autres tutos | déjà pris : REP-TUTO-PARTIES, ouvert |
| T15-R5 ; T12-41 ; LP-25 et T17-84 | déjà pris : T17-REMIX ; T17-MIX ; T17-PADLIVE |
| `pre-vol.sh:257` ; HumanLucasBugsTest ; mots japonais du tuto | déjà pris : BANC-SCRIPTS ; TESTS ; TUTO-3 |
| REV-L1153, écrans N6b, N6c, N7a | refusé par Benjamin ou hors limites : on n'y touche pas |
| T12-56, échec muet si un autre son se prépare | voulu : le son en préparation ou en enregistrement garde son propre message |
| SONS-31, les flèches et outils de rythme ne coupent rien | choix écrit du lot (`docs/decisions/rep-rvm.md`) |
| REV-L1042 ; anciens morceaux qui gardent leur langue ; étoile « Défi » à 130 % | choix écrits des lots |
| SONS-12 | abandon déjà proposé par le lot |
| T15-R10, case Remix qui repasse de « prête » à « vide » | doute né d'un siège, aucun chemin confirmé dans le code (LiveScreen.kt:1602-1604) ; à reprendre si un testeur le revoit |
| T15-R2, T15-R7, T15-R11 | preuve partielle, aucun chemin utilisateur établi |
| T12-42 | à confirmer sur un téléphone, rien à écrire avant |
| DIALOG-110 | origine introuvable dans le code |
| « Loop », « Double » dans DefaultNames | faux : l'écran montre « Boucle » et « Doublure » |
| « Batterie » dans GuideDialog en Simple | faux : le mode Simple a sa propre page |
| Pas de « Voir » après un pad de batterie | déjà ainsi avant le lot, mineur |
| Atelier de découpe qui rouvre la dernière piste | doute, aucun mal montré |
| Prise de 17 puis 16 mesures arrêtée à la limite | mineur, prise entière gardée |
| Tempos 112,4 et 112,6 qui posent la question ; message à 200 % sans flèche | sans mal pour l'utilisateur |
| Fichiers réverbe et écho sans « Sans les envois » ; « Volume : — » avant la mesure | mineurs, rien de faux |
| Pads de 41 dp à 360 × 640 et 130 % ; note de tempo du Pad Live | cas extrême ; aucun effet visible |
| « ? » absent sur le Morceau (ScreenScanTest, plafond de repères) | plafond relevé par le paquet, aucun bouton neuf |
| Clés orphelines | purgées à l'entrée du paquet |
| Tests faibles (RepPartageTest, T17TutoRestartTest, RepEcouteTrioletTest) | ils prouvent moins, ils ne mentent pas ; à renforcer si le code bouge |

## 5. Ligne du plan, ordre d'ouverture et coût

Ligne à ajouter au tableau des lots de `PLAN-REPARATIONS.md` (le chef l'écrit ; d'ici là, `verifie-fiches.py` dit « plan None » pour ce lot et ses 7 défauts, qu'il faut aussi ranger dans le tableau des défauts) :

| 3 | [REP-RESTES-A](../../lots/REP-RESTES-A.md) | ce que le Remix, le Guide et les tests ont laissé en route | 7 : 2 gênes, 5 détails | 95 min | 11 $ | ASSISTANT, ECOUTE, GUIDE, MORCEAU, TESTS |

Paquet conseillé : P8 au plus tôt, ou le premier paquet après l'entrée de P5 et de P7. Aucun lot du plan ne partage ses fichiers sans être avant lui.

Ordre conseillé (il ne change pas celui du plan) :
1. T17-PRISES (deux graves), dès que PADLIVE et RVM sont entrés, avec ses deux ajouts en dernier.
2. T17-REMIX, SYNTHE, AIDE, TUTO-2, quand leur « Après » est levé.
3. RESTES-A et T17-PARTAGE, puis T17-PADLIVE.
4. T17-MIX, T17-SONS, puis T17-FEUILLES en dernier.

Coût estimé (3 $ par lot neuf, 1,2 $ par défaut) : fiche neuve 11 $ ; 19 ajouts, environ 23 $ ; total environ 34 $.

| Fiche | Défauts après ajout | Prix à écrire | Minutes en plus, environ |
|---|---|---|---|
| T17-REMIX | 10 : 8 gênes, 2 détails | 15 $ | 12 |
| T17-PRISES | 6 : 2 graves, 1 gêne, 3 détails | 10 $ | 8 |
| T17-MIX | 13 : 9 gênes, 4 détails | 19 $ | 16 |
| AIDE | 13 : 1 gêne, 12 détails | 19 $ | 10 |
| T17-PARTAGE | 10 : 4 gênes, 6 détails | 15 $ | 10 |
| TUTO-2 | 9 : 7 gênes, 2 détails | 14 $ | 8 |
| SYNTHE | 11 : 5 gênes, 6 détails | 16 $ | 8 |
| T17-PADLIVE | 16 : 12 gênes, 4 détails | 22 $ | 8 |
| T17-SONS | 10 : 3 gênes, 7 détails | 15 $ | 10 |
| T17-FEUILLES | 10 : 6 gênes, 4 détails | 15 $ | 12 |
