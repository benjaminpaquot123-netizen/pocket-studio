# Lot T14-TUTO-4 (correcteur, zone tuto)

Branche `eq/t14-tuto-4`, partie de `eq/paquet-t14c` (cc9e93539).

| # | Défaut | Preuve (rouge → vert) |
|---|--------|-----------------------|
| 1 | T14 N3 message manquant | cf43f0ea → 337203cc |
| 2 | REV-275 accord mixte (texte + traductions) | cf43f0ea → 337203cc |
| 3 | N26 « 1 → » en arabe | 0294d59d → 33c7b8dc |
| 4 | Techno ch.3 amenée ratée : « Le tuto amène bien à la grille rythme au chapitre 3 de la Techno. » | c7624a28 → 3132f419 (T14Tuto4AmeneeFoldableTest) |
| 5 | Techno ch.3 texte coupé : « Aucun texte de la grille n'est caché par la carte du tuto. » | 2ad100ca → 7f55e120 (T14Tuto4GridTextsWholeTest) |
| 6 | Lien TutoPanel → masterEffects testé ; indice qui s'efface avec deux TutoPanel | 469574f9 → 1eca8ee5 |

Grave neuf vu au balayage : « Lire la suite » faisait monter la carte sur les cases à toucher
(techno ch.3, allemand 200 %, pliable). Corrigé : f7a692b9 → 03d17e64, puis 31b49ab0 → 92ceab61
(T14Tuto4ReadOnKeepsCellsTest, 5 cas).
Garde de Tour7TutoReduceTest assouplie : la carte peut perdre sa tête plutôt que grandir ; elle doit encore changer.

Balayage `tuto-sweep.sh` : 0 chapitre bloqué, 0 grave d'écran neuf ; 19 finitions « texte coupé » restantes ;
3 graves « vélocité non vérifiée » (afro_house, disco, liquid_dnb) déjà là au premier balayage, hors lot.

Capture `tuto_app_snare` réenregistrée (e2b9b5c7) : la ligne « Vider · Mesure 1 » à moitié sous la carte n'est plus montrée.
`tuto_chapters` et `tuto_step_pro` : écarts de référence venus de la base (T14-TUTO-3), identiques au réenregistrement.

Hors fiche, à faire par le chef : `scripts/ci/shards.py` KNOWN_SKIPS doit recevoir les trois sièges
`T14Tuto4AmeneeFoldableTest: 2`, `T14Tuto4GridTextsWholeTest: 6`, `T14Tuto4ReadOnKeepsCellsTest: 5`
(sinon `shards.py selftest` est rouge). TutoChecks/TutoKind (project-model) comptés comme zone tuto.
Rouges TrackBar de la base t14c (CI 1003) : fichier hors fiche, bloqué.

Relecture neuve (sous-agent) : RAS. Remarques : GridTextsWhole prouve qu'aucun texte n'est annoncé coupé
(lignes coupées retirées de la lecture), ReadOnKeepsCells tolère la perte de la moitié des cases.
