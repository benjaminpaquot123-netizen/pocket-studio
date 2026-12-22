# Restes des lots REP finis dans la nuit du 2026-12-21 au 22

Lecture seule : code lu sur la branche de chaque lot (guide 0be514c7, planche e958204f, mix b04fd967, coupe 042d4a7b, padlive 1afc96a0, rvm 90fd0841, ecoute 9af8f21c, partage 44db72af, tuto-1 d665585e, t17-reprise 3efabca8, assistant 64499745). Aucun test joué. Les numéros de ligne valent sur ces branches et bougeront à l'entrée des paquets.

**Résultat (mis à jour le 2026-12-22, ajouts collés) : aucun grave. Deux fiches neuves, `docs/lots/REP-RESTES-A.md` (7 défauts) et `docs/lots/REP-RESTES-B.md` (3 défauts) ; 20 ajouts collés dans 10 fiches pas encore ouvertes ; le reste écarté, avec sa raison.** Les lignes venues de ROBOT et de TUTO-PARTIES ont été lues sur 32e3d8b25 et 0df575491.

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
| « Repart tous les : » (LP-45-SUITE) | PADLIVE | fiche neuve | détail | RESTES-B |
| Textes de 8 sp, « Aufnehmen » coupé | PADLIVE | fiche neuve | détail | RESTES-B |
| Noms de pistes, de packs et de sons sans « » dans les rapports de plantage (PLANTAGE-NOMS) | ROBOT | fiche neuve, vrai dans le code | gêne | RESTES-B |
| Techno sans étape pour Drop 2 et Fin (TECHNO-FIN) | TUTO-PARTIES | ajout | gêne | TUTO-3 |
| 16 Intros dont le texte ne dit pas ce qu'on entend (INTRO-MOTS) | TUTO-PARTIES | ajout | gêne | TUTO-3 |
| Fins de Pop et de Dubstep inexactes (FIN-MOTS) | TUTO-PARTIES | ajout | détail | TUTO-3 |
| Nouveautés remontées en haut après une rotation | ASSISTANT | ajout | détail | T17-SONS |
| « Avec le rythme » caché au-delà de 115 % | ASSISTANT | ajout | détail | T17-SONS |
| Double toucher « Recommencer le tuto » : deux chansons vides | T17-REPRISE | ajout | gêne | T17-FEUILLES |
| « Annuler » ne dit ce qu'il défait qu'en Simple (T12-38) | RVM | ajout | détail | T17-FEUILLES |

## 2. Ajouts, collés le 2026-12-22

Le texte de chaque ajout est dans sa fiche, et là seulement ; fichiers permis, tests de fin, durée et prix y sont à jour.
- T17-REMIX 9 et 10 ; T17-PRISES 5 et 6 ; T17-MIX 11 à 13 ; AIDE 12 et 13 ; T17-PARTAGE 9 et 10 ; TUTO-2 9 ; SYNTHE 11 ; T17-SONS 9 et 10 ; T17-FEUILLES 9 et 10 ; TUTO-3 12 à 14.
- T17-PADLIVE reste à 14 défauts : ses deux ajouts l'auraient portée à 16, ils sont dans RESTES-B.
- T17-PARTAGE prend `RhythmViewModel.kt` pour son n° 9 : elle passe après RVM et T17-PRISES, avant T17-ANNULER.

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
| Drop 2 de neuf tutos et Montée de trois tutos : l'écoute garde une brique que « À toi » enlève (TUTO-PARTIES) | noté, pas jugé : choix écrit dans `docs/decisions/rep-tuto-parties.md`, à reprendre si Benjamin le remarque |
| Clés orphelines | purgées à l'entrée du paquet |
| Tests faibles (RepPartageTest, T17TutoRestartTest, RepEcouteTrioletTest) | ils prouvent moins, ils ne mentent pas ; à renforcer si le code bouge |

## 5. Plan, ordre et coût

Les lignes du plan, les compteurs et les paquets sont dans `PLAN-REPARATIONS.md` (§ 1, 3, 5, 12). Ordre conseillé :
1. T17-PRISES (deux graves), dès que PADLIVE et RVM sont entrés, avec ses deux ajouts en dernier.
2. T17-REMIX, SYNTHE, AIDE, TUTO-2, quand leur « Après » est levé.
3. RESTES-A, T17-PARTAGE et TUTO-3, puis T17-PADLIVE, puis RESTES-B (des noms privés partent dans des issues publiques).
4. T17-MIX, T17-SONS, puis T17-FEUILLES en dernier.

Coût estimé en plus : RESTES-A 11 $, RESTES-B 7 $, 20 ajouts environ 24 $ ; total environ 42 $.
