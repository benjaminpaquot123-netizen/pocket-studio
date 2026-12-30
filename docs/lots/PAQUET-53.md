# Paquet 53, étage 1 : les bases communes (journal, tenu au fil de l'eau)

Branche `eq/paquet-53`, partie de l'intégration `c1b5e25a8541bc42ae8d284720e69534a653366b`, avancée sur `e3a0b195541d936dfb33b037d683653df4d03d3c`
(un commit de textes). Modèle suivi : `docs/audits/ultra/PAQUET-52.md` (la fiche disait `docs/lots/`, le fichier est là-bas).
Aucune branche de lot ne bouge. Jamais fusionnés : `9617ed5d66` (absent du dépôt cloné en entier), `4b11f8c02d` (présent, contenu ni dans
REP-DECOUPE-APPROOT ni dans REP-RESTES-PLANCHE).

## 1. Les têtes (sha relus sur origin, tous identiques à la fiche)
| Zone de la porte | Tête |
|---|---|
| `c18t 86` | `478972006a355827a8e956e46f727a147a7a84f6` |
| `c18t 41` | `6248806098f89812b96b6c4e05e066e38dd9dba7` |
| `c18t 28b` | `f217b1ab565e2eebfbc4b3f12ef23cf950825108` |
| `c18t 88` | `3b102432fa8ea0a314f8e5ed2f9331a5b6c6cc26` |
| `c18t 91b` | `36199937ce83ba0c0be4282c6d70b58988c8b568` |
| `c18t 89` | `8b1f09e8799a24547bc49b81a05cfb044aa939db` |
| `c18t 83` | `ef619d13b24eda33562d970ebd47809a971752ee` |
| `t18 04` | `cc4fc393d753ed2d51c6969d630d5cec8027e0d8` |
| `c18t 24` | `77cb1adb0bd520dffe1931dcb781866412efb63a` |
| `c18t 49` | `e7846a9319999acbc35ded039f623bc0fd9533f4` |
| `c18t 84` | `c3a37826532f83ec32e727528da2dc5abcbe4de9` |
| `c18t 54` | `82767c22caa0d9733afdf2710a37ebb233017c3b` |
| `t18 03` | `737f119eb2739bc675b2e8f72bf8f5861430a7d1` |
| `t18 05` | `4852fe96fb1a7e71e9791fef85ad00d48f7966bb` |
| `t18 06` | `416929e213668b13ae5b532a9c678155c65207dd` |
| `t18 02` | `e77317e08a4fb2fc1c93a6ecabd64c0bc44a9701` |
| `t18 10` | `70d285cd38c405dfdddffb82ff3feeba5243354e` |
| `rep decoupe-approot` | `dd0573e0486699721a60c29436e915b310329999` |
| `rep restes-planche` | `1391ddccc0324c2b59f75c9c263867b32120327a` |

`c18t 24` porte 24 et 76b.

## 2. Combien de fusions
- Au sens de git, deux suffisent : REP-DECOUPE-APPROOT contient les 17 autres têtes, sauf REP-RESTES-PLANCHE. Vérifié par `git merge-base --is-ancestor`.
- La porte, elle, veut chaque lot porté déclaré sous son nom (déjà vu au paquet 52) : présentée seule, REP-DECOUPE-APPROOT est RECALÉE, « fichier(s)
  hors de la liste », ces fichiers étant ceux des lots qu'elle contient. REP-RESTES-PLANCHE n'a que des « À VOIR ».
- Donc les lots entrent un par un, dans l'ordre du tableau (bases d'abord).

## 3. Conflits prévus (`git merge-tree`)
- Intégration + REP-DECOUPE-APPROOT, puis + REP-RESTES-PLANCHE : aucun conflit.
- La chaîne du tableau donne le même arbre final, octet pour octet : `74ec7ca8d1dcebac2de077372ebc8d214e9e4b95`.
- Dans cette chaîne, trois têtes sont en conflit prises seules : T18-05, T18-02, T18-10. Seuls des fichiers `i18n/<langue>/t18_NN.json` : créés vides
  par tous, remplis chacun par son lot (add/add). Aucun ordre essayé (4) ne les évite. REP-DECOUPE-APPROOT porte déjà chaque fichier rempli.
- Conflit de sens cherché : REP-RESTES-PLANCHE ne touche pas elle-même `ui/AppRoot.kt`, que REP-DECOUPE-APPROOT découpe.

## 4. `garde-classes.txt`
Rapports des 19 lots cherchés : aucun ne note de classe « à ajouter ». Rien ajouté.

## 5. L'essai et le vrai étage
**L'essai : `df090a5f7e`, sur `eq/paquet-53`.** Assemblé hors de la porte large, par deux fusions à la main (`1c736c3d75` REP-DECOUPE-APPROOT, `df090a5f7e`
REP-RESTES-PLANCHE), parce que la porte refusait 86 et 41 l'un par l'autre. Le chef a tranché le 2026-12-29 : c'est un essai, il sert à voir les
conflits et les rouges, il n'entre pas et n'a pas de CI (même refus que le 2026-12-23 : « pas d'entrée à la main, on empile puis on passe la porte »).
Code identique à l'arbre prévu `74ec7ca8d1` ; les 19 têtes y sont, `4b11f8c02d` n'y est pas.

**Le vrai étage : `eq/paquet-53b`**, depuis l'intégration, par la porte large. Le chef autorise à faire avancer les branches des 19 lots, par fusion
seulement. Empilement retenu, répété dans un clone jetable (l'arbre final a le même code que l'essai) :
- C18T : 24 (avec 76B) entre en premier ; 88 sur 24 et 41 ; 91b et 89 sur 88 ; 83 sur 89 ; 84 et 49 sur 83 et 91b ; 54 sur 49 et 84 ; 86 sur 84.
- T18 : 04, 05 sur 04, 02 sur 05, 06 sur 02, 10 sur 06. Seuls conflits : des `t18_NN.json` vides d'un côté, remplis de l'autre ; le rempli est gardé.
- 41, 28b, T18-03, REP-RESTES-PLANCHE et REP-DECOUPE-APPROOT ne reçoivent aucun lot dessous.
- Rapports complétés (code inchangé) : 24 (tests et fichiers du 76B), 88 (ses tests), T18-04 et REP-DECOUPE-APPROOT (zones de textes), 86 (mesure, § 7).
- Relectures neuves demandées par la porte : 24, 88, 86, T18-02, T18-03, T18-04, T18-05, REP-DECOUPE-APPROOT, puis T18-10 après son siège.

**Bloqué, dit au chef : T18-10** touche la zone du tuto (`synth/PianoRoll.kt`) sans siège de contrôle (prévu par DECISIONS du 2026-12-24, jamais joué).
REP-DECOUPE-APPROOT le contient et attend avec lui. Les 17 autres n'attendent pas.

**Têtes empilées et poussées (2026-12-29), dans l'ordre d'entrée**, par fusion seulement. Répétées dans un clone sur `ee27d113a6` : 17 fusions sans
conflit, 17 pré-vols « PRÊT ».
1. `eq/c18t-24` `a63e9050825c5cb85091f1f3ac52d49fe411ea08`
2. `eq/c18t-41` `6248806098f89812b96b6c4e05e066e38dd9dba7`
3. `eq/c18t-28b` `f217b1ab565e2eebfbc4b3f12ef23cf950825108`
4. `eq/c18t-88` `944322502ffa74ed9278ec1aae00d2e22925f4fb`
5. `eq/c18t-91b` `0c87bb4094da82781cc8dbaa5bbc9c00497d9c1e`
6. `eq/c18t-89` `29be94d5840d6924f695fbbf7f94d1a84b589c74`
7. `eq/c18t-83` `f651e6dead0aa100ab161a2d379ff27928516777`
8. `eq/t18-04` `541e2b3ea791320592089b1d2f9c43e1fff63c01`
9. `eq/c18t-49` `502eb29e10b5ab41b922467bf8ee3edc505a4cb0`
10. `eq/c18t-84` `bc89df1f66de02c977e4f7b5743b79a98ee2b67b`
11. `eq/c18t-86` `1630ccace67b841895c875584efabbabd714597c`
12. `eq/c18t-54` `f0fe0b0ff8c90fd85126b4e49b909aa793b8dfe3`
13. `eq/t18-05` `2e466fd4f5e86d80c308e7dfee31d97069417801`
14. `eq/t18-03` `c2af5c8444674cedaec553ff1ae4c28d0f4a12f7`
15. `eq/t18-02` `75e21c08c031d85cfa025b4ce2ac51d84b9946e0`
16. `eq/t18-06` `2118c1e2eea107bd98279ce95454e41e8823a52f`
17. `eq/rep-restes-planche` `1391ddccc0324c2b59f75c9c263867b32120327a`

T18-10 n'est pas avancé : son siège `t1810c` se joue sur `eq/t18-10` ; il s'empile sur T18-06 après, puis REP-DECOUPE-APPROOT entre avec lui.

## 6. Ce que l'essai a montré (`df090a5f7e`)
- Contrôles rapides, les deux parties : verts. Garde transverse : verte, 48 classes, 757 tests, 19 min. `:project-model:test` entier : vert.
- Classes de `garde-classes.txt` : vertes, 28 classes, 732 tests, 0 rouge, 5 sautés d'origine, 26 min 37. **Le pré-vol de l'essai est donc vert** ;
  aucun des cinq rouges hérités du tableau n'est dans ses classes, mais la CI complète, elle, les jouera.
- Relectures neuves reçues le 2026-12-29 : 24, 88, 86, T18-03, T18-04, T18-05, REP-DECOUPE-APPROOT, T18-02, toutes 0 bloquant, 0 grave.
- Rouges hérités, joués sur cette tête (22 tests, 5 rouges, 1 sauté) :

| Test | Sur la tête | Ce que dit le journal |
|---|---|---|
| `CountWordsTest#aCountedWordGoesThroughThePluralRule` | ROUGE | des mots comptés hors de la règle des pluriels, dont `rhythm/RvmNotes.kt:51` |
| `Cma89RecordStaysPutTest#recordStaysUnderTheFingerAsTheMusicStarts` | ROUGE | attendu 280.0, eu 316.0 ; `ui/PartHeader.kt:134-136` d'après EN-COURS |
| `Tour7MixEntryAboveGuideTest#phoneAt100` | ROUGE | `automation_entry_open` coupé par la barre du Guide (954) ; fichier fautif pas établi |
| `C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid` | ROUGE | dit « Les pads live de ta prise sont sur la piste audio « Voix » » au lieu de « pistes toutes prises » ; réaligné dans `a51409a32b`, hors étage |
| `L22PadLiveTempoTest#theFirstLoopOnAPad…` | ROUGE | attendu 120.0, eu 114.0 ; réaligné dans `a51409a32b`, hors étage |
| `C18t24ParcoursTest` (zip) | VERT, 3 sur 3 | n'est plus rouge |

## 7. Mesure du moteur avant le lot 86 (faite après coup, 2026-12-29)
Moteur d'avant le lot (`a72f2c9eab`), tests du commit rouge `303e3e0be8`, par leur nom exact : 6 tests rouges, 5 témoins `control…` verts.
- 377, de 50 à 300 ms après la fin du morceau : piste vivante 0,1886, piste gelée 0,0000.
- 453 et 454, mesures 1 à 4 : 0,116 0,114 0,108 0,108 (attendu sous 0,001 à la 4e) ; témoins 0,000.
- 427, mesures 6 et 13 : boucle de 8 mesures 0,0965 puis 0,0000 ; boucle de 16 mesures 0,0965 puis 0,0954.

## 8. Vrai étage : `eq/paquet-53b`
- 2026-12-29, 13:19Z : les **17 lots** sont entrés par `porte-paquet.sh --large`, un appel par niveau d'empilement, tête `ac538158c0` (base `ee27d113a6`). Aucun conflit, aucun refus sauf un, logique : 91b demandé avant que 88, qu'il empile, soit entré.
- Pas dedans : T18-10 (siège de contrôle en cours) et REP-DECOUPE-APPROOT (empilé sur lui).
- Morceaux, sur `ac538158c0` : `prevol-modele` **vert** (546 s). Les autres suivent.

### Dette du juge
- Compté par `verifie-chantier.py`, même résumé de self-test : base `ee27d113a6` **1214**, tête `ac538158c0` **1243**. Des 30 écarts neufs, 17 sont « fusion sans trace du portail » (le morceau `traces` les solde) ; un ancien est soldé (`c3a7589ba7`, C18-remix-35, resté ouvert au paquet 52). Attendu après les traces : 1226, soit **+12**.
- À prouver par rejeu (test rouge sur le parent, vert sur le vert) : `00fe5228b8` (T18-02, solde aussi le rouge `4c203dbcc7`), `6c231bb05d`, `76e4201ac4`, `6d49b6c736`, `3e1092086f`, `9951fed0cf` (T18-05, avec le rouge `dc637b96a9`), `439bd26208` (T18-02), `701ef2c5b9` (REP-RESTES-PLANCHE).
- Pas prouvables par ce chemin : `4dbf3b945c` (un ancien test aligné, aucun code), `6d55bbaaca` (une traduction en hindi).
- `8c5937aac5` (rouge de C18-remix-35) reste compté : son vert `15c8194256` a soldé l'ancien rouge du même test. Le test existe et sera joué ici.

## 9. T18-10 entré ; REP-DECOUPE-APPROOT refusé à tort par la porte (2026-12-29)

- **T18-10 entré** : tête du paquet `b778fb081d`, 18 lots sur 19. Au premier essai, refus juste : trois filtres du
  rapport nommaient des fichiers, pas des classes (`F49SettingsRoomTest`, `L25SynthRollTest`,
  `Tour6TutoSoundButtonInSightTest`). Remplacés par les huit classes concrètes de ces fichiers (`4a71e2094f`), relu à
  neuf : 0 bloquant, 0 grave. Deux gênes à trier : « Dupliquer » une note tenue entre une et deux mesures pose la copie
  sur l'original (`NoteEdits.kt:114`) ; bande de grille parfois vide pendant le tuto, carte ouverte (`PianoRoll.kt:1269`).
- **REP-DECOUPE-APPROOT, refus exact** : « decoupe-approot: changed after the review (dce5d9df42…) : » suivi de 70
  fichiers `i18n/<langue>/t18_02, 04, 05, 06, 10.json`, « not merged ».
- **Preuve que le refus est faux** : `git diff --name-only dce5d9df42 origin/eq/rep-decoupe-approot` ne rend que la
  relecture ; pour les cinq fichiers, comparés en arabe, relu = paquet au bit près ; `git merge-tree` du paquet et du lot rend 0.
- **Cause** : `scripts/bench/fusion-equipes.sh:51-63` (`common_base`). Le paquet et le lot ont six bases communes ;
  l'outil les fusionne deux à deux et accepte le code 1 de `git merge-tree` (`-le 1`), donc un arbre avec marqueurs de
  conflit. La base fabriquée en porte dans 70 fichiers (add/add : `{}` d'un côté, les textes de l'autre). Le lot en
  diffère forcément, d'où « lost », puis le refus.
- Pas contourné. Autre chemin possible, au choix du chef : empiler le lot sur la tête du paquet (une seule base) et le
  faire relire à neuf ; non essayé.

## 10. Les 19 lots sont entrés (2026-12-29)

- Accord du chef : fusion ordinaire du paquet (18 lots) dans `eq/rep-decoupe-approot` (`ce56fbd034`), relecture neuve
  (0 bloquant, 0 grave, 3 gênes), porte large code 0. `fusion-equipes.sh` n'est pas touché : son défaut (§ 9) reste à
  réparer, il reviendra dès que deux bases communes se contredisent.
- **Tête du vrai étage : `92f40c1d25`, 19 lots sur 19.** Hors `docs/`, le code du lot empilé est identique à celui de
  l'essai `df090a5f7e` (`git diff --stat` vide).
- Tests ciblés du lot sur la fusion : 11 classes, 63 tests, 0 rouge, 0 sauté. `approot-identique.py` : identique, self-test bon.
- Gêne de la relecture : le balayage du tuto du lot date de `6aa4e2f23e`, avant REP-RESTES-PLANCHE. Rejoué sur ce code, résultat ci-dessous quand il est fini.
- Les morceaux joués à 18 lots (`prevol-modele`, `prevol-garde`, verts) sont périmés ; tous rejoués à 19.
- Morceaux sur `92f40c1d25` : `prevol-classes` vert (1567 s), `prevol-garde` vert (1099 s), `prevol-modele` vert (403 s).
- Balayage du tuto rejoué sur ce code : 0 bloqué, 0 grave, 31 finitions, mêmes comptes que celui du lot. Gêne levée.

## 11. `filtres` rouge sur `92f40c1d25` : pas de CI

Tampon rouge poussé sur `eq/porte/paquet-53b/filtres`. 548 classes, 3423 tests joués, 4 rouges :

| Test | Verdict | Constat |
|---|---|---|
| `Cma89RecordStaysPutTest#recordStaysUnderTheFingerAsTheMusicStarts` | rouge stable, hérité (§ des hérités) | « Enregistrer » à 316.0 |
| `C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid` | rouge stable, hérité | réaligné dans `a51409a32b`, qui n'est pas dans ce paquet |
| `C18t24ParcoursTest#aZipMadeFromShareSaysTheSoundItLacks` | rouge ici, vert seul (2 passages sur 2, même code) | la phrase attendue n'est pas vue en 15 s (`C18t24ParcoursTest.kt:71`) ; cause non établie |
| `C18t49AllerVoirTest#seeAfterTheVoiceOnALivePadShowsThatPad` | rouge ici, vert seul (2 passages sur 2, même code) | aucun pad live ne porte le morceau, message vide (`C18t49AllerVoirTest.kt:118`) ; absent de l'intégration, donc amené par un lot du paquet ; cause non établie |

- Les deux derniers ne sont pas soldés par « vert seul » : ils restent rouges dans la grande suite, seul endroit où la porte les juge.
- `Tour10EditionRollHintTest` a réécrit `app/screenshots/tour10/roll_360_200_fr.png` : la capture commitée est ancienne. Rendu actuel, police à 200 % : « Simple » beaucoup plus gros, « le morceau » et « Tempo » plus petits, « + P » plus coupé à droite. Fichier remis tel que commité ; à juger puis réenregistrer par un lot. Tant qu'il est périmé, il salit l'atelier : les trois morceaux suivants ont été refusés pour ça.
- `prevol-controles` : un premier passage coupé par mon délai de 580 s, sans verdict ; relancé, avec `rejeux-1`, pour donner une liste entière.
- Suite : `prevol-controles` **vert** (625 s), `rejeux-1` **vert** (2730 s). Sur `92f40c1d25`, `filtres` est donc le seul morceau rouge ; `traces` n'est pas joué, il attend `filtres`.
- État : arrêté là, aucune CI lancée. Reprise : le lot de réparation des 4 tests et de la capture entre dans `eq/paquet-53b` par la porte large, puis tous les morceaux se rejouent (le code change), `filtres` d'abord ; `traces` et `prevol-controles` en dernier. Dette du juge à recompter à ce moment (dernier compte fait à 17 lots, § 9 et suivants).

### Pour refaire les deux échecs capricieux

Relevé des horodatages des rapports JUnit de `filtres` (548 classes, une seule JVM : `maxParallelForks` ne vaut que pour les sièges, pas de `forkEvery` dans `app/build.gradle.kts`). Les classes, dans l'ordre joué :

- `C18t24ParcoursTest` : 100e classe jouée. Juste avant : `C18t75InstrumentPanelTest`, `C18t76bInstrumentsTest`, `C18tN10InstrumentsTest`, `C18t07CreationsTest` (16,6 s), `C18t07StockagePleinTest` (17,2 s). La classe a duré 17,1 s : le test a épuisé son attente de 15 s.
- `C18t49AllerVoirTest` : 239e classe jouée. Juste avant : `C18t42AnnulerTest`, `C18t42LisibleTest`, `C18t42MorceauTest`, `C18t46MoveAndUndoTest`, `C18t46RetouchBarsTest`. La classe a duré 7,7 s.
- Limite : je n'ai que ces cinq voisines. La liste complète des classes d'avant n'a pas été gardée (rapports écrasés par `rejeux-1`). Rejouer les cinq voisines peut ne pas suffire ; le chemin sûr est le morceau entier : `bash scripts/bench/entree-paquet.sh --morceau filtres eq/paquet-53b` (environ 1750 s), puis copier `app/build/test-results/testDebugUnitTest/` avant tout autre Gradle.
- Piste, non vérifiée : `C18t07StockagePleinTest` précède immédiatement `C18t24ParcoursTest`, et les deux touchent au stockage.
- `traces` : pas jouable, `entree-paquet.sh:851` exige `filtres` vert sur ce code. Ses éventuels rouges restent donc inconnus.
- Autres rouges à prévoir en CI complète, mesurés sur l'essai `df090a5f7e` (même étage, § des hérités), absents de `filtres` : `CountWordsTest`, `Tour7MixEntryAboveGuideTest#phoneAt100`, `L22PadLiveTempoTest#theFirstLoopOnAPad…`. Attendu rouge mais non joué : `I18nCatalogTest#noTranslationIsLeftUnused`.

## 12. REP-ETAGE-1 refusé par la porte : bloqué (2026-12-29)

- Commande : `porte-paquet.sh --large eq/paquet-53b rep etage-1`, sur `eq/rep-etage-1` `f7fd195354`. Code 2, **rien fusionné** : `eq/paquet-53b` est toujours à `92f40c1d25`. Aucun morceau rejoué (pas de nouvelle tête), aucune CI lancée.
- Refus exact : « RECALÉ  deux lots ouverts touchent « app/src/main/java/com/pocketstudio/app/ui/AppRootTracks.kt » : eq/rep-etage-1 et eq/rep-restes-mix ; un fichier = un seul lot ouvert, le second attend l'entrée du premier », puis « PRÉ-VOL : RECALÉ (1 à corriger, 8 à voir). » et « REFUSÉ : PRÉ-VOL pas PRÊT (ci-dessus). » Les 8 « à voir » ne bloquent pas.
- Cause : l'ordre décidé par le chef (REP-ETAGE-1 maintenant, `eq/rep-restes-mix` à l'étage 2) ne se déclare nulle part. `lots-ouverts.sh` n'admet que : un lot empilé sur la tête de l'autre, des changements identiques, ou une branche abandonnée. `eq/rep-restes-mix` n'est pas abandonnée : l'inscrire comme telle serait faux.
- Voie propre, essayée à blanc dans un clone jetable (rien de poussé) : `eq/rep-restes-mix` (`26ad8424f5`) fusionne la tête `f7fd195354` de `eq/rep-etage-1`. Fusion sans conflit ; `lots-ouverts.sh rep --base 92f40c1d25 --branche eq/rep-etage-1` passe du code 1 au code 0 (« aucun fichier commun entre les 5 lot(s) ouvert(s) de rep »). Le résultat fusionné n'a été ni compilé ni testé. Cette branche n'est pas à la discussion de paquet : c'est à son équipe, ou au chef de l'autoriser.

### Juge recompté (clone complet, même résumé de self-test ; la fusion de REP-ETAGE-1 est simulée dans le clone)

| Tête | Écarts | dont « fusion sans trace » neuves | Attendu après `traces` |
|---|---|---|---|
| intégration `905dcb0cff` | 1214 | – | – |
| paquet `92f40c1d25` | 1250 | 19 | 1231 (+17) |
| paquet + REP-ETAGE-1 | 1254 | 20 | 1234 (+20) |

- Le compte de l'équipe (1231 → 1234) est confirmé, avec les mêmes trois verts : `4bf5114982`, `cabc5d9fa1`, `b77d711e49`.
- Écarts neufs face à l'intégration, hors traces (21, moins `c3a7589ba7` soldé) :
  - verts sans rouge : `00fe5228b8`, `1bb74ab6f9`, `3e1092086f`, `439bd26208`, `4bf5114982`, `4dbf3b945c`, `6c231bb05d`, `6d49b6c736`, `6d55bbaaca`, `701ef2c5b9`, `76e4201ac4`, `953c6d68da`, `9951fed0cf`, `aae8d11cba`, `b77d711e49`, `cabc5d9fa1` ;
  - rouges sans vert : `4c203dbcc7`, `5218ce96c8`, `8c5937aac5`, `9b7bb765de`, `dc637b96a9`.
- Neufs depuis le compte du § 8 (17 lots), hors REP-ETAGE-1 : `1bb74ab6f9`, `953c6d68da`, `aae8d11cba`, `5218ce96c8`, `9b7bb765de`.
- La porte s'est arrêtée au pré-vol : son avis sur le juge n'est **pas connu**, un second refus reste possible.
- Reprise : même commande dès que `eq/rep-restes-mix` contient `f7fd195354`, puis tous les morceaux, `filtres` d'abord.

## 13. REP-ETAGE-1 entré : 20 lots, tête `fe86f946af` (2026-12-29)

- `eq/rep-restes-mix` `da91f6d525` contient désormais `f7fd195354` (vérifié ici : ancêtre). Porte large relancée sur REP-ETAGE-1 : code 0, fusion `4c109c4de7`, fiche `fe86f946af`, poussée. REP-RESTES-MIX n'entre pas : étage 2.
- Le code change (`8936ea8c5d`) : tous les morceaux se rejouent, dans l'ordre `filtres`, `prevol-classes`, `prevol-garde`, `prevol-modele`, `rejeux-1`, puis `traces`, puis la fusion des textes de l'intégration, puis `prevol-controles`.
- `filtres` : **ROUGE** (1510 s, 552 classes, 3431 tests, 1 rouge) : `journey.T1802NewNameTest#anEmptySongThenTheAssistantProposesANewName`, 40,2 s. Extrait : « java.lang.AssertionError: home: not in time » (`T1802NewNameTest.kt:102`, appelé par `home()` ligne 145, depuis la ligne 212). C'est le premier retour à l'accueil du test, juste après `started()` (« Mon projet 1 ») : six « Retour » puis 40 s d'attente n'y ramènent pas ; l'écran resté affiché est la page Rythme.
  - C'est un des deux tests à surveiller, mais **pas la même méthode** : à la grande suite de la base, l'équipe avait vu rouge `rightAfterAColdStartTheNameIsNew`, verte ici.
  - `C18t32RetourAssistantTest` : vert. Les 4 rouges de `92f40c1d25` sont verts ; la capture n'est plus réécrite, l'atelier reste propre.
  - Rang 105 sur 552 ; les cinq classes jouées juste avant : `C18t07StockagePleinTest`, `C18t24ParcoursTest`, `C18t32RetourAssistantTest`, `C18t49QuitteViteTest`, `OldScreensLikeLiveTest`. L'ordre entier est gardé cette fois.
- Les morceaux suivants tournent ; `traces` attend `filtres` vert, donc pas de CI en l'état.
- Bilan des morceaux sur `fe86f946af` : `prevol-classes` vert (940 s), `prevol-garde` vert (886 s), `prevol-modele` vert (280 s), `rejeux-1` vert (2046 s), `filtres` ROUGE. `traces` pas jouable (exige `filtres` vert) ; `prevol-controles` pas joué (dernier, après `traces` et les textes de l'intégration). **Aucune CI lancée.**

### Les deux tests surveillés : reproductibles, pas du hasard

Rejeux sur le même code, atelier à part, une seule JVM :

| Essai | Résultat |
|---|---|
| `T1802NewNameTest` seul | vert, 2 fois sur 2 |
| derrière ses 5 voisines | vert, 1 fois sur 1 |
| les 105 premières classes de `filtres`, 1er passage | ROUGE : `T1802NewNameTest#rightAfterAColdStartTheNameIsNew` (40,2 s) |
| les 105 premières classes, 2e passage | ROUGE : `T1802NewNameTest#fromTheHomeScreenTheNextNameIsNew` (40,2 s) et `C18t32RetourAssistantTest#theAssistantIsStillThereAfterAKill` (0,2 s) |

- Deux autres passages (seul, et derrière les voisines) ont été resservis par le cache de Gradle : pas comptés. Pour rejouer vraiment, il faut `--rerun`.
- `T1802NewNameTest` rougit donc 3 fois sur 3 derrière cette suite (morceau compris), jamais sans elle ; la méthode touchée change. Toujours « home: not in time ».
- `C18t32RetourAssistantTest`, extrait : « the assistant I was in is gone, without a word: [Ouverture du projet…, Mode retours, …] ». Rouge 1 fois sur 3 derrière la suite.
- Piste, non vérifiée : quelque chose laissé par une classe jouée plus tôt. La classe en cause n'est pas isolée. On ne sait pas non plus si un vrai téléphone peut connaître la même panne.
- Refaire (8 à 9 min) : `cd <atelier> && bash scripts/bench/gradle-file.sh :app:testDebugUnitTest --rerun $(sed 's/^/--tests /' docs/lots/PAQUET-53-suite-t1802.txt)` ; la liste est sur `eq/paquet-53`.

### Suite

- Juge sur la vraie tête : 1254, soit **1234 attendus** après `traces`, contre 1214 à l'intégration. Aucun refus du juge rencontré : `traces` n'a pas pu être joué.
- Il faut un lot de réparation sur ces deux tests, puis la porte large et tous les morceaux. Rejouer `filtres` jusqu'à un vert de chance ne serait pas une preuve.

## 14. REP-ETAGE-1B entré : 21 lots, tête `e5f181fc9c` (2026-12-30)

- Nouvelle discussion (la première est pleine), clone complet. `porte-paquet.sh --large eq/paquet-53b rep etage-1b`, lot `0602a7ba0c` : code 0, 11 s, fusion `6296be8525`, fiche `e5f181fc9c`, poussée. Aucun refus, aucune dispense.
- Les verts de `fe86f946af` sont périmés : toutes les pièces se rejouent, dans l'ordre `filtres`, `prevol-classes`, `prevol-garde`, `prevol-modele`, `rejeux-1`, puis `traces`, les textes de l'intégration, `prevol-controles`.
- Une pièce Gradle à la fois : `gradle-file.sh` arrête les autres Gradle de la machine, et le self-test de `rejeux-1` occupe exprès tous les processeurs et refuse un Gradle voisin. Les jouer ensemble donnerait de faux rouges.
- Fusion des textes de l'intégration (`08eead6c61`), essayée en mémoire : aucun conflit, 4 fichiers (`docs/DECISIONS.md`, `docs/REGLES-CHEF.md`, `docs/RETOURS.md`, `EN-COURS.md`), aucun code.
- `filtres` : **vert** (1716 s, 554 classes, 3438 tests, 0 rouge, 935 sautés), joué une seule fois, dans un atelier neuf. `T1802NewNameTest`, `C18t32RetourAssistantTest` et `RepEtage1bRetourOuvertureTest` : 4 tests chacun, 0 sauté, 0 rouge, dans la grande suite.
- `prevol-classes` : **vert** (1086 s, 28 classes, 732 tests). `prevol-garde` : **vert** (1001 s, 50 classes, 774 tests).
- `prevol-modele` : **vert** (305 s, 521 classes, 2471 tests). `rejeux-1` : **vert** (2284 s, self-test compris). Les cinq pièces ont été jouées une seule fois chacune sur `e5f181fc9c`. `traces` lancé.

### `traces`, le juge et la tête finale (2026-12-30)

- `traces` : **VERT** (2074 s), 21 lots sur 21, tête `143cf5fa6a`, poussée par la porte.
- Textes de l'intégration `e4f58ab1f5` fusionnés : tête **`c918cc9511`**, 4 fichiers de `docs/` (`DECISIONS`, `REGLES-CHEF`, `RETOURS`, `EN-COURS`), aucun conflit, aucun code.
- Juge sur `c918cc9511` : **1214 écarts, à ne pas comparer au 1214 de l'intégration** (les deux ne lisent pas le même résumé de self-test) :

| Résumé de self-test lu | Intégration `e4f58ab1f5` | Paquet `c918cc9511` | Écart |
|---|---|---|---|
| ancien (T18-01, 2026-12-25) | 1194 | 1234 | trompeur : refusé côté paquet (autre code) |
| neuf (REP-ETAGE-1B, 2026-12-30) | 1214 | 1214 | trompeur : refusé côté intégration (autre code) |
| chacun le sien (résumé accepté) | 1194 | 1214 | **+20** |

- Un résumé refusé ajoute 20 lignes (19 gardes « pas vertes » et la ligne du refus) : c'est toute la différence entre 1234 attendu et 1214 lu. Les 21 écarts neufs du § 12 sont toujours là, `c3a7589ba7` est soldé, aucune fusion du paquet n'est sans trace. **Le paquet ajoute donc 20 écarts, comme prévu.**
- `prevol-controles` : **VERT** (526 s) sur `c918cc9511`. Les 7 morceaux sont verts sur le même code (`61e3be1ebe37`), chacun joué une seule fois, tampons relus par la fonction de la porte. **Pré-vol vert.**
- CI complète lancée sur `c918cc9511` : passage **1248** (`ci.yml`, à la main, puis `ci-attente.sh`, comme le dit la fiche ; pas `--large`, qui relancerait seul les jobs rouges).

### CI 1248 : rouge (2026-12-30, `c918cc9511`, run 52685065534)

- 20 jobs verts sur 22 : contrôles rapides, bancs 1/2 et 2/2, séparation, fumée sur émulateur, moteur (Linux et sanitizers), tous les bancs de son, APK de la CI, lots de tests 1 à 4 et 6 à 9. Rouge réel : « Unit tests (shard 5/9) ». « Build, unit tests, screenshots » est rouge par conséquence ; « Publish APK » sauté.
- 18779 tests, 2538 classes, 2 rouges, aux deux essais : `C18t92SongTabNameTest#wholeAt200` et `#theLatencyTipIsWholeAt200`. Extrait : « Assert failed: The component with (Text + InputText + EditableText contains 'Mon morceau' (ignoreCase: false) as substring) && (hasAnyAncestorThat(TestTag = 'audio_target')) is not displayed! » (`C18t92SongTabNameTest.kt:67`).
- Classe jouée seule (`--rerun`) : rouge sur `c918cc9511` (2 sur 8), verte sur la base `c1b5e25a85`. Vrai rouge : aucune relance de la CI.
- Dichotomie, classe seule à chaque fois : vertes `d154ba14d7`, `3cc8ebd7f6` (t18-04), `30096494c0`, `f3a09c4121`, `d6307d5fae` ; rouge `4c109c4de7` (entrée de rep-etage-1). Dans ce lot : `61e7f470c5` rouge, son parent vert.
- **Lot fautif : REP-ETAGE-1, commit `61e7f470c5`** (CMA-89, place gardée sous « Partie : A » sur la page Audio).
- Cause mesurée (360 × 780, police 200 %, Mode simple, test jetable non commité) : l'en-tête passe de 40 à 160 dp, soit 120 dp de blanc gardés pour une note qui n'est pas affichée. La liste `audio_tracks` a **0 dp** de haut, au repos comme en lecture : pistes, « Enregistrer » et carte « Enregistrer sur » sont tous invisibles. À 100 % : 256 dp ; à 130 % : 192 dp. Le message « Le moteur audio n'a pas démarré », propre au banc, prend 112 dp sous la liste, en plus : sans lui la page ne serait pas à zéro, mais très courte (non mesuré).
- Correction proposée, essayée en atelier jetable, non commitée : `AppRootTracks.kt`, `val kept = if (keepsNotePlace && !lying && LocalDensity.current.fontScale <= 1.3f) …`. À 200 % la liste revient à 120 dp au repos ; rien ne change à 100 et 130 %. `C18t92SongTabNameTest` 8/8, `Cma89RecordStaysPutTest`, `RythmeHeaderBigTextTest` verts.
- Prix de cette correction : au-dessus de 130 %, la note pousse à nouveau la page quand la musique part (70 dp à 200 %, et la liste tombe à 50 dp). CMA-89 n'est alors tenu que jusqu'à 130 %.
- `C18t92SongTabNameTest` est absente de `scripts/bench/garde-classes.txt` : à y entrer avec la réparation.

### Le juge : +20 trié, neuf preuves « rouge constaté » (2026-12-30)

- Ligne de la porte, morceau `traces` : la première « 24: judge: 1214 écarts (previous portal trace: 1225, docs/audits/ultra/portail/2026-12-25-t18-01) », la dernière « etage-1b: judge: 1214 écarts (previous portal trace: 1215, docs/audits/ultra/portail/2026-12-30-rep-etage-1) ». `PS_JUGE_BOOST` n'était pas posé (absent de l'environnement et de la commande ; aucun « boost » dans le journal du morceau).
- **Compte** : intégration 1194, paquet 1214, **paquet avec ces preuves 1202**, soit encore **+8**. Compté dans un atelier jetable sur `c918cc9511` plus les neuf dossiers, avec le résumé de self-test du paquet (accepté). Les preuves sont sur `eq/paquet-53`, pas sur `eq/paquet-53b` : il faut les y porter pour qu'elles comptent.
- Chaque preuve : test joué sur le parent du vert (rouge), puis sur le vert (vert), `--rerun`, XML bruts de Gradle.

| Vert | Parent | Test vu rouge puis vert |
|---|---|---|
| `00fe5228b8` | `4c203dbcc7` | `T1802AssistantTest#foldingAFamilyStopsTheExcerptAndTheOneBeingPrepared` (ferme aussi le rouge `4c203dbcc7`) |
| `439bd26208` | `4dbf3b945c` | `Tour11NoTechWordTest#theseScreensSayMorceauAndPartager` |
| `701ef2c5b9` | `003d5be13f` | `WorkshopLostSaysTest#aBrokenListTakenBackFromItsBackupIsSaidSoWithItsPieces` |
| `76e4201ac4` | `6c231bb05d` | `T1805MixTest#v2_073_theSimpleMixSaysTheVibesAreInPro` (les preuves T18-05 ferment aussi le rouge `dc637b96a9`) |
| `6d49b6c736` | `76e4201ac4` | `T1805MixTest#v2_127_aDoubleTouchBesideALoopPointTakesItAway` |
| `3e1092086f` | `6d49b6c736` | `T1805MixTest#v2_074_theLastPlaceTakenThePickerNamesTheFirstFreeOne` |
| `9951fed0cf` | `3e1092086f` | `T1805MixTest#v2_029_thePadsSentenceSaysToStartFromTheDot` |
| `1bb74ab6f9` | `aae8d11cba` | `Coquille3SeatTest#p1_theZoomChosenAfterNotesStaysWhenTheGridComesBack` |
| `6d55bbaaca` | `9951fed0cf` | `F58HindiSimpleTest#hindiSimpleModeSaysTheseWordsInEverydayHindi` |

Restent dix lignes neuves, **non payables** par cette preuve :

- `4bf5114982`, `4dbf3b945c`, `b77d711e49`, `cabc5d9fa1` : ne changent aucun fichier de l'appli, le juge exige une correction de code.
- `6c231bb05d` : change `T1805MixInSightTest` hors des fonctions @Test simples, ce que la règle refuse quel que soit le test nommé.
- `953c6d68da` et les rouges `9b7bb765de`, `5218ce96c8` qu'il devait fermer : ni son parent `d47f1a3ca8` ni lui ne compilent (`PianoRoll.kt:553`, `:561`, `:641`), aucun test ne peut y tourner.
- `aae8d11cba` : son parent `953c6d68da` ne compile pas.
- `8c5937aac5` (rouge) : son vert `15c8194256` ferme déjà le vieux rouge `c3a7589ba7`, même défaut ; un vert qui a fermé un rouge n'a pas sa preuve lue. Rejoué quand même (rouge sur `a073784b60`, vert sur `15c8194256`), preuve sans effet, donc non gardée.

Calcul : 10 neuves, moins 2 anciennes fermées (`c3a7589ba7`, `70ed951d2c`) = +8. `70ed951d2c` (hindi, SEA-29) se ferme par contrecoup : la preuve de `6d55bbaaca` nomme le test que ce vieux rouge avait ajouté. Ce n'est pas une réparation nouvelle de ce vieux défaut, dont le vert est `92cf88c658`.

À l'entrée, la relecture neuve doit écrire elle-même une ligne « rouge constaté : … » pour chacun des neuf verts (`docs/AIDE-FUSIONS-TESTS.md`, l. 56).

## 15. REP-ETAGE-1C entré, preuves posées : 22 lots, tête `4521c664f5`, CI 1249 verte (2026-12-30)

**Entrées.** `eq/rep-etage-1c` `f7a7d3c917` par la porte large : fusion `95b7e20f2f`, fiche `23683d9f05`. Il répare CI 1248 (`C18t92SongTabNameTest`).

La porte a d'abord refusé deux fois (`AppRootTracks.kt` aussi touché par `eq/rep-filtre`). Relais : 1C fusionnée dans `eq/rep-restes-mix` (`a3c3aae48c`, sans conflit), puis cette tête fusionnée par REP-FILTRE dans sa branche (`d5188d65dc`). Tests ciblés sur `a3c3aae48c` : 634, 99, puis les quatre sous-classes de `TutoJourneyTest` (75) : 0 rouge ; 227 sautés par leurs propres conditions. Aucune fusion hors portail.

**Preuves** (`1504667a1d`, documents seuls) : les 9 du paquet et les 9 de REP-PREUVES-53. Relecture neuve des 9 premières : `docs/audits/ultra/paquet-53-preuves-relecture.md`, sur `eq/paquet-53b`, 0 bloquant, 0 grave, 2 constats légers ; lecture des XML et du code, rien de rejoué.

**Juge mesuré** (`verifie-chantier.py`, résumé de self-test accepté) :

| Tête | Écarts |
|---|---|
| intégration `e4f58ab1f5` | 1194 |
| paquet avec les preuves `1504667a1d` | 1188 |
| tête finale `4521c664f5` | **1188** |

Avant les preuves (`c918cc9511`) : 1234 avec un résumé refusé, qui ajoute 20 écarts, soit 1214.

**Pré-vol : sept verts** (code `20bfb7e5c505`) : rejeux-1 2561 s, filtres 1476 s, prevol-garde 1069 s, prevol-modele 372 s, prevol-classes 1056 s, traces 95 s, prevol-controles 534 s sur `4521c664f5`. `C18t92SongTabNameTest` jouée : 8 tests, 0 rouge, 0 sauté.

`prevol-controles` a d'abord été rouge (`test_porte_large.py`, `Sentence2.test_traces_stopped_by_the_keyboard_or_a_closed_terminal_start_again_alone`, « 0 != 129 »). Cause : le lancement avec `nohup`, qui fait ignorer le signal HUP que ce test envoie. Prouvé côte à côte sur le même code : vert sans `nohup`, rouge avec. Rejoué en entier sans `nohup` : vert. Ne jamais lancer un morceau avec `nohup`.

**CI 1249** (run 52749833368, complète, à la main, sur `4521c664f546f8fabb9a84b2388d3b52753bf55e`) : verte, 24 travaux sur 24, premier essai, aucun relancement.

**Textes de l'intégration** : `e4f58ab1f5` est contenue dans le paquet, revérifié juste avant la CI.

**Ce qui n'est pas vert** :

- `ci-attente.sh` finit en code 1 pour un seul motif : 901 captures périmées (772 différentes, 129 sans référence), contre 871 au paquet 52 (CI 1246). Les 30 de plus n'ont pas été regardées. Précédent : paquet 49, entré avec 672 (`docs/DECISIONS.md`, 2026-12-23).
- Hérité, grave, ouvert (dit par 1C) : taille d'interface 130 % et lettres 150 ou 200 %, la liste de la page Audio tombe à 0 dp ; son reste moyen est ouvert aussi.

**Pour l'entrée** : la tête à entrer est `4521c664f5`. Ce § 15 est sur `eq/paquet-53`, pas sur `eq/paquet-53b` : `prevol-controles` ne vaut que sur la tête exacte. `eq/paquet-53b` garde donc un § 15 plus ancien (« refusé, en cours ») ; celui-ci le remplace.
