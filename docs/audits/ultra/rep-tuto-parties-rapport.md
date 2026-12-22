# REP-TUTO-PARTIES : rapport

Branche `eq/rep-tuto-parties`, code testé `2ab924d1`.

| Défaut | État | Preuve |
|---|---|---|
| RET-326 bis | tenté dans les 7 tutos qui ont une Intro 2 ; house : sans objet (son morceau n'en a pas) | `RepTutoPartiesTest#theIntro2HasItsStepBetweenTheIntroAndTheDrop` : rouge b1723520, vert 8c177545 |
| RET-327 bis | tenté dans acid_techno, acidcore, hard_techno et minimal ; detroit, industrial_techno, retro_techno : sans objet (pas de Montée) | `RepTutoPartiesTest#theMonteeHasItsStepAtItsPlace` : mêmes commits |
| PARTIES-TOUS | tenté dans 36 tutos ; techno : Drop 2 et Fin non pris | `RepTutoPartiesTest#everyPartOfEverySongHasItsStepInOrder` : mêmes commits |
| ETAPE-3SUR5 | tenté | `RepTutoPartiesCounterTest` (Acid Techno, House) : mêmes commits |
| Relecture n° 1, 2, 3 et 6 (texte d'Intro qui ne dit pas ce qu'on entend) | tenté : acid_techno, industrial_techno, retro_techno, trance, uk_garage | `RepTutoPartiesTest#whatArrivesWasNotThereBefore` et `#theGarageIntroNamesTheRimAndTheShaker` : rouge 1c107f49, vert 2ab924d1. Trance n'était pas rouge : le clap et le charley ouvert y arrivaient sans être nommés, corrigé sans test rouge |

## Non pris
- Techno, Drop 2 et Fin : `RepTuto1PartsInOrderTest` (hors de la fiche) veut `map_phrases` juste après la Montée. À faire avec ce test dans un autre lot.

## Tests
tests: *RepTutoParties*, *RepTuto1*, TutoTest, CountWordsTest, TutoRead*, :project-model:test
fichiers: project-model/src/main/resources/tutos/*.json (37), project-model/src/main/resources/i18n/*/tuto_rep1.json (14), project-model/src/test/resources/tuto/pro-step-ids.txt, project-model/src/test/kotlin/com/pocketstudio/model/tuto/RepTutoPartiesTest.kt, app/src/test/java/com/pocketstudio/app/tuto/RepTutoPartiesCounterTest.kt, docs/decisions/rep-tuto-parties.md
chemin: Tuto, « Comprendre les parties », Acid Techno | test: RepTutoPartiesCounterTest#acidTechnoCountsEveryPart
chemin: Tuto, « Comprendre les parties », House | test: RepTutoPartiesCounterTest#houseCountsEveryPart

- `:project-model:test` entier, sur 2ab924d1 : 1633 tests, 0 rouge (2 sautés, d'avant ce lot).
- Appli, sur 2ab924d1 : 41 classes ciblées du tuto, 120 tests, 0 rouge.
- `garde-transverse.sh` entier, sur 2ab924d1 : VERT, 14 classes, 551 tests.
- Robot du tuto, sur 2ab924d1 : 0 chapitre bloqué, 0 grave ; finitions : 8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe, les mêmes nombres qu'à REP-TUTO-1.
- 38 phrases neuves, traduites en 14 langues. Aucune clé orpheline.

controle: tuto-sweep | code testé: 2ab924d1 | bloqués: 0 | graves neufs: 0

## Ce qui n'est pas vert
- Rien de vu ni d'entendu sur un téléphone ; le siège de contrôle du tuto n'est pas joué (mode boost).
- Techno sans étape pour son Drop 2 et sa Fin.
- Pendant une étape écoutée par ses briques (toutes les étapes en `parts:`), aucun bloc ne s'allume seul sur la carte.
- Drop 2 de neuf tutos et Montée de trois tutos : l'écoute garde une brique que « À toi » enlève (`docs/decisions/rep-tuto-parties.md`).
- Textes d'Intro d'avant ce lot, faux sur ce qu'on entend, pas corrigés (comptes de notes de la relecture) :
  - « sans batterie » alors que les charleys jouent : reggaeton, synthwave, pop (le kick aussi, et pas de piano) ;
  - brique annoncée absente ou exclue mais jouée : acid_house (ni 303 ni charley, le kick seul), amapiano (le kick joue), deep_house (le piano joue), riddim et neurofunk (pas de nappe), speed_garage (pas d'orgue), jungle (pas de basse), jump_up (batterie seule, pas d'ambiance) ;
  - « seul(e) » alors que d'autres briques jouent : trap, drill, phonk, lofi, boom_bap.
- Pop, Fin (texte neuf) : « les briques s'en vont, la mélodie reste », mais le kick et les charleys restent aussi. Dubstep, Fin (texte neuf) : la percussion joue sans être nommée.
- Les traductions n'ont pas été relues par un natif.
