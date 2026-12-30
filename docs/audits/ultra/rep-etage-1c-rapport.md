# REP-ETAGE-1C : la page Audio à 200 % (rapport)

Base : 0602a7ba0c1e6ce4841799831bfbd384a55dd2b0 (tête d'`eq/rep-etage-1b`). Branche : `eq/rep-etage-1c`. Code testé : 4e6f16a56f ; `a320773858` a exactement la même appli et les mêmes tests. Tout est « tenté » (pas encore constaté par un testeur neuf). `engine/`, `project-model/` et les textes ne sont pas touchés.

tests: *C18t92SongTabNameTest *RepEtage1cAudioBigTextTest *Cma89RecordStaysPutTest *RythmeHeaderBigTextTest
fichiers: app/src/main/java/com/pocketstudio/app/ui/AppRootTracks.kt app/src/test/java/com/pocketstudio/app/ui/RepEtage1cAudioBigTextTest.kt scripts/bench/garde-classes.txt docs/decisions/rep-etage-1c.md docs/lots/REP-ETAGE-1C.md

## Liste des chemins

chemin: Audio, Mode simple, lettres à 200 %, carte « Enregistrer sur » | test: RepEtage1cAudioBigTextTest#atTwiceTheTextTheTargetCardAndTheTabNameAreInSight
chemin: Audio, ▶ à 100 % | test: RepEtage1cAudioBigTextTest#recordStaysPutAt100
chemin: Audio, ▶ à 130 % | test: RepEtage1cAudioBigTextTest#recordStaysPutAt130
chemin: Audio, ▶ à 150 % | test: RepEtage1cAudioBigTextTest#recordStaysPutAt150
chemin: Audio, ▶ à 200 % | test: RepEtage1cAudioBigTextTest#recordStaysPutAt200

## Défauts

corrige: REP-ETAGE-1C-1 | gravité: grave

| Point | Phrase | État |
|---|---|---|
| 1 | À 200 %, sur la page Audio du Mode simple, je vois la carte « Enregistrer sur » et le nom de l'onglet. | tenté : rouge avant, vert après |
| 2 | À 100 % et 130 %, « Enregistrer » reste sous mon doigt quand la musique part. | tenu, et aussi à 150 et 200 % |

- Cause : la place gardée pour la plus longue note de lecture (CMA-89) grandit avec les lettres ; à 200 % elle ne laissait rien à la liste.
- Correction : au-dessus de 130 %, sur cette page tenue droite, la note que ▶ fait venir n'est ni affichée ni réservée.

## Mesuré (360 × 780 dp, avec le message « moteur audio » du banc)

| Lettres | Liste avant | Liste après, au repos et en lecture | « Enregistrer » bouge |
|---|---|---|---|
| 100 % | 256 dp | 256 dp | non |
| 130 % | 192 dp | 192 dp | non |
| 150 % | 127 dp | 211 dp | non |
| 200 % | 0 dp | 120 dp | non |

## Joué

- C18t92SongTabNameTest : 2 rouges sur 8 au parent `d274daf9f9`, 8 verts après, sans être changée. Preuve : `docs/audits/ultra/rouges-constates/4e6f16a56fd59ea33fa04cdca63078c9cc8f3d39/`.
- RepEtage1cAudioBigTextTest : 2 rouges sur 5 avant (la carte à 200 %, « Enregistrer » à 200 %), 5 verts après.
- Avec Cma89RecordStaysPutTest (non changée), RythmeHeaderBigTextTest, Tour11SPartHeaderWordsTest et les classes de REP-ETAGE-1 et 1B : 21 classes, 87 tests, 2 sautés, 0 rouge.
- ProjectSessionTwoThreadsTest (REP-ETAGE-1, project-model) : verte.
- `scripts/bench/garde-transverse.sh` : vert, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Juge du chantier (sans résumé) : 1235 écarts sur la base, 1235 ici.
- Écrans entiers regardés à 100 et 200 %, pendant la lecture.

## Pourquoi un vert refait

Le titre du vert `4e6f16a56f` ne nommait pas le test de son rouge, et le juge montait de 1. Sans réécrire l'histoire : `b0349984da` l'a défait (l'appli y est celle du rouge), `a320773858` l'a refait à l'identique sous le titre du rouge.

## Ce qui n'est pas vert

- Limite voulue : au-dessus de 130 %, la page Audio ne montre plus la phrase « En boucle… ▶ joue cette partie seule. ». Le haut de l'écran dit « en boucle » et « cette partie », mais « en boucle » y est déjà rogné à 200 % (vu sur la capture, d'avant ce lot, non touché).
- Rouge hérité connu, non touché : `ArchitectureRulesTest#oneSoundBrowser`.
- Aucune CI lancée, aucun vrai téléphone, aucun testeur neuf.
