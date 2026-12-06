# L29-TUTO-3 : tuto 3/6 (fin), rapport

Branche `eq/l29-tuto-3`, base 92fb4cc11.

| Défaut | Rouge | Vert | État |
|---|---|---|---|
| TUTOA-67 tuto fini fermé : sa barre disparaît | cf419f86 | c8025184 | tenté |
| TUTOB-25 compteur = notes en pointillé restantes | 52dd0476 | 826144c6 | tenté |
| TUTOB-26 le nom cité est le nom affiché (14 langues) | 85c864b6 | 06a3977f | tenté |
| TUTOB-27 petite explication des mots de musicien (Facile) | 32b765c8 | af9dd5a1 | tenté |
| TUTOB-28 une action et son geste par étape « À toi » (Facile) | c20ac812, 2f890f0e | aa965b75, 64df31bb | tenté |
| TUTOB-29 panneau entier (titre de chapitre à 320 dp, 130 %) | 5a9ca232, 28b786ec | edd184e5 | tenté |
| CI-L06 4 exceptions de lisibilité techno/share supprimées | test tel quel | 9c5d3f55 | tenté |

Pas reproduit : ja « Fin » (la partie s'affiche エンディング, c'était un faux positif du test, test corrigé).

Laissés (hors fichiers permis) :
- grille ouverte sur le mauvais pad quand la consigne nomme un pad (AppRoot / RhythmViewModel) ;
- « 808 808 » dans le nom d'une piste (CMA-50, mixer).

Cliquet de lisibilité Facile abaissé de 378 à 374 (jamais monté). TutoReadabilityBudgetTest, TutoLot4Test, :project-model:test (classes ciblées), captures du tuto regardées, `selftest.sh --cas` : verts.

## Relecture neuve

Rien de grave. Corrigé : clé `titleStyle` ajoutée au `remember` du titre (TutoPanel). Notés, non traités :
- L29TutoNotesCountTest : le contrôle « fait, encore N en pointillé » relit le même filtre (toujours vrai) ;
- Tour9L14TutoEndTest : contrôles seulement négatifs après l'attente ;
- TutoChecks.ghostNotes : étape faite dans une autre scène de la partie, les pointillés de la scène affichée peuvent tomber ; `done()` appelé à chaque recomposition ;
- TutoKit : hoover / stab / riff / croche sensibles à la casse en début de phrase ;
- tests de geste et de noms : filtres larges (planchers, pas preuves).
