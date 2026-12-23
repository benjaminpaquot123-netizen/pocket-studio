# C18T-DOUTES : relecture neuve

relu : 34c93912a832d25b8236de126c155ffc2d013455

Relu : `c18t-doutes-rapport.md` et les six classes de tests, face aux énoncés du tri et aux fiches des lots.
Rejoué en trois passages : 33 confirmés sur 45 et les 7 écartés, chacun avec son témoin. Tous les résultats obtenus sont ceux du rapport, et tous les témoins sont verts. Les désaccords portent sur le sens d'un vert ou d'un rouge, pas sur sa couleur.

Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`, RVM = `A/rhythm/RhythmViewModel.kt`.

## Verdicts rejoués

| Id | Obtenu | D'accord | Pourquoi |
|---|---|---|---|
| S10 (grave) | rouge | oui | le manque de mémoire traverse le `catch (Exception)` de `loadPackKit` ; remarque 6 |
| S20 (grave) | rouge (deuxième piste) | oui | le changement de piste seul est vert, le rapport le dit |
| S01, S02, S04, S06, S08, S09, S11, S14, S15 | rouge | oui | le rouge porte sur ce que l'utilisateur voit ou entend |
| S16, S19 | rouge | oui | vrais, mais rares ; remarque 7. S19 : la prise courte est verte |
| S22 | rouge | oui | prouve l'échec non dit, pas la durée limite (le rapport le dit) |
| S23 | rouge | oui | le test appelle `resetMixLevels()` sans passer par le bouton |
| S25, S26, S28 | rouge | oui | |
| S29 | rouge (deux tests) | oui | états du Live posés à la main ; le compte par piste de `Engine.cpp` va dans le même sens |
| V1-030, 184, 194, 195, 201, 211, 223, 235 | rouge | oui | mesures prises sur l'écran affiché |
| V1-050 | rouge | oui, en partie | la moitié « Continuer sans rien de commencé » n'est pas jouée ; remarque 8 |
| V1-082 | rouge en bas à droite, vert en bas au milieu | oui | |
| V1-225, 228 | rouge | oui | |
| V1-041 | rouge | oui pour le défaut, pas pour le test | remarque 3 |
| V1-104 | rouge | oui pour le défaut, pas pour la phrase | remarque 2 |
| S12 (écarté) | vert | oui | un seul bouton ouvre la découpe, et il n'est dessiné que si le son est là |
| V1-011 (écarté) | vert (deux tests) | oui | boutons entiers sur la capture ; les noms y sont tout petits |
| **V1-023 (écarté)** | vert | **non** | la moitié « marquée » n'est pas prouvée, et la capture la montre fausse ; remarque 1 |
| V1-042 (écarté) | vert (deux tests) | oui | |
| V1-049 (écarté) | vert | oui, avec réserve | le test ouvre `open_library` ; équivalence avec « Changer le son » du Pad Live non vérifiée |
| V1-170 (écarté) | vert | oui | le doigt est bien posé sur la poignée |
| V1-179 (écarté) | vert | en partie | ne vaut que pour une piste ajoutée ; remarque 5 |

## Remarques

1. **Grave : V1-023 est écarté à tort, pour moitié.** La phrase demande que la case à adoucir soit « visible et marquée ». Visible : oui, le panneau se replie. Marquée : non. La capture écrite par le test (`app/build/doutes/v1-023.png`) montre l'anneau autour de la grille entière et rien sur la case 15. Le test affirme seulement que `tuto_spot_ring` existe, or le cadre de ce nœud est tout l'écran : il serait vert où que soit l'anneau. Le rapport le note en « Remarque » mais classe le défaut écarté : personne ne le réparera. À faire : passer la moitié « marquée » en confirmé, avec un test qui compare l'anneau, ou une marque, au cadre de la case. Piste : `TutoHints.cells` ne marque que les cases vides (`A/rhythm/RhythmScreen.kt`, vers 1160, `velocity == null`), et `TutoHints.erase` que les coups à enlever ; je n'ai trouvé aucune marque pour un coup à adoucir.
2. **Gêne : V1-104, la phrase d'acceptation est déjà verte.** « Retour depuis un pack » marche (`controlV1_104_backFromAFolderKeepsIt`). Le rouge est un autre chemin : le retour après une recherche (`BackHandler` de `A/library/SoundShelfBrowser.kt` 380-414 ne regarde que le dossier ouvert). Phrase à donner au lot : « Après une recherche, retour me rend la liste ; le choix reste ouvert. »
3. **Gêne : V1-041, le test s'arrête avant ▶.** Il échoue à sa première assertion, au retour sur « Mon morceau », après un seul pad joué depuis le Mix. Le défaut du tri (la boucle continue) est bien vu, mais le test ne dit pas ce que fait ▶ ensuite. Une réparation du seul ▶ le laisserait rouge. Le lot doit choisir lequel des deux il répare et adapter le test.
4. **Gêne : V1-150, il manque des fichiers au lot.** Le rapport n'ajoute que `KitAndPadSheets.kt` à C18T-66, mais cite aussi `A/mixer/Console.kt` 551-565 (permis seulement chez C18T-16, déjà fini) et `A/ui/AppRoot.kt` 790 et 873. À ajouter, ou à répartir.
5. **Gêne : V1-179, écarté pour une piste ajoutée seulement.** `PM/guide/GuideStart.kt` 41-49 ne lit que `p.tracks` : changer le son de la première piste ne coche pas la carte. C'est C18-rythme-414, tenu par C18T-67. Le test touche le premier `track_sound_` venu ; comme il est vert, ce ne peut être que le son d'une piste ajoutée (déduit du code, non relevé à l'écran). Le rapport doit renvoyer à 414 pour que V1-179 ne serve pas à le fermer.
6. Détail : S10, « reste occupée » est l'effet du banc ; sur le téléphone, l'erreur non rattrapée fermerait l'appli. `importPack`, nommé par le tri, n'est pas mentionné : à la lecture (RVM 8590-8625), son `runCatching` rattrape le manque de mémoire, donc rien à y réparer.
7. Détail : S16 n'arrive que si les huit pistes audio se remplissent pendant le gel ; avant, un message existe. S19 est très rare aussi. À dire au lot pour l'ordre des réparations.
8. Détail : V1-050, `GuideStart.kt` (C18T-67) est cité sans le « + » qui signale un fichier hors du lot désigné.
9. Détail, chemins et noms : `TranscribeCard.kt` est dans `A/synth/` ; `Spotlight.kt` est dans `A/learn/`, hors de la fiche C18T-53 et sans « + » ; `MuteSolo.kt` (V1-182) sans « + » ; `PartIntentsTest` ligne 59 attend « Intro 3 », pas « Intro 2 ».

## Sondage du rapport

- Comptes : 45 (19 S et 26 V1), 7 et 3, soit 55. Justes.
- Une vingtaine de renvois à des lignes de code ouverts : justes, hors remarque 9. « 30 fichiers s'en servent » : exact.
- Lots désignés comparés à une vingtaine de fiches : justes, hors remarques 4, 8 et 9. Les « lot neuf » contrôlés le sont bien.
- Anciens tests cités : les 22 classes et les 7 méthodes cherchées existent.
- Trois non jouables : raisons acceptables à la lecture.

## Non vérifié

- Douze confirmés non rejoués : V1-046, 065, 088, 091, 110, 114, 150, 169, 181, 182, 190, 216 (150 : seuls le rapport et la fiche sont relus).
- La colonne « Déjà réparé ? » et les essais sur la pile de lots, dont S20 vert sur C18T-21.
- La vraie bibliothèque de calage du son (60 et 70 ms), les rouges hérités, KNOWN_SKIPS.
- S13 et S24 dans le code. Aucun essai sur un vrai téléphone.

Verdict : 0 bloquant, 1 grave

## Deuxième passage

relu : 73017c485

Rejoué : les sept tests V1-023 et V1-041 de `C18tDoutesSieges2Test`. Trois rouges (`v1_023_theCellToSoftenIsMarked`, `v1_041_theSongPlaysWholeAfterOneSoundAlone`, `v1_041_playStartsTheSongAfterOneSoundAlone`), quatre verts dont les trois témoins. Captures de V1-023 regardées en entier.

- **V1-023 : réglé.** Le test compare la case 15, demandée, à la 13, que personne ne demande : 0 % d'écart ; le témoin voit 68 % sur une case à poser et 0 % entre deux cases ordinaires. La capture dit la même chose. Limite (détail) : seuls les 27 % de droite de la case sont lus ; une marque posée à gauche, ou tout autour hors de la case, resterait rouge.
- **V1-041, la cause est juste** : quitter le Mix appelle `stopAlone` (`A/ui/AppRoot.kt` 2869), qui laisse tourner la boucle parce que la musique jouait avant (`resume`) ; `toggleWholeSong` voit « ça joue » sans « ⟳ Partie » et arrête. C18T-83 est le bon lot.
- Comptes recomptés : 46 (19 S et 27 V1), 6, 3, soit 55 lignes, sans doublon. Les remarques 2 et 4 à 9 sont bien reprises.

### Ce qui reste faux

1. **Grave : V1-041, la nouvelle phrase et le nouveau test contredisent C18-rythme-371, réparé dans le même lot.** Dans ce parcours, le morceau joue déjà (`demo_play`) avant « Écouter seul ». 371 demande que ce morceau continue quand l'écoute seule s'éteint, et `docs/DECISIONS.md:1255` que la musique continue. Une fois 371 réparé, le morceau joue donc déjà au retour sur « Mon morceau » : la touche unique sur ▶ est alors un ■, elle l'arrête, et `v1_041_playStartsTheSongAfterOneSoundAlone` reste rouge (déduit du code de `toggleWholeSong` 10644-10650, non joué). Pour le verdir, le réparateur devrait casser 371 ou le bouton d'arrêt.
   À faire : phrase « Le morceau joue, j'écoute un son seul dans le Mix, je reviens : le morceau continue en entier, partie après partie. » Le test à verdir est l'ancien, `v1_041_theSongPlaysWholeAfterOneSoundAlone`. Garder le nouveau comme constat du défaut d'aujourd'hui, en écrivant qu'il ne doit pas être copié dans le lot, ou lui faire accepter « le morceau joue » avant ▶.
2. Détail : la ligne V1-041 doit dire que le morceau jouait avant (parti du silence, `stopAlone` arrête la boucle et ▶ marche, à la lecture) et citer `docs/DECISIONS.md:1255`.

Non vérifié de plus : les autres tests n'ont pas été rejoués, leur code n'a pas changé.

Verdict : 0 bloquant, 1 grave

## Troisième passage

relu : 01aebf3a5

V1-041 seulement, rejoué : les deux tests sont rouges, le témoin est vert. **Le grave est réglé.** La nouvelle phrase s'accorde avec C18-rythme-371 et `docs/DECISIONS.md:1255`. Le test de ▶ accepte le morceau déjà reparti au retour, et l'ancien reste celui à verdir : une seule réparation peut les rendre verts tous les deux (à la lecture ; aucune réparation n'est jouée ici). La ligne du rapport et son § 4 disent la même chose que les tests.

Rien ne reste faux à ma connaissance. Les listes « Non vérifié » des deux premiers passages tiennent toujours.

Verdict : 0 bloquant, 0 grave
