# REP-TUTO-PARTIES : rapport

Branche `eq/rep-tuto-parties`, code testé `dde6818a`.

| Défaut | État | Preuve |
|---|---|---|
| RET-326 bis | tenté dans les 7 tutos qui ont une Intro 2 ; house : sans objet (son morceau n'en a pas) | `RepTutoPartiesTest#theIntro2HasItsStepBetweenTheIntroAndTheDrop` : rouge b1723520, vert 8c177545 |
| RET-327 bis | tenté dans acid_techno, acidcore, hard_techno et minimal ; detroit, industrial_techno, retro_techno : sans objet (pas de Montée) | `RepTutoPartiesTest#theMonteeHasItsStepAtItsPlace` : mêmes commits |
| PARTIES-TOUS | tenté dans 36 tutos ; techno : Drop 2 et Fin non pris | `RepTutoPartiesTest#everyPartOfEverySongHasItsStepInOrder` : mêmes commits |
| ETAPE-3SUR5 | tenté | `RepTutoPartiesCounterTest` (Acid Techno, House) : mêmes commits |

## Non pris
- Techno, Drop 2 et Fin : `RepTuto1PartsInOrderTest` (hors de la fiche) veut `map_phrases` juste après la Montée. À faire avec ce test dans un autre lot.

## Tests
tests: *RepTutoParties*, *RepTuto1*, TutoTest, CountWordsTest, TutoRead*, :project-model:test
fichiers: project-model/src/main/resources/tutos/*.json (37), project-model/src/main/resources/i18n/*/tuto_rep1.json (14), project-model/src/test/resources/tuto/pro-step-ids.txt, project-model/src/test/kotlin/com/pocketstudio/model/tuto/RepTutoPartiesTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTutoPartiesCounterTest.kt, docs/decisions/rep-tuto-parties.md
chemin: Tuto, « Comprendre les parties », Acid Techno | test: RepTutoPartiesCounterTest#acidTechnoCountsEveryPart
chemin: Tuto, « Comprendre les parties », House | test: RepTutoPartiesCounterTest#houseCountsEveryPart

- `:project-model:test` entier, sur 8c177545 : 1631 tests, 0 rouge (2 sautés, d'avant ce lot).
- Appli, sur 8c177545 : 40 tests ciblés, 0 rouge.
- `garde-transverse.sh` entier, sur 8c177545 : VERT, 14 classes, 551 tests.
- Robot du tuto, sur dde6818a (intégration fusionnée, textes et docs seulement) : 0 chapitre bloqué, 0 grave ; finitions : 8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe, les mêmes nombres qu'à REP-TUTO-1.
- 37 phrases neuves, traduites en 14 langues. Aucune clé orpheline.

controle: tuto-sweep | code testé: dde6818a | bloqués: 0 | graves neufs: 0

## Ce qui n'est pas vert
- Rien de vu ni d'entendu sur un téléphone ; le siège de contrôle du tuto n'est pas joué (mode boost).
- Techno sans étape pour son Drop 2 et sa Fin.
- Pendant une étape écoutée par ses briques (Intro 2, certaines Fins et Montées), aucun bloc ne s'allume seul sur la carte.
- Les traductions n'ont pas été relues par un natif.
